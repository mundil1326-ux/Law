package com.example.i18n

import com.example.model.AppLanguage
import com.example.model.BadgeId
import com.example.model.LocalizedText
import com.example.model.VocabSet

object Strings {
    val appTitle = LocalizedText("LawForce English", "LawForce English", "LawForce English")
    val appSubtitle = LocalizedText(
        "English for Law Enforcement Cadets",
        "Английский для курсантов правоохранительных органов",
        "Huquq-tartibot kursantlari uchun ingliz tili"
    )
    val footerDisclaimer = LocalizedText(
        "Educational purposes only. Not an official publication of any state body.",
        "Только в образовательных целях. Не является официальным изданием государственного органа.",
        "Faqat ta'lim maqsadlarida. Hech bir davlat organining rasmiy nashri emas."
    )
    val verifySources = LocalizedText(
        "Verify with official sources: lex.uz, mvd.uz, prosecutor.uz",
        "Сверяйте с официальными источниками: lex.uz, mvd.uz, prosecutor.uz",
        "Rasmiy manbalar bilan tekshiring: lex.uz, mvd.uz, prosecutor.uz"
    )

    // Navigation
    val navHome = LocalizedText("Home", "Главная", "Bosh sahifa")
    val navLearn = LocalizedText("Learn", "Органы", "Organlar")
    val navVocab = LocalizedText("Vocab", "Словарь", "Lug'at")
    val navPractice = LocalizedText("Practice", "Практика", "Amaliyot")
    val navProfile = LocalizedText("Profile", "Профиль", "Profil")

    // Home
    val welcomeBack = LocalizedText("Duty Ready,", "На посту,", "Xizmatga tayyor,")
    val cadetNamePlaceholder = LocalizedText("Enter cadet name", "Введите имя курсанта", "Kursant ismini kiriting")
    val saveName = LocalizedText("Save", "Сохранить", "Saqlash")
    val xpLabel = LocalizedText("XP", "XP", "XP")
    val coinsLabel = LocalizedText("Coins", "Монеты", "Tanga")
    val streakLabel = LocalizedText("Day Streak", "Дней подряд", "Kunlik seriya")
    val overallProgress = LocalizedText("Overall Progress", "Общий прогресс", "Umumiy natija")
    val missionOfTheDay = LocalizedText("Mission of the Day", "Миссия дня", "Kun vazifasi")
    val missionCompleted = LocalizedText("Mission Completed! +50 XP", "Миссия выполнена! +50 XP", "Vazifa bajarildi! +50 XP")
    val claimReward = LocalizedText("Start Mission", "Начать миссию", "Vazifani boshlash")

    val tileLearn = LocalizedText("Bodies & Services", "Органы и службы", "Organlar va xizmatlar")
    val tileLearnDesc = LocalizedText("8 Uzbek bodies + Compare", "8 органов + Сравнение", "8 organ + Taqqoslash")
    val tileFlashcards = LocalizedText("Vocab & Cards", "Слова и карточки", "Lug'at va kartalar")
    val tileFlashcardsDesc = LocalizedText("60+ terms & Word Builder", "60+ терминов и словообр.", "60+ atama va so'z yasash")
    val tileReading = LocalizedText("Reading Lab", "Чтение", "O'qish bo'limi")
    val tileReadingDesc = LocalizedText("3 graded texts + Tap translate", "3 текста + Перевод по тапу", "3 matn + Bosib tarjima")
    val tileDialogues = LocalizedText("Dialogues", "Диалоги", "Dialoglar")
    val tileDialoguesDesc = LocalizedText("6 role-plays + Mic check", "6 ролевых сцен + Микрофон", "6 rolli sahna + Mikrofon")
    val tileQuiz = LocalizedText("Main Quiz", "Главный тест", "Asosiy test")
    val tileQuizDesc = LocalizedText("60+ questions, 3 tiers", "60+ вопросов, 3 уровня", "60+ savol, 3 daraja")
    val tileGames = LocalizedText("Training Games", "Мини-игры", "O'quv o'yinlari")
    val tileGamesDesc = LocalizedText("5 interactive simulations", "5 интерактивных игр", "5 interaktiv o'yin")
    val tileFacts = LocalizedText("Fun Facts", "Факты", "Qiziqarli faktlar")
    val tileFactsDesc = LocalizedText("25+ swipeable policing facts", "25+ карточек фактов", "25+ fakt kartochkalari")
    val tileLeaderboard = LocalizedText("Rank & Certificate", "Рейтинг и диплом", "Reyting va sertifikat")
    val tileLeaderboardDesc = LocalizedText("Stats, badges & export", "Статистика и сертификат", "Statistika va sertifikat")
    val tileTeacher = LocalizedText("Teacher Panel", "Панель преподавателя", "O'qituvchi paneli")

