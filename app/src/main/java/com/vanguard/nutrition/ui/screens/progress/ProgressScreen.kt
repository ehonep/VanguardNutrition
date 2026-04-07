package com.vanguard.nutrition.ui.screens.progress

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vanguard.nutrition.ui.components.*
import com.vanguard.nutrition.ui.theme.*

@Composable
fun ProgressScreen(
    onNavigateToWeeklyReview: () -> Unit = {},
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val accent = LocalAccentColor.current

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Übersicht", "Gewicht", "Makros", "Streaks")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Spacing.L, vertical = Spacing.M),
        verticalArrangement = Arrangement.spacedBy(Spacing.M)
    ) {
        // ═══════════════════════════════════════════════════════
        // HEADER
        // ═══════════════════════════════════════════════════════
        item {
            Text(
                text = "FORTSCHRITT",
                style = MaterialTheme.typography.displaySmall.copy(letterSpacing = 4.sp),
                color = accent
            )
        }

        // ═══════════════════════════════════════════════════════
        // TAB SELECTOR
        // ═══════════════════════════════════════════════════════
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.S)
            ) {
                tabs.forEachIndexed { index, tab ->
                    Surface(
                        onClick = { selectedTab = index },
                        shape = RoundedCornerShape(Radius.M),
                        color = if (selectedTab == index) accent else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = tab,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selectedTab == index) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = Spacing.S),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }

        when (selectedTab) {
            // ═══════════════════════════════════════════════════
            // TAB 0: OVERVIEW
            // ═══════════════════════════════════════════════════
            0 -> {
                // Daily Score
                item {
                    PremiumCard(hasGlow = true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("TAGES-SCORE", style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp), color = accent)
                                Spacer(modifier = Modifier.height(Spacing.XS))
                                Text(
                                    text = "${state.todayScore}",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = when {
                                        state.todayScore >= 90 -> NutritionColors.SuccessGreen
                                        state.todayScore >= 70 -> NutritionColors.WarningAmber
                                        else -> NutritionColors.ErrorRed
                                    }
                                )
                                Text("von 100", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Ø 7 TAGE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${state.weeklyAvgScore}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }

                // Streak card
                item {
                    StreakCard(
                        currentStreak = state.currentStreak,
                        longestStreak = state.longestStreak
                    )
                }

                // Weekly review button
                item {
                    Button(
                        onClick = onNavigateToWeeklyReview,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Radius.L),
                        colors = ButtonDefaults.buttonColors(containerColor = accent)
                    ) {
                        Icon(Icons.Default.Assessment, null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(Spacing.S))
                        Text("WÖCHENTLICHES REVIEW", color = Color.Black, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                }

                // Milestones
                item { SectionHeader(title = "Meilensteine") }
                item {
                    PremiumCard {
                        state.milestones.forEach { milestone ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = Spacing.S),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (milestone.isUnlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = if (milestone.isUnlocked) NutritionColors.MilestoneGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(Spacing.M))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = milestone.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (milestone.isUnlocked) MaterialTheme.colorScheme.onBackground
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = milestone.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (!milestone.isUnlocked && milestone.progress > 0f) {
                                    CircularProgressIndicator(
                                        progress = { milestone.progress },
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 3.dp,
                                        color = accent,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ═══════════════════════════════════════════════════
            // TAB 1: WEIGHT
            // ═══════════════════════════════════════════════════
            1 -> {
                item {
                    PremiumCard(hasGlow = true) {
                        Text("AKTUELLES GEWICHT", style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp), color = accent)
                        Spacer(modifier = Modifier.height(Spacing.S))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${state.currentWeight}",
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(" kg", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (state.weightChange != 0f) {
                            val isLoss = state.weightChange < 0
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isLoss) Icons.Default.TrendingDown else Icons.Default.TrendingUp,
                                    contentDescription = null,
                                    tint = if (isLoss) NutritionColors.SuccessGreen else NutritionColors.WarningAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = " ${String.format("%.1f", state.weightChange)} kg (7 Tage)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isLoss) NutritionColors.SuccessGreen else NutritionColors.WarningAmber
                                )
                            }
                        }
                    }
                }

                // Weight chart placeholder
                item {
                    PremiumCard {
                        Text("GEWICHTSVERLAUF", style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp), color = accent)
                        Spacer(modifier = Modifier.height(Spacing.M))
                        // Vico chart will be integrated here
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Grafik wird nach ersten Einträgen angezeigt",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Body fat
                if (state.currentBodyFat != null) {
                    item {
                        PremiumCard {
                            Text("KÖRPERFETTANTEIL", style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp), color = accent)
                            Spacer(modifier = Modifier.height(Spacing.S))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text("${state.currentBodyFat}", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                                Text(" %", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // ═══════════════════════════════════════════════════
            // TAB 2: MACROS
            // ═══════════════════════════════════════════════════
            2 -> {
                item {
                    PremiumCard {
                        Text("MAKRO-VERTEILUNG (7 TAGE)", style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp), color = accent)
                        Spacer(modifier = Modifier.height(Spacing.L))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            MacroRing("Protein", state.avgProtein, state.targetProtein, NutritionColors.Protein, size = 90.dp)
                            MacroRing("Carbs", state.avgCarbs, state.targetCarbs, NutritionColors.Carbs, size = 90.dp)
                            MacroRing("Fett", state.avgFat, state.targetFat, NutritionColors.Fat, size = 90.dp)
                        }
                    }
                }

                // Micro nutrients
                item { SectionHeader(title = "Mikronährstoffe (7-Tage Ø)") }
                item {
                    PremiumCard {
                        NutrientBar("Vitamin D", state.avgVitD, 20f, "mcg", NutritionColors.VitaminD)
                        NutrientBar("Eisen", state.avgIron, 8f, "mg", NutritionColors.Iron)
                        NutrientBar("Calcium", state.avgCalcium, 1000f, "mg", NutritionColors.Calcium)
                        NutrientBar("Magnesium", state.avgMagnesium, 400f, "mg", NutritionColors.Magnesium)
                        NutrientBar("Zink", state.avgZinc, 11f, "mg", NutritionColors.Zinc)
                        NutrientBar("Omega-3", state.avgOmega3, 1600f, "mg", NutritionColors.Omega3)
                        NutrientBar("Vitamin C", state.avgVitC, 90f, "mg", NutritionColors.VitaminC)
                        NutrientBar("Kalium", state.avgPotassium, 3400f, "mg", NutritionColors.VitaminA)
                    }
                }
            }

            // ═══════════════════════════════════════════════════
            // TAB 3: STREAKS
            // ═══════════════════════════════════════════════════
            3 -> {
                item {
                    StreakCard(
                        currentStreak = state.currentStreak,
                        longestStreak = state.longestStreak
                    )
                }

                // Calendar heatmap placeholder
                item {
                    PremiumCard {
                        Text("AKTIVITÄTS-KALENDER", style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp), color = accent)
                        Spacer(modifier = Modifier.height(Spacing.M))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Heatmap wird nach ersten Einträgen generiert",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Achievements
                item { SectionHeader(title = "Erfolge") }
                item {
                    PremiumCard {
                        state.milestones.forEach { milestone ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.S),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (milestone.isUnlocked) Icons.Default.Star else Icons.Default.StarBorder,
                                    null,
                                    tint = if (milestone.isUnlocked) NutritionColors.MilestoneGold else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(Spacing.M))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(milestone.title, style = MaterialTheme.typography.titleSmall)
                                    Text(milestone.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(Spacing.Nav)) }
    }
}
