package com.vanguard.nutrition.ui.screens.weeklyreview

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vanguard.nutrition.data.model.Goal
import com.vanguard.nutrition.ui.components.*
import com.vanguard.nutrition.ui.theme.*

// ═══════════════════════════════════════════════════════════════
// WEEKLY REVIEW SCREEN
// ═══════════════════════════════════════════════════════════════

@Composable
fun WeeklyReviewScreen(
    onNavigateBack: () -> Unit = {},
    onGenerateWeekPlan: () -> Unit = {},
    viewModel: WeeklyReviewViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val accent = LocalAccentColor.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Spacing.L, vertical = Spacing.M),
        verticalArrangement = Arrangement.spacedBy(Spacing.M)
    ) {
        // ═══════════════════════════════════════════════════════
        // HEADER
        // ═══════════════════════════════════════════════════════
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onNavigateBack()
                }) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Zurück",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.width(Spacing.S))
                Column {
                    Text(
                        text = "WOCHEN-REVIEW",
                        style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 3.sp),
                        color = accent
                    )
                    Text(
                        text = state.weekLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // SEKTION 1: ÜBERBLICK
        // ═══════════════════════════════════════════════════════
        item {
            SectionHeader(title = "Überblick")
        }

        item {
            val scoreColor by animateColorAsState(
                targetValue = when {
                    state.avgScore > 80 -> NutritionColors.SuccessGreen
                    state.avgScore > 60 -> NutritionColors.WarningAmber
                    else -> NutritionColors.ErrorRed
                },
                animationSpec = tween(600),
                label = "scoreColor"
            )

            PremiumCard(glowColor = scoreColor, hasGlow = state.avgScore > 80) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "WOCHEN-SCORE",
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                        color = accent
                    )
                    Spacer(modifier = Modifier.height(Spacing.M))
                    Text(
                        text = "${state.avgScore}",
                        style = MaterialTheme.typography.displayLarge,
                        color = scoreColor
                    )
                    Text(
                        text = "von 100 Punkten",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(Spacing.S))
                    Text(
                        text = when {
                            state.avgScore >= 90 -> "Herausragend! Weiter so."
                            state.avgScore >= 75 -> "Gute Woche — kleines Feintuning möglich."
                            state.avgScore >= 60 -> "Solide Basis — Luft nach oben."
                            else -> "Schwierige Woche — nächste wird besser!"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(Spacing.L))
                    HorizontalDivider(color = accent.copy(alpha = Alpha.Subtle))
                    Spacer(modifier = Modifier.height(Spacing.M))

                    // Adherenz-Zeile
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Kalorien-Adherenz
                        val calAdherence = if (state.targetCalories > 0f) {
                            ((state.avgCalories / state.targetCalories) * 100).toInt().coerceIn(0, 150)
                        } else 0
                        AdherenceMetric(
                            label = "KALORIEN",
                            percentage = calAdherence,
                            color = NutritionColors.Calories
                        )

                        // Protein-Adherenz
                        val proteinAdherence = if (state.targetProtein > 0f) {
                            ((state.avgProtein / state.targetProtein) * 100).toInt().coerceIn(0, 150)
                        } else 0
                        AdherenceMetric(
                            label = "PROTEIN",
                            percentage = proteinAdherence,
                            color = NutritionColors.Protein
                        )

                        // Streak
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = NutritionColors.StreakFire,
                                modifier = Modifier.size(IconSize.M)
                            )
                            Spacer(modifier = Modifier.height(Spacing.XS))
                            Text(
                                text = "${state.streakDays}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = NutritionColors.StreakFire
                            )
                            Text(
                                text = "STREAK",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(Spacing.M))

                    // Statistik-Zeile
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatChip(
                            label = "Mahlzeiten",
                            value = "${state.totalLoggedMeals}",
                            icon = Icons.Default.Restaurant
                        )
                        StatChip(
                            label = "Bester Tag",
                            value = state.bestDay,
                            icon = Icons.Default.EmojiEvents
                        )
                    }
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // SEKTION 2: TAGE IM ÜBERBLICK
        // ═══════════════════════════════════════════════════════
        item {
            SectionHeader(title = "Tage im Überblick")
        }

        itemsIndexed(
            items = state.weekDays,
            key = { _, day -> day.date }
        ) { _, dayReview ->
            DayReviewCard(
                dayReview = dayReview,
                targetCalories = state.targetCalories,
                targetProtein = state.targetProtein,
                accent = accent
            )
        }

        // ═══════════════════════════════════════════════════════
        // SEKTION 3: MAKRO-DURCHSCHNITT
        // ═══════════════════════════════════════════════════════
        item {
            SectionHeader(title = "Makro-Durchschnitt")
        }

        item {
            PremiumCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MacroRing(
                        label = "Protein",
                        current = state.avgProtein,
                        target = state.targetProtein,
                        color = NutritionColors.Protein,
                        unit = "g"
                    )
                    MacroRing(
                        label = "Kohlenhydrate",
                        current = state.avgCarbs,
                        target = state.targetCarbs,
                        color = NutritionColors.Carbs,
                        unit = "g"
                    )
                    MacroRing(
                        label = "Fett",
                        current = state.avgFat,
                        target = state.targetFat,
                        color = NutritionColors.Fat,
                        unit = "g"
                    )
                }
                Spacer(modifier = Modifier.height(Spacing.M))
                HorizontalDivider(color = accent.copy(alpha = Alpha.Subtle))
                Spacer(modifier = Modifier.height(Spacing.S))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Ø ${state.avgCalories.toInt()} kcal/Tag (Ziel: ${state.targetCalories.toInt()})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // SEKTION 4: GEWICHT
        // ═══════════════════════════════════════════════════════
        item {
            SectionHeader(title = "Gewicht")
        }

        item {
            val hasWeightData = state.weightStart > 0f || state.weightEnd > 0f

            if (hasWeightData) {
                val isPositiveChange = when (state.userGoal) {
                    Goal.LOSE_FAT -> state.weightChange <= 0f
                    Goal.BUILD_MUSCLE, Goal.LEAN_BULK -> state.weightChange >= 0f
                    Goal.MAINTAIN -> kotlin.math.abs(state.weightChange) < 0.3f
                    Goal.RECOMP -> true
                }
                val changeColor = if (isPositiveChange) NutritionColors.SuccessGreen else NutritionColors.WarningAmber

                PremiumCard(glowColor = changeColor) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Start-Gewicht
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "START",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(Spacing.XS))
                            Text(
                                text = String.format("%.1f", state.weightStart),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "kg",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Pfeil + Delta
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = when {
                                    state.weightChange < -0.1f -> Icons.Default.TrendingDown
                                    state.weightChange > 0.1f -> Icons.Default.TrendingUp
                                    else -> Icons.Default.TrendingFlat
                                },
                                contentDescription = null,
                                tint = changeColor,
                                modifier = Modifier.size(IconSize.XL)
                            )
                            Spacer(modifier = Modifier.height(Spacing.XS))
                            Text(
                                text = "${if (state.weightChange > 0) "+" else ""}${String.format("%.1f", state.weightChange)} kg",
                                style = MaterialTheme.typography.titleLarge,
                                color = changeColor
                            )
                            Text(
                                text = when (state.userGoal) {
                                    Goal.LOSE_FAT -> if (isPositiveChange) "Im Plan" else "Überprüfen"
                                    Goal.BUILD_MUSCLE, Goal.LEAN_BULK -> if (isPositiveChange) "Aufbau läuft" else "Mehr essen"
                                    Goal.MAINTAIN -> if (isPositiveChange) "Stabil" else "Schwankung"
                                    Goal.RECOMP -> "Rekomp-Phase"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = changeColor
                            )
                        }

                        // End-Gewicht
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "ENDE",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(Spacing.XS))
                            Text(
                                text = String.format("%.1f", state.weightEnd),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "kg",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                PremiumCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.Scale,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(IconSize.M)
                        )
                        Spacer(modifier = Modifier.width(Spacing.S))
                        Text(
                            text = "Keine Gewichtsdaten für diese Woche",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // SEKTION 5: ERKENNTNISSE
        // ═══════════════════════════════════════════════════════
        item {
            SectionHeader(title = "Erkenntnisse")
        }

        item {
            if (state.suggestions.isNotEmpty()) {
                PremiumCard(glowColor = accent, hasGlow = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(IconSize.M)
                        )
                        Spacer(modifier = Modifier.width(Spacing.S))
                        Text(
                            text = "BASIEREND AUF DEINEN DATEN",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                            color = accent
                        )
                    }
                    Spacer(modifier = Modifier.height(Spacing.M))

                    state.suggestions.forEachIndexed { index, suggestion ->
                        if (index > 0) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = Alpha.Subtle),
                                modifier = Modifier.padding(vertical = Spacing.S)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                Icons.Default.LightbulbCircle,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(IconSize.S)
                            )
                            Spacer(modifier = Modifier.width(Spacing.S))
                            Text(
                                text = suggestion,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            } else if (!state.isLoading) {
                PremiumCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(IconSize.M)
                        )
                        Spacer(modifier = Modifier.width(Spacing.S))
                        Text(
                            text = "Mehr Daten nötig für Erkenntnisse",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // WOCHENPLAN GENERIEREN BUTTON
        // ═══════════════════════════════════════════════════════
        item {
            Spacer(modifier = Modifier.height(Spacing.S))
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onGenerateWeekPlan()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(Radius.L),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color.Black
                )
            ) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(IconSize.M)
                )
                Spacer(modifier = Modifier.width(Spacing.S))
                Text(
                    text = "NEUEN WOCHENPLAN GENERIEREN",
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp)
                )
            }
        }

        // Bottom spacing fuer Navigation
        item { Spacer(modifier = Modifier.height(Spacing.Nav)) }
    }
}

