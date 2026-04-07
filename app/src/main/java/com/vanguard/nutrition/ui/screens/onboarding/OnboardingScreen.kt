package com.vanguard.nutrition.ui.screens.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vanguard.nutrition.data.model.*
import com.vanguard.nutrition.ui.components.PremiumCard
import com.vanguard.nutrition.ui.components.ToggleRow
import com.vanguard.nutrition.ui.theme.*
import com.vanguard.nutrition.util.NutritionEngine

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val accent = LocalAccentColor.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black,
                        Color(0xFF0A0A0C),
                        Color(0xFF111114)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Spacing.L)
        ) {
            Spacer(modifier = Modifier.height(Spacing.XXL))

            // Skip option + Progress indicator
            if (state.currentStep > 0 && state.currentStep < state.totalSteps - 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.completeOnboarding(onComplete)
                    }) {
                        Text(
                            "Überspringen",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(state.totalSteps) { index ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(4.dp)
                            .width(if (index == state.currentStep) 32.dp else 16.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (index <= state.currentStep) accent
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.XL))

            // Step content
            AnimatedContent(
                targetState = state.currentStep,
                transitionSpec = {
                    (fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 3 })
                        .togetherWith(fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { -it / 3 })
                },
                modifier = Modifier.weight(1f),
                label = "onboarding_step"
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    when (step) {
                        0 -> StepWelcome(state, viewModel)
                        1 -> StepBodyMetrics(state, viewModel)
                        2 -> StepGoalActivity(state, viewModel)
                        3 -> StepDietPreferences(state, viewModel)
                        4 -> StepAllergiesExclusions(state, viewModel)
                        5 -> StepSchedule(state, viewModel)
                        6 -> StepSummary(state, viewModel)
                    }
                }
            }

            // Navigation buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = Spacing.XL),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (state.currentStep > 0) {
                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.prevStep()
                        },
                        shape = RoundedCornerShape(Radius.L),
                        border = BorderStroke(1.dp, accent.copy(alpha = Alpha.Border))
                    ) {
                        Icon(Icons.Default.ArrowBack, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(Spacing.S))
                        Text("Zurück")
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                if (state.currentStep < state.totalSteps - 1) {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.nextStep()
                        },
                        shape = RoundedCornerShape(Radius.L),
                        colors = ButtonDefaults.buttonColors(containerColor = accent)
                    ) {
                        Text("Weiter", color = Color.Black, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(Spacing.S))
                        Icon(Icons.Default.ArrowForward, null, tint = Color.Black, modifier = Modifier.size(18.dp))
                    }
                } else {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.completeOnboarding(onComplete)
                        },
                        enabled = !state.isSaving,
                        shape = RoundedCornerShape(Radius.L),
                        colors = ButtonDefaults.buttonColors(containerColor = accent)
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.Black
                            )
                        } else {
                            Text("STARTEN", color = Color.Black, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                            Spacer(modifier = Modifier.width(Spacing.S))
                            Icon(Icons.Default.Rocket, null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// STEP 0: Welcome + Name
// ═══════════════════════════════════════════════════════════════

@Composable
private fun StepWelcome(state: OnboardingState, vm: OnboardingViewModel) {
    val accent = LocalAccentColor.current

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(Spacing.XXL))

        Text(
            text = "VANGUARD",
            style = MaterialTheme.typography.displaySmall.copy(letterSpacing = 4.sp),
            color = accent
        )
        Text(
            text = "NUTRITION",
            style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 6.sp),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(Spacing.XL))

        Text(
            text = "Deine Ernährung.\nWissenschaftlich optimiert.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(Spacing.XXL))

        OutlinedTextField(
            value = state.name,
            onValueChange = { vm.updateName(it) },
            label = { Text("Dein Name") },
            singleLine = true,
            shape = RoundedCornerShape(Radius.L),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accent,
                unfocusedBorderColor = accent.copy(alpha = 0.5f),
                cursorColor = accent
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// ═══════════════════════════════════════════════════════════════
// STEP 1: Body Metrics
// ═══════════════════════════════════════════════════════════════

@Composable
private fun StepBodyMetrics(state: OnboardingState, vm: OnboardingViewModel) {
    val accent = LocalAccentColor.current

    Column {
        Text(
            text = "KÖRPERDATEN",
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp),
            color = accent
        )
        Spacer(modifier = Modifier.height(Spacing.S))
        Text(
            text = "Für die perfekte Berechnung deiner Nährstoffe",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(Spacing.L))

        // Gender selection
        PremiumCard {
            Text("Geschlecht", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(Spacing.M))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Gender.entries.forEach { gender ->
                    SelectableChip(
                        label = when (gender) {
                            Gender.MALE -> "Mann"
                            Gender.FEMALE -> "Frau"
                            Gender.OTHER -> "Divers"
                        },
                        isSelected = state.gender == gender,
                        onClick = { vm.updateGender(gender) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.M))

        // Age
        PremiumCard {
            NumberField("Alter", state.age.toString(), "Jahre") { vm.updateAge(it.toIntOrNull() ?: 25) }
            Spacer(modifier = Modifier.height(Spacing.M))
            NumberField("Grösse", state.heightCm.toInt().toString(), "cm") { vm.updateHeight(it.toFloatOrNull() ?: 175f) }
        }

        Spacer(modifier = Modifier.height(Spacing.M))

        // Weight with slider
        PremiumCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text("Gewicht", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = String.format("%.1f", state.weightKg),
                        style = MaterialTheme.typography.headlineSmall,
                        color = accent
                    )
                    Text(" kg", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.height(Spacing.S))
            Slider(
                value = state.weightKg,
                onValueChange = { vm.updateWeight(it) },
                valueRange = 40f..180f,
                steps = 279,
                colors = SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("40 kg", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("180 kg", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// STEP 2: Goal + Activity Level
// ═══════════════════════════════════════════════════════════════

@Composable
private fun StepGoalActivity(state: OnboardingState, vm: OnboardingViewModel) {
    val accent = LocalAccentColor.current

    Column {
        Text("DEIN ZIEL", style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp), color = accent)
        Spacer(modifier = Modifier.height(Spacing.L))

        PremiumCard {
            Goal.entries.forEach { goal ->
                SelectableRow(
                    label = when (goal) {
                        Goal.LOSE_FAT -> "Fettabbau"
                        Goal.BUILD_MUSCLE -> "Muskelaufbau"
                        Goal.LEAN_BULK -> "Lean Bulk (sauber aufbauen)"
                        Goal.MAINTAIN -> "Gewicht halten"
                        Goal.RECOMP -> "Rekomposition"
                    },
                    subtitle = when (goal) {
                        Goal.LOSE_FAT -> "Kaloriendefizit, hoher Proteinanteil"
                        Goal.BUILD_MUSCLE -> "Kalorienüberschuss für maximales Wachstum"
                        Goal.LEAN_BULK -> "Leichter Überschuss, minimaler Fettaufbau"
                        Goal.MAINTAIN -> "Kalorien = Verbrauch"
                        Goal.RECOMP -> "Leichtes Defizit, Muskeln aufbauen & Fett abbauen"
                    },
                    isSelected = state.goal == goal,
                    onClick = { vm.updateGoal(goal) }
                )
                if (goal != Goal.entries.last()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.L))
        Text("AKTIVITÄTSLEVEL", style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp), color = accent)
        Spacer(modifier = Modifier.height(Spacing.M))

        PremiumCard {
            ActivityLevel.entries.forEach { level ->
                SelectableRow(
                    label = when (level) {
                        ActivityLevel.SEDENTARY -> "Sitzend (Bürojob)"
                        ActivityLevel.LIGHTLY_ACTIVE -> "Leicht aktiv (1-2x/Woche)"
                        ActivityLevel.MODERATELY_ACTIVE -> "Moderat (3-5x/Woche)"
                        ActivityLevel.VERY_ACTIVE -> "Sehr aktiv (6-7x/Woche)"
                        ActivityLevel.EXTRA_ACTIVE -> "Extrem aktiv (2x/Tag)"
                    },
                    isSelected = state.activityLevel == level,
                    onClick = { vm.updateActivityLevel(level) }
                )
                if (level != ActivityLevel.entries.last()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// STEP 3: Diet Preferences
// ═══════════════════════════════════════════════════════════════

@Composable
private fun StepDietPreferences(state: OnboardingState, vm: OnboardingViewModel) {
    val accent = LocalAccentColor.current

    Column {
        Text("ERNÄHRUNGSFORM", style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp), color = accent)
        Spacer(modifier = Modifier.height(Spacing.M))

        PremiumCard {
            val restrictions = listOf(
                DietaryRestriction.NONE to "Keine Einschränkung",
                DietaryRestriction.VEGETARIAN to "Vegetarisch",
                DietaryRestriction.VEGAN to "Vegan",
                DietaryRestriction.PESCATARIAN to "Pescatarisch",
                DietaryRestriction.KETO to "Keto",
                DietaryRestriction.PALEO to "Paleo",
                DietaryRestriction.GLUTEN_FREE to "Glutenfrei",
                DietaryRestriction.LACTOSE_FREE to "Laktosefrei",
                DietaryRestriction.HALAL to "Halal",
                DietaryRestriction.KOSHER to "Koscher"
            )
            restrictions.forEach { (restriction, label) ->
                SelectableRow(
                    label = label,
                    isSelected = state.dietaryRestriction == restriction,
                    onClick = { vm.updateDietRestriction(restriction) }
                )
                if (restriction != restrictions.last().first) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.L))
        Text("MAHLZEITEN PRO TAG", style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp), color = accent)
        Spacer(modifier = Modifier.height(Spacing.M))

        PremiumCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                (3..6).forEach { count ->
                    SelectableChip(
                        label = "$count",
                        isSelected = state.mealsPerDay == count,
                        onClick = { vm.updateMealsPerDay(count) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(Spacing.S))
            Text(
                text = "Empfohlen: 4 Mahlzeiten (optimale Protein-Verteilung)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// STEP 4: Allergies & Exclusions
// ═══════════════════════════════════════════════════════════════

@Composable
private fun StepAllergiesExclusions(state: OnboardingState, vm: OnboardingViewModel) {
    val accent = LocalAccentColor.current

    Column {
        Text("ALLERGIEN", style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp), color = accent)
        Spacer(modifier = Modifier.height(Spacing.M))

        PremiumCard {
            val allergies = listOf("Nüsse", "Erdnüsse", "Milch", "Eier", "Weizen", "Soja", "Fisch", "Schalentiere", "Sesam", "Sellerie")
            FlowChipRow(
                items = allergies,
                selectedItems = state.allergies,
                onToggle = { vm.toggleAllergy(it) }
            )
        }

        Spacer(modifier = Modifier.height(Spacing.L))
        Text("UNERWÜNSCHTE LEBENSMITTEL", style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp), color = accent)
        Spacer(modifier = Modifier.height(Spacing.S))
        Text(
            "Was soll NIE in deinem Plan auftauchen?",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(Spacing.M))

        PremiumCard {
            val commonExclusions = listOf(
                "Fisch", "Leber", "Innereien", "Tofu", "Brokkoli", "Pilze",
                "Oliven", "Avocado", "Spargel", "Rosenkohl", "Blumenkohl",
                "Spinat", "Rote Beete", "Meeresfrüchte", "Quark"
            )
            FlowChipRow(
                items = commonExclusions,
                selectedItems = state.excludedFoods,
                onToggle = { vm.toggleExcludedFood(it) }
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// STEP 5: Schedule
// ═══════════════════════════════════════════════════════════════

@Composable
private fun StepSchedule(state: OnboardingState, vm: OnboardingViewModel) {
    val accent = LocalAccentColor.current

    Column {
        Text("TAGESABLAUF", style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp), color = accent)
        Spacer(modifier = Modifier.height(Spacing.S))
        Text(
            "Damit wir deine Mahlzeiten optimal timen",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(Spacing.L))

        PremiumCard {
            TimeRow("Aufstehen", state.wakeUpTime) { vm.updateWakeUp(it) }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = Spacing.S))
            TimeRow("Training", state.workoutTime) { vm.updateWorkout(it) }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = Spacing.S))
            TimeRow("Schlafen", state.sleepTime) { vm.updateSleep(it) }
        }

        Spacer(modifier = Modifier.height(Spacing.L))

        PremiumCard {
            ToggleRow(
                label = "Intermittent Fasting",
                checked = state.intermittentFasting,
                onCheckedChange = { vm.updateIF(it) }
            )
            if (state.intermittentFasting) {
                Spacer(modifier = Modifier.height(Spacing.S))
                Text(
                    text = "Essens-Fenster wird bei der Mahlzeitenplanung berücksichtigt",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// STEP 6: Summary
// ═══════════════════════════════════════════════════════════════

@Composable
private fun StepSummary(state: OnboardingState, vm: OnboardingViewModel) {
    val accent = LocalAccentColor.current

    val tdee = NutritionEngine.calculateTDEE(
        state.weightKg, state.heightCm, state.age, state.gender, state.activityLevel
    )
    val targetCal = NutritionEngine.calculateTargetCalories(
        tdee, state.goal, state.experienceLevel
    )
    val macros = NutritionEngine.calculateMacros(targetCal, state.weightKg, state.goal)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("DEIN PLAN", style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp), color = accent)
        Spacer(modifier = Modifier.height(Spacing.S))
        Text(
            text = "Berechnet auf Basis neuester Studien",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(Spacing.L))

        // Calorie target
        PremiumCard(hasGlow = true) {
            Text("TÄGLICHES ZIEL", style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp), color = accent)
            Spacer(modifier = Modifier.height(Spacing.S))
            Text(
                text = "$targetCal",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text("KALORIEN", style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp), color = accent)
        }

        Spacer(modifier = Modifier.height(Spacing.M))

        // Macros
        PremiumCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MacroSummaryItem("Protein", "${macros.proteinG.toInt()}g", NutritionColors.Protein)
                MacroSummaryItem("Carbs", "${macros.carbsG.toInt()}g", NutritionColors.Carbs)
                MacroSummaryItem("Fett", "${macros.fatG.toInt()}g", NutritionColors.Fat)
            }
        }

        Spacer(modifier = Modifier.height(Spacing.M))

        // Profile summary
        PremiumCard {
            SummaryRow("Name", state.name)
            SummaryRow("Ziel", when (state.goal) {
                Goal.LOSE_FAT -> "Fettabbau"
                Goal.BUILD_MUSCLE -> "Muskelaufbau"
                Goal.LEAN_BULK -> "Lean Bulk"
                Goal.MAINTAIN -> "Gewicht halten"
                Goal.RECOMP -> "Rekomposition"
            })
            SummaryRow("TDEE", "${tdee.toInt()} kcal")
            SummaryRow("Mahlzeiten", "${state.mealsPerDay}x pro Tag")
            SummaryRow("Protein/Mahlzeit", "${(macros.proteinG / state.mealsPerDay).toInt()}g")
            if (state.allergies.isNotEmpty()) {
                SummaryRow("Allergien", state.allergies.joinToString(", "))
            }
            if (state.excludedFoods.isNotEmpty()) {
                SummaryRow("Ausgeschlossen", state.excludedFoods.joinToString(", "))
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// HELPER COMPOSABLES
// ═══════════════════════════════════════════════════════════════

@Composable
private fun SelectableChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    val accent = LocalAccentColor.current
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(Radius.M))
            .background(if (isSelected) accent else MaterialTheme.colorScheme.surfaceVariant)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = Spacing.M, vertical = Spacing.S),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SelectableRow(
    label: String,
    subtitle: String = "",
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val accent = LocalAccentColor.current
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(vertical = Spacing.M),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = accent)
        )
        Spacer(modifier = Modifier.width(Spacing.S))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FlowChipRow(
    items: List<String>,
    selectedItems: Set<String>,
    onToggle: (String) -> Unit
) {
    val accent = LocalAccentColor.current
    val haptic = LocalHapticFeedback.current

    // Simple wrap layout using multiple rows
    val rows = items.chunked(4)
    rows.forEach { row ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.S)
        ) {
            row.forEach { item ->
                val isSelected = selectedItems.contains(item)
                Box(
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(Radius.Full))
                        .background(
                            if (isSelected) NutritionColors.ErrorRed.copy(alpha = 0.2f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .border(
                            1.dp,
                            if (isSelected) NutritionColors.ErrorRed else Color.Transparent,
                            RoundedCornerShape(Radius.Full)
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggle(item)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = item,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) NutritionColors.ErrorRed else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun NumberField(label: String, value: String, unit: String, onValueChange: (String) -> Unit) {
    val accent = LocalAccentColor.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(Radius.M),
                modifier = Modifier.width(100.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = accent.copy(alpha = 0.5f),
                    cursorColor = accent
                )
            )
            Spacer(modifier = Modifier.width(Spacing.S))
            Text(unit, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeRow(label: String, time: String, onTimeChange: (String) -> Unit) {
    var showPicker by remember { mutableStateOf(false) }
    val accent = LocalAccentColor.current
    val parts = time.split(":")
    val initialHour = parts.getOrNull(0)?.toIntOrNull() ?: 6
    val initialMinute = parts.getOrNull(1)?.toIntOrNull() ?: 0

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(Radius.M))
                .background(accent.copy(alpha = Alpha.Glow))
                .clickable { showPicker = true }
                .padding(horizontal = Spacing.M, vertical = Spacing.S)
        ) {
            Text(
                text = time,
                style = MaterialTheme.typography.titleMedium,
                color = accent
            )
        }
    }

    if (showPicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    onTimeChange(String.format("%02d:%02d", timePickerState.hour, timePickerState.minute))
                    showPicker = false
                }) { Text("OK", color = accent) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Abbrechen") }
            },
            title = { Text(label, style = MaterialTheme.typography.titleMedium) },
            text = {
                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        selectorColor = accent,
                        clockDialSelectedContentColor = Color.Black,
                        timeSelectorSelectedContainerColor = accent.copy(alpha = Alpha.Subtle)
                    )
                )
            },
            containerColor = DarkColors.SurfaceElevated
        )
    }
}

@Composable
private fun MacroSummaryItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = color)
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = color.copy(alpha = 0.7f))
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
    }
}

