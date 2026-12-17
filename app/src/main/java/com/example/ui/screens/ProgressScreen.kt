package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BodiesData
import com.example.i18n.Strings
import com.example.model.BadgeId
import com.example.model.CadetRank
import com.example.model.LeaderboardEntry
import com.example.model.UserProgress
import com.example.ui.components.GlassCard
import com.example.ui.components.RankInsigniaBadge
import com.example.ui.theme.LocalExtraColors
import com.example.utils.ExportHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(progress: UserProgress) {
    val lang = progress.language
    val extra = LocalExtraColors.current
    val context = LocalContext.current
    val currentRank = CadetRank.forXp(progress.xp)
    val wordsLearned = progress.leitnerBoxes.count { it.value >= 3 }
    val accuracy = if (progress.totalQuizAnswered > 0) (progress.totalQuizCorrect * 100) / progress.totalQuizAnswered else 0

    val leaderboard = (progress.localLeaderboard + LeaderboardEntry(
        name = "${progress.cadetName} (You)",
        xp = progress.xp,
        rankLevel = currentRank.level,
        accuracy = accuracy,
        isCurrentUser = true
    )).sortedByDescending { it.xp }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Rank Progression Ladder
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(Strings.t(Strings.rankProgress, lang), style = MaterialTheme.typography.titleLarge, color = extra.gold)
                    CadetRank.entries.forEach { rank ->
                        val unlocked = progress.xp >= rank.minXp
                        val isCurrent = rank == currentRank
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                RankInsigniaBadge(rank = rank, size = 34.dp)
                                Column {
                                    Text(
                                        text = rank.title.get(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isCurrent) extra.cyan else if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text("${rank.minXp} XP", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (isCurrent) {
                                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                    Text("CURRENT", style = MaterialTheme.typography.labelSmall, color = extra.cyan, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            } else if (!unlocked) {
                                Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Analytics & Animated Bar Chart
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(Strings.t(Strings.statsTitle, lang), style = MaterialTheme.typography.titleLarge, color = extra.cyan)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatMetric("Words", "$wordsLearned")
                        StatMetric("Accuracy", "$accuracy%")
                        StatMetric("Games", "${progress.gamesPlayed}")
                        StatMetric("Time", "${progress.minutesSpent}m")
                    }

                    val chartItems = listOf(
                        "Bodies" to (progress.learnedBodies.size.toFloat() / BodiesData.bodies.size),
                        "Words" to (wordsLearned.toFloat() / 64f).coerceIn(0f, 1f),
                        "Quiz" to (accuracy / 100f),
                        "Games" to (progress.gamesPlayed.toFloat() / 10f).coerceIn(0f, 1f)
                    )
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant
                    val barColors = listOf(MaterialTheme.colorScheme.primary, extra.cyan, extra.gold, extra.success)

                    Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
                        val slotW = size.width / chartItems.size
                        val barW = slotW * 0.45f
                        chartItems.forEachIndexed { idx, (_, frac) ->
                            val x = idx * slotW + (slotW - barW) / 2f
                            drawRoundRect(
                                color = trackColor,
                                topLeft = Offset(x, 8f),
                                size = Size(barW, size.height - 16f),
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                            val fillH = ((size.height - 16f) * frac.coerceIn(0.06f, 1f))
                            drawRoundRect(
                                color = barColors[idx % barColors.size],
                                topLeft = Offset(x, size.height - 8f - fillH),
                                size = Size(barW, fillH),
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        chartItems.forEach { (label, _) ->
                            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Badges
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(Strings.t(Strings.badgesTitle, lang), style = MaterialTheme.typography.titleLarge, color = extra.gold)
                    FlowRow(
                        maxItemsInEachRow = 2,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BadgeId.entries.forEach { badge ->
                            val earned = badge in progress.badges
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (earned) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(
                                        imageVector = if (earned) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = if (earned) extra.gold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(Strings.badgeTitle(badge).get(lang), style = MaterialTheme.typography.labelLarge)
                                    Text(Strings.badgeDescription(badge).get(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Certificate & Export
        item {
            val unlockedCert = progress.xp >= 150
            GlassCard(borderColor = if (unlockedCert) extra.gold else null) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Verified, contentDescription = null, tint = if (unlockedCert) extra.gold else MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Strings.t(Strings.certificateTitle, lang), style = MaterialTheme.typography.titleMedium)
                    }
                    if (!unlockedCert) {
                        Text(Strings.t(Strings.unlockCertHint, lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = { ExportHelper.shareCertificatePng(context, progress, lang) },
                        enabled = unlockedCert,
                        modifier = Modifier.fillMaxWidth().testTag("share_certificate_btn")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(Strings.t(Strings.shareCertificate, lang))
                    }
                    OutlinedButton(
                        onClick = { ExportHelper.shareJsonResults(context, progress) },
                        modifier = Modifier.fillMaxWidth().testTag("export_json_btn")
                    ) {
                        Text(Strings.t(Strings.exportResults, lang))
                    }
                }
            }
        }

        // Local Academy Leaderboard
        item {
            Text(Strings.t(Strings.leaderboardTitle, lang), style = MaterialTheme.typography.titleLarge, color = extra.cyan)
        }
        items(leaderboard) { entry ->
            GlassCard(borderColor = if (entry.isCurrentUser) extra.gold else null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(entry.name, style = MaterialTheme.typography.titleSmall, fontWeight = if (entry.isCurrentUser) FontWeight.Bold else FontWeight.Medium)
                        Text("Accuracy: ${entry.accuracy}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("${entry.xp} XP", style = MaterialTheme.typography.titleMedium, color = extra.gold)
                }
            }
        }
    }
}

@Composable
private fun StatMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
