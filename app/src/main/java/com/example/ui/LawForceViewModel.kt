package com.example.ui

import android.app.Application
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BodiesData
import com.example.data.VocabData
import com.example.data.local.ProgressRepository
import com.example.model.AppLanguage
import com.example.model.BadgeId
import com.example.model.CadetRank
import com.example.model.ClassResultEntry
import com.example.model.QuizDifficulty
import com.example.model.QuizQuestion
import com.example.model.UserProgress
import com.example.model.VocabTerm
import com.example.utils.SoundEffects
import com.example.utils.TtsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class LawForceViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = ProgressRepository(application)
    val tts = TtsManager(application)

    val progress: StateFlow<UserProgress> = repo.progressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProgress())

    private val _levelUpRank = MutableStateFlow<CadetRank?>(null)
    val levelUpRank: StateFlow<CadetRank?> = _levelUpRank.asStateFlow()

    val prefersReducedMotion: Boolean by lazy {
        try {
            val scale = Settings.Global.getFloat(
                application.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale == 0f
        } catch (_: Exception) {
            false
        }
    }

    init {
        viewModelScope.launch {
            repo.progressFlow.collect { current ->
                checkDailyStreak(current)
            }
        }
    }

    private fun todayString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayString(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun dayOfYear(): Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

    private var streakChecked = false
    private fun checkDailyStreak(current: UserProgress) {
        if (streakChecked) return
        streakChecked = true
        val today = todayString()
        if (current.lastActiveDate == today) return
        val newStreak = if (current.lastActiveDate == yesterdayString()) {
            current.streakDays + 1
        } else if (current.lastActiveDate.isEmpty()) {
            1
        } else {
            1
        }
        val badges = current.badges.toMutableSet()
        if (newStreak >= 7) badges.add(BadgeId.STREAK_7)
        updateProgress {
            it.copy(
                streakDays = newStreak,
                lastActiveDate = today,
                badges = badges
            )
        }
    }

    private fun updateProgress(transform: (UserProgress) -> UserProgress) {
        viewModelScope.launch {
            val current = progress.value
            val oldRank = CadetRank.forXp(current.xp)
            val updated = evaluateBadges(transform(current))
            val newRank = CadetRank.forXp(updated.xp)
            repo.save(updated)
            if (newRank.level > oldRank.level) {
                SoundEffects.playLevelUp(updated.soundEnabled)
                _levelUpRank.value = newRank
            }
        }
    }

    private fun evaluateBadges(p: UserProgress): UserProgress {
        val badges = p.badges.toMutableSet()
        if (p.quizzesCompleted >= 1) badges.add(BadgeId.FIRST_ARREST)
        if ((p.gameBestScores["crime_scene"] ?: 0) >= 70) badges.add(BadgeId.SHARP_EYE)
        val masteredWords = p.leitnerBoxes.count { it.value >= 3 }
        if (masteredWords >= 25) badges.add(BadgeId.LINGUIST)
        if (p.streakDays >= 7) badges.add(BadgeId.STREAK_7)
        if ((p.gameBestScores["radio_dispatch"] ?: 0) > 0) badges.add(BadgeId.RADIO_ACE)
        if (p.learnedBodies.size >= BodiesData.bodies.size) badges.add(BadgeId.SCHOLAR)
        return p.copy(badges = badges)
    }

    fun dismissLevelUp() {
        _levelUpRank.value = null
    }

    fun setLanguage(lang: AppLanguage) {
        updateProgress { it.copy(language = lang) }
    }

    fun toggleTheme() {
        updateProgress { it.copy(darkTheme = !it.darkTheme) }
    }

    fun toggleSound() {
        updateProgress { it.copy(soundEnabled = !it.soundEnabled) }
    }

    fun setCadetName(name: String) {
        val trimmed = name.trim().ifBlank { "Cadet" }
        updateProgress { it.copy(cadetName = trimmed) }
    }

    fun speak(text: String) {
        tts.speak(text)
    }

    fun markBodyStudied(bodyId: String) {
        updateProgress { p ->
            if (bodyId in p.learnedBodies) p
            else p.copy(
                learnedBodies = p.learnedBodies + bodyId,
                xp = p.xp + 15,
                coins = p.coins + 5
            )
        }
    }

    // Leitner Box update: rating 0 = Don't know (box 1, hard), 1 = Almost (same/2), 2 = Know it (box + 1, max 5)
    private var sessionCardReviews = 0
    fun rateFlashcard(termId: String, rating: Int) {
        sessionCardReviews++
        updateProgress { p ->
            val currentBox = p.leitnerBoxes[termId] ?: 1
            val newBox = when (rating) {
                0 -> 1
                1 -> currentBox.coerceAtLeast(2).coerceAtMost(3)
                else -> (currentBox + 1).coerceAtMost(5)
            }
            val newHard = when (rating) {
                0 -> p.hardWords + termId
                2 -> p.hardWords - termId
                else -> p.hardWords
            }
            val xpGain = if (rating == 2) 5 else 2
            val missionDoneDate = if (dayOfYear() % 5 == 1 && sessionCardReviews >= 5) {
                todayString()
            } else p.dailyMissionCompletedDate
            val missionBonus = if (missionDoneDate == todayString() && p.dailyMissionCompletedDate != todayString()) 50 else 0

            p.copy(
                leitnerBoxes = p.leitnerBoxes + (termId to newBox),
                hardWords = newHard,
                xp = p.xp + xpGain + missionBonus,
                coins = p.coins + (if (rating == 2) 2 else 1),
                dailyMissionCompletedDate = missionDoneDate,
                minutesSpent = p.minutesSpent + 1
            )
        }
    }

    fun toggleHardWord(termId: String) {
        updateProgress { p ->
            val updated = if (termId in p.hardWords) p.hardWords - termId else p.hardWords + termId
            p.copy(hardWords = updated)
        }
    }

    fun completeReading(readingId: String, score: Int, total: Int) {
        updateProgress { p ->
            val firstTime = readingId !in p.completedReadings
            val xpGain = (if (firstTime) 30 else 10) + score * 5
            val missionBonus = if (dayOfYear() % 5 == 4 && p.dailyMissionCompletedDate != todayString() && score == total) 50 else 0
            val missionDate = if (missionBonus > 0) todayString() else p.dailyMissionCompletedDate
            p.copy(
                completedReadings = p.completedReadings + readingId,
                xp = p.xp + xpGain + missionBonus,
                coins = p.coins + score * 2,
                dailyMissionCompletedDate = missionDate,
                minutesSpent = p.minutesSpent + 3
            )
        }
    }

    fun completeDialogue(scenarioId: String, scorePercent: Int) {
        updateProgress { p ->
            val firstTime = scenarioId !in p.completedDialogues
            val xpGain = (if (firstTime) 35 else 15) + (scorePercent / 10)
            val missionBonus = if (dayOfYear() % 5 == 2 && p.dailyMissionCompletedDate != todayString()) 50 else 0
            val missionDate = if (missionBonus > 0) todayString() else p.dailyMissionCompletedDate
            p.copy(
                completedDialogues = p.completedDialogues + scenarioId,
                xp = p.xp + xpGain + missionBonus,
                coins = p.coins + 8,
                dailyMissionCompletedDate = missionDate,
                minutesSpent = p.minutesSpent + 2
            )
        }
    }

    fun spendCoins(amount: Int): Boolean {
        if (progress.value.coins < amount) return false
        updateProgress { p -> p.copy(coins = (p.coins - amount).coerceAtLeast(0)) }
        return true
    }

    fun recordQuizFinish(difficulty: QuizDifficulty, correct: Int, total: Int) {
        updateProgress { p ->
            val xpGain = correct * difficulty.xpMultiplier + (if (correct == total && total > 0) 25 else 0)
            val coinGain = correct * 3
            val badges = p.badges.toMutableSet()
            if (correct == total && total > 0) badges.add(BadgeId.PERFECT_SCORE)
            val missionBonus = if (dayOfYear() % 5 == 0 && p.dailyMissionCompletedDate != todayString()) 50 else 0
            val missionDate = if (missionBonus > 0) todayString() else p.dailyMissionCompletedDate
            p.copy(
                quizzesCompleted = p.quizzesCompleted + 1,
                totalQuizAnswered = p.totalQuizAnswered + total,
                totalQuizCorrect = p.totalQuizCorrect + correct,
                xp = p.xp + xpGain + missionBonus,
                coins = p.coins + coinGain,
                badges = badges,
                dailyMissionCompletedDate = missionDate,
                minutesSpent = p.minutesSpent + 3
            )
        }
    }

    fun recordGameScore(gameId: String, score: Int, xpReward: Int) {
        updateProgress { p ->
            val prevBest = p.gameBestScores[gameId] ?: 0
            val newBest = maxOf(prevBest, score)
            val missionBonus = if (dayOfYear() % 5 == 3 && p.dailyMissionCompletedDate != todayString()) 50 else 0
            val missionDate = if (missionBonus > 0) todayString() else p.dailyMissionCompletedDate
            p.copy(
                gamesPlayed = p.gamesPlayed + 1,
                gameBestScores = p.gameBestScores + (gameId to newBest),
                xp = p.xp + xpReward + missionBonus,
                coins = p.coins + (xpReward / 2).coerceAtLeast(3),
                dailyMissionCompletedDate = missionDate,
                minutesSpent = p.minutesSpent + 2
            )
        }
    }

    fun markFactRead(factId: String) {
        updateProgress { p ->
            if (factId in p.factsRead) p
            else p.copy(factsRead = p.factsRead + factId, xp = p.xp + 3)
        }
    }

    // Teacher Panel functions
    fun updateTeacherPin(newPin: String) {
        if (newPin.length >= 4) {
            updateProgress { it.copy(teacherPin = newPin) }
        }
    }

    fun addCustomVocab(term: VocabTerm) {
        updateProgress { it.copy(customVocab = it.customVocab + term) }
    }

    fun deleteCustomVocab(id: String) {
        updateProgress { it.copy(customVocab = it.customVocab.filterNot { v -> v.id == id }) }
    }

    fun addCustomQuestion(question: QuizQuestion) {
        updateProgress { it.copy(customQuestions = it.customQuestions + question) }
    }

    fun deleteCustomQuestion(id: String) {
        updateProgress { it.copy(customQuestions = it.customQuestions.filterNot { q -> q.id == id }) }
    }

    fun importClassResultJson(rawJson: String): Boolean {
        return try {
            val trimmed = rawJson.trim()
            val list = mutableListOf<ClassResultEntry>()
            if (trimmed.startsWith("[")) {
                val arr = JSONArray(trimmed)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(parseResultObj(o))
                }
            } else {
                list.add(parseResultObj(JSONObject(trimmed)))
            }
            updateProgress { it.copy(importedClassResults = it.importedClassResults + list) }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun parseResultObj(o: JSONObject) = ClassResultEntry(
        cadetName = o.optString("cadetName", "Cadet"),
        xp = o.optInt("xp", 0),
        wordsLearned = o.optInt("wordsLearned", 0),
        quizAccuracy = o.optInt("quizAccuracy", 0),
        gamesPlayed = o.optInt("gamesPlayed", 0),
        exportedAt = o.optString("exportedAt", todayString())
    )

    fun clearImportedResults() {
        updateProgress { it.copy(importedClassResults = emptyList()) }
    }

    fun allVocabTerms(): List<VocabTerm> = VocabData.terms + progress.value.customVocab

    override fun onCleared() {
        super.onCleared()
        tts.shutdown()
    }
}
