package com.vanguard.nutrition.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vanguard.nutrition.ui.theme.*

// ═══════════════════════════════════════════════════════════════
// PREMIUM CARD (Glassmorphism - identical to Prime/Hypertrophy)
// ═══════════════════════════════════════════════════════════════

@Composable
fun PremiumCard(
    modifier: Modifier = Modifier,
    glowColor: Color = LocalAccentColor.current,
    hasGlow: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderAlpha = if (hasGlow) Alpha.Border else Alpha.Subtle
    val bgAlpha = 0.4f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.XL))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        if (hasGlow) glowColor.copy(alpha = Alpha.Glow) else Color.White.copy(alpha = 0.03f),
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = bgAlpha),
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = bgAlpha * 0.8f)
                    )
                )
            )
            .then(
                Modifier.premiumBorder(
                    color = if (hasGlow) glowColor else Color.White,
                    alpha = borderAlpha,
                    radius = Radius.XL
                )
            )
    ) {
        Column(
            modifier = Modifier.padding(Spacing.XL.minus(4.dp)),
            content = content
        )
    }
}

fun Modifier.premiumBorder(
    color: Color = Color.White,
    alpha: Float = Alpha.Subtle,
    radius: Dp = Radius.XL,
    width: Dp = if (alpha >= 0.25f) 1.dp else 0.5.dp
): Modifier = this.border(
    width = width,
    brush = Brush.linearGradient(
        colors = listOf(
            color.copy(alpha = alpha),
            Color.Transparent,
            color.copy(alpha = alpha * 0.3f)
        )
    ),
    shape = RoundedCornerShape(radius)
)

// ═══════════════════════════════════════════════════════════════
// SECTION HEADER
// ═══════════════════════════════════════════════════════════════

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    color: Color = LocalAccentColor.current
) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
        color = color,
        modifier = modifier.padding(vertical = Spacing.M)
    )
}

// ═══════════════════════════════════════════════════════════════
// MACRO RING (Circular progress for macros)
// ═══════════════════════════════════════════════════════════════