    // Learn
    val bodiesTab = LocalizedText("Law Enforcement Bodies", "Правоохранительные органы", "Huquq-tartibot organlari")
    val servicesTab = LocalizedText("Police Services", "Службы полиции", "Politsiya xizmatlari")
    val compareTab = LocalizedText("Compare 2 Bodies", "Сравнить 2 органа", "2 organni taqqoslash")
    val listenEn = LocalizedText("Listen", "Слушать", "Tinglash")
    val keyVocabulary = LocalizedText("Key Vocabulary", "Ключевые термины", "Asosiy atamalar")
    val markStudied = LocalizedText("Mark as Studied (+15 XP)", "Отметить изученным (+15 XP)", "O'rganildi (+15 XP)")
    val studiedLabel = LocalizedText("Studied", "Изучено", "O'rganilgan")
    val mainFunction = LocalizedText("Main Function", "Основная функция", "Asosiy vazifasi")
    val servesWhom = LocalizedText("Who They Protect / Serve", "Кого защищают / обслуживают", "Kimni himoya qiladi")
    val typicalTasks = LocalizedText("Typical Tasks", "Типичные задачи", "Odatiy vazifalar")
    val selectBodyA = LocalizedText("Select Body A", "Выберите орган A", "A organini tanlang")
    val selectBodyB = LocalizedText("Select Body B", "Выберите орган B", "B organini tanlang")

    // Vocab & Flashcards
    val flashcardsTab = LocalizedText("Flashcards (SRS)", "Карточки (SRS)", "Kartochkalar (SRS)")
    val wordListTab = LocalizedText("Dictionary", "Справочник", "Lug'at")
    val wordBuilderTab = LocalizedText("Word Builder", "Словообразование", "So'z yasash")
    val searchPlaceholder = LocalizedText("Search English, RU, UZ...", "Поиск EN, RU, UZ...", "EN, RU, UZ qidirish...")
    val hardWordsOnly = LocalizedText("Hard Words", "Сложные слова", "Qiyin so'zlar")
    val allSets = LocalizedText("All Sets", "Все темы", "Barcha mavzular")
    val tapToFlip = LocalizedText("Tap card to flip", "Нажмите для переворота", "Ag'darish uchun bosing")
    val dontKnow = LocalizedText("Don't Know", "Не знаю", "Bilmayman")
    val almost = LocalizedText("Almost", "Почти", "Deyarli")
    val knowIt = LocalizedText("Know It", "Знаю", "Bilaman")
    val boxLabel = LocalizedText("Leitner Box", "Ящик Лейтнера", "Leytner qutisi")
    val noCardsMatch = LocalizedText("No terms match your filter.", "Нет слов по фильтру.", "Filtrga mos so'z topilmadi.")
    val ttsUnavailable = LocalizedText("Text-to-Speech unavailable on this device.", "Озвучка недоступна на устройстве.", "Qurilmada ovozli o'qish mavjud emas.")

    // Reading
    val tapWordHint = LocalizedText(
        "Tap any highlighted or English word below for instant translation.",
        "Нажмите на любое слово в тексте для мгновенного перевода.",
        "Matndagi istalgan so'zni bosib darhol tarjimasini ko'ring."
    )
    val translationPopup = LocalizedText("Instant Translation", "Быстрый перевод", "Tezkor tarjima")
    val comprehensionCheck = LocalizedText("Comprehension Check", "Проверка понимания", "Matnni tushunish testi")
    val completeReading = LocalizedText("Complete Reading (+30 XP)", "Завершить чтение (+30 XP)", "O'qishni yakunlash (+30 XP)")

