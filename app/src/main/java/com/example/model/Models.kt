package com.example.model

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "EN"),
    RU("ru", "RU"),
    UZ("uz", "UZ")
}

data class LocalizedText(
    val en: String,
    val ru: String,
    val uz: String
) {
    fun get(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> en
        AppLanguage.RU -> ru
        AppLanguage.UZ -> uz
    }
}

data class BodyVocabItem(
    val en: String,
    val ru: String,
    val uz: String
)

data class LawBody(
    val id: String,
    val nameEn: String,
    val nameRu: String,
    val nameUz: String,
    val shortCode: String,
    val category: String,
    val descriptionEn: String,
    val descriptionRu: String,
    val descriptionUz: String,
    val mainFunction: LocalizedText,
    val servesWhom: LocalizedText,
    val typicalTasks: List<LocalizedText>,
    val keyVocab: List<BodyVocabItem>
)

data class PoliceService(
    val id: String,
    val name: LocalizedText,
    val descriptionEn: String,
    val descriptionNote: LocalizedText,
    val keyTerms: List<BodyVocabItem>
)

enum class VocabSet(val id: String) {
    BODIES_RANKS("bodies_ranks"),
    CRIMES_OFFENCES("crimes_offences"),
    EQUIPMENT("equipment"),
    PROCEDURES("procedures"),
    TRAFFIC_ORDER("traffic_order"),
    COURTROOM("courtroom")
}

data class VocabTerm(
    val id: String,
    val word: String,
    val ipa: String,
    val partOfSpeech: String,
    val set: VocabSet,
    val definitionEn: String,
    val exampleEn: String,
    val ru: String,
    val uz: String,
    val isCustom: Boolean = false
)

data class WordBuilderItem(
    val id: String,
    val root: String,
    val forms: List<WordFormEntry>
)

data class WordFormEntry(
    val word: String,
    val partOfSpeech: String,
    val ru: String,
    val uz: String,
    val example: String
)

data class ReadingQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: LocalizedText
)

data class ReadingPassage(
    val id: String,
    val level: String,
    val title: String,
    val subtitle: LocalizedText,
    val paragraphs: List<String>,
    val questions: List<ReadingQuestion>
)

data class DialogueOption(
    val id: String,
    val textEn: String,
    val toneLabel: LocalizedText,
    val professionalismScore: Int,
    val politenessScore: Int,
    val accuracyScore: Int,
    val feedback: LocalizedText,
    val nextNodeId: String?
)

data class DialogueNode(
    val id: String,
    val speakerName: LocalizedText,
    val isOfficerPrompt: Boolean,
    val lineEn: String,
    val lineTranslation: LocalizedText,
    val options: List<DialogueOption>
)

data class DialogueScenario(
    val id: String,
    val title: LocalizedText,
    val contextNote: LocalizedText,
    val difficulty: String,
    val startNodeId: String,
    val nodes: Map<String, DialogueNode>
)

data class PhraseItem(
    val en: String,
    val ru: String,
    val uz: String,
    val category: LocalizedText
)

enum class QuizDifficulty(val xpMultiplier: Int) {
    RECRUIT(10),
    OFFICER(15),
    COMMANDER(25)
}

enum class QuizType {
    MULTIPLE_CHOICE,
    TRUE_FALSE,
    FILL_BLANK,
    MATCHING,
    WORD_ORDER,
    LISTEN_CHOOSE
}

data class QuizQuestion(
    val id: String,
    val difficulty: QuizDifficulty,
    val type: QuizType,
    val promptEn: String,
    val audioText: String? = null,
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val matchPairs: List<Pair<String, String>> = emptyList(),
    val scrambledWords: List<String> = emptyList(),
    val correctSentence: String = "",
    val explanation: LocalizedText,
    val isCustom: Boolean = false
)

data class FunFact(
    val id: String,
    val category: LocalizedText,
    val title: LocalizedText,
    val body: LocalizedText
)

data class DetectiveClue(
    val id: String,
    val wordEn: String,
    val ru: String,
    val uz: String,
    val hint: LocalizedText,
    val normX: Float,
    val normY: Float
)

data class DispatchScenario(
    val id: String,
    val audioScriptEn: String,
    val correctLocation: String,
    val locationOptions: List<String>,
    val correctIncident: String,
    val incidentOptions: List<String>,
    val correctUnit: String,
    val unitOptions: List<String>
)

data class WhoAmIPuzzle(
    val id: String,
    val answerEn: String,
    val answerRu: String,
    val answerUz: String,
    val clues: List<String>,
    val options: List<String>
)

enum class CadetRank(
    val level: Int,
    val minXp: Int,
    val title: LocalizedText
) {
    RECRUIT(1, 0, LocalizedText("Recruit", "Рекрут", "Kursant (Recruit)")),
    CADET(2, 150, LocalizedText("Cadet", "Курсант", "Kursant")),
    JUNIOR_SERGEANT(3, 400, LocalizedText("Junior Sergeant", "Младший сержант", "Kichik serjant")),
    SERGEANT(4, 750, LocalizedText("Sergeant", "Сержант", "Serjant")),
    SENIOR_SERGEANT(5, 1200, LocalizedText("Senior Sergeant", "Старший сержант", "Katta serjant")),
    LIEUTENANT(6, 1800, LocalizedText("Lieutenant", "Лейтенант", "Leytenant")),
    CAPTAIN(7, 2600, LocalizedText("Captain", "Капитан", "Kapitan"));

    companion object {
        fun forXp(xp: Int): CadetRank {
            return entries.lastOrNull { xp >= it.minXp } ?: RECRUIT
        }
    }
}

enum class BadgeId {
    FIRST_ARREST,
    SHARP_EYE,
    LINGUIST,
    STREAK_7,
    PERFECT_SCORE,
    RADIO_ACE,
    SCHOLAR
}

data class LeaderboardEntry(
    val name: String,
    val xp: Int,
    val rankLevel: Int,
    val accuracy: Int,
    val isCurrentUser: Boolean = false
)

data class ClassResultEntry(
    val cadetName: String,
    val xp: Int,
    val wordsLearned: Int,
    val quizAccuracy: Int,
    val gamesPlayed: Int,
    val exportedAt: String
)

data class UserProgress(
    val cadetName: String = "Cadet",
    val language: AppLanguage = AppLanguage.EN,
    val darkTheme: Boolean = true,
    val soundEnabled: Boolean = false,
    val xp: Int = 0,
    val coins: Int = 50,
    val streakDays: Int = 1,
    val lastActiveDate: String = "",
    val dailyMissionCompletedDate: String = "",
    val learnedBodies: Set<String> = emptySet(),
    val leitnerBoxes: Map<String, Int> = emptyMap(),
    val hardWords: Set<String> = emptySet(),
    val completedReadings: Set<String> = emptySet(),
    val completedDialogues: Set<String> = emptySet(),
    val quizzesCompleted: Int = 0,
    val totalQuizAnswered: Int = 0,
    val totalQuizCorrect: Int = 0,
    val gamesPlayed: Int = 0,
    val gameBestScores: Map<String, Int> = emptyMap(),
    val factsRead: Set<String> = emptySet(),
    val badges: Set<BadgeId> = emptySet(),
    val minutesSpent: Int = 0,
    val teacherPin: String = "1234",
    val customVocab: List<VocabTerm> = emptyList(),
    val customQuestions: List<QuizQuestion> = emptyList(),
    val importedClassResults: List<ClassResultEntry> = emptyList(),
    val localLeaderboard: List<LeaderboardEntry> = emptyList()
)
