package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.i18n.Strings
import com.example.model.AppLanguage
import com.example.model.CadetRank
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldBadge
import com.example.ui.theme.LocalExtraColors
import com.example.ui.theme.NavyDeep
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashIntroOverlay(
    reducedMotion: Boolean,
    onFinished: () -> Unit
) {
    val pathProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val glowAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val titleChars = remember { Animatable(if (reducedMotion) 16f else 0f) }

    LaunchedEffect(Unit) {
        if (!reducedMotion) {
            pathProgress.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
            glowAlpha.animateTo(1f, tween(350))
            titleChars.animateTo(16f, tween(650, easing = LinearEasing))
            delay(500)
        } else {
            delay(350)
        }
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(NavyDeep, Color(0xFF0F2045), NavyDeep)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Canvas(modifier = Modifier.size(140.dp)) {
                val w = size.width
                val h = size.height
                val shieldPath = Path().apply {
                    moveTo(w * 0.50f, h * 0.08f)
                    lineTo(w * 0.86f, h * 0.22f)
                    lineTo(w * 0.86f, h * 0.54f)
                    quadraticTo(w * 0.86f, h * 0.80f, w * 0.50f, h * 0.93f)
                    quadraticTo(w * 0.14f, h * 0.80f, w * 0.14f, h * 0.54f)
                    lineTo(w * 0.14f, h * 0.22f)
                    close()
                }
                if (glowAlpha.value > 0f) {
                    drawPath(
                        path = shieldPath,
                        brush = Brush.verticalGradient(
                            listOf(
                                ElectricBlue.copy(alpha = 0.28f * glowAlpha.value),
                                CyberCyan.copy(alpha = 0.12f * glowAlpha.value)
                            )
                        )
                    )
                }
                val measure = PathMeasure()
                measure.setPath(shieldPath, false)
                val segment = Path()
                measure.getSegment(0f, measure.length * pathProgress.value, segment, true)
                drawPath(
                    path = segment,
                    brush = Brush.linearGradient(listOf(CyberCyan, ElectricBlue, CyberCyan)),
                    style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Inner chevron
                if (pathProgress.value > 0.5f) {
                    val chevProgress = ((pathProgress.value - 0.5f) * 2f).coerceIn(0f, 1f)
                    val chevron = Path().apply {
                        moveTo(w * 0.30f, h * 0.60f)
                        lineTo(w * 0.50f, h * 0.44f)
                        lineTo(w * 0.70f, h * 0.60f)
                    }
                    val cm = PathMeasure()
                    cm.setPath(chevron, false)
                    val cSeg = Path()
                    cm.getSegment(0f, cm.length * chevProgress, cSeg, true)
                    drawPath(
                        path = cSeg,
                        color = GoldBadge,
                        style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val fullTitle = "LAWFORCE ENGLISH"
            val shownCount = titleChars.value.toInt().coerceIn(0, fullTitle.length)
            Text(
                text = fullTitle.substring(0, shownCount),
                style = MaterialTheme.typography.headlineMedium.copy(
                    letterSpacing = 2.sp,
                    color = Color.White
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            AnimatedVisibility(
                visible = shownCount >= fullTitle.length,
                enter = fadeIn(tween(300))
            ) {
                Text(
                    text = "ACADEMY TRAINING SYSTEM",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = CyberCyan,
                        letterSpacing = 1.8.sp
                    )
                )
            }
        }
    }
}

@Composable
fun LawForceTopHeader(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalExtraColors.current
    Surface(
        color = extra.glassSurface,
        border = BorderStroke(1.dp, extra.glassBorder),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Animated EN | RU | UZ Pill Switcher
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppLanguage.entries.forEach { lang ->
                    val selected = lang == language
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "lang_pill"
                    )
                    val textColor by animateColorAsState(
                        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "lang_text"
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(11.dp))
                            .background(pillColor)
                            .clickable { onLanguageChange(lang) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("lang_${lang.code}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = lang.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = textColor
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier.testTag("toggle_sound_button")
                ) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                        contentDescription = if (soundEnabled) "Sound On" else "Sound Off",
                        tint = if (soundEnabled) extra.cyan else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("toggle_theme_button")
                ) {
                    Icon(
                        imageVector = if (darkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = if (darkTheme) "Switch to Light Mode" else "Switch to Dark Mode",
                        tint = if (darkTheme) extra.gold else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit
) {
    val extra = LocalExtraColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.975f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "card_press_scale"
    )

    Surface(
        color = extra.glassSurface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, borderColor ?: extra.glassBorder),
        tonalElevation = 2.dp,
        modifier = modifier
            .scale(scale)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(),
                        onClick = onClick
                    )
                } else Modifier
            )
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

@Composable
fun ShimmerXpBar(
    progressFraction: Float,
    modifier: Modifier = Modifier
) {
    val extra = LocalExtraColors.current
    val animatedFraction by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "xp_fill"
    )
    val infinite = rememberInfiniteTransition(label = "shimmer_xp")
    val shimmerX by infinite.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing)),
        label = "shimmer_x"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val fillW = size.width * animatedFraction
            if (fillW > 0f) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(ElectricBlue, extra.cyan, extra.gold),
                        startX = 0f,
                        endX = fillW
                    ),
                    size = Size(fillW, size.height)
                )
                val highlightCenter = fillW * shimmerX
                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.4f), Color.Transparent),
                        startX = highlightCenter - 50f,
                        endX = highlightCenter + 50f
                    ),
                    size = Size(fillW, size.height)
                )
            }
        }
    }
}

