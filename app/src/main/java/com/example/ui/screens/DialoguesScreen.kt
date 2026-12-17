package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.DialoguesData
import com.example.i18n.Strings
import com.example.model.AppLanguage
import com.example.model.DialogueOption
import com.example.model.UserProgress
import com.example.ui.components.GlassCard
import com.example.ui.components.ListenButton
import com.example.ui.theme.LocalExtraColors
import com.example.utils.SpeechPracticeHelper
import kotlinx.coroutines.delay

private data class ChatBubbleEntry(
    val isOfficer: Boolean,
    val speaker: String,
    val textEn: String,
    val translation: String,
    val feedback: String? = null
)

@Composable
fun DialoguesScreen(
    progress: UserProgress,
    ttsAvailable: Boolean,
    onSpeak: (String) -> Unit,
    onCompleteDialogue: (String, Int) -> Unit
) {
    val lang = progress.language
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(Strings.t(Strings.simulatorTab, lang), maxLines = 1) },
                modifier = Modifier.testTag("tab_dialogue_sim")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(Strings.t(Strings.phraseBankTab, lang), maxLines = 1) },
                modifier = Modifier.testTag("tab_phrase_bank")
            )
        }

        AnimatedContent(targetState = selectedTab, label = "dialogue_tabs") { tab ->
            if (tab == 0) {
                DialogueSimulatorContent(
                    progress = progress,
                    ttsAvailable = ttsAvailable,
                    onSpeak = onSpeak,
                    onCompleteDialogue = onCompleteDialogue
                )
            } else {
                PhraseBankContent(
                    lang = lang,
                    ttsAvailable = ttsAvailable,
                    onSpeak = onSpeak
                )
            }
        }
    }
}

