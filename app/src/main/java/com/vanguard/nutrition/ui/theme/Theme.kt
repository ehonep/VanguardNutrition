package com.vanguard.nutrition.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ═══════════════════════════════════════════════════════════════
// ACCENT COLOR PRESETS (shared across all Vanguard apps)
// ═══════════════════════════════════════════════════════════════

object AccentPresets {
    val Gold = Color(0xFFD4A941)
    val Red = Color(0xFFE94560)
    val Blue = Color(0xFF0F3460)
    val Cyan = Color(0xFF00B4D8)
    val Green = Color(0xFF06D6A0)
    val Orange = Color(0xFFFF6B35)
    val Purple = Color(0xFFA855F7)
    val Pink = Color(0xFFEC4899)
    val Indigo = Color(0xFF6366F1)
    val Teal = Color(0xFF14B8A6)

    val all = listOf(Gold, Red, Blue, Cyan, Green, Orange, Purple, Pink, Indigo, Teal)
    val names = listOf("Gold", "Rot", "Blau", "Cyan", "Grün", "Orange", "Lila", "Pink", "Indigo", "Teal")
}

// Gold gradient shades
object GoldShades {
    val Light = Color(0xFFE8C54A)
    val Medium = Color(0xFFD4A941)
    val Dark = Color(0xFFB8892E)
}

// ═══════════════════════════════════════════════════════════════
// SEMANTIC COLORS (nutrition-specific)
// ═══════════════════════════════════════════════════════════════

object NutritionColors {
    val Protein = Color(0xFFE94560)
    val Carbs = Color(0xFF3B82F6)
    val Fat = Color(0xFFF59E0B)
    val Fiber = Color(0xFF06D6A0)
    val Water = Color(0xFF00B4D8)
    val Calories = Color(0xFFD4A941)

    val SuccessGreen = Color(0xFF4CAF50)
    val WarningAmber = Color(0xFFFFC107)
    val ErrorRed = Color(0xFFCF6679)
    val InfoBlue = Color(0xFF2196F3)

    val StreakFire = Color(0xFFFF6B35)
    val MilestoneGold = Color(0xFFFFEB3B)

    // Meal type colors
    val Breakfast = Color(0xFFF59E0B)
    val Lunch = Color(0xFF06D6A0)
    val Dinner = Color(0xFF6366F1)
    val Snack = Color(0xFFEC4899)
    val Cheat = Color(0xFFE94560)

    // Micronutrient category colors
    val VitaminA = Color(0xFFFF6B35)
    val VitaminB = Color(0xFF3B82F6)
    val VitaminC = Color(0xFFF59E0B)
    val VitaminD = Color(0xFFFFEB3B)
    val Iron = Color(0xFFE94560)
    val Calcium = Color(0xFFF2F2F7)
    val Zinc = Color(0xFF8B5CF6)
    val Magnesium = Color(0xFF06D6A0)
    val Omega3 = Color(0xFF00B4D8)
}

// ═══════════════════════════════════════════════════════════════
// DARK / LIGHT COLOR SCHEMES
// ═══════════════════════════════════════════════════════════════

object DarkColors {
    val Background = Color(0xFF000000)
    val Surface = Color(0xFF000000)
    val SurfaceVariant = Color(0xFF1A1A20)
    val SurfaceElevated = Color(0xFF222228)
    val OnBackground = Color(0xFFF2F2F7)
    val OnSurface = Color(0xFFF2F2F7)
    val OnSurfaceVariant = Color(0xFF8E8E9D)
    val Outline = Color(0xFF2A2A35)
}

object LightColors {
    val Background = Color(0xFFF2F2F7)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceVariant = Color(0xFFE5E5EA)
    val SurfaceElevated = Color(0xFFF8F8FA)
    val OnBackground = Color(0xFF1C1C1E)
    val OnSurface = Color(0xFF1C1C1E)
    val OnSurfaceVariant = Color(0xFF6E6E73)
    val Outline = Color(0xFFD1D1D6)
}

// ═══════════════════════════════════════════════════════════════
// COMPOSITION LOCAL
// ═══════════════════════════════════════════════════════════════

val LocalAccentColor = compositionLocalOf { AccentPresets.Gold }

// ═══════════════════════════════════════════════════════════════
// TYPOGRAPHY (identical to Prime/Hypertrophy)
// ═══════════════════════════════════════════════════════════════

val VanguardTypography = Typography(
    displayLarge = TextStyle(
        fontWeight = FontWeight.Black,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = (-1).sp
    ),
    displayMedium = TextStyle(
        fontWeight = FontWeight.Black,
        fontSize = 45.sp,
        lineHeight = 52.sp,
        letterSpacing = (-0.5).sp
    ),
    displaySmall = TextStyle(
        fontWeight = FontWeight.Black,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.25).sp
    ),
    headlineLarge = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp,
        lineHeight = 40.sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 1.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 1.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 1.5.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.15.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.25.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.4.sp
    )
)

// ═══════════════════════════════════════════════════════════════
// THEME COMPOSABLE
// ═══════════════════════════════════════════════════════════════

@Composable
fun VanguardNutritionTheme(
    accentColorLong: Long = 0xFFD4A941,
    useDarkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val accent = Color(accentColorLong)
    val onAccent = if (accent.luminance() > 0.5f) Color.Black else Color.White

    val colorScheme = if (useDarkTheme) {
        darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent.copy(alpha = 0.15f),
            onPrimaryContainer = accent,
            secondary = accent.copy(alpha = 0.7f),
            onSecondary = onAccent,
            secondaryContainer = accent.copy(alpha = 0.12f),
            onSecondaryContainer = accent,
            background = DarkColors.Background,
            onBackground = DarkColors.OnBackground,
            surface = DarkColors.Surface,
            onSurface = DarkColors.OnSurface,
            surfaceVariant = DarkColors.SurfaceVariant,
            onSurfaceVariant = DarkColors.OnSurfaceVariant,
            outline = DarkColors.Outline,
            error = NutritionColors.ErrorRed,
            onError = Color.Black
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent.copy(alpha = 0.12f),
            onPrimaryContainer = accent,
            secondary = accent.copy(alpha = 0.7f),
            onSecondary = onAccent,
            secondaryContainer = accent.copy(alpha = 0.08f),
            onSecondaryContainer = accent,
            background = LightColors.Background,
            onBackground = LightColors.OnBackground,
            surface = LightColors.Surface,
            onSurface = LightColors.OnSurface,
            surfaceVariant = LightColors.SurfaceVariant,
            onSurfaceVariant = LightColors.OnSurfaceVariant,
            outline = LightColors.Outline,
            error = NutritionColors.ErrorRed,
            onError = Color.White
        )
    }

    CompositionLocalProvider(LocalAccentColor provides accent) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VanguardTypography,
            content = content
        )
    }
}
