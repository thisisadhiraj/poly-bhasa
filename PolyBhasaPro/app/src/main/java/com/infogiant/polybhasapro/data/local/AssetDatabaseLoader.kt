package com.infogiant.polybhasapro.data.local

import android.content.Context
import com.infogiant.polybhasapro.data.model.AbcdPhonicsItem
import com.infogiant.polybhasapro.data.model.DiagnosticQuestion
import com.infogiant.polybhasapro.data.model.GrammarExample
import com.infogiant.polybhasapro.data.model.GrammarLesson
import com.infogiant.polybhasapro.data.model.IeltsBandUpgrade
import com.infogiant.polybhasapro.data.model.OfflineCourseDatabase
import com.infogiant.polybhasapro.data.model.PartOfSpeechItem
import com.infogiant.polybhasapro.data.model.ProficiencyTier
import com.infogiant.polybhasapro.data.model.ProgressionPath
import com.infogiant.polybhasapro.data.model.PronunciationTip
import com.infogiant.polybhasapro.data.model.QuizExercise
import com.infogiant.polybhasapro.data.model.SpeakingPrompt
import com.infogiant.polybhasapro.data.model.VocabWord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

object AssetDatabaseLoader {

    @Volatile
    private var cachedDatabase: OfflineCourseDatabase? = null

    suspend fun loadDatabase(context: Context): OfflineCourseDatabase {
        cachedDatabase?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedDatabase?.let { return@withContext it }
            val jsonText = context.assets
                .open("abcd_to_ielts8_offline_database.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = parseJson(JSONObject(jsonText))
            cachedDatabase = parsed
            parsed
        }
    }