@Composable
private fun DialogueSimulatorContent(
    progress: UserProgress,
    ttsAvailable: Boolean,
    onSpeak: (String) -> Unit,
    onCompleteDialogue: (String, Int) -> Unit
) {
    val lang = progress.language
    val extra = LocalExtraColors.current
    val context = LocalContext.current

    var scenarioIndex by remember { mutableIntStateOf(0) }
    val scenario = DialoguesData.scenarios[scenarioIndex]

    var currentNodeId by remember(scenario.id) { mutableStateOf<String?>(scenario.startNodeId) }
    var isTyping by remember(scenario.id) { mutableStateOf(false) }
    val chatHistory = remember(scenario.id) { mutableStateListOf<ChatBubbleEntry>() }
    var profTotal by remember(scenario.id) { mutableIntStateOf(0) }
    var politeTotal by remember(scenario.id) { mutableIntStateOf(0) }
    var accTotal by remember(scenario.id) { mutableIntStateOf(0) }
    var stepsCount by remember(scenario.id) { mutableIntStateOf(0) }
    var finished by remember(scenario.id) { mutableStateOf(false) }

    var micStatusText by remember { mutableStateOf<String?>(null) }
    var pendingSpeechTarget by remember { mutableStateOf<String?>(null) }
    val micSupported = remember { SpeechPracticeHelper.isSupported(context) }

    val startSpeech: (String) -> Unit = { expected ->
        if (!micSupported) {
            micStatusText = Strings.t(Strings.micUnavailable, lang)
        } else {
            micStatusText = "Listening..."
            SpeechPracticeHelper.startListening(
                context = context,
                onResult = { spoken ->
                    val pct = SpeechPracticeHelper.calculateMatchPercent(expected, spoken)
                    micStatusText = "\"$spoken\" — $pct% match"
                },
                onError = {
                    micStatusText = Strings.t(Strings.micUnavailable, lang)
                }
            )
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val target = pendingSpeechTarget
        if (granted && target != null) {
            startSpeech(target)
        } else {
            micStatusText = Strings.t(Strings.micUnavailable, lang)
        }
    }

    LaunchedEffect(scenario.id, currentNodeId) {
        val nodeId = currentNodeId ?: return@LaunchedEffect
        val node = scenario.nodes[nodeId] ?: return@LaunchedEffect
        if (chatHistory.none { it.textEn == node.lineEn }) {
            isTyping = true
            delay(350)
            isTyping = false
            chatHistory.add(
                ChatBubbleEntry(
                    isOfficer = false,
                    speaker = node.speakerName.get(lang),
                    textEn = node.lineEn,
                    translation = node.lineTranslation.get(lang)
                )
            )
        }
    }

    val currentNode = currentNodeId?.let { scenario.nodes[it] }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DialoguesData.scenarios.indices.toList()) { idx ->
                    val s = DialoguesData.scenarios[idx]
                    val done = s.id in progress.completedDialogues
                    FilterChip(
                        selected = idx == scenarioIndex,
                        onClick = { scenarioIndex = idx },
                        label = { Text("${s.title.get(lang)}${if (done) " ✓" else ""}") }
                    )
                }
            }
        }

        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${scenario.title.get(lang)} (${scenario.difficulty})",
                        style = MaterialTheme.typography.titleMedium,
                        color = extra.cyan
                    )
                    Text(
                        text = scenario.contextNote.get(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(chatHistory) { bubble ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (bubble.isOfficer) Arrangement.End else Arrangement.Start
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (bubble.isOfficer) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (bubble.isOfficer) extra.cyan.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(0.88f)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = bubble.speaker,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (bubble.isOfficer) extra.cyan else extra.gold
                        )
                        Text(text = bubble.textEn, style = MaterialTheme.typography.bodyMedium)
                        if (bubble.translation.isNotBlank() && lang != AppLanguage.EN) {
                            Text(
                                text = bubble.translation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        bubble.feedback?.let { fb ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                            ) {
                                Text(
                                    text = fb,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.cyan,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ListenButton(
                                text = bubble.textEn,
                                ttsAvailable = ttsAvailable,
                                label = Strings.t(Strings.listenEn, lang),
                                onSpeak = onSpeak
                            )
                            if (bubble.isOfficer) {
                                OutlinedButton(
                                    onClick = {
                                        pendingSpeechTarget = bubble.textEn
                                        val granted = ContextCompat.checkSelfPermission(
                                            context, Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) startSpeech(bubble.textEn)
                                        else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Filled.Mic, contentDescription = "Mic", modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(Strings.t(Strings.micPractice, lang), maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            AnimatedVisibility(visible = micStatusText != null) {
                micStatusText?.let { msg ->
                    GlassCard(borderColor = extra.cyan) {
                        Text(text = msg, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        if (isTyping) {
            item {
                Text(
                    text = "•••",
                    style = MaterialTheme.typography.titleLarge,
                    color = extra.cyan,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        } else if (!finished && currentNode != null) {
            item {
                Text(
                    text = Strings.t(Strings.chooseResponse, lang),
                    style = MaterialTheme.typography.titleSmall,
                    color = extra.gold
                )
            }
            items(currentNode.options, key = { it.id }) { option ->
                GlassCard(
                    onClick = {
                        chatHistory.add(
                            ChatBubbleEntry(
                                isOfficer = true,
                                speaker = progress.cadetName,
                                textEn = option.textEn,
                                translation = option.toneLabel.get(lang),
                                feedback = option.feedback.get(lang)
                            )
                        )
                        profTotal += option.professionalismScore
                        politeTotal += option.politenessScore
                        accTotal += option.accuracyScore
                        stepsCount += 1

                        if (option.nextNodeId != null) {
                            currentNodeId = option.nextNodeId
                        } else {
                            finished = true
                            val maxPts = (stepsCount * 30).coerceAtLeast(1)
                            val pct = (((profTotal + politeTotal + accTotal) * 100f) / maxPts).toInt().coerceIn(0, 100)
                            onCompleteDialogue(scenario.id, pct)
                        }
                    },
                    modifier = Modifier.testTag("dialogue_option_${option.id}")
                ) {
                    Text(text = option.textEn, style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else if (finished) {
            item {
                val maxPerMetric = (stepsCount * 10).coerceAtLeast(1)
                GlassCard(borderColor = extra.success) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = extra.success)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = Strings.t(Strings.scenarioComplete, lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = extra.success
                            )
                        }
                        ScoreMetricBar(Strings.t(Strings.professionalism, lang), profTotal.toFloat() / maxPerMetric)
                        ScoreMetricBar(Strings.t(Strings.politeness, lang), politeTotal.toFloat() / maxPerMetric)
                        ScoreMetricBar(Strings.t(Strings.accuracy, lang), accTotal.toFloat() / maxPerMetric)
                        Button(
                            onClick = {
                                chatHistory.clear()
                                currentNodeId = scenario.startNodeId
                                profTotal = 0
                                politeTotal = 0
                                accTotal = 0
                                stepsCount = 0
                                finished = false
                                micStatusText = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(Strings.t(Strings.restartScenario, lang))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreMetricBar(label: String, fraction: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text("${(fraction.coerceIn(0f, 1f) * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { fraction.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(7.dp)
        )
    }
}

@Composable
private fun PhraseBankContent(
    lang: AppLanguage,
    ttsAvailable: Boolean,
    onSpeak: (String) -> Unit
) {
    val extra = LocalExtraColors.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(DialoguesData.phraseBank) { item ->
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = item.category.get(lang),
                        style = MaterialTheme.typography.labelMedium,
                        color = extra.gold
                    )
                    Text(text = item.en, style = MaterialTheme.typography.titleSmall)
                    if (lang != AppLanguage.EN) {
                        Text(
                            text = if (lang == AppLanguage.RU) item.ru else item.uz,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.cyan
                        )
                    } else {
                        Text(
                            text = "RU: ${item.ru}\nUZ: ${item.uz}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    ListenButton(
                        text = item.en,
                        ttsAvailable = ttsAvailable,
                        label = Strings.t(Strings.listenEn, lang),
                        onSpeak = onSpeak
                    )
                }
            }
        }
    }
}
