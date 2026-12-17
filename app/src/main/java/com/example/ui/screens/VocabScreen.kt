package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.VocabData
import com.example.i18n.Strings
import com.example.model.AppLanguage
import com.example.model.UserProgress
import com.example.model.VocabSet
import com.example.model.VocabTerm
import com.example.ui.components.GlassCard
import com.example.ui.components.ListenButton
import com.example.ui.theme.LocalExtraColors

@Composable
fun VocabScreen(
    progress: UserProgress,
    allTerms: List<VocabTerm>,
    ttsAvailable: Boolean,
    onSpeak: (String) -> Unit,
    onRateCard: (String, Int) -> Unit,
    onToggleHardWord: (String) -> Unit
) {
    val lang = progress.language
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedSet by remember { mutableStateOf<VocabSet?>(null) }
    var onlyHardWords by remember { mutableStateOf(false) }

    val filteredTerms = remember(allTerms, searchQuery, selectedSet, onlyHardWords, progress.hardWords) {
        allTerms.filter { t ->
            val setOk = selectedSet == null || t.set == selectedSet
            val hardOk = !onlyHardWords || t.id in progress.hardWords
            val q = searchQuery.trim().lowercase()
            val queryOk = q.isEmpty() ||
                t.word.lowercase().contains(q) ||
                t.ru.lowercase().contains(q) ||
                t.uz.lowercase().contains(q) ||
                t.definitionEn.lowercase().contains(q)
            setOk && hardOk && queryOk
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(Strings.t(Strings.flashcardsTab, lang), maxLines = 1) },
                modifier = Modifier.testTag("tab_flashcards")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(Strings.t(Strings.wordListTab, lang), maxLines = 1) },
                modifier = Modifier.testTag("tab_dictionary")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text(Strings.t(Strings.wordBuilderTab, lang), maxLines = 1) },
                modifier = Modifier.testTag("tab_word_builder")
            )
        }

        if (selectedTab != 2) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(Strings.t(Strings.searchPlaceholder, lang)) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vocab_search_input")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedSet == null,
                            onClick = { selectedSet = null },
                            label = { Text(Strings.t(Strings.allSets, lang)) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = onlyHardWords,
                            onClick = { onlyHardWords = !onlyHardWords },
                            label = { Text("${Strings.t(Strings.hardWordsOnly, lang)} (${progress.hardWords.size})") }
                        )
                    }
                    items(VocabSet.entries) { set ->
                        FilterChip(
                            selected = selectedSet == set,
                            onClick = { selectedSet = if (selectedSet == set) null else set },
                            label = { Text(Strings.vocabSetName(set).get(lang)) }
                        )
                    }
                }
            }
        }

        AnimatedContent(targetState = selectedTab, label = "vocab_tab_content") { tab ->
            when (tab) {
                0 -> FlashcardsSection(
                    terms = filteredTerms,
                    progress = progress,
                    ttsAvailable = ttsAvailable,
                    onSpeak = onSpeak,
                    onRateCard = onRateCard,
                    onToggleHardWord = onToggleHardWord
                )

                1 -> DictionarySection(
                    terms = filteredTerms,
                    progress = progress,
                    ttsAvailable = ttsAvailable,
                    onSpeak = onSpeak,
                    onToggleHardWord = onToggleHardWord
                )

                else -> WordBuilderSection(
                    lang = lang,
                    ttsAvailable = ttsAvailable,
                    onSpeak = onSpeak
                )
            }
        }
    }
}

