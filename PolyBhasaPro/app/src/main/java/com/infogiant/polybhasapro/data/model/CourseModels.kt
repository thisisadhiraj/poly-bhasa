package com.infogiant.polybhasapro.data.model

import androidx.compose.runtime.Immutable

enum class AppThemeMode {
    TURQUOISE,
    BLUE
}

enum class ExamType(val label: String) {
    IELTS("IELTS"),
    PTE("PTE Academic")
}

@Immutable
data class ProficiencyTier(
    val tierId: String,
    val levelName: String,
    val ieltsEquiv: String,
    val pteEquiv: String,
    val description: String,
    val recommendedWeeks: Int,
    val coreFocus: List<String>
)

@Immutable
data class DiagnosticQuestion(
    val qId: String,
    val bandWeight: Double,
    val skill: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

@Immutable
data class ProgressionPath(
    val pathId: String,
    val exam: String,
    val startScore: String,
    val targetScore: String,
    val feasibleWindow: String,
    val dailyBlueprint: String,
    val keyUpgrade: String
)

@Immutable
data class PartOfSpeechItem(
    val id: String,
    val name: String,
    val simpleDefinition: String,
    val nepaliHindiTip: String,
    val examples: List<String>,
    val trick: String
)

@Immutable
data class PronunciationTip(
    val id: String,
    val title: String,
    val problem: String,
    val rule: String,
    val devanagariBridge: String,
    val practicePairs: List<String>
)

@Immutable
data class GrammarExample(
    val en: String,
    val neHi: String
)

@Immutable
data class GrammarLesson(
    val lessonId: String,
    val day: Int,
    val title: String,
    val formula: String,
    val explanation: String,
    val examples: List<GrammarExample>
)

@Immutable
data class VocabWord(
    val id: Int,
    val day: Int,
    val word: String,
    val tier: String,
    val partOfSpeech: String,
    val pronunciationGuide: String,
    val meaningEn: String,
    val meaningNeOnTap: String,
    val meaningNeHi: String,
    val exampleSentence: String
)

@Immutable
data class QuizExercise(
    val id: String,
    val category: String,
    val type: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

@Immutable
data class AbcdPhonicsItem(
    val letter: String,
    val phonetic: String,
    val bridge: String,
    val tip: String
)

@Immutable
data class IeltsBandUpgrade(
    val id: String,
    val bandJump: String,
    val category: String,
    val basicSentence: String,
    val upgradedSentence: String,
    val whyItScoresHigher: String
)

@Immutable
data class SpeakingPrompt(
    val promptId: String,
    val tierId: String,
    val bandLabel: String,
    val category: String,
    val promptText: String,
    val followUpTips: String,
    val modelAnswer: String,
    val targetKeywords: List<String>,
    val fluencyChecklist: List<String>
)

@Immutable
data class OfflineCourseDatabase(
    val appName: String,
    val splashDurationMs: Long,
    val dailyGoalMinutes: Int,
    val proficiencyTiers: List<ProficiencyTier>,
    val diagnosticMockTest: List<DiagnosticQuestion>,
    val progressionPaths: List<ProgressionPath>,
    val partsOfSpeech: List<PartOfSpeechItem>,
    val pronunciationTips: List<PronunciationTip>,
    val grammarLessons: List<GrammarLesson>,
    val vocabulary: List<VocabWord>,
    val exercisesAndQuizzes: List<QuizExercise>,
    val abcdPhonicsBasics: List<AbcdPhonicsItem>,
    val ieltsBandUpgrades: List<IeltsBandUpgrade>,
    val speakingPrompts: List<SpeakingPrompt>
)

@Immutable
data class UserPreferences(
    val themeMode: AppThemeMode = AppThemeMode.TURQUOISE,
    val examType: ExamType = ExamType.IELTS,
    val currentScore: Double = 5.0,
    val targetScore: Double = 6.5,
    val timeframeMonths: Int = 2,
    val onboardingCompleted: Boolean = false,
    val masteredWordIds: Set<Int> = emptySet(),
    val completedLessonIds: Set<String> = emptySet(),
    val completedSpeakingIds: Set<String> = emptySet(),
    val bestQuizScore: Int = 0,
    val bestQuizTotal: Int = 0,
    val lastDiagnosticBand: Double = 0.0,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0
)