    // Dialogues
    val simulatorTab = LocalizedText("Role-Play Simulator", "Ролевой симулятор", "Rolli simulyator")
    val phraseBankTab = LocalizedText("Officer Phrase Bank", "Банк фраз офицера", "Ofitser iboralari")
    val chooseResponse = LocalizedText("Choose the best officer response:", "Выберите лучший ответ офицера:", "Eng to'g'ri ofitser javobini tanlang:")
    val professionalism = LocalizedText("Professionalism", "Профессионализм", "Professionallik")
    val politeness = LocalizedText("Politeness", "Вежливость", "Xushmuomalalik")
    val accuracy = LocalizedText("Accuracy", "Точность", "Aniqlik")
    val micPractice = LocalizedText("Speak Line (Mic)", "Произнести (Микр.)", "Talaffuz mashqi (Mikr.)")
    val micUnavailable = LocalizedText("Speech recognition not supported on this device.", "Распознавание речи не поддерживается.", "Nutqni aniqlash bu qurilmada ishlamaydi.")
    val scenarioComplete = LocalizedText("Scenario Complete!", "Сценарий завершен!", "Ssenariy yakunlandi!")
    val restartScenario = LocalizedText("Replay Scenario", "Пройти снова", "Qayta boshlash")

    // Quiz
    val quizSetupTitle = LocalizedText("Select Duty Difficulty", "Выберите уровень сложности", "Qiyinlik darajasini tanlang")
    val timerEnabledLabel = LocalizedText("Question Timer (25s)", "Таймер вопроса (25с)", "Savol taymeri (25s)")
    val startQuiz = LocalizedText("Start Assessment", "Начать тест", "Testni boshlash")
    val hint5050 = LocalizedText("50/50 (15c)", "50/50 (15м)", "50/50 (15t)")
    val hintSkip = LocalizedText("Skip (20c)", "Пропуск (20м)", "O'tkazish (20t)")
    val checkAnswer = LocalizedText("Check Answer", "Проверить", "Tekshirish")
    val nextQuestion = LocalizedText("Next", "Далее", "Keyingi")
    val tapPairsHint = LocalizedText("Tap a left term, then tap its matching right definition.", "Нажмите слева, затем выберите пару справа.", "Chapdan atamani, o'ngdan mos javobni bosing.")
    val buildSentenceHint = LocalizedText("Tap words in order to build the correct English sentence.", "Нажимайте слова по порядку, чтобы собрать предложение.", "To'g'ri inglizcha gap tuzish uchun so'zlarni tartib bilan bosing.")
    val typeMissingWord = LocalizedText("Type the missing word...", "Введите пропущенное слово...", "Tushib qolgan so'zni yozing...")
    val quizFinished = LocalizedText("Assessment Complete", "Тест завершен", "Test yakunlandi")
    val reviewMistakes = LocalizedText("Mistake Review", "Разбор ошибок", "Xatolar tahlili")
    val retryMistakes = LocalizedText("Retry Mistakes", "Повторить ошибки", "Xatolarni qayta ishlash")
    val playAgain = LocalizedText("New Run", "Новый тест", "Yangi test")

