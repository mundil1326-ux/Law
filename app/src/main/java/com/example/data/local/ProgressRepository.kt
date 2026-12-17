package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.BadgeId
import com.example.model.ClassResultEntry
import com.example.model.LeaderboardEntry
import com.example.model.LocalizedText
import com.example.model.QuizDifficulty
import com.example.model.QuizQuestion
import com.example.model.QuizType
import com.example.model.UserProgress
import com.example.model.VocabSet
import com.example.model.VocabTerm
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore(name = "lawforce_prefs")

class ProgressRepository(private val context: Context) {
    private val stateJsonKey = stringPreferencesKey("user_progress_json")

    val progressFlow: Flow<UserProgress> = context.dataStore.data.map { prefs ->
        val raw = prefs[stateJsonKey]
        if (raw.isNullOrBlank()) defaultProgress() else deserialize(raw)
    }

    suspend fun save(progress: UserProgress) {
        context.dataStore.edit { prefs ->
            prefs[stateJsonKey] = serialize(progress)
        }
    }

    private fun defaultProgress(): UserProgress {
        return UserProgress(
            localLeaderboard = listOf(
                LeaderboardEntry("Cadet Jasur", 920, 4, 88),
                LeaderboardEntry("Cadet Dilnoza", 640, 3, 84),
                LeaderboardEntry("Cadet Sardor", 310, 2, 79)
            )
        )
    }

    private fun serialize(p: UserProgress): String {
        val obj = JSONObject()
        obj.put("cadetName", p.cadetName)
        obj.put("language", p.language.code)
        obj.put("darkTheme", p.darkTheme)
        obj.put("soundEnabled", p.soundEnabled)
        obj.put("xp", p.xp)
        obj.put("coins", p.coins)
        obj.put("streakDays", p.streakDays)
        obj.put("lastActiveDate", p.lastActiveDate)
        obj.put("dailyMissionCompletedDate", p.dailyMissionCompletedDate)
        obj.put("learnedBodies", JSONArray(p.learnedBodies.toList()))
        obj.put("leitnerBoxes", JSONObject().apply {
            p.leitnerBoxes.forEach { (k, v) -> put(k, v) }
        })
        obj.put("hardWords", JSONArray(p.hardWords.toList()))
        obj.put("completedReadings", JSONArray(p.completedReadings.toList()))
        obj.put("completedDialogues", JSONArray(p.completedDialogues.toList()))
        obj.put("quizzesCompleted", p.quizzesCompleted)
        obj.put("totalQuizAnswered", p.totalQuizAnswered)
        obj.put("totalQuizCorrect", p.totalQuizCorrect)
        obj.put("gamesPlayed", p.gamesPlayed)
        obj.put("gameBestScores", JSONObject().apply {
            p.gameBestScores.forEach { (k, v) -> put(k, v) }
        })
        obj.put("factsRead", JSONArray(p.factsRead.toList()))
        obj.put("badges", JSONArray(p.badges.map { it.name }))
        obj.put("minutesSpent", p.minutesSpent)
        obj.put("teacherPin", p.teacherPin)

        obj.put("customVocab", JSONArray().apply {
            p.customVocab.forEach { v ->
                put(JSONObject().apply {
                    put("id", v.id)
                    put("word", v.word)
                    put("ipa", v.ipa)
                    put("pos", v.partOfSpeech)
                    put("set", v.set.id)
                    put("def", v.definitionEn)
                    put("ex", v.exampleEn)
                    put("ru", v.ru)
                    put("uz", v.uz)
                })
            }
        })

        obj.put("customQuestions", JSONArray().apply {
            p.customQuestions.forEach { q ->
                put(JSONObject().apply {
                    put("id", q.id)
                    put("difficulty", q.difficulty.name)
                    put("prompt", q.promptEn)
                    put("options", JSONArray(q.options))
                    put("correctIndex", q.correctIndex)
                    put("expEn", q.explanation.en)
                    put("expRu", q.explanation.ru)
                    put("expUz", q.explanation.uz)
                })
            }
        })

        obj.put("importedClassResults", JSONArray().apply {
            p.importedClassResults.forEach { r ->
                put(JSONObject().apply {
                    put("cadetName", r.cadetName)
                    put("xp", r.xp)
                    put("wordsLearned", r.wordsLearned)
                    put("quizAccuracy", r.quizAccuracy)
                    put("gamesPlayed", r.gamesPlayed)
                    put("exportedAt", r.exportedAt)
                })
            }
        })

        obj.put("localLeaderboard", JSONArray().apply {
            p.localLeaderboard.forEach { e ->
                put(JSONObject().apply {
                    put("name", e.name)
                    put("xp", e.xp)
                    put("rankLevel", e.rankLevel)
                    put("accuracy", e.accuracy)
                })
            }
        })
        return obj.toString()
    }