@Composable
fun AnimatedProgressRing(
    progress: Float,
    size: Dp = 76.dp,
    strokeWidth: Dp = 8.dp,
    label: String
) {
    val extra = LocalExtraColors.current
    val animatedSweep by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f) * 360f,
        animationSpec = tween(750, easing = FastOutSlowInEasing),
        label = "ring_sweep"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val primaryColor = MaterialTheme.colorScheme.primary

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(primaryColor, extra.cyan, extra.gold, primaryColor)),
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun RankInsigniaBadge(
    rank: CadetRank,
    size: Dp = 52.dp
) {
    val extra = LocalExtraColors.current
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val shield = Path().apply {
            moveTo(w * 0.5f, h * 0.06f)
            lineTo(w * 0.90f, h * 0.22f)
            lineTo(w * 0.90f, h * 0.58f)
            quadraticTo(w * 0.90f, h * 0.84f, w * 0.5f, h * 0.95f)
            quadraticTo(w * 0.10f, h * 0.84f, w * 0.10f, h * 0.58f)
            lineTo(w * 0.10f, h * 0.22f)
            close()
        }
        drawPath(
            path = shield,
            brush = Brush.verticalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0F172A)))
        )
        drawPath(
            path = shield,
            color = if (rank.level >= 6) extra.gold else extra.cyan,
            style = Stroke(width = 3f)
        )
        // Draw chevrons / stars based on level
        val chevrons = rank.level.coerceAtMost(3)
        for (i in 0 until chevrons) {
            val yOffset = h * (0.64f - i * 0.12f)
            val chev = Path().apply {
                moveTo(w * 0.28f, yOffset + h * 0.08f)
                lineTo(w * 0.50f, yOffset)
                lineTo(w * 0.72f, yOffset + h * 0.08f)
            }
            drawPath(chev, color = extra.gold, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
        }
        if (rank.level >= 4) {
            val stars = (rank.level - 3).coerceAtMost(4)
            val startX = w * 0.5f - (stars - 1) * (w * 0.09f)
            for (s in 0 until stars) {
                drawCircle(
                    color = extra.gold,
                    radius = w * 0.045f,
                    center = Offset(startX + s * (w * 0.18f), h * 0.28f)
                )
            }
        }
    }
}

@Composable
fun CountUpNumber(
    target: Int,
    suffix: String = "",
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleLarge,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    val animated by animateIntAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "count_up"
    )
    Text(text = "$animated$suffix", style = style, color = color)
}

@Composable
fun ListenButton(
    text: String,
    ttsAvailable: Boolean,
    label: String,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalExtraColors.current
    Surface(
        onClick = { if (ttsAvailable) onSpeak(text) },
        enabled = ttsAvailable,
        shape = RoundedCornerShape(14.dp),
        color = if (ttsAvailable) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (ttsAvailable) extra.cyan.copy(alpha = 0.5f) else Color.Transparent),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = label,
                tint = if (ttsAvailable) extra.cyan else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (ttsAvailable) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ConfettiBurstOverlay(
    triggerKey: Int,
    reducedMotion: Boolean
) {
    if (triggerKey <= 0 || reducedMotion) return
    val progress = remember(triggerKey) { Animatable(0f) }
    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }
    if (progress.value >= 1f) return

    val colors = remember { listOf(CyberCyan, ElectricBlue, GoldBadge, Color(0xFF10B981)) }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height * 0.38f
        val t = progress.value
        for (i in 0 until 26) {
            val angle = (i * 13.8f) * (Math.PI / 180.0)
            val dist = (80f + (i % 5) * 45f) * t
            val px = cx + (cos(angle) * dist * 1.4).toFloat()
            val py = cy + (sin(angle) * dist).toFloat() + (t * t * 140f)
            drawCircle(
                color = colors[i % colors.size].copy(alpha = (1f - t).coerceIn(0f, 1f)),
                radius = 7f * (1f - t * 0.4f),
                center = Offset(px, py)
            )
        }
    }
}

@Composable
fun LevelUpDialog(
    rank: CadetRank,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    val extra = LocalExtraColors.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.78f))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            ConfettiBurstOverlay(triggerKey = rank.level, reducedMotion = false)
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(2.dp, extra.gold),
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { }
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = Strings.t(Strings.levelUpTitle, language),
                        style = MaterialTheme.typography.headlineMedium,
                        color = extra.gold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = Strings.t(Strings.levelUpSubtitle, language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    RankInsigniaBadge(rank = rank, size = 96.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = rank.title.get(language),
                        style = MaterialTheme.typography.headlineSmall,
                        color = extra.cyan
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(Strings.t(Strings.continueBtn, language))
                    }
                }
            }
        }
    }
}