    private fun parseJson(root: JSONObject): OfflineCourseDatabase {
        val meta = root.optJSONObject("app_metadata") ?: JSONObject()
        return OfflineCourseDatabase(
            appName = meta.optString("app_name", "PolyBhasa Pro: ABCD to IELTS 8"),
            splashDurationMs = meta.optLong("splash_duration_ms", 600L).coerceIn(300L, 650L),
            dailyGoalMinutes = meta.optInt("daily_goal_minutes", 60),
            proficiencyTiers = parseTiers(root.optJSONArray("proficiency_tiers")),
            diagnosticMockTest = parseDiagnostic(root.optJSONArray("diagnostic_mock_test")),
            progressionPaths = parsePaths(root.optJSONArray("ielts_pte_progression_paths")),
            partsOfSpeech = parsePartsOfSpeech(root.optJSONArray("parts_of_speech")),
            pronunciationTips = parsePronunciation(root.optJSONArray("pronunciation_for_nepali_hindi")),
            grammarLessons = parseGrammar(root.optJSONArray("grammar_lessons")),
            vocabulary = parseVocabulary(root.optJSONArray("vocabulary")),
            exercisesAndQuizzes = parseQuizzes(root.optJSONArray("exercises_and_quizzes")),
            abcdPhonicsBasics = parsePhonics(root.optJSONArray("abcd_phonics_basics")),
            ieltsBandUpgrades = parseUpgrades(root.optJSONArray("ielts_band_upgrades")),
            speakingPrompts = parseSpeakingPrompts(root.optJSONArray("speaking_prompts"))
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        val list = ArrayList<String>(length())
        for (i in 0 until length()) list.add(optString(i))
        return list
    }

    private fun parseTiers(arr: JSONArray?): List<ProficiencyTier> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            ProficiencyTier(
                tierId = o.optString("tier_id"),
                levelName = o.optString("level_name"),
                ieltsEquiv = o.optString("ielts_equiv"),
                pteEquiv = o.optString("pte_equiv"),
                description = o.optString("description"),
                recommendedWeeks = o.optInt("recommended_weeks", 4),
                coreFocus = o.optJSONArray("core_focus").toStringList()
            )
        }
    }

    private fun parseDiagnostic(arr: JSONArray?): List<DiagnosticQuestion> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            DiagnosticQuestion(
                qId = o.optString("q_id"),
                bandWeight = o.optDouble("band_weight", 5.0),
                skill = o.optString("skill"),
                question = o.optString("question"),
                options = o.optJSONArray("options").toStringList(),
                correctIndex = o.optInt("correct_index", 0),
                explanation = o.optString("explanation")
            )
        }
    }

    private fun parsePaths(arr: JSONArray?): List<ProgressionPath> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            ProgressionPath(
                pathId = o.optString("path_id"),
                exam = o.optString("exam"),
                startScore = o.optString("start_score"),
                targetScore = o.optString("target_score"),
                feasibleWindow = o.optString("feasible_window"),
                dailyBlueprint = o.optString("daily_blueprint"),
                keyUpgrade = o.optString("key_upgrade")
            )
        }
    }

    private fun parsePartsOfSpeech(arr: JSONArray?): List<PartOfSpeechItem> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            PartOfSpeechItem(
                id = o.optString("id"),
                name = o.optString("name"),
                simpleDefinition = o.optString("simple_definition"),
                nepaliHindiTip = o.optString("nepali_hindi_tip"),
                examples = o.optJSONArray("examples").toStringList(),
                trick = o.optString("trick")
            )
        }
    }

    private fun parsePronunciation(arr: JSONArray?): List<PronunciationTip> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            PronunciationTip(
                id = o.optString("id"),
                title = o.optString("title"),
                problem = o.optString("problem"),
                rule = o.optString("rule"),
                devanagariBridge = o.optString("devanagari_bridge"),
                practicePairs = o.optJSONArray("practice_pairs").toStringList()
            )
        }
    }

    private fun parseGrammar(arr: JSONArray?): List<GrammarLesson> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val exArr = o.optJSONArray("examples")
            val examples = if (exArr == null) emptyList() else (0 until exArr.length()).map { j ->
                val ex = exArr.getJSONObject(j)
                GrammarExample(
                    en = ex.optString("en"),
                    neHi = ex.optString("ne_hi")
                )
            }
            GrammarLesson(
                lessonId = o.optString("lesson_id"),
                day = o.optInt("day", i + 1),
                title = o.optString("title"),
                formula = o.optString("formula"),
                explanation = o.optString("explanation"),
                examples = examples
            )
        }
    }

    private fun parseVocabulary(arr: JSONArray?): List<VocabWord> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val rawId = o.optInt("id", i + 1)
            val uniqueId = if (i > 0 && rawId == 27 && o.optString("word") == "Detrimental") 257 else rawId
            VocabWord(
                id = uniqueId,
                day = o.optInt("day", (i / 10) + 1),
                word = o.optString("word"),
                tier = o.optString("tier", "Core 1-25"),
                partOfSpeech = o.optString("part_of_speech"),
                pronunciationGuide = o.optString("pronunciation_guide"),
                meaningEn = o.optString("meaning_en"),
                meaningNeOnTap = o.optString("meaning_ne_on_tap"),
                meaningNeHi = o.optString("meaning_ne_hi"),
                exampleSentence = o.optString("example_sentence")
            )
        }
    }

    private fun parseQuizzes(arr: JSONArray?): List<QuizExercise> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            QuizExercise(
                id = o.optString("id"),
                category = o.optString("category"),
                type = o.optString("type"),
                question = o.optString("question"),
                options = o.optJSONArray("options").toStringList(),
                correctIndex = o.optInt("correct_index", 0),
                explanation = o.optString("explanation")
            )
        }
    }

    private fun parsePhonics(arr: JSONArray?): List<AbcdPhonicsItem> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            AbcdPhonicsItem(
                letter = o.optString("letter"),
                phonetic = o.optString("phonetic"),
                bridge = o.optString("bridge"),
                tip = o.optString("tip")
            )
        }
    }

    private fun parseUpgrades(arr: JSONArray?): List<IeltsBandUpgrade> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            IeltsBandUpgrade(
                id = o.optString("id"),
                bandJump = o.optString("band_jump"),
                category = o.optString("category"),
                basicSentence = o.optString("basic_sentence"),
                upgradedSentence = o.optString("upgraded_sentence"),
                whyItScoresHigher = o.optString("why_it_scores_higher")
            )
        }
    }

    private fun parseSpeakingPrompts(arr: JSONArray?): List<SpeakingPrompt> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            SpeakingPrompt(
                promptId = o.optString("prompt_id"),
                tierId = o.optString("tier_id"),
                bandLabel = o.optString("band_label"),
                category = o.optString("category"),
                promptText = o.optString("prompt_text"),
                followUpTips = o.optString("follow_up_tips"),
                modelAnswer = o.optString("model_answer"),
                targetKeywords = o.optJSONArray("target_keywords").toStringList(),
                fluencyChecklist = o.optJSONArray("fluency_checklist").toStringList()
            )
        }
    }
}