// ═══════════════════════════════════════════════════════════════
// DAY REVIEW CARD
// ═══════════════════════════════════════════════════════════════

@Composable
private fun DayReviewCard(
    dayReview: DayReview,
    targetCalories: Float,
    targetProtein: Float,
    accent: Color
) {
    val hasData = dayReview.calories > 0f
    val calorieRatio = if (targetCalories > 0f && hasData) {
        (dayReview.calories / targetCalories).coerceIn(0f, 1.5f)
    } else 0f
    val proteinRatio = if (targetProtein > 0f && hasData) {
        (dayReview.protein / targetProtein).coerceIn(0f, 1.5f)
    } else 0f

    val scoreColor = when {
        dayReview.score >= 80 -> NutritionColors.SuccessGreen
        dayReview.score >= 60 -> NutritionColors.WarningAmber
        dayReview.score > 0 -> NutritionColors.ErrorRed
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    PremiumCard(
        glowColor = if (dayReview.score >= 80) NutritionColors.SuccessGreen else Color.White,
        hasGlow = dayReview.score >= 90
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tag-Name + Score Badge
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(56.dp)
            ) {
                Text(
                    text = dayReview.dayName.take(2).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (hasData) MaterialTheme.colorScheme.onBackground
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(Spacing.XS))
                // Score Badge
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(scoreColor.copy(alpha = Alpha.Subtle)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (hasData) "${dayReview.score}" else "—",
                        style = MaterialTheme.typography.labelMedium,
                        color = scoreColor
                    )
                }
                if (dayReview.isTrainingDay) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Icon(
                        Icons.Default.FitnessCenter,
                        contentDescription = "Trainingstag",
                        tint = accent,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(Spacing.M))

            // Balken + Makros
            Column(modifier = Modifier.weight(1f)) {
                if (hasData) {
                    // Kalorien-Balken
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${dayReview.calories.toInt()} kcal",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.width(80.dp)
                        )
                        Spacer(modifier = Modifier.width(Spacing.S))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            val barColor = when {
                                calorieRatio > 1.1f -> NutritionColors.ErrorRed
                                calorieRatio > 0.95f -> NutritionColors.SuccessGreen
                                calorieRatio > 0.8f -> NutritionColors.WarningAmber
                                else -> NutritionColors.InfoBlue
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(calorieRatio.coerceAtMost(1f))
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(barColor)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(Spacing.S))

                    // Makro-Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.S)
                    ) {
                        MacroChip(
                            text = "P ${dayReview.protein.toInt()}g",
                            color = NutritionColors.Protein
                        )
                        MacroChip(
                            text = "K ${dayReview.carbs.toInt()}g",
                            color = NutritionColors.Carbs
                        )
                        MacroChip(
                            text = "F ${dayReview.fat.toInt()}g",
                            color = NutritionColors.Fat
                        )
                        if (dayReview.waterMl > 0) {
                            MacroChip(
                                text = "${dayReview.waterMl}ml",
                                color = NutritionColors.Water
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Nicht getrackt",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// ADHERENCE METRIC (compact)
// ═══════════════════════════════════════════════════════════════

@Composable
private fun AdherenceMetric(
    label: String,
    percentage: Int,
    color: Color
) {
    val statusColor = when {
        percentage in 90..110 -> NutritionColors.SuccessGreen
        percentage in 80..120 -> NutritionColors.WarningAmber
        else -> NutritionColors.ErrorRed
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "${percentage}%",
            style = MaterialTheme.typography.headlineMedium,
            color = statusColor
        )
        Spacer(modifier = Modifier.height(Spacing.XS))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(Spacing.XS))
        LinearProgressIndicator(
            progress = { (percentage / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .width(56.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = statusColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

// ═══════════════════════════════════════════════════════════════
// STAT CHIP
// ═══════════════════════════════════════════════════════════════

@Composable
private fun StatChip(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    val accent = LocalAccentColor.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(
                accent.copy(alpha = Alpha.Glow),
                RoundedCornerShape(Radius.M)
            )
            .padding(horizontal = Spacing.M, vertical = Spacing.S)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(IconSize.S)
        )
        Spacer(modifier = Modifier.width(Spacing.S))
        Column {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}