    private fun deserialize(raw: String): UserProgress {
        return try {
            val obj = JSONObject(raw)
            val lang = AppLanguage.entries.find { it.code == obj.optString("language", "en") } ?: AppLanguage.EN

            val learnedBodies = obj.optJSONArray("learnedBodies").toStringSet()
            val hardWords = obj.optJSONArray("hardWords").toStringSet()
            val completedReadings = obj.optJSONArray("completedReadings").toStringSet()
            val completedDialogues = obj.optJSONArray("completedDialogues").toStringSet()
            val factsRead = obj.optJSONArray("factsRead").toStringSet()

            val leitnerMap = mutableMapOf<String, Int>()
            obj.optJSONObject("leitnerBoxes")?.let { boxes ->
                boxes.keys().forEach { k -> leitnerMap[k] = boxes.optInt(k, 1) }
            }

            val gameScores = mutableMapOf<String, Int>()
            obj.optJSONObject("gameBestScores")?.let { scores ->
                scores.keys().forEach { k -> gameScores[k] = scores.optInt(k, 0) }
            }

            val badges = obj.optJSONArray("badges").toStringSet().mapNotNull { name ->
                BadgeId.entries.find { it.name == name }
            }.toSet()

            val customVocab = mutableListOf<VocabTerm>()
            obj.optJSONArray("customVocab")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val v = arr.getJSONObject(i)
                    val set = VocabSet.entries.find { it.id == v.optString("set") } ?: VocabSet.PROCEDURES
                    customVocab.add(
                        VocabTerm(
                            id = v.optString("id"),
                            word = v.optString("word"),
                            ipa = v.optString("ipa", ""),
                            partOfSpeech = v.optString("pos", "noun"),
                            set = set,
                            definitionEn = v.optString("def"),
                            exampleEn = v.optString("ex"),
                            ru = v.optString("ru"),
                            uz = v.optString("uz"),
                            isCustom = true
                        )
                    )
                }
            }

            val customQuestions = mutableListOf<QuizQuestion>()
            obj.optJSONArray("customQuestions")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val q = arr.getJSONObject(i)
                    val diff = QuizDifficulty.entries.find { it.name == q.optString("difficulty") } ?: QuizDifficulty.RECRUIT
                    val opts = mutableListOf<String>()
                    val optsArr = q.optJSONArray("options")
                    if (optsArr != null) {
                        for (j in 0 until optsArr.length()) opts.add(optsArr.getString(j))
                    }
                    customQuestions.add(
                        QuizQuestion(
                            id = q.optString("id"),
                            difficulty = diff,
                            type = QuizType.MULTIPLE_CHOICE,
                            promptEn = q.optString("prompt"),
                            options = opts,
                            correctIndex = q.optInt("correctIndex", 0),
                            explanation = LocalizedText(
                                q.optString("expEn", ""),
                                q.optString("expRu", ""),
                                q.optString("expUz", "")
                            ),
                            isCustom = true
                        )
                    )
                }
            }

            val classResults = mutableListOf<ClassResultEntry>()
            obj.optJSONArray("importedClassResults")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val r = arr.getJSONObject(i)
                    classResults.add(
                        ClassResultEntry(
                            cadetName = r.optString("cadetName"),
                            xp = r.optInt("xp"),
                            wordsLearned = r.optInt("wordsLearned"),
                            quizAccuracy = r.optInt("quizAccuracy"),
                            gamesPlayed = r.optInt("gamesPlayed"),
                            exportedAt = r.optString("exportedAt")
                        )
                    )
                }
            }

            val leaderboard = mutableListOf<LeaderboardEntry>()
            obj.optJSONArray("localLeaderboard")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val e = arr.getJSONObject(i)
                    leaderboard.add(
                        LeaderboardEntry(
                            name = e.optString("name"),
                            xp = e.optInt("xp"),
                            rankLevel = e.optInt("rankLevel", 1),
                            accuracy = e.optInt("accuracy", 0)
                        )
                    )
                }
            }

            UserProgress(
                cadetName = obj.optString("cadetName", "Cadet"),
                language = lang,
                darkTheme = obj.optBoolean("darkTheme", true),
                soundEnabled = obj.optBoolean("soundEnabled", false),
                xp = obj.optInt("xp", 0),
                coins = obj.optInt("coins", 50),
                streakDays = obj.optInt("streakDays", 1),
                lastActiveDate = obj.optString("lastActiveDate", ""),
                dailyMissionCompletedDate = obj.optString("dailyMissionCompletedDate", ""),
                learnedBodies = learnedBodies,
                leitnerBoxes = leitnerMap,
                hardWords = hardWords,
                completedReadings = completedReadings,
                completedDialogues = completedDialogues,
                quizzesCompleted = obj.optInt("quizzesCompleted", 0),
                totalQuizAnswered = obj.optInt("totalQuizAnswered", 0),
                totalQuizCorrect = obj.optInt("totalQuizCorrect", 0),
                gamesPlayed = obj.optInt("gamesPlayed", 0),
                gameBestScores = gameScores,
                factsRead = factsRead,
                badges = badges,
                minutesSpent = obj.optInt("minutesSpent", 0),
                teacherPin = obj.optString("teacherPin", "1234"),
                customVocab = customVocab,
                customQuestions = customQuestions,
                importedClassResults = classResults,
                localLeaderboard = leaderboard.ifEmpty { defaultProgress().localLeaderboard }
            )
        } catch (_: Exception) {
            defaultProgress()
        }
    }

    private fun JSONArray?.toStringSet(): Set<String> {
        if (this == null) return emptySet()
        val set = mutableSetOf<String>()
        for (i in 0 until length()) set.add(optString(i))
        return set
    }
}
