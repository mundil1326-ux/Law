package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.ReadingData
import com.example.data.VocabData
import com.example.i18n.Strings
import com.example.model.AppLanguage
import com.example.model.UserProgress
import com.example.ui.components.GlassCard
import com.example.ui.components.ListenButton
import com.example.ui.theme.LocalExtraColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReadingScreen(
    progress: UserProgress,
    ttsAvailable: Boolean,
    onSpeak: (String) -> Unit,
    onCompleteReading: (String, Int, Int) -> Unit
) {
    val lang = progress.language
    val extra = LocalExtraColors.current
    var selectedPassageIndex by remember { mutableIntStateOf(0) }
    val passage = ReadingData.passages[selectedPassageIndex]
    var tappedWordInfo by remember(passage.id) { mutableStateOf<Triple<String, String, String>?>(null) }
    val answers = remember(passage.id) { mutableStateMapOf<String, Int>() }
    var submitted by remember(passage.id) { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReadingData.passages.forEachIndexed { idx, p ->
                    val done = p.id in progress.completedReadings
                    FilterChip(
                        selected = idx == selectedPassageIndex,
                        onClick = { selectedPassageIndex = idx },
                        label = { Text("${p.level}${if (done) " ✓" else ""}") },
                        modifier = Modifier.testTag("reading_level_${p.level}")
                    )
                }
            }
        }

        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(passage.title, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        passage.subtitle.get(lang),
                        style = MaterialTheme.typography.labelLarge,
                        color = extra.cyan
                    )
                    Text(
                        Strings.t(Strings.tapWordHint, lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.gold
                    )

                    ListenButton(
                        text = passage.paragraphs.joinToString(" "),
                        ttsAvailable = ttsAvailable,
                        label = Strings.t(Strings.listenEn, lang),
                        onSpeak = onSpeak
                    )

                    // Interactive tap-to-translate paragraphs
                    passage.paragraphs.forEach { paragraph ->
                        val tokens = remember(paragraph) { paragraph.split(" ") }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            tokens.forEach { rawToken ->
                                val clean = rawToken.lowercase().replace(Regex("[^a-z-]"), "")
                                val dictEntry = VocabData.quickTapDictionary[clean]
                                val hasDict = dictEntry != null
                                Text(
                                    text = rawToken,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = if (hasDict) extra.cyan else MaterialTheme.colorScheme.onSurface,
                                        textDecoration = if (hasDict) TextDecoration.Underline else TextDecoration.None
                                    ),
                                    modifier = Modifier
                                        .clickable {
                                            if (dictEntry != null) {
                                                tappedWordInfo = Triple(clean, dictEntry.first, dictEntry.second)
                                                onSpeak(clean)
                                            } else if (clean.isNotBlank()) {
                                                tappedWordInfo = Triple(
                                                    clean,
                                                    "Слово из текста (см. контекст)",
                                                    "Matndagi so'z (kontekstga qarang)"
                                                )
                                                onSpeak(clean)
                                            }
                                        }
                                        .padding(vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }

        // Instant translation popup card
        item {
            AnimatedVisibility(visible = tappedWordInfo != null) {
                tappedWordInfo?.let { (word, ru, uz) ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, extra.cyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${Strings.t(Strings.translationPopup, lang)}: $word",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = extra.cyan
                                )
                                Text(
                                    text = when (lang) {
                                        AppLanguage.RU -> "RU: $ru"
                                        AppLanguage.UZ -> "UZ: $uz"
                                        AppLanguage.EN -> "RU: $ru  •  UZ: $uz"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            IconButton(onClick = { tappedWordInfo = null }) {
                                Icon(Icons.Filled.Close, contentDescription = "Close translation")
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = Strings.t(Strings.comprehensionCheck, lang),
                style = MaterialTheme.typography.titleLarge,
                color = extra.gold
            )
        }

        itemsIndexed(passage.questions) { idx, q ->
            val selected = answers[q.id]
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${idx + 1}. ${q.prompt}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    q.options.forEachIndexed { optIdx, opt ->
                        val isChosen = selected == optIdx
                        val isRight = submitted && optIdx == q.correctIndex
                        val isWrong = submitted && isChosen && optIdx != q.correctIndex
                        Surface(
                            onClick = { if (!submitted) answers[q.id] = optIdx },
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isRight -> extra.success.copy(alpha = 0.22f)
                                isWrong -> MaterialTheme.colorScheme.error.copy(alpha = 0.22f)
                                isChosen -> MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isRight -> extra.success
                                    isWrong -> MaterialTheme.colorScheme.error
                                    isChosen -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.outline
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    if (submitted) {
                        Text(
                            text = q.explanation.get(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.cyan
                        )
                    }
                }
            }
        }

        item {
            val allAnswered = answers.size == passage.questions.size
            val correctCount = passage.questions.count { answers[it.id] == it.correctIndex }
            if (!submitted) {
                Button(
                    onClick = {
                        submitted = true
                        onCompleteReading(passage.id, correctCount, passage.questions.size)
                    },
                    enabled = allAnswered,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("submit_reading_btn")
                ) {
                    Text(Strings.t(Strings.completeReading, lang))
                }
            } else {
                GlassCard(borderColor = extra.success) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = extra.success)
                        Text(
                            text = "Score: $correctCount / ${passage.questions.size}",
                            style = MaterialTheme.typography.titleMedium,
                            color = extra.success
                        )
                    }
                }
            }
        }
    }
}
