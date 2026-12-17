package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BodiesData
import com.example.data.DialoguesData
import com.example.data.ReadingData
import com.example.data.VocabData
import com.example.i18n.Strings
import com.example.model.CadetRank
import com.example.model.UserProgress
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.components.CountUpNumber
import com.example.ui.components.GlassCard
import com.example.ui.components.RankInsigniaBadge
import com.example.ui.components.ShimmerXpBar
import com.example.ui.theme.LocalExtraColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    progress: UserProgress,
    dayOfYear: Int,
    onSaveName: (String) -> Unit,
    onNavigate: (String) -> Unit
) {
    val lang = progress.language
    val extra = LocalExtraColors.current
    val rank = CadetRank.forXp(progress.xp)
    val nextRank = CadetRank.entries.firstOrNull { it.level == rank.level + 1 }
    val xpFraction = if (nextRank != null) {
        val span = (nextRank.minXp - rank.minXp).coerceAtLeast(1)
        ((progress.xp - rank.minXp).toFloat() / span).coerceIn(0f, 1f)
    } else 1f

    val totalUnits = BodiesData.bodies.size + ReadingData.passages.size + DialoguesData.scenarios.size + 10
    val completedUnits = progress.learnedBodies.size +
        progress.completedReadings.size +
        progress.completedDialogues.size +
        (progress.leitnerBoxes.count { it.value >= 3 }.coerceAtMost(10))
    val overallProgress = (completedUnits.toFloat() / totalUnits.coerceAtLeast(1)).coerceIn(0f, 1f)

    var editingName by remember { mutableStateOf(false) }
    var nameInput by remember(progress.cadetName) { mutableStateOf(progress.cadetName) }
    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val missionDone = progress.dailyMissionCompletedDate == todayStr

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Banner
        item {
            GlassCard(contentPadding = PaddingValues(0.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(MaterialTheme.shapes.medium)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_academy_hero),
                        contentDescription = Strings.t(Strings.appTitle, lang),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x330A1224),
                                        Color(0xE60A1224)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = Strings.t(Strings.welcomeBack, lang),
                            style = MaterialTheme.typography.labelLarge,
                            color = extra.cyan
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = progress.cadetName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            IconButton(
                                onClick = { editingName = !editingName },
                                modifier = Modifier.testTag("edit_cadet_name_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Edit Name",
                                    tint = extra.cyan
                                )
                            }
                        }
                        Text(
                            text = Strings.t(Strings.appSubtitle, lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                }
            }
        }

        // Inline name editor
        item {
            AnimatedVisibility(visible = editingName) {
                GlassCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text(Strings.t(Strings.cadetNamePlaceholder, lang)) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cadet_name_input")
                        )
                        Button(
                            onClick = {
                                onSaveName(nameInput)
                                editingName = false
                            },
                            modifier = Modifier.testTag("save_cadet_name_btn")
                        ) {
                            Text(Strings.t(Strings.saveName, lang))
                        }
                    }
                }
            }
        }

        // Cadet Profile Card + Progress Ring
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            RankInsigniaBadge(rank = rank, size = 56.dp)
                            Column {
                                Text(
                                    text = rank.title.get(lang),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = extra.gold
                                )
                                Text(
                                    text = "Lvl ${rank.level} • ${progress.badges.size}/7 ${Strings.t(Strings.badgesTitle, lang)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        AnimatedProgressRing(
                            progress = overallProgress,
                            size = 70.dp,
                            label = "${(overallProgress * 100).toInt()}%"
                        )
                    }

                    ShimmerXpBar(progressFraction = xpFraction)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatMiniPill(
                            icon = Icons.Filled.AutoAwesome,
                            tint = extra.cyan,
                            value = progress.xp,
                            label = Strings.t(Strings.xpLabel, lang)
                        )
                        StatMiniPill(
                            icon = Icons.Filled.MonetizationOn,
                            tint = extra.gold,
                            value = progress.coins,
                            label = Strings.t(Strings.coinsLabel, lang)
                        )
                        StatMiniPill(
                            icon = Icons.Filled.LocalFireDepartment,
                            tint = Color(0xFFF97316),
                            value = progress.streakDays,
                            label = Strings.t(Strings.streakLabel, lang)
                        )
                    }
                }
            }
        }

        // Mission of the Day
        item {
            val missionTargetRoute = when (dayOfYear % 5) {
                0 -> "quiz"
                1 -> "vocab"
                2 -> "dialogues"
                3 -> "games"
                else -> "reading"
            }
            GlassCard(
                borderColor = if (missionDone) extra.success else extra.gold.copy(alpha = 0.7f),
                onClick = { onNavigate(missionTargetRoute) }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = (if (missionDone) extra.success else extra.gold).copy(alpha = 0.18f),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (missionDone) Icons.Filled.CheckCircle else Icons.Filled.Flag,
                                contentDescription = Strings.t(Strings.missionOfTheDay, lang),
                                tint = if (missionDone) extra.success else extra.gold
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = Strings.t(Strings.missionOfTheDay, lang),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (missionDone) extra.success else extra.gold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (missionDone) Strings.t(Strings.missionCompleted, lang)
                            else Strings.dailyMissionText(dayOfYear).get(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Quick Action Tiles Grid
        item {
            val tiles = listOf(
                QuickTile("learn", Strings.t(Strings.tileLearn, lang), Strings.t(Strings.tileLearnDesc, lang), Icons.Filled.AccountBalance, MaterialTheme.colorScheme.primary),
                QuickTile("vocab", Strings.t(Strings.tileFlashcards, lang), Strings.t(Strings.tileFlashcardsDesc, lang), Icons.Filled.Style, extra.cyan),
                QuickTile("reading", Strings.t(Strings.tileReading, lang), Strings.t(Strings.tileReadingDesc, lang), Icons.AutoMirrored.Filled.MenuBook, extra.success),
                QuickTile("dialogues", Strings.t(Strings.tileDialogues, lang), Strings.t(Strings.tileDialoguesDesc, lang), Icons.Filled.Forum, Color(0xFFA855F7)),
                QuickTile("quiz", Strings.t(Strings.tileQuiz, lang), Strings.t(Strings.tileQuizDesc, lang), Icons.Filled.Quiz, extra.gold),
                QuickTile("games", Strings.t(Strings.tileGames, lang), Strings.t(Strings.tileGamesDesc, lang), Icons.Filled.SportsEsports, Color(0xFFF97316)),
                QuickTile("facts", Strings.t(Strings.tileFacts, lang), Strings.t(Strings.tileFactsDesc, lang), Icons.Filled.AutoAwesome, Color(0xFFEC4899)),
                QuickTile("profile", Strings.t(Strings.tileLeaderboard, lang), Strings.t(Strings.tileLeaderboardDesc, lang), Icons.Filled.EmojiEvents, extra.gold)
            )
            FlowRow(
                maxItemsInEachRow = 2,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                tiles.forEach { tile ->
                    GlassCard(
                        onClick = { onNavigate(tile.route) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_${tile.route}")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = tile.accent.copy(alpha = 0.16f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = tile.icon,
                                        contentDescription = tile.title,
                                        tint = tile.accent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Text(
                                text = tile.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = tile.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Teacher Panel Entry + Disclaimer Footer
        item {
            GlassCard(
                onClick = { onNavigate("teacher") },
                modifier = Modifier.testTag("tile_teacher")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = Strings.t(Strings.tileTeacher, lang),
                        tint = extra.cyan
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = Strings.t(Strings.tileTeacher, lang),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "PIN-protected • Import class JSON • Custom vocab & quiz",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = Strings.t(Strings.footerDisclaimer, lang),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
            )
        }
    }
}

private data class QuickTile(
    val route: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
private fun StatMiniPill(
    icon: ImageVector,
    tint: Color,
    value: Int,
    label: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        CountUpNumber(target = value, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
