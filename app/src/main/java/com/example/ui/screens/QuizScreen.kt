package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.QuizData
import com.example.i18n.Strings
import com.example.model.QuizDifficulty
import com.example.model.QuizQuestion
import com.example.model.QuizType
import com.example.model.UserProgress
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.GlassCard
import com.example.ui.components.ListenButton
import com.example.ui.components.ShimmerXpBar
import com.example.ui.theme.LocalExtraColors
import com.example.utils.SoundEffects
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private data class MistakeItem(
    val question: QuizQuestion,
    val userChoice: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(
    progress: UserProgress,
    ttsAvailable: Boolean,
    reducedMotion: Boolean,
    onSpeak: (String) -> Unit,
    onSpendCoins: (Int) -> Boolean,
    onFinishQuiz: (QuizDifficulty, Int, Int) -> Unit
) {
    val lang = progress.language
    val extra = LocalExtraColors.current

    var difficulty by remember { mutableStateOf(QuizDifficulty.RECRUIT) }
    var timerEnabled by remember { mutableStateOf(true) }
    var activeQuestions by remember { mutableStateOf<List<QuizQuestion>?>(null) }

    var qIndex by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    var combo by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(25) }
    var answeredThis by remember { mutableStateOf(false) }
    var wasCorrectThis by remember { mutableStateOf(false) }
    var confettiTrigger by remember { mutableIntStateOf(0) }
    var quizEnded by remember { mutableStateOf(false) }

    val mistakes = remember { mutableStateListOf<MistakeItem>() }
    val hiddenOptions = remember { mutableStateListOf<Int>() }

    // Interactive state for Matching & Word Order
    var selectedLeft by remember { mutableStateOf<String?>(null) }
    val matchedPairs = remember { mutableStateMapOf<String, String>() }
    val builtWords = remember { mutableStateListOf<String>() }

    val shakeOffset = remember { Animatable(0f) }

    fun prepareQuestions(diff: QuizDifficulty, customSubset: List<QuizQuestion>? = null) {
        val pool = customSubset ?: (QuizData.questions + progress.customQuestions).filter { it.difficulty == diff }
        val shuffled = pool.shuffled().take(12).map { q ->
            if (q.type in listOf(QuizType.MULTIPLE_CHOICE, QuizType.FILL_BLANK, QuizType.LISTEN_CHOOSE) && q.options.isNotEmpty()) {
                val correctText = q.options.getOrNull(q.correctIndex) ?: q.options[0]
                val newOpts = q.options.shuffled()
                q.copy(options = newOpts, correctIndex = newOpts.indexOf(correctText).coerceAtLeast(0))
            } else q
        }
        activeQuestions = shuffled
        qIndex = 0
        lives = 3
        combo = 0
        correctCount = 0
        timeLeft = 25
        answeredThis = false
        wasCorrectThis = false
        quizEnded = false
        mistakes.clear()
        hiddenOptions.clear()
        selectedLeft = null
        matchedPairs.clear()
        builtWords.clear()
    }

    val questions = activeQuestions
    if (questions == null) {
        // Quiz Setup Screen
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Text(
                    text = Strings.t(Strings.quizSetupTitle, lang),
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            items(QuizDifficulty.entries) { diff ->
                val selected = difficulty == diff
                val title = when (diff) {
                    QuizDifficulty.RECRUIT -> "Recruit (Easy • +10 XP/q)"
                    QuizDifficulty.OFFICER -> "Officer (Medium • +15 XP/q)"
                    QuizDifficulty.COMMANDER -> "Commander (Hard • +25 XP/q)"
                }
                val count = (QuizData.questions + progress.customQuestions).count { it.difficulty == diff }
                GlassCard(
                    onClick = { difficulty = diff },
                    borderColor = if (selected) extra.cyan else null,
                    modifier = Modifier.testTag("diff_${diff.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(title, style = MaterialTheme.typography.titleMedium, color = if (selected) extra.cyan else MaterialTheme.colorScheme.onSurface)
                            Text("$count questions available", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (selected) {
                            Text("●", color = extra.cyan, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(Strings.t(Strings.timerEnabledLabel, lang), style = MaterialTheme.typography.titleSmall)
                        Switch(checked = timerEnabled, onCheckedChange = { timerEnabled = it })
                    }
                }
            }
            item {
                Button(
                    onClick = { prepareQuestions(difficulty) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("start_quiz_btn")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(Strings.t(Strings.startQuiz, lang))
                }
            }
        }
        return
    }

    if (quizEnded || qIndex >= questions.size) {
        val total = questions.size.coerceAtLeast(1)
        val accuracy = (correctCount * 100) / total
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                GlassCard(borderColor = extra.gold) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(Strings.t(Strings.quizFinished, lang), style = MaterialTheme.typography.headlineSmall, color = extra.gold)
                        Text("$correctCount / $total ($accuracy%)", style = MaterialTheme.typography.displaySmall, color = extra.cyan)
                        Text(
                            "+${correctCount * difficulty.xpMultiplier} XP",
                            style = MaterialTheme.typography.titleMedium,
                            color = extra.success
                        )
                    }
                }
            }
            if (mistakes.isNotEmpty()) {
                item {
                    Text(Strings.t(Strings.reviewMistakes, lang), style = MaterialTheme.typography.titleLarge, color = extra.gold)
                }
                items(mistakes) { m ->
                    GlassCard(borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.5f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(m.question.promptEn, style = MaterialTheme.typography.titleSmall)
                            Text("Your answer: ${m.userChoice}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            Text(m.question.explanation.get(lang), style = MaterialTheme.typography.bodySmall, color = extra.cyan)
                        }
                    }
                }
                item {
                    OutlinedButton(
                        onClick = { prepareQuestions(difficulty, mistakes.map { it.question }) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(Strings.t(Strings.retryMistakes, lang))
                    }
                }
            }
            item {
                Button(
                    onClick = { activeQuestions = null },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(Strings.t(Strings.playAgain, lang))
                }
            }
        }
        return
    }

    val currentQ = questions[qIndex]

    fun submitResult(correct: Boolean, userChoiceText: String) {
        if (answeredThis) return
        answeredThis = true
        wasCorrectThis = correct
        if (correct) {
            correctCount++
            combo++
            confettiTrigger++
            SoundEffects.playCorrect(progress.soundEnabled)
        } else {
            combo = 0
            lives = (lives - 1).coerceAtLeast(0)
            mistakes.add(MistakeItem(currentQ, userChoiceText))
            SoundEffects.playWrong(progress.soundEnabled)
        }
    }

    LaunchedEffect(answeredThis, wasCorrectThis) {
        if (answeredThis && !wasCorrectThis && !reducedMotion) {
            for (delta in listOf(-16f, 16f, -10f, 10f, 0f)) {
                shakeOffset.animateTo(delta, tween(45))
            }
        }
    }

    LaunchedEffect(qIndex, timerEnabled, answeredThis) {
        if (!timerEnabled || answeredThis) return@LaunchedEffect
        timeLeft = 25
        while (timeLeft > 0 && !answeredThis) {
            delay(1000)
            timeLeft--
        }
        if (timeLeft == 0 && !answeredThis) {
            submitResult(false, "Time up")
        }
    }

    fun advanceNext() {
        if (lives <= 0 || qIndex + 1 >= questions.size) {
            quizEnded = true
            onFinishQuiz(difficulty, correctCount, questions.size)
        } else {
            qIndex++
            answeredThis = false
            wasCorrectThis = false
            hiddenOptions.clear()
            selectedLeft = null
            matchedPairs.clear()
            builtWords.clear()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        for (i in 0 until 3) {
                            Icon(
                                imageVector = if (i < lives) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Life",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        if (combo >= 2) {
                            Icon(Icons.Filled.LocalFireDepartment, contentDescription = "Combo", tint = extra.gold, modifier = Modifier.size(20.dp))
                            Text("x$combo", style = MaterialTheme.typography.titleSmall, color = extra.gold)
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.MonetizationOn, contentDescription = "Coins", tint = extra.gold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${progress.coins}", style = MaterialTheme.typography.labelLarge)
                        if (timerEnabled) {
                            Spacer(Modifier.width(12.dp))
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(38.dp)) {
                                CircularProgressIndicator(
                                    progress = { timeLeft / 25f },
                                    strokeWidth = 3.dp,
                                    color = if (timeLeft <= 6) MaterialTheme.colorScheme.error else extra.cyan,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Text("$timeLeft", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            item {
                ShimmerXpBar(progressFraction = (qIndex + 1f) / questions.size)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Question ${qIndex + 1} / ${questions.size} • ${currentQ.type.name.replace('_', ' ')}",
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.cyan
                )
            }

            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(currentQ.promptEn, style = MaterialTheme.typography.titleMedium)
                        currentQ.audioText?.let { audio ->
                            ListenButton(
                                text = audio,
                                ttsAvailable = ttsAvailable,
                                label = Strings.t(Strings.listenEn, lang),
                                onSpeak = onSpeak
                            )
                        }
                    }
                }
            }

            when (currentQ.type) {
                QuizType.MULTIPLE_CHOICE, QuizType.TRUE_FALSE, QuizType.FILL_BLANK, QuizType.LISTEN_CHOOSE -> {
                    items(currentQ.options.indices.toList()) { optIdx ->
                        if (optIdx in hiddenOptions) return@items
                        val opt = currentQ.options[optIdx]
                        val isRight = answeredThis && optIdx == currentQ.correctIndex
                        Surface(
                            onClick = {
                                if (!answeredThis) {
                                    submitResult(optIdx == currentQ.correctIndex, opt)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                isRight -> extra.success.copy(alpha = 0.22f)
                                answeredThis -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                else -> extra.glassSurface
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isRight) extra.success else extra.glassBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("quiz_opt_$optIdx")
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                QuizType.MATCHING -> {
                    item {
                        val rightItems = remember(currentQ.id) { currentQ.matchPairs.map { it.second }.shuffled() }
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(Strings.t(Strings.tapPairsHint, lang), style = MaterialTheme.typography.bodySmall, color = extra.gold)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                    currentQ.matchPairs.forEach { (left, _) ->
                                        val isMatched = left in matchedPairs
                                        val isSel = selectedLeft == left
                                        Surface(
                                            onClick = { if (!answeredThis && !isMatched) selectedLeft = left },
                                            shape = RoundedCornerShape(12.dp),
                                            color = when {
                                                isMatched -> extra.success.copy(alpha = 0.2f)
                                                isSel -> MaterialTheme.colorScheme.primaryContainer
                                                else -> extra.glassSurface
                                            },
                                            border = BorderStroke(1.dp, if (isSel) extra.cyan else extra.glassBorder),
                                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                        ) {
                                            Text(left, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(10.dp))
                                        }
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                    rightItems.forEach { right ->
                                        val alreadyUsed = right in matchedPairs.values
                                        Surface(
                                            onClick = {
                                                val left = selectedLeft
                                                if (!answeredThis && left != null && !alreadyUsed) {
                                                    matchedPairs[left] = right
                                                    selectedLeft = null
                                                    if (matchedPairs.size == currentQ.matchPairs.size) {
                                                        val allRight = currentQ.matchPairs.all { matchedPairs[it.first] == it.second }
                                                        submitResult(allRight, matchedPairs.entries.joinToString { "${it.key}->${it.value}" })
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (alreadyUsed) extra.success.copy(alpha = 0.2f) else extra.glassSurface,
                                            border = BorderStroke(1.dp, extra.glassBorder),
                                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                        ) {
                                            Text(right, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                QuizType.WORD_ORDER -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(Strings.t(Strings.buildSentenceHint, lang), style = MaterialTheme.typography.bodySmall, color = extra.gold)
                            GlassCard(borderColor = extra.cyan.copy(alpha = 0.6f)) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    if (builtWords.isEmpty()) {
                                        Text("...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    builtWords.forEachIndexed { idx, w ->
                                        Surface(
                                            onClick = { if (!answeredThis) builtWords.removeAt(idx) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text(w, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                        }
                                    }
                                }
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                currentQ.scrambledWords.forEach { w ->
                                    val used = builtWords.count { it == w } >= currentQ.scrambledWords.count { it == w }
                                    Surface(
                                        onClick = { if (!answeredThis && !used) builtWords.add(w) },
                                        enabled = !used,
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (used) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else extra.glassSurface,
                                        border = BorderStroke(1.dp, extra.glassBorder),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text(w, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                                    }
                                }
                            }
                            if (!answeredThis) {
                                Button(
                                    onClick = {
                                        val sentence = builtWords.joinToString(" ")
                                        submitResult(sentence.equals(currentQ.correctSentence, ignoreCase = true), sentence)
                                    },
                                    enabled = builtWords.isNotEmpty(),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(Strings.t(Strings.checkAnswer, lang))
                                }
                            }
                        }
                    }
                }
            }

            if (!answeredThis && currentQ.type in listOf(QuizType.MULTIPLE_CHOICE, QuizType.FILL_BLANK, QuizType.LISTEN_CHOOSE)) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                if (currentQ.options.size > 2 && hiddenOptions.isEmpty() && onSpendCoins(15)) {
                                    val wrongIndices = currentQ.options.indices.filter { it != currentQ.correctIndex }.shuffled().take(2)
                                    hiddenOptions.addAll(wrongIndices)
                                }
                            },
                            enabled = progress.coins >= 15 && hiddenOptions.isEmpty() && currentQ.options.size > 2,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(Strings.t(Strings.hint5050, lang), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                if (onSpendCoins(20)) {
                                    advanceNext()
                                }
                            },
                            enabled = progress.coins >= 20,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(Strings.t(Strings.hintSkip, lang), maxLines = 1)
                        }
                    }
                }
            }

            if (answeredThis) {
                item {
                    GlassCard(borderColor = if (wasCorrectThis) extra.success else MaterialTheme.colorScheme.error) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (wasCorrectThis) "✓ Correct!" else "✕ Incorrect",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (wasCorrectThis) extra.success else MaterialTheme.colorScheme.error
                            )
                            Text(currentQ.explanation.get(lang), style = MaterialTheme.typography.bodySmall)
                            Button(
                                onClick = { advanceNext() },
                                modifier = Modifier.fillMaxWidth().testTag("quiz_next_btn")
                            ) {
                                Text(Strings.t(Strings.nextQuestion, lang))
                            }
                        }
                    }
                }
            }
        }

        ConfettiBurstOverlay(triggerKey = confettiTrigger, reducedMotion = reducedMotion)
    }
}