@Composable
private fun FlashcardsSection(
    terms: List<VocabTerm>,
    progress: UserProgress,
    ttsAvailable: Boolean,
    onSpeak: (String) -> Unit,
    onRateCard: (String, Int) -> Unit,
    onToggleHardWord: (String) -> Unit
) {
    val lang = progress.language
    val extra = LocalExtraColors.current

    // Order cards by lowest Leitner box first for spaced repetition
    val sortedTerms = remember(terms, progress.leitnerBoxes) {
        terms.sortedBy { progress.leitnerBoxes[it.id] ?: 1 }
    }
    var cardIndex by remember(sortedTerms.size) { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    if (sortedTerms.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(Strings.t(Strings.noCardsMatch, lang), style = MaterialTheme.typography.titleMedium)
        }
        return
    }

    val current = sortedTerms[cardIndex % sortedTerms.size]
    val currentBox = progress.leitnerBoxes[current.id] ?: 1
    val isHard = current.id in progress.hardWords

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "flashcard_flip"
    )
    val density = LocalDensity.current.density

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${(cardIndex % sortedTerms.size) + 1} / ${sortedTerms.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = extra.cyan
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${Strings.t(Strings.boxLabel, lang)} $currentBox/5",
                        style = MaterialTheme.typography.labelMedium,
                        color = extra.gold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        item {
            GlassCard(
                onClick = { isFlipped = !isFlipped },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .graphicsLayer {
                        rotationY = rotation
                        cameraDistance = 12f * density
                    }
                    .testTag("flashcard_card")
            ) {
                if (rotation <= 90f) {
                    // Front face
                    Box(modifier = Modifier.fillMaxSize()) {
                        IconButton(
                            onClick = { onToggleHardWord(current.id) },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Icon(
                                imageVector = if (isHard) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Mark hard word",
                                tint = if (isHard) extra.gold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = current.partOfSpeech,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = current.word,
                                style = MaterialTheme.typography.displaySmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (current.ipa.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = current.ipa,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extra.cyan
                                )
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = Strings.t(Strings.tapToFlip, lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    // Back face (counter-rotated so text is readable)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationY = 180f },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "RU: ${current.ru}",
                            style = MaterialTheme.typography.titleMedium,
                            color = extra.cyan,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "UZ: ${current.uz}",
                            style = MaterialTheme.typography.titleMedium,
                            color = extra.gold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = current.definitionEn,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "\"${current.exampleEn}\"",
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ListenButton(
                    text = "${current.word}. ${current.exampleEn}",
                    ttsAvailable = ttsAvailable,
                    label = Strings.t(Strings.listenEn, lang),
                    onSpeak = onSpeak
                )
                OutlinedButton(onClick = {
                    isFlipped = false
                    cardIndex = (cardIndex + 1) % sortedTerms.size
                }) {
                    Text(Strings.t(Strings.nextQuestion, lang))
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        onRateCard(current.id, 0)
                        isFlipped = false
                        cardIndex = (cardIndex + 1) % sortedTerms.size
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("srs_dont_know")
                ) {
                    Text(Strings.t(Strings.dontKnow, lang), maxLines = 1)
                }
                Button(
                    onClick = {
                        onRateCard(current.id, 1)
                        isFlipped = false
                        cardIndex = (cardIndex + 1) % sortedTerms.size
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = extra.gold, contentColor = Color.Black),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("srs_almost")
                ) {
                    Text(Strings.t(Strings.almost, lang), maxLines = 1)
                }
                Button(
                    onClick = {
                        onRateCard(current.id, 2)
                        isFlipped = false
                        cardIndex = (cardIndex + 1) % sortedTerms.size
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = extra.success),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("srs_know_it")
                ) {
                    Text(Strings.t(Strings.knowIt, lang), maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun DictionarySection(
    terms: List<VocabTerm>,
    progress: UserProgress,
    ttsAvailable: Boolean,
    onSpeak: (String) -> Unit,
    onToggleHardWord: (String) -> Unit
) {
    val lang = progress.language
    val extra = LocalExtraColors.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(terms, key = { it.id }) { term ->
            val hard = term.id in progress.hardWords
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${term.word}  ${term.ipa}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "RU: ${term.ru}  •  UZ: ${term.uz}",
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.cyan
                            )
                        }
                        IconButton(onClick = { onToggleHardWord(term.id) }) {
                            Icon(
                                imageVector = if (hard) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Bookmark hard word",
                                tint = if (hard) extra.gold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(text = term.definitionEn, style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "\"${term.exampleEn}\"",
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ListenButton(
                        text = term.word,
                        ttsAvailable = ttsAvailable,
                        label = Strings.t(Strings.listenEn, lang),
                        onSpeak = onSpeak
                    )
                }
            }
        }
    }
}

@Composable
private fun WordBuilderSection(
    lang: AppLanguage,
    ttsAvailable: Boolean,
    onSpeak: (String) -> Unit
) {
    val extra = LocalExtraColors.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(VocabData.wordBuilders, key = { it.id }) { item ->
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Root: ${item.root.uppercase()}",
                        style = MaterialTheme.typography.titleMedium,
                        color = extra.gold
                    )
                    item.forms.forEach { form ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${form.word} (${form.partOfSpeech})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = extra.cyan
                                    )
                                    Text(
                                        text = if (lang == AppLanguage.RU) form.ru else if (lang == AppLanguage.UZ) form.uz else "${form.ru} / ${form.uz}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = form.example,
                                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                ListenButton(
                                    text = form.word,
                                    ttsAvailable = ttsAvailable,
                                    label = "▶",
                                    onSpeak = onSpeak
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