    // Games
    val gameCrimeScene = LocalizedText("Crime Scene Detective", "Детектив на месте", "Jinoyat joyi detektivi")
    val gameCrimeSceneDesc = LocalizedText("Tap evidence items matching English clues", "Найдите улики по английским подсказкам", "Inglizcha izohlar bo'yicha dalillarni toping")
    val gameMatchBody = LocalizedText("Match the Body", "Сопоставь орган", "Organni moslashtir")
    val gameMatchBodyDesc = LocalizedText("Pair each agency with its core mandate", "Соедините орган с его главной задачей", "Har bir organni asosiy vazifasi bilan bog'lang")
    val gameWordRush = LocalizedText("Rank Up – Word Rush", "Словесный рывок", "So'z poygasi")
    val gameWordRushDesc = LocalizedText("Catch falling terms before they hit bottom", "Успейте выбрать перевод падающих слов", "Tushayotgan so'zlar tarjimasini toping")
    val gameRadioDispatch = LocalizedText("Radio Dispatch", "Радиодиспетчер", "Radio dispetcher")
    val gameRadioDispatchDesc = LocalizedText("Listen to dispatch audio & log the report", "Прослушайте эфир и заполните рапорт", "Radio xabarni tinglang va hisobotni to'ldiring")
    val gameWhoAmI = LocalizedText("Who Am I?", "Кто я?", "Men kimman?")
    val gameWhoAmIDesc = LocalizedText("Guess the body or role from 3 clues", "Угадайте орган или роль по 3 подсказкам", "3 ta ishora bo'yicha organ yoki rolni toping")
    val bestScore = LocalizedText("Best", "Рекорд", "Rekord")

    // Facts
    val didYouKnow = LocalizedText("Did You Know?", "Знаете ли вы?", "Bilasizmi?")
    val swipeHint = LocalizedText("Swipe card left/right or tap Next", "Свайпните карточку или нажмите Далее", "Kartani chap/o'ngga suring yoki Keyingi tugmasini bosing")

    // Profile & Teacher
    val rankProgress = LocalizedText("Rank Progression", "Карьерная лестница", "Unvonlar darajasi")
    val badgesTitle = LocalizedText("Cadet Badges", "Награды курсанта", "Kursant nishonlari")
    val statsTitle = LocalizedText("Training Analytics", "Статистика обучения", "O'quv statistikasi")
    val leaderboardTitle = LocalizedText("Academy Leaderboard", "Таблица лидеров", "Akademiya reytingi")
    val certificateTitle = LocalizedText("Certificate of Completion", "Сертификат об окончании", "Tugatish sertifikati")
    val shareCertificate = LocalizedText("Share Certificate (PNG)", "Поделиться сертификатом", "Sertifikatni ulashish (PNG)")
    val exportResults = LocalizedText("Export Results (JSON)", "Экспорт результатов (JSON)", "Natijalarni eksport (JSON)")
    val unlockCertHint = LocalizedText("Earn 150 XP (Cadet rank) to unlock your printable certificate.", "Наберите 150 XP (Курсант) для сертификата.", "Sertifikatni ochish uchun 150 XP (Kursant) to'plang.")

    val teacherEnterPin = LocalizedText("Enter Instructor PIN (default: 1234)", "Введите ПИН преподавателя (по умолч.: 1234)", "O'qituvchi PIN-kodini kiriting (standart: 1234)")
    val unlock = LocalizedText("Unlock", "Открыть", "Ochish")
    val wrongPin = LocalizedText("Incorrect PIN", "Неверный ПИН", "Noto'g'ri PIN")

    // Practice Hub
    val practiceTitle = LocalizedText("Field Practice & Drills", "Практикум и игры", "Amaliy mashg'ulotlar")

    // Level Up
    val levelUpTitle = LocalizedText("PROMOTION!", "ПОВЫШЕНИЕ!", "UNVON KO'TARILDI!")
    val levelUpSubtitle = LocalizedText("New Academy Rank Unlocked", "Новое звание получено", "Yangi akademiya unvoni ochildi")
    val continueBtn = LocalizedText("Continue", "Продолжить", "Davom etish")

    fun vocabSetName(set: VocabSet): LocalizedText = when (set) {
        VocabSet.BODIES_RANKS -> LocalizedText("Bodies & Ranks", "Органы и звания", "Organlar va unvonlar")
        VocabSet.CRIMES_OFFENCES -> LocalizedText("Crimes & Offences", "Преступления", "Jinoyat va huquqbuzarlik")
        VocabSet.EQUIPMENT -> LocalizedText("Police Equipment", "Снаряжение", "Politsiya jihozlari")
        VocabSet.PROCEDURES -> LocalizedText("Procedures", "Процедуры", "Protseduralar")
        VocabSet.TRAFFIC_ORDER -> LocalizedText("Traffic & Order", "Движение и порядок", "Yo'l harakati va tartib")
        VocabSet.COURTROOM -> LocalizedText("Courtroom Basics", "Основы суда", "Sud asoslari")
    }

