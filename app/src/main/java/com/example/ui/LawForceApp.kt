package com.example.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.i18n.Strings
import com.example.model.AppLanguage
import com.example.ui.components.GlassCard
import com.example.ui.components.LawForceTopHeader
import com.example.ui.components.LevelUpDialog
import com.example.ui.components.PoliceTechBackground
import com.example.ui.components.SplashIntroOverlay
import com.example.ui.screens.DialoguesScreen
import com.example.ui.screens.FunFactsScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ReadingScreen
import com.example.ui.screens.TeacherPanelScreen
import com.example.ui.screens.VocabScreen
import com.example.ui.theme.LawForceTheme
import com.example.ui.theme.LocalExtraColors

private data class NavTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun LawForceApp(vm: LawForceViewModel = viewModel()) {
    val progress by vm.progress.collectAsStateWithLifecycle()
    val ttsAvailable by vm.tts.isAvailable.collectAsStateWithLifecycle()
    val levelUpRank by vm.levelUpRank.collectAsStateWithLifecycle()
    var showSplash by remember { mutableStateOf(true) }

    val lang = progress.language

    LawForceTheme(darkTheme = progress.darkTheme) {
        if (showSplash) {
            SplashIntroOverlay(
                reducedMotion = vm.prefersReducedMotion,
                onFinished = { showSplash = false }
            )
            return@LawForceTheme
        }

        val navController = rememberNavController()
        val backStack by navController.currentBackStackEntryAsState()
        val currentRoute = backStack?.destination?.route ?: "home"

        val primaryTabs = listOf(
            NavTabItem("home", Strings.t(Strings.navHome, lang), Icons.Filled.Home),
            NavTabItem("learn", Strings.t(Strings.navLearn, lang), Icons.Filled.AccountBalance),
            NavTabItem("vocab", Strings.t(Strings.navVocab, lang), Icons.Filled.Style),
            NavTabItem("practice", Strings.t(Strings.navPractice, lang), Icons.Filled.SportsEsports),
            NavTabItem("profile", Strings.t(Strings.navProfile, lang), Icons.Filled.EmojiEvents)
        )
        val isSubScreen = currentRoute in setOf("reading", "dialogues", "quiz", "games", "facts", "teacher")

        fun navigateTo(route: String) {
            navController.navigate(route) {
                launchSingleTop = true
                if (route in primaryTabs.map { it.route }) {
                    popUpTo("home") { saveState = true }
                    restoreState = true
                }
            }
        }

        PoliceTechBackground(reducedMotion = vm.prefersReducedMotion) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(Modifier.weight(1f))
                            primaryTabs.forEach { tab ->
                                val selected = currentRoute == tab.route ||
                                    (tab.route == "practice" && currentRoute in setOf("reading", "dialogues", "quiz", "games", "facts"))
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(tab.route) },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                            Spacer(Modifier.weight(1f))
                        }
                    }

                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        topBar = {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth()
                                ) {
                                    if (isSubScreen) {
                                        IconButton(
                                            onClick = { navController.popBackStack() },
                                            modifier = Modifier.testTag("subscreen_back_btn")
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                        }
                                    }
                                    LawForceTopHeader(
                                        language = lang,
                                        onLanguageChange = vm::setLanguage,
                                        darkTheme = progress.darkTheme,
                                        onToggleTheme = vm::toggleTheme,
                                        soundEnabled = progress.soundEnabled,
                                        onToggleSound = vm::toggleSound,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                                ) {
                                    primaryTabs.forEach { tab ->
                                        val selected = currentRoute == tab.route ||
                                            (tab.route == "practice" && currentRoute in setOf("reading", "dialogues", "quiz", "games", "facts"))
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTo(tab.route) },
                                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                                            label = { Text(tab.label, maxLines = 1) },
                                            modifier = Modifier.testTag("nav_${tab.route}")
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = "home",
                                modifier = Modifier
                                    .widthIn(max = 840.dp)
                                    .fillMaxSize(),
                                enterTransition = {
                                    slideIntoContainer(
                                        AnimatedContentTransitionScope.SlideDirection.Start,
                                        spring(stiffness = Spring.StiffnessMediumLow)
                                    ) + fadeIn()
                                },
                                exitTransition = {
                                    fadeOut()
                                },
                                popEnterTransition = {
                                    slideIntoContainer(
                                        AnimatedContentTransitionScope.SlideDirection.End,
                                        spring(stiffness = Spring.StiffnessMediumLow)
                                    ) + fadeIn()
                                },
                                popExitTransition = {
                                    fadeOut()
                                }
                            ) {
                                composable("home") {
                                    HomeScreen(
                                        progress = progress,
                                        dayOfYear = vm.dayOfYear(),
                                        onSaveName = vm::setCadetName,
                                        onNavigate = ::navigateTo
                                    )
                                }
                                composable("learn") {
                                    LearnScreen(
                                        progress = progress,
                                        ttsAvailable = ttsAvailable,
                                        onSpeak = vm::speak,
                                        onMarkStudied = vm::markBodyStudied
                                    )
                                }
                                composable("vocab") {
                                    VocabScreen(
                                        progress = progress,
                                        allTerms = vm.allVocabTerms(),
                                        ttsAvailable = ttsAvailable,
                                        onSpeak = vm::speak,
                                        onRateCard = vm::rateFlashcard,
                                        onToggleHardWord = vm::toggleHardWord
                                    )
                                }
                                composable("practice") {
                                    PracticeHubScreen(lang = lang, onNavigate = ::navigateTo)
                                }
                                composable("reading") {
                                    ReadingScreen(
                                        progress = progress,
                                        ttsAvailable = ttsAvailable,
                                        onSpeak = vm::speak,
                                        onCompleteReading = vm::completeReading
                                    )
                                }
                                composable("dialogues") {
                                    DialoguesScreen(
                                        progress = progress,
                                        ttsAvailable = ttsAvailable,
                                        onSpeak = vm::speak,
                                        onCompleteDialogue = vm::completeDialogue
                                    )
                                }
                                composable("quiz") {
                                    QuizScreen(
                                        progress = progress,
                                        ttsAvailable = ttsAvailable,
                                        reducedMotion = vm.prefersReducedMotion,
                                        onSpeak = vm::speak,
                                        onSpendCoins = vm::spendCoins,
                                        onFinishQuiz = vm::recordQuizFinish
                                    )
                                }
                                composable("games") {
                                    GamesScreen(
                                        progress = progress,
                                        ttsAvailable = ttsAvailable,
                                        onSpeak = vm::speak,
                                        onRecordGameScore = vm::recordGameScore
                                    )
                                }
                                composable("facts") {
                                    FunFactsScreen(
                                        progress = progress,
                                        ttsAvailable = ttsAvailable,
                                        onSpeak = vm::speak,
                                        onFactRead = vm::markFactRead
                                    )
                                }
                                composable("profile") {
                                    ProgressScreen(progress = progress)
                                }
                                composable("teacher") {
                                    TeacherPanelScreen(
                                        progress = progress,
                                        onUpdatePin = vm::updateTeacherPin,
                                        onAddCustomVocab = vm::addCustomVocab,
                                        onDeleteCustomVocab = vm::deleteCustomVocab,
                                        onAddCustomQuestion = vm::addCustomQuestion,
                                        onDeleteCustomQuestion = vm::deleteCustomQuestion,
                                        onImportJson = vm::importClassResultJson,
                                        onClearImported = vm::clearImportedResults
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        levelUpRank?.let { newRank ->
            LevelUpDialog(
                rank = newRank,
                language = lang,
                onDismiss = vm::dismissLevelUp
            )
        }
    }
}

@Composable
private fun PracticeHubScreen(
    lang: AppLanguage,
    onNavigate: (String) -> Unit
) {
    val extra = LocalExtraColors.current
    val items = listOf(
        Triple("reading", Strings.t(Strings.tileReading, lang), Strings.t(Strings.tileReadingDesc, lang)) to Icons.AutoMirrored.Filled.MenuBook,
        Triple("dialogues", Strings.t(Strings.tileDialogues, lang), Strings.t(Strings.tileDialoguesDesc, lang)) to Icons.Filled.Forum,
        Triple("quiz", Strings.t(Strings.tileQuiz, lang), Strings.t(Strings.tileQuizDesc, lang)) to Icons.Filled.Quiz,
        Triple("games", Strings.t(Strings.tileGames, lang), Strings.t(Strings.tileGamesDesc, lang)) to Icons.Filled.SportsEsports,
        Triple("facts", Strings.t(Strings.tileFacts, lang), Strings.t(Strings.tileFactsDesc, lang)) to Icons.Filled.AutoAwesome,
        Triple("teacher", Strings.t(Strings.tileTeacher, lang), "PIN • Class JSON • Custom Content") to Icons.Filled.School
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(Strings.t(Strings.practiceTitle, lang), style = MaterialTheme.typography.headlineSmall, color = extra.cyan)
        }
        items(items) { (info, icon) ->
            val (route, title, desc) = info
            GlassCard(
                onClick = { onNavigate(route) },
                modifier = Modifier.testTag("practice_$route")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Icon(icon, contentDescription = title, tint = extra.gold)
                    Column {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
