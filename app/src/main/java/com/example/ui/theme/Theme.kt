package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = NavySurfaceElevated,
    onPrimaryContainer = CyberCyan,
    secondary = CyberCyan,
    onSecondary = NavyDeep,
    secondaryContainer = Color(0xFF0E334E),
    onSecondaryContainer = Color(0xFFA5F3FC),
    tertiary = GoldBadge,
    onTertiary = NavyDeep,
    tertiaryContainer = Color(0xFF422F0A),
    onTertiaryContainer = GoldBadgeSoft,
    background = NavyDeep,
    onBackground = TextPrimaryDark,
    surface = NavySurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = NavySurfaceElevated,
    onSurfaceVariant = TextSecondaryDark,
    outline = NavyBorder,
    error = ErrorRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = LightTertiary,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    background = LightBackground,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = LightBorder,
    error = ErrorRed,
    onError = Color.White
)

@Immutable
data class LawForceExtraColors(
    val isDark: Boolean,
    val glassSurface: Color,
    val glassBorder: Color,
    val success: Color,
    val gold: Color,
    val cyan: Color,
    val gridLine: Color
)

val LocalExtraColors = staticCompositionLocalOf {
    LawForceExtraColors(
        isDark = true,
        glassSurface = NavySurfaceGlass,
        glassBorder = NavyBorder,
        success = EmeraldSuccess,
        gold = GoldBadge,
        cyan = CyberCyan,
        gridLine = Color(0x143B82F6)
    )
}

val LawForceShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LawForceTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) {
        LawForceExtraColors(
            isDark = true,
            glassSurface = Color(0xCC132242),
            glassBorder = Color(0xFF284378),
            success = EmeraldSuccess,
            gold = GoldBadge,
            cyan = CyberCyan,
            gridLine = Color(0x183B82F6)
        )
    } else {
        LawForceExtraColors(
            isDark = false,
            glassSurface = Color(0xEBFFFFFF),
            glassBorder = Color(0xFFCBD5E1),
            success = Color(0xFF059669),
            gold = Color(0xFFD97706),
            cyan = Color(0xFF0891B2),
            gridLine = Color(0x121D4ED8)
        )
    }

    CompositionLocalProvider(LocalExtraColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LawForceTypography,
            shapes = LawForceShapes,
            content = content
        )
    }
}