    fun badgeTitle(id: BadgeId): LocalizedText = when (id) {
        BadgeId.FIRST_ARREST -> LocalizedText("First Arrest", "Первый выезд", "Birinchi topshiriq")
        BadgeId.SHARP_EYE -> LocalizedText("Sharp Eye", "Зоркий глаз", "O'tkir ko'z")
        BadgeId.LINGUIST -> LocalizedText("Linguist", "Лингвист", "Tilshunos")
        BadgeId.STREAK_7 -> LocalizedText("7-Day Streak", "Серия 7 дней", "7 kunlik seriya")
        BadgeId.PERFECT_SCORE -> LocalizedText("Perfect Score", "Идеальный результат", "Mukammal natija")
        BadgeId.RADIO_ACE -> LocalizedText("Radio Ace", "Мастер эфира", "Radio ustasi")
        BadgeId.SCHOLAR -> LocalizedText("Academy Scholar", "Отличник академии", "Akademiya bilimdoni")
    }

    fun badgeDescription(id: BadgeId): LocalizedText = when (id) {
        BadgeId.FIRST_ARREST -> LocalizedText("Complete your first quiz", "Пройдите первый тест", "Birinchi testni yakunlang")
        BadgeId.SHARP_EYE -> LocalizedText("Score 70+ in Crime Scene Detective", "Наберите 70+ в игре Детектив", "Detektiv o'yinida 70+ ball oling")
        BadgeId.LINGUIST -> LocalizedText("Master 25+ vocabulary terms", "Изучите 25+ терминов", "25+ atamani o'zlashtiring")
        BadgeId.STREAK_7 -> LocalizedText("Train 7 days in a row", "Занимайтесь 7 дней подряд", "7 kun ketma-ket shug'ullaning")
        BadgeId.PERFECT_SCORE -> LocalizedText("Get 100% accuracy in a quiz", "Получите 100% точности в тесте", "Testda 100% aniqlik ko'rsating")
        BadgeId.RADIO_ACE -> LocalizedText("Complete a Radio Dispatch drill", "Завершите игру Радиодиспетчер", "Radio dispetcher o'yinini tugating")
        BadgeId.SCHOLAR -> LocalizedText("Study all 8 law enforcement bodies", "Изучите все 8 органов", "Barcha 8 organni o'rganing")
    }

    fun dailyMissionText(dayOfYear: Int): LocalizedText = when (dayOfYear % 5) {
        0 -> LocalizedText(
            "Complete 1 Main Quiz run to sharpen your terminology.",
            "Пройдите 1 главный тест для закрепления терминов.",
            "Atamalarni mustahkamlash uchun 1 ta asosiy testni bajaring."
        )
        1 -> LocalizedText(
            "Review at least 5 flashcards in the Vocabulary lab.",
            "Повторите минимум 5 карточек в словаре.",
            "Lug'at bo'limida kamida 5 ta kartochkani takrorlang."
        )
        2 -> LocalizedText(
            "Finish 1 Role-Play Dialogue simulation.",
            "Завершите 1 ролевой диалог.",
            "1 ta rolli dialog mashqini yakunlang."
        )
        3 -> LocalizedText(
            "Play any Training Game and set a new high score.",
            "Сыграйте в любую мини-игру и обновите рекорд.",
            "Istalgan o'quv o'yinini o'ynab rekord o'rnating."
        )
        else -> LocalizedText(
            "Read 1 graded passage and answer all comprehension questions.",
            "Прочитайте 1 текст и ответьте на все вопросы.",
            "1 ta matnni o'qing va barcha savollarga javob bering."
        )
    }

    fun t(text: LocalizedText, lang: AppLanguage): String = text.get(lang)
}