@Composable
fun MacroRing(
    label: String,
    current: Float,
    target: Float,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 80.dp,
    strokeWidth: Dp = 6.dp,
    unit: String = "g"
) {
    val progress = if (target > 0f) (current / target).coerceIn(0f, 1.2f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "macroRing"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val overColor = NutritionColors.WarningAmber

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(size)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = strokeWidth.toPx()
                val sweepAngle = (animatedProgress.coerceAtMost(1f)) * 360f
                val ringColor = if (animatedProgress > 1f) overColor else color

                // Track
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                // Progress
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            // Center text
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${current.toInt()}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(Spacing.XS))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = color
        )
        Text(
            text = "/ ${target.toInt()}$unit",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ═══════════════════════════════════════════════════════════════
// CALORIE PROGRESS BAR
// ═══════════════════════════════════════════════════════════════

@Composable
fun CalorieProgressBar(
    consumed: Int,
    target: Int,
    burned: Int = 0,
    modifier: Modifier = Modifier
) {
    val remaining = target - consumed + burned
    val progress = if (target > 0) (consumed.toFloat() / target).coerceIn(0f, 1.5f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "calorieBar"
    )
    val accent = LocalAccentColor.current

    PremiumCard(hasGlow = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "KALORIEN",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                    color = accent
                )
                Spacer(modifier = Modifier.height(Spacing.XS))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$consumed",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = " / $target kcal",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (remaining >= 0) "$remaining" else "${-remaining}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (remaining >= 0) NutritionColors.SuccessGreen else NutritionColors.ErrorRed
                )
                Text(
                    text = if (remaining >= 0) "übrig" else "drüber",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(Spacing.M))

        // Progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress.coerceAtMost(1f))
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = if (animatedProgress <= 1f)
                                listOf(accent, accent.copy(alpha = 0.8f))
                            else
                                listOf(NutritionColors.WarningAmber, NutritionColors.ErrorRed)
                        )
                    )
            )
        }

        if (burned > 0) {
            Spacer(modifier = Modifier.height(Spacing.S))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = NutritionColors.StreakFire,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(Spacing.XS))
                Text(
                    text = "$burned kcal verbrannt",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// MEAL CARD
// ═══════════════════════════════════════════════════════════════

@Composable
fun MealCard(
    mealType: String,
    mealName: String,
    calories: Int,
    protein: Float,
    carbs: Float,
    fat: Float,
    time: String,
    isLogged: Boolean = false,
    mealColor: Color = NutritionColors.Lunch,
    onClick: () -> Unit = {},
    onLog: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current

    PremiumCard(
        glowColor = if (isLogged) NutritionColors.SuccessGreen else mealColor,
        hasGlow = isLogged
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Meal type indicator
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(Radius.M))
                    .background(mealColor.copy(alpha = Alpha.Subtle)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (mealType.lowercase()) {
                        "frühstück", "breakfast" -> Icons.Default.WbSunny
                        "mittagessen", "lunch" -> Icons.Default.LunchDining
                        "abendessen", "dinner" -> Icons.Default.DarkMode
                        "snack" -> Icons.Default.Cookie
                        else -> Icons.Default.Restaurant
                    },
                    contentDescription = mealType,
                    tint = mealColor,
                    modifier = Modifier.size(IconSize.M)
                )
            }

            Spacer(modifier = Modifier.width(Spacing.M))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = mealType.uppercase(),
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp),
                        color = mealColor
                    )
                    Text(
                        text = time,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = mealName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(Spacing.S))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MacroChip("${calories}kcal", NutritionColors.Calories)
                    MacroChip("P ${protein.toInt()}g", NutritionColors.Protein)
                    MacroChip("K ${carbs.toInt()}g", NutritionColors.Carbs)
                    MacroChip("F ${fat.toInt()}g", NutritionColors.Fat)
                }
            }

            Spacer(modifier = Modifier.width(Spacing.S))

            // Log/Check button
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLog()
                }
            ) {
                Icon(
                    imageVector = if (isLogged) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = if (isLogged) "Geloggt" else "Loggen",
                    tint = if (isLogged) NutritionColors.SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(IconSize.L)
                )
            }
        }
    }
}

@Composable
fun MacroChip(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = modifier
            .background(
                color.copy(alpha = Alpha.Glow),
                RoundedCornerShape(Radius.S)
            )
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

// ═══════════════════════════════════════════════════════════════
// WATER TRACKER
// ═══════════════════════════════════════════════════════════════

@Composable
fun WaterTracker(
    currentMl: Int,
    targetMl: Int,
    onAdd: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val progress = if (targetMl > 0) (currentMl.toFloat() / targetMl).coerceIn(0f, 1.2f) else 0f
    val glasses = currentMl / 250

    PremiumCard(
        glowColor = NutritionColors.Water,
        hasGlow = progress >= 1f,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "WASSER",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                    color = NutritionColors.Water
                )
                Spacer(modifier = Modifier.height(Spacing.XS))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "${currentMl}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = " / ${targetMl}ml",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
                Text(
                    text = "$glasses Gläser",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.S)) {
                WaterButton("+150ml") { onAdd(150) }
                WaterButton("+250ml") { onAdd(250) }
                WaterButton("+500ml") { onAdd(500) }
            }
        }
    }
}

@Composable
private fun WaterButton(
    label: String,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    OutlinedButton(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        shape = RoundedCornerShape(Radius.M),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = NutritionColors.Water
        ),
        border = BorderStroke(1.dp, NutritionColors.Water.copy(alpha = Alpha.Border)),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp
        )
    }
}

// ═══════════════════════════════════════════════════════════════
// STREAK CARD
// ═══════════════════════════════════════════════════════════════

