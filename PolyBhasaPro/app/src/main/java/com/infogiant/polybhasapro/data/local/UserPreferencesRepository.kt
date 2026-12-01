package com.infogiant.polybhasapro.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.infogiant.polybhasapro.data.model.AppThemeMode
import com.infogiant.polybhasapro.data.model.ExamType
import com.infogiant.polybhasapro.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "polybhasa_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val EXAM_TYPE = stringPreferencesKey("exam_type")
        val CURRENT_SCORE = doublePreferencesKey("current_score")
        val TARGET_SCORE = doublePreferencesKey("target_score")
        val TIMEFRAME_MONTHS = intPreferencesKey("timeframe_months")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val MASTERED_WORDS = stringSetPreferencesKey("mastered_word_ids")
        val COMPLETED_LESSONS = stringSetPreferencesKey("completed_lesson_ids")
        val COMPLETED_SPEAKING = stringSetPreferencesKey("completed_speaking_ids")
        val BEST_QUIZ_SCORE = intPreferencesKey("best_quiz_score")
        val BEST_QUIZ_TOTAL = intPreferencesKey("best_quiz_total")
        val LAST_DIAGNOSTIC_BAND = doublePreferencesKey("last_diagnostic_band")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: AppThemeMode.TURQUOISE.name
        val examStr = prefs[Keys.EXAM_TYPE] ?: ExamType.IELTS.name
        UserPreferences(
            themeMode = runCatching { AppThemeMode.valueOf(themeStr) }.getOrDefault(AppThemeMode.TURQUOISE),
            examType = runCatching { ExamType.valueOf(examStr) }.getOrDefault(ExamType.IELTS),
            currentScore = prefs[Keys.CURRENT_SCORE] ?: 5.0,
            targetScore = prefs[Keys.TARGET_SCORE] ?: 6.5,
            timeframeMonths = prefs[Keys.TIMEFRAME_MONTHS] ?: 2,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            masteredWordIds = prefs[Keys.MASTERED_WORDS]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet(),
            completedLessonIds = prefs[Keys.COMPLETED_LESSONS] ?: emptySet(),
            completedSpeakingIds = prefs[Keys.COMPLETED_SPEAKING] ?: emptySet(),
            bestQuizScore = prefs[Keys.BEST_QUIZ_SCORE] ?: 0,
            bestQuizTotal = prefs[Keys.BEST_QUIZ_TOTAL] ?: 0,
            lastDiagnosticBand = prefs[Keys.LAST_DIAGNOSTIC_BAND] ?: 0.0,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 20,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateGoal(
        examType: ExamType,
        currentScore: Double,
        targetScore: Double,
        timeframeMonths: Int
    ) {
        context.dataStore.edit {
            it[Keys.EXAM_TYPE] = examType.name
            it[Keys.CURRENT_SCORE] = currentScore
            it[Keys.TARGET_SCORE] = targetScore
            it[Keys.TIMEFRAME_MONTHS] = timeframeMonths
            it[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun skipOnboarding() {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = true }
    }

    suspend fun toggleWordMastered(wordId: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.MASTERED_WORDS]?.toMutableSet() ?: mutableSetOf()
            val key = wordId.toString()
            if (current.contains(key)) current.remove(key) else current.add(key)
            prefs[Keys.MASTERED_WORDS] = current
        }
    }

    suspend fun toggleLessonCompleted(lessonId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_LESSONS]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(lessonId)) current.remove(lessonId) else current.add(lessonId)
            prefs[Keys.COMPLETED_LESSONS] = current
        }
    }

    suspend fun markSpeakingDone(promptId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_SPEAKING]?.toMutableSet() ?: mutableSetOf()
            current.add(promptId)
            prefs[Keys.COMPLETED_SPEAKING] = current
        }
    }

    suspend fun saveQuizResult(score: Int, total: Int) {
        context.dataStore.edit { prefs ->
            val prevBest = prefs[Keys.BEST_QUIZ_SCORE] ?: 0
            if (score >= prevBest) {
                prefs[Keys.BEST_QUIZ_SCORE] = score
                prefs[Keys.BEST_QUIZ_TOTAL] = total
            }
        }
    }

    suspend fun saveDiagnosticBand(band: Double) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_DIAGNOSTIC_BAND] = band
            prefs[Keys.EXAM_TYPE] = ExamType.IELTS.name
            prefs[Keys.CURRENT_SCORE] = band
            prefs[Keys.TARGET_SCORE] = (band + 1.0).coerceAtMost(8.0)
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun updateReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.REMINDER_ENABLED] = enabled
            prefs[Keys.REMINDER_HOUR] = hour
            prefs[Keys.REMINDER_MINUTE] = minute
        }
    }
}
