package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BodiesData
import com.example.data.FactsAndGamesData
import com.example.i18n.Strings
import com.example.model.AppLanguage
import com.example.model.UserProgress
import com.example.ui.components.GlassCard
import com.example.ui.components.ListenButton
import com.example.ui.theme.LocalExtraColors
import com.example.utils.SoundEffects
import kotlinx.coroutines.delay

@Composable
fun GamesScreen(
    progress: UserProgress,
    ttsAvailable: Boolean,
    onSpeak: (String) -> Unit,
    onRecordGameScore: (String, Int, Int) -> Unit
) {
    val lang = progress.language
    val extra = LocalExtraColors.current
    var activeGameId by remember { mutableStateOf<String?>(null) }

    if (activeGameId != null) {
        androidx.activity.compose.BackHandler { activeGameId = null }
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                IconButton(onClick = { activeGameId = null }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Games")
                }
                Text(
                    text = when (activeGameId) {
                        "crime_scene" -> Strings.t(Strings.gameCrimeScene, lang)
                        "match_body" -> Strings.t(Strings.gameMatchBody, lang)
                        "word_rush" -> Strings.t(Strings.gameWordRush, lang)
                        "radio_dispatch" -> Strings.t(Strings.gameRadioDispatch, lang)
                        else -> Strings.t(Strings.gameWhoAmI, lang)
                    },
                    style = MaterialTheme.typography.titleLarge
                )
            }
            when (activeGameId) {
                "crime_scene" -> CrimeSceneDetectiveGame(progress, onFinish = { s ->
                    onRecordGameScore("crime_scene", s, (s / 3).coerceAtLeast(15))
                })
                "match_body" -> MatchBodyGame(progress, onFinish = { s ->
                    onRecordGameScore("match_body", s, (s / 3).coerceAtLeast(15))
                })
                "word_rush" -> WordRushGame(progress, onFinish = { s ->
                    onRecordGameScore("word_rush", s, (s / 2).coerceAtLeast(15))
                })
                "radio_dispatch" -> RadioDispatchGame(progress, ttsAvailable, onSpeak, onFinish = { s ->
                    onRecordGameScore("radio_dispatch", s, (s / 3).coerceAtLeast(15))
                })
                "who_am_i" -> WhoAmIGame(progress, onFinish = { s ->
                    onRecordGameScore("who_am_i", s, (s / 3).coerceAtLeast(15))
                })
            }
        }
        return
    }

    val gamesList = listOf(
        Triple("crime_scene", Strings.t(Strings.gameCrimeScene, lang), Strings.t(Strings.gameCrimeSceneDesc, lang)),
        Triple("match_body", Strings.t(Strings.gameMatchBody, lang), Strings.t(Strings.gameMatchBodyDesc, lang)),
        Triple("word_rush", Strings.t(Strings.gameWordRush, lang), Strings.t(Strings.gameWordRushDesc, lang)),
        Triple("radio_dispatch", Strings.t(Strings.gameRadioDispatch, lang), Strings.t(Strings.gameRadioDispatchDesc, lang)),
        Triple("who_am_i", Strings.t(Strings.gameWhoAmI, lang), Strings.t(Strings.gameWhoAmIDesc, lang))
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(gamesList) { (id, title, desc) ->
            val best = progress.gameBestScores[id] ?: 0
            GlassCard(
                onClick = { activeGameId = id },
                modifier = Modifier.testTag("game_card_$id")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(title, style = MaterialTheme.typography.titleMedium, color = extra.cyan)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                            text = "${Strings.t(Strings.bestScore, lang)}: $best",
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.gold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CrimeSceneDetectiveGame(
    progress: UserProgress,
    onFinish: (Int) -> Unit
) {
    val lang = progress.language
    val extra = LocalExtraColors.current
    val clues = FactsAndGamesData.detectiveClues
    var clueIdx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(60) }
    var finished by remember { mutableStateOf(false) }
    val foundIds = remember { mutableStateListOf<String>() }
    var feedback by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(finished) {
        while (!finished && secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
        if (!finished && secondsLeft == 0) {
            finished = true
            onFinish(score)
        }
    }

    val currentClue = clues.getOrNull(clueIdx)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Score: $score", style = MaterialTheme.typography.titleMedium, color = extra.gold)
                Text("Found: ${foundIds.size}/${clues.size}", style = MaterialTheme.typography.titleMedium, color = extra.cyan)
                Text("${secondsLeft}s", style = MaterialTheme.typography.titleMedium, color = if (secondsLeft <= 10) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
            }
        }

        if (!finished && currentClue != null) {
            item {
                GlassCard(borderColor = extra.cyan) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = extra.cyan)
                            Text(
                                text = "Find: ${currentClue.wordEn.uppercase()}",
                                style = MaterialTheme.typography.titleMedium,
                                color = extra.cyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val trans = when (lang) {
                            AppLanguage.RU -> currentClue.ru
                            AppLanguage.UZ -> currentClue.uz
                            AppLanguage.EN -> "${currentClue.ru} / ${currentClue.uz}"
                        }
                        Text(
                            text = "$trans • ${currentClue.hint.get(lang)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(MaterialTheme.shapes.medium)
                    .border(1.dp, extra.glassBorder, MaterialTheme.shapes.medium)
            ) {
                val widthPx = constraints.maxWidth.toFloat()
                val heightPx = constraints.maxHeight.toFloat()
                Image(
                    painter = painterResource(id = R.drawable.img_crime_scene_bg),
                    contentDescription = "Crime Scene Training Illustration",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                clues.forEach { clue ->
                    val found = clue.id in foundIds
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (clue.normX * widthPx - 64).toInt(),
                                    (clue.normY * heightPx - 64).toInt()
                                )
                            }
                            .minimumInteractiveComponentSize()
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(
                                if (found) extra.success.copy(alpha = 0.65f)
                                else Color(0x4422D3EE)
                            )
                            .border(
                                2.dp,
                                if (found) extra.success else extra.cyan.copy(alpha = 0.8f),
                                CircleShape
                            )
                            .clickable(enabled = !finished && !found) {
                                if (currentClue?.id == clue.id) {
                                    foundIds.add(clue.id)
                                    score += 15
                                    SoundEffects.playCorrect(progress.soundEnabled)
                                    feedback = "✓ Found ${clue.wordEn} (+15)"
                                    if (clueIdx + 1 >= clues.size) {
                                        score += secondsLeft
                                        finished = true
                                        onFinish(score)
                                    } else {
                                        clueIdx++
                                    }
                                } else {
                                    score = (score - 3).coerceAtLeast(0)
                                    SoundEffects.playWrong(progress.soundEnabled)
                                    feedback = "✕ Not ${currentClue?.wordEn ?: "target"} (-3)"
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (found) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = clue.wordEn, tint = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(extra.gold)
                            )
                        }
                    }
                }
            }
        }

        feedback?.let { msg ->
            item {
                Text(msg, style = MaterialTheme.typography.titleSmall, color = extra.gold)
            }
        }

        if (finished) {
            item {
                GlassCard(borderColor = extra.success) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Mission Complete! Final Score: $score", style = MaterialTheme.typography.titleMedium, color = extra.success)
                        Button(
                            onClick = {
                                foundIds.clear()
                                clueIdx = 0
                                score = 0
                                secondsLeft = 60
                                feedback = null
                                finished = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(Strings.t(Strings.playAgain, lang))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchBodyGame(
    progress: UserProgress,
    onFinish: (Int) -> Unit
) {
    val lang = progress.language
    val extra = LocalExtraColors.current
    val items = remember { BodiesData.bodies.take(6) }
    val shuffledFuncs = remember { items.map { it.id to it.mainFunction.get(lang) }.shuffled() }
    var selectedBodyId by remember { mutableStateOf<String?>(null) }
    val matched = remember { mutableStateMapOf<String, Boolean>() }
    var mistakes by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(Strings.t(Strings.tapPairsHint, lang), style = MaterialTheme.typography.bodySmall, color = extra.gold)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    items.forEach { b ->
                        val isDone = matched[b.id] == true
                        val isSel = selectedBodyId == b.id
                        Surface(
                            onClick = { if (!finished && !isDone) selectedBodyId = b.id },
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isDone -> extra.success.copy(alpha = 0.22f)
                                isSel -> MaterialTheme.colorScheme.primaryContainer
                                else -> extra.glassSurface
                            },
                            border = BorderStroke(1.dp, if (isSel) extra.cyan else extra.glassBorder),
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Text(b.shortCode, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(12.dp))
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1.4f)) {
                    shuffledFuncs.forEach { (id, funcText) ->
                        val isDone = matched[id] == true
                        Surface(
                            onClick = {
                                val sel = selectedBodyId
                                if (!finished && sel != null && !isDone) {
                                    if (sel == id) {
                                        matched[id] = true
                                        selectedBodyId = null
                                        SoundEffects.playCorrect(progress.soundEnabled)
                                        if (matched.size == items.size) {
                                            finished = true
                                            val score = (100 - mistakes * 10).coerceAtLeast(30)
                                            onFinish(score)
                                        }
                                    } else {
                                        mistakes++
                                        selectedBodyId = null
                                        SoundEffects.playWrong(progress.soundEnabled)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDone) extra.success.copy(alpha = 0.22f) else extra.glassSurface,
                            border = BorderStroke(1.dp, extra.glassBorder),
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Text(funcText, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                        }
                    }
                }
            }
        }
        if (finished) {
            item {
                val score = (100 - mistakes * 10).coerceAtLeast(30)
                GlassCard(borderColor = extra.success) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("All Matched! Score: $score (Mistakes: $mistakes)", style = MaterialTheme.typography.titleMedium, color = extra.success)
                        Button(
                            onClick = {
                                matched.clear()
                                mistakes = 0
                                selectedBodyId = null
                                finished = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(Strings.t(Strings.playAgain, lang))
                        }
                    }
                }
            }
        }
    }
}