@Composable
fun StreakCard(
    currentStreak: Int,
    longestStreak: Int,
    modifier: Modifier = Modifier
) {
    PremiumCard(
        glowColor = NutritionColors.StreakFire,
        hasGlow = currentStreak >= 7,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = NutritionColors.StreakFire,
                    modifier = Modifier.size(IconSize.L)
                )
                Spacer(modifier = Modifier.height(Spacing.XS))
                Text(
                    text = "$currentStreak",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "AKTUELL",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = NutritionColors.MilestoneGold,
                    modifier = Modifier.size(IconSize.L)
                )
                Spacer(modifier = Modifier.height(Spacing.XS))
                Text(
                    text = "$longestStreak",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "REKORD",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// NUTRIENT BAR (horizontal bar for micronutrients)
// ═══════════════════════════════════════════════════════════════

@Composable
fun NutrientBar(
    name: String,
    current: Float,
    target: Float,
    unit: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val progress = if (target > 0f) (current / target).coerceIn(0f, 1.5f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(600),
        label = "nutrient"
    )
    val isDeficient = progress < 0.5f
    val isOver = progress > 1.2f

    Column(modifier = modifier.padding(vertical = Spacing.XS)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (isDeficient) {
                    Spacer(modifier = Modifier.width(Spacing.XS))
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = "Mangel",
                        tint = NutritionColors.WarningAmber,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Text(
                text = "${String.format("%.1f", current)} / ${String.format("%.0f", target)} $unit",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress.coerceAtMost(1f))
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        when {
                            isDeficient -> NutritionColors.WarningAmber
                            isOver -> NutritionColors.ErrorRed
                            else -> color
                        }
                    )
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// QUICK ACTION BUTTON
// ═══════════════════════════════════════════════════════════════

@Composable
fun QuickActionButton(
    icon: ImageVector,
    label: String,
    color: Color = LocalAccentColor.current,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(Radius.M))
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(Spacing.S)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(Radius.L))
                .background(color.copy(alpha = Alpha.Subtle)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(IconSize.M)
            )
        }
        Spacer(modifier = Modifier.height(Spacing.XS))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

// ═══════════════════════════════════════════════════════════════
// ACCENT COLOR SELECTOR (shared with Prime/Hypertrophy)
// ═══════════════════════════════════════════════════════════════

@Composable
fun AccentColorSelector(
    selectedColor: Color,
    onColorSelected: (Color) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        AccentPresets.all.forEach { color ->
            val isSelected = color == selectedColor
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color)
                    .then(
                        if (isSelected) Modifier.border(2.dp, Color.White, CircleShape)
                        else Modifier
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onColorSelected(color)
                    }
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// KNOWLEDGE CARD
// ═══════════════════════════════════════════════════════════════

@Composable
fun KnowledgeTopicCard(
    title: String,
    description: String,
    progress: Float,
    icon: ImageVector = Icons.Default.MenuBook,
    isCompleted: Boolean = false,
    onClick: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val accent = LocalAccentColor.current

    PremiumCard(
        glowColor = if (isCompleted) NutritionColors.SuccessGreen else accent,
        hasGlow = isCompleted
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(Radius.M))
                    .background(accent.copy(alpha = Alpha.Subtle)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(IconSize.M)
                )
            }

            Spacer(modifier = Modifier.width(Spacing.M))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(Spacing.S))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = if (isCompleted) NutritionColors.SuccessGreen else accent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            if (isCompleted) {
                Spacer(modifier = Modifier.width(Spacing.S))
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Abgeschlossen",
                    tint = NutritionColors.SuccessGreen,
                    modifier = Modifier.size(IconSize.M)
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// TOGGLE ROW (shared with Prime/Hypertrophy)
// ═══════════════════════════════════════════════════════════════

@Composable
fun ToggleRow(
    label: String,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.XS, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = LocalAccentColor.current
            )
        )
    }
}
