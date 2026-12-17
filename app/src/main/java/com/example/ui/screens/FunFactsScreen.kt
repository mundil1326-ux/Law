package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.FactsAndGamesData
import com.example.i18n.Strings
import com.example.model.AppLanguage
import com.example.model.UserProgress
import com.example.ui.components.GlassCard
import com.example.ui.components.ListenButton
import com.example.ui.theme.LocalExtraColors
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun FunFactsScreen(
    progress: UserProgress,
    ttsAvailable: Boolean,
    onSpeak: (String) -> Unit,
    onFactRead: (String) -> Unit
) {
    val lang = progress.language
    val extra = LocalExtraColors.current
    val facts = FactsAndGamesData.funFacts
    var index by remember { mutableIntStateOf(0) }
    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val currentFact = facts[index % facts.size]
    val nextFact = facts[(index + 1) % facts.size]

    LaunchedEffect(currentFact.id) {
        onFactRead(currentFact.id)
    }

    fun goNext() {
        scope.launch {
            offsetX.animateTo(800f, spring(stiffness = Spring.StiffnessMediumLow))
            index = (index + 1) % facts.size
            offsetX.snapTo(0f)
        }
    }

    fun goPrev() {
        scope.launch {
            offsetX.animateTo(-800f, spring(stiffness = Spring.StiffnessMediumLow))
            index = if (index == 0) facts.lastIndex else index - 1
            offsetX.snapTo(0f)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = extra.gold)
                Text(Strings.t(Strings.didYouKnow, lang), style = MaterialTheme.typography.titleLarge, color = extra.gold)
            }
            Text("${index + 1} / ${facts.size}", style = MaterialTheme.typography.labelLarge, color = extra.cyan)
        }

        Text(
            text = Strings.t(Strings.swipeHint, lang),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            // Stacked background preview card
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .graphicsLayer {
                        scaleX = 0.94f
                        scaleY = 0.94f
                        translationY = 26f
                        alpha = 0.6f
                    }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(nextFact.category.get(lang), style = MaterialTheme.typography.labelMedium, color = extra.cyan)
                    Text(nextFact.title.get(lang), style = MaterialTheme.typography.titleLarge)
                }
            }

            // Foreground swipeable card
            GlassCard(
                borderColor = extra.cyan.copy(alpha = 0.7f),
                contentPadding = PaddingValues(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                    .graphicsLayer {
                        rotationZ = (offsetX.value / 45f).coerceIn(-12f, 12f)
                    }
                    .pointerInput(index) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                scope.launch {
                                    if (offsetX.value > 180f) {
                                        goNext()
                                    } else if (offsetX.value < -180f) {
                                        goPrev()
                                    } else {
                                        offsetX.animateTo(0f, spring(dampingRatio = 0.7f))
                                    }
                                }
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                scope.launch { offsetX.snapTo(offsetX.value + dragAmount) }
                            }
                        )
                    }
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                text = currentFact.category.get(lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.cyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Text(
                            text = currentFact.title.get(lang),
                            style = MaterialTheme.typography.headlineSmall,
                            color = extra.gold
                        )
                        Text(
                            text = currentFact.body.get(lang),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        if (lang != AppLanguage.EN) {
                            Text(
                                text = currentFact.body.en,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    ListenButton(
                        text = "${currentFact.title.en}. ${currentFact.body.en}",
                        ttsAvailable = ttsAvailable,
                        label = Strings.t(Strings.listenEn, lang),
                        onSpeak = onSpeak
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { goPrev() },
                modifier = Modifier.weight(1f).testTag("fact_prev_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Fact")
            }
            Button(
                onClick = { goNext() },
                modifier = Modifier.weight(1f).testTag("fact_next_btn")
            ) {
                Text(Strings.t(Strings.nextQuestion, lang))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Fact")
            }
        }
    }
}
