package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BodiesData
import com.example.i18n.Strings
import com.example.model.AppLanguage
import com.example.model.LawBody
import com.example.model.UserProgress
import com.example.ui.components.GlassCard
import com.example.ui.components.ListenButton
import com.example.ui.theme.LocalExtraColors

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(
    progress: UserProgress,
    ttsAvailable: Boolean,
    onSpeak: (String) -> Unit,
    onMarkStudied: (String) -> Unit
) {
    val lang = progress.language
    val extra = LocalExtraColors.current
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(Strings.t(Strings.bodiesTab, lang), maxLines = 1) },
                modifier = Modifier.testTag("tab_bodies")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(Strings.t(Strings.servicesTab, lang), maxLines = 1) },
                modifier = Modifier.testTag("tab_services")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text(Strings.t(Strings.compareTab, lang), maxLines = 1) },
                modifier = Modifier.testTag("tab_compare")
            )
        }

        AnimatedContent(targetState = selectedTab, label = "learn_tabs") { tab ->
            when (tab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(BodiesData.bodies, key = { it.id }) { body ->
                            val studied = body.id in progress.learnedBodies
                            var expanded by remember(body.id) { mutableStateOf(false) }
                            GlassCard(
                                onClick = { expanded = !expanded },
                                borderColor = if (studied) extra.success.copy(alpha = 0.6f) else null
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = body.shortCode,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = extra.cyan,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        if (studied) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = Strings.t(Strings.studiedLabel, lang),
                                                    tint = extra.success
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = Strings.t(Strings.studiedLabel, lang),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = extra.success
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = body.nameEn,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.EN -> body.category
                                            AppLanguage.RU -> body.nameRu
                                            AppLanguage.UZ -> body.nameUz
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = extra.gold
                                    )
                                    Text(
                                        text = body.descriptionEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (lang != AppLanguage.EN) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                        ) {
                                            Text(
                                                text = if (lang == AppLanguage.RU) body.descriptionRu else body.descriptionUz,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }

                                    AnimatedVisibility(visible = expanded) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = Strings.t(Strings.keyVocabulary, lang),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = extra.cyan
                                            )
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                body.keyVocab.forEach { term ->
                                                    val trans = if (lang == AppLanguage.RU) term.ru else term.uz
                                                    Surface(
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = MaterialTheme.colorScheme.secondaryContainer
                                                    ) {
                                                        Text(
                                                            text = if (lang == AppLanguage.EN) "${term.en} (${term.uz})" else "${term.en} — $trans",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = Strings.t(Strings.typicalTasks, lang),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = extra.gold
                                            )
                                            body.typicalTasks.forEach { task ->
                                                Text(
                                                    text = "• ${task.get(lang)}",
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        ListenButton(
                                            text = "${body.nameEn}. ${body.descriptionEn}",
                                            ttsAvailable = ttsAvailable,
                                            label = Strings.t(Strings.listenEn, lang),
                                            onSpeak = onSpeak
                                        )
                                        if (!studied) {
                                            Button(
                                                onClick = { onMarkStudied(body.id) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("study_body_${body.id}")
                                            ) {
                                                Text(Strings.t(Strings.markStudied, lang), maxLines = 1)
                                            }
                                        } else {
                                            OutlinedButton(
                                                onClick = { expanded = !expanded },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(if (expanded) "▲" else "▼")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            OfficialVerificationFooter(lang)
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(BodiesData.services, key = { it.id }) { svc ->
                            GlassCard {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = svc.name.get(lang),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = extra.cyan
                                    )
                                    Text(
                                        text = svc.descriptionEn,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    if (lang != AppLanguage.EN) {
                                        Text(
                                            text = svc.descriptionNote.get(lang),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        svc.keyTerms.forEach { k ->
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = "${k.en} — ${if (lang == AppLanguage.RU) k.ru else k.uz}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                    }
                                    ListenButton(
                                        text = "${svc.name.en}. ${svc.descriptionEn}",
                                        ttsAvailable = ttsAvailable,
                                        label = Strings.t(Strings.listenEn, lang),
                                        onSpeak = onSpeak
                                    )
                                }
                            }
                        }
                        item { OfficialVerificationFooter(lang) }
                    }
                }

                else -> {
                    CompareBodiesView(lang = lang)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompareBodiesView(lang: AppLanguage) {
    val bodies = BodiesData.bodies
    var bodyA by remember { mutableStateOf(bodies[0]) }
    var bodyB by remember { mutableStateOf(bodies[1]) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                BodySelectorDropdown(
                    label = Strings.t(Strings.selectBodyA, lang),
                    selected = bodyA,
                    options = bodies,
                    onSelect = { bodyA = it },
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Filled.CompareArrows, contentDescription = "Compare")
                BodySelectorDropdown(
                    label = Strings.t(Strings.selectBodyB, lang),
                    selected = bodyB,
                    options = bodies,
                    onSelect = { bodyB = it },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            ComparisonRowCard(
                title = Strings.t(Strings.mainFunction, lang),
                leftHeader = bodyA.shortCode,
                leftBody = bodyA.mainFunction.get(lang),
                rightHeader = bodyB.shortCode,
                rightBody = bodyB.mainFunction.get(lang)
            )
        }
        item {
            ComparisonRowCard(
                title = Strings.t(Strings.servesWhom, lang),
                leftHeader = bodyA.shortCode,
                leftBody = bodyA.servesWhom.get(lang),
                rightHeader = bodyB.shortCode,
                rightBody = bodyB.servesWhom.get(lang)
            )
        }
        item {
            ComparisonRowCard(
                title = Strings.t(Strings.typicalTasks, lang),
                leftHeader = bodyA.shortCode,
                leftBody = bodyA.typicalTasks.joinToString("\n") { "• ${it.get(lang)}" },
                rightHeader = bodyB.shortCode,
                rightBody = bodyB.typicalTasks.joinToString("\n") { "• ${it.get(lang)}" }
            )
        }
        item { OfficialVerificationFooter(lang) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BodySelectorDropdown(
    label: String,
    selected: LawBody,
    options: List<LawBody>,
    onSelect: (LawBody) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected.shortCode,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { item ->
                DropdownMenuItem(
                    text = { Text("${item.shortCode} — ${item.nameEn}") },
                    onClick = {
                        onSelect(item)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun ComparisonRowCard(
    title: String,
    leftHeader: String,
    leftBody: String,
    rightHeader: String,
    rightBody: String
) {
    val extra = LocalExtraColors.current
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = extra.gold)
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(leftHeader, style = MaterialTheme.typography.labelLarge, color = extra.cyan, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(leftBody, style = MaterialTheme.typography.bodySmall)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(rightHeader, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(rightBody, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun OfficialVerificationFooter(lang: AppLanguage) {
    val extra = LocalExtraColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Filled.Info, contentDescription = "Verify", tint = extra.cyan)
            Text(
                text = Strings.t(Strings.verifySources, lang),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
