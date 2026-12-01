package com.infogiant.polybhasapro.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.infogiant.polybhasapro.audio.SpeechManager
import com.infogiant.polybhasapro.audio.SpeechUiState
import com.infogiant.polybhasapro.data.local.AssetDatabaseLoader
import com.infogiant.polybhasapro.data.local.UserPreferencesRepository
import com.infogiant.polybhasapro.data.model.AppThemeMode
import com.infogiant.polybhasapro.data.model.ExamType
import com.infogiant.polybhasapro.data.model.OfflineCourseDatabase
import com.infogiant.polybhasapro.data.model.ProficiencyTier
import com.infogiant.polybhasapro.data.model.ProgressionPath
import com.infogiant.polybhasapro.data.model.UserPreferences
import com.infogiant.polybhasapro.reminder.ReminderScheduler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StudyBlock(
    val id: String,
    val title: String,
    val durationMinutes: Int,
    val detail: String
)

data class SessionTimerState(
    val activeBlockIndex: Int = 0,
    val secondsRemaining: Int = 15 * 60,
    val isRunning: Boolean = false,
    val completedBlockIds: Set<String> = emptySet()
)

data class FeasibilityAssessment(
    val isRealistic: Boolean,
    val headline: String,
    val advice: String
)

class PolyBhasaViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application)
    val speechManager = SpeechManager(application)

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserPreferences()
    )

    val speechState: StateFlow<SpeechUiState> = speechManager.state

    private val _database = MutableStateFlow<OfflineCourseDatabase?>(null)
    val database: StateFlow<OfflineCourseDatabase?> = _database.asStateFlow()

    val studyBlocks: List<StudyBlock> = listOf(
        StudyBlock("vocab", "Vocabulary Drills", 15, "Review 10 words with tap-to-reveal Nepali meaning & audio"),
        StudyBlock("grammar", "Grammar & Tier Skill", 20, "Study 1 core rule, SVO/tense pattern, or Band 6–8 upgrade"),
        StudyBlock("quiz", "Quiz & Error Fix", 15, "Practice timed MCQs & diagnostic error-correction items"),
        StudyBlock("speak", "Speaking Out Loud", 10, "Shadow model answer & check fluency with SpeechRecognizer")
    )

    private val _timerState = MutableStateFlow(SessionTimerState())
    val timerState: StateFlow<SessionTimerState> = _timerState.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            _database.value = AssetDatabaseLoader.loadDatabase(getApplication())
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun saveGoal(examType: ExamType, current: Double, target: Double, months: Int) {
        viewModelScope.launch { prefsRepo.updateGoal(examType, current, target, months) }
    }

    fun skipOnboarding() {
        viewModelScope.launch { prefsRepo.skipOnboarding() }
    }

    fun toggleWordMastered(wordId: Int) {
        viewModelScope.launch { prefsRepo.toggleWordMastered(wordId) }
    }

    fun toggleLessonCompleted(lessonId: String) {
        viewModelScope.launch { prefsRepo.toggleLessonCompleted(lessonId) }
    }

    fun markSpeakingDone(promptId: String) {
        viewModelScope.launch { prefsRepo.markSpeakingDone(promptId) }
    }

    fun saveQuizScore(score: Int, total: Int) {
        viewModelScope.launch { prefsRepo.saveQuizResult(score, total) }
    }

    fun applyDiagnosticResult(estimatedBand: Double) {
        viewModelScope.launch { prefsRepo.saveDiagnosticBand(estimatedBand) }
    }

    fun updateReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            prefsRepo.updateReminder(enabled, hour, minute)
            val ctx = getApplication<Application>()
            if (enabled) {
                ReminderScheduler.scheduleDailyReminder(ctx, hour, minute)
            } else {
                ReminderScheduler.cancelReminder(ctx)
            }
        }
    }

    fun selectStudyBlock(index: Int) {
        val block = studyBlocks.getOrNull(index) ?: return
        timerJob?.cancel()
        _timerState.value = _timerState.value.copy(
            activeBlockIndex = index,
            secondsRemaining = block.durationMinutes * 60,
            isRunning = false
        )
    }

    fun toggleTimerRunning() {
        val current = _timerState.value
        if (current.isRunning) {
            timerJob?.cancel()
            _timerState.value = current.copy(isRunning = false)
        } else {
            _timerState.value = current.copy(isRunning = true)
            timerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    val state = _timerState.value
                    if (!state.isRunning) break
                    if (state.secondsRemaining > 1) {
                        _timerState.value = state.copy(secondsRemaining = state.secondsRemaining - 1)
                    } else {
                        val doneId = studyBlocks[state.activeBlockIndex].id
                        val nextIdx = (state.activeBlockIndex + 1).coerceAtMost(studyBlocks.lastIndex)
                        val nextBlock = studyBlocks[nextIdx]
                        _timerState.value = state.copy(
                            isRunning = false,
                            secondsRemaining = if (nextIdx != state.activeBlockIndex) nextBlock.durationMinutes * 60 else 0,
                            activeBlockIndex = nextIdx,
                            completedBlockIds = state.completedBlockIds + doneId
                        )
                        break
                    }
                }
            }
        }
    }

    fun resetActiveBlockTimer() {
        timerJob?.cancel()
        val idx = _timerState.value.activeBlockIndex
        val block = studyBlocks[idx]
        _timerState.value = _timerState.value.copy(
            secondsRemaining = block.durationMinutes * 60,
            isRunning = false
        )
    }

    fun markActiveBlockDone() {
        val idx = _timerState.value.activeBlockIndex
        val id = studyBlocks[idx].id
        val nextIdx = (idx + 1).coerceAtMost(studyBlocks.lastIndex)
        timerJob?.cancel()
        _timerState.value = _timerState.value.copy(
            completedBlockIds = _timerState.value.completedBlockIds + id,
            activeBlockIndex = nextIdx,
            secondsRemaining = studyBlocks[nextIdx].durationMinutes * 60,
            isRunning = false
        )
    }

    fun resolveTierForUser(prefs: UserPreferences, db: OfflineCourseDatabase): ProficiencyTier? {
        val ieltsEquiv = if (prefs.examType == ExamType.IELTS) {
            prefs.currentScore
        } else {
            when {
                prefs.currentScore < 30 -> 3.0
                prefs.currentScore < 43 -> 4.5
                prefs.currentScore < 59 -> 6.0
                else -> 7.5
            }
        }
        return when {
            ieltsEquiv < 3.8 -> db.proficiencyTiers.getOrNull(0)
            ieltsEquiv < 5.3 -> db.proficiencyTiers.getOrNull(1)
            ieltsEquiv < 6.8 -> db.proficiencyTiers.getOrNull(2)
            else -> db.proficiencyTiers.getOrNull(3)
        } ?: db.proficiencyTiers.firstOrNull()
    }

    fun resolveRecommendedPath(prefs: UserPreferences, db: OfflineCourseDatabase): ProgressionPath? {
        val examKey = if (prefs.examType == ExamType.IELTS) "IELTS" else "PTE"
        val matching = db.progressionPaths.filter { it.exam.contains(examKey, ignoreCase = true) }
        if (matching.isEmpty()) return db.progressionPaths.firstOrNull()
        return matching.minByOrNull { path ->
            val start = path.startScore.filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 5.0
            kotlin.math.abs(start - prefs.currentScore)
        }
    }

    fun assessFeasibility(
        examType: ExamType,
        current: Double,
        target: Double,
        months: Int
    ): FeasibilityAssessment {
        val delta = target - current
        if (delta <= 0.0) {
            return FeasibilityAssessment(
                isRealistic = true,
                headline = "Maintenance & Band Polishing",
                advice = "Your target matches your current level. Use daily 60m sessions to lock in error-free accuracy."
            )
        }
        return if (examType == ExamType.IELTS) {
            val maxRealisticJump = months * 0.75 + 0.25
            if (delta <= maxRealisticJump) {
                FeasibilityAssessment(
                    isRealistic = true,
                    headline = "Realistic & Achievable Plan",
                    advice = "Moving +${String.format("%.1f", delta)} IELTS band in $months month(s) is practical with 60m/day focused practice."
                )
            } else {
                FeasibilityAssessment(
                    isRealistic = false,
                    headline = "Ambitious Jump — Stage Your Target",
                    advice = "Jumping +${String.format("%.1f", delta)} bands in $months month(s) is steep. Consider targeting +1.0 band first or extending to 3 months."
                )
            }
        } else {
            val maxRealisticPte = months * 12.0 + 5.0
            if (delta <= maxRealisticPte) {
                FeasibilityAssessment(
                    isRealistic = true,
                    headline = "Realistic PTE Timeline",
                    advice = "Gaining +${delta.toInt()} PTE points in $months month(s) fits a 60m/day Read-Aloud + Dictation + Grammar plan."
                )
            } else {
                FeasibilityAssessment(
                    isRealistic = false,
                    headline = "Ambitious PTE Jump — Milestone Needed",
                    advice = "Gaining +${delta.toInt()} PTE points in $months month(s) is aggressive. Target +10 to +15 points per month."
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        speechManager.release()
    }
}
