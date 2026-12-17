package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.FactsAndGamesData
import com.example.data.VocabData
import com.example.i18n.Strings
import com.example.model.AppLanguage
import com.example.model.UserProgress
import com.example.model.VocabTerm
import com.example.ui.components.GlassCard
import com.example.ui.components.ListenButton
import com.example.ui.theme.LocalExtraColors
import com.example.utils.SoundEffects
import kotlinx.coroutines.delay

@Composable
fun WordRushGame(
    progress: UserProgress,
    onFinish: (Int) -> Unit
) {
    val lang = progress.language
    val extra = LocalExtraColors.current
    val pool = remember { VocabData.terms.shuffled() }
    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    var dropFraction by remember { mutableFloatStateOf(0f) }
    var finished by remember { mutableStateOf(false) }

    val currentTerm: VocabTerm = pool[round % pool.size]
    val options = remember(round) {
        val distractors = pool.filter { it.id != currentTerm.id }.shuffled().take(3)
        (distractors + currentTerm).shuffled()
    }

    fun translationOf(term: VocabTerm): String = when (lang) {
        AppLanguage.RU -> term.ru
        AppLanguage.UZ -> term.uz
        AppLanguage.EN -> "${term.uz} / ${term.ru}"
    }

    LaunchedEffect(round, finished) {
        if (finished) return@LaunchedEffect
        dropFraction = 0f
        while (dropFraction < 1f && !finished) {
            delay(60)
            dropFraction += (0.012f + (round * 0.0012f)).coerceAtMost(0.028f)
        }
        if (dropFraction >= 1f && !finished) {
            lives--
            SoundEffects.playWrong(progress.soundEnabled)
            if (lives <= 0 || round >= 11) {
                finished = true
                onFinish(score)
            } else {
                round++
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Score: $score", style = MaterialTheme.typography.titleMedium, color = extra.gold)
            Text("Round ${round + 1}/12", style = MaterialTheme.typography.titleMedium, color = extra.cyan)
            Text("♥".repeat(lives.coerceAtLeast(0)), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
        }

        if (finished) {
            GlassCard(borderColor = extra.success) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Word Rush Complete! Score: $score", style = MaterialTheme.typography.titleLarge, color = extra.success)
                    Button(
                        onClick = {
                            round = 0
                            score = 0
                            lives = 3
                            finished = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(Strings.t(Strings.playAgain, lang))
                    }
                }
            }
            return@Column
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f), MaterialTheme.shapes.medium)
                .padding(12.dp)
        ) {
            val maxY = (constraints.maxHeight - 130).coerceAtLeast(60)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(2.dp, extra.cyan),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset { IntOffset(0, (maxY * dropFraction).toInt()) }
            ) {
                Text(
                    text = currentTerm.word.uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = extra.cyan,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { opt ->
                Surface(
                    onClick = {
                        if (opt.id == currentTerm.id) {
                            score += 10 + ((1f - dropFraction) * 10).toInt()
                            SoundEffects.playCorrect(progress.soundEnabled)
                        } else {
                            lives--
                            SoundEffects.playWrong(progress.soundEnabled)
                        }
                        if (lives <= 0 || round >= 11) {
                            finished = true
                            onFinish(score)
                        } else {
                            round++
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = extra.glassSurface,
                    border = BorderStroke(1.dp, extra.glassBorder),
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = translationOf(opt),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RadioDispatchGame(
    progress: UserProgress,
    ttsAvailable: Boolean,
    onSpeak: (String) -> Unit,
    onFinish: (Int) -> Unit
) {
    val lang = progress.language
    val extra = LocalExtraColors.current
    var idx by remember { mutableIntStateOf(0) }
    val scenario = FactsAndGamesData.dispatchScenarios[idx]
    var selLoc by remember(scenario.id) { mutableStateOf<String?>(null) }
    var selInc by remember(scenario.id) { mutableStateOf<String?>(null) }
    var selUnit by remember(scenario.id) { mutableStateOf<String?>(null) }
    var submitted by remember(scenario.id) { mutableStateOf(false) }
    var totalScore by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (finished) {
            item {
                GlassCard(borderColor = extra.success) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Dispatch Log Complete! Score: $totalScore", style = MaterialTheme.typography.titleLarge, color = extra.success)
                        Button(
                            onClick = {
                                idx = 0
                                totalScore = 0
                                finished = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(Strings.t(Strings.playAgain, lang))
                        }
                    }
                }
            }
            return@LazyColumn
        }

        item {
            GlassCard(borderColor = extra.cyan) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Call ${idx + 1} / ${FactsAndGamesData.dispatchScenarios.size}", style = MaterialTheme.typography.labelLarge, color = extra.gold)
                    ListenButton(
                        text = scenario.audioScriptEn,
                        ttsAvailable = ttsAvailable,
                        label = Strings.t(Strings.listenEn, lang),
                        onSpeak = onSpeak
                    )
                    if (!ttsAvailable) {
                        Text(scenario.audioScriptEn, style = MaterialTheme.typography.bodySmall)
                    } else {
                        Text("Tap Listen, then complete the dispatch log below.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            DispatchFieldPicker("Location", scenario.locationOptions, selLoc, submitted, scenario.correctLocation) { selLoc = it }
        }
        item {
            DispatchFieldPicker("Incident Type", scenario.incidentOptions, selInc, submitted, scenario.correctIncident) { selInc = it }
        }
        item {
            DispatchFieldPicker("Units Needed", scenario.unitOptions, selUnit, submitted, scenario.correctUnit) { selUnit = it }
        }

        item {
            if (!submitted) {
                Button(
                    onClick = {
                        submitted = true
                        var pts = 0
                        if (selLoc == scenario.correctLocation) pts += 10
                        if (selInc == scenario.correctIncident) pts += 10
                        if (selUnit == scenario.correctUnit) pts += 10
                        totalScore += pts
                        if (pts == 30) SoundEffects.playCorrect(progress.soundEnabled) else SoundEffects.playWrong(progress.soundEnabled)
                    },
                    enabled = selLoc != null && selInc != null && selUnit != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(Strings.t(Strings.checkAnswer, lang))
                }
            } else {
                Button(
                    onClick = {
                        if (idx + 1 >= FactsAndGamesData.dispatchScenarios.size) {
                            finished = true
                            onFinish(totalScore)
                        } else {
                            idx++
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(Strings.t(Strings.nextQuestion, lang))
                }
            }
        }
    }
}

@Composable
private fun DispatchFieldPicker(
    title: String,
    options: List<String>,
    selected: String?,
    submitted: Boolean,
    correct: String,
    onSelect: (String) -> Unit
) {
    val extra = LocalExtraColors.current
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = extra.cyan)
            options.forEach { opt ->
                val isSel = selected == opt
                val isRight = submitted && opt == correct
                Surface(
                    onClick = { if (!submitted) onSelect(opt) },
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        isRight -> extra.success.copy(alpha = 0.22f)
                        isSel -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    },
                    border = BorderStroke(1.dp, if (isRight) extra.success else if (isSel) extra.cyan else Color.Transparent),
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                ) {
                    Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(10.dp))
                }
            }
        }
    }
}

@Composable
fun WhoAmIGame(
    progress: UserProgress,
    onFinish: (Int) -> Unit
) {
    val lang = progress.language
    val extra = LocalExtraColors.current
    var idx by remember { mutableIntStateOf(0) }
    val puzzle = FactsAndGamesData.whoAmIPuzzles[idx]
    var cluesShown by remember(puzzle.id) { mutableIntStateOf(1) }
    var answered by remember(puzzle.id) { mutableStateOf<String?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (finished) {
            item {
                GlassCard(borderColor = extra.success) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Who Am I? Final Score: $score", style = MaterialTheme.typography.titleLarge, color = extra.success)
                        Button(
                            onClick = {
                                idx = 0
                                score = 0
                                finished = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(Strings.t(Strings.playAgain, lang))
                        }
                    }
                }
            }
            return@LazyColumn
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Puzzle ${idx + 1}/${FactsAndGamesData.whoAmIPuzzles.size}", style = MaterialTheme.typography.labelLarge, color = extra.cyan)
                Text("Score: $score", style = MaterialTheme.typography.titleMedium, color = extra.gold)
            }
        }

        item {
            GlassCard(borderColor = extra.gold) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (c in 0 until cluesShown) {
                        Text("Clue ${c + 1}: ${puzzle.clues[c]}", style = MaterialTheme.typography.bodyMedium)
                    }
                    if (cluesShown < puzzle.clues.size && answered == null) {
                        OutlinedButton(onClick = { cluesShown++ }) {
                            Text("Reveal Next Clue (fewer points)")
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                puzzle.options.forEach { opt ->
                    val isRight = answered != null && opt == puzzle.answerEn
                    Surface(
                        onClick = {
                            if (answered == null) {
                                answered = opt
                                if (opt == puzzle.answerEn) {
                                    val pts = when (cluesShown) {
                                        1 -> 30
                                        2 -> 20
                                        else -> 10
                                    }
                                    score += pts
                                    SoundEffects.playCorrect(progress.soundEnabled)
                                } else {
                                    SoundEffects.playWrong(progress.soundEnabled)
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isRight) extra.success.copy(alpha = 0.22f) else extra.glassSurface,
                        border = BorderStroke(1.dp, if (isRight) extra.success else extra.glassBorder),
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Text(opt, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(14.dp))
                    }
                }
            }
        }

        if (answered != null) {
            item {
                val trans = when (lang) {
                    AppLanguage.RU -> puzzle.answerRu
                    AppLanguage.UZ -> puzzle.answerUz
                    AppLanguage.EN -> "${puzzle.answerRu} / ${puzzle.answerUz}"
                }
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${puzzle.answerEn} ($trans)", style = MaterialTheme.typography.titleSmall, color = extra.cyan, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = {
                                if (idx + 1 >= FactsAndGamesData.whoAmIPuzzles.size) {
                                    finished = true
                                    onFinish(score)
                                } else {
                                    idx++
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(Strings.t(Strings.nextQuestion, lang))
                        }
                    }
                }
            }
        }
    }
}
