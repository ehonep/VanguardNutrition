package com.vanguard.nutrition.ui.screens.recipedetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vanguard.nutrition.ui.components.*
import com.vanguard.nutrition.ui.theme.*

@Composable
fun RecipeDetailScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: RecipeDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val accent = LocalAccentColor.current

    if (state.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = accent)
        }
        return
    }

    val recipe = state.recipe
    if (recipe == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.SearchOff, null, tint = NutritionColors.WarningAmber, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(Spacing.M))
                Text("Rezept nicht gefunden", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(Spacing.L))
                OutlinedButton(onClick = onNavigateBack, shape = RoundedCornerShape(Radius.L)) {
                    Text("Zurück")
                }
            }
        }
        return
    }

    val scaleFactor = state.servingMultiplier / recipe.servings.toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Spacing.L, vertical = Spacing.M),
        verticalArrangement = Arrangement.spacedBy(Spacing.M)
    ) {
        // Top bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onNavigateBack()
                }) {
                    Icon(Icons.Default.ArrowBack, "Zurück", tint = MaterialTheme.colorScheme.onBackground)
                }
                IconButton(onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.toggleFavorite()
                }) {
                    Icon(
                        imageVector = if (recipe.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorit",
                        tint = if (recipe.isFavorite) NutritionColors.ErrorRed else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Title + Description
        item {
            Text(recipe.name, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
            if (recipe.description.isNotEmpty()) {
                Spacer(Modifier.height(Spacing.S))
                Text(recipe.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (recipe.tags.isNotEmpty()) {
                Spacer(Modifier.height(Spacing.S))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.XS)) {
                    recipe.tags.split(",").take(4).forEach { tag ->
                        MacroChip(text = tag.trim(), color = accent)
                    }
                }
            }
        }

        // Time & Servings
        item {
            PremiumCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    InfoChip(Icons.Default.Schedule, "Vorbereitung", "${recipe.prepTimeMin} Min")
                    InfoChip(Icons.Default.LocalFireDepartment, "Kochen", "${recipe.cookTimeMin} Min")
                    InfoChip(Icons.Default.People, "Portionen", "${state.servingMultiplier.toInt()}")
                }
            }
        }

        // Macro Summary
        item {
            SectionHeader(title = "Nährwerte pro Portion")
            PremiumCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MacroChip("${(recipe.totalCalories * scaleFactor).toInt()} kcal", NutritionColors.Calories)
                    MacroChip("P ${(recipe.totalProtein * scaleFactor).toInt()}g", NutritionColors.Protein)
                    MacroChip("K ${(recipe.totalCarbs * scaleFactor).toInt()}g", NutritionColors.Carbs)
                    MacroChip("F ${(recipe.totalFat * scaleFactor).toInt()}g", NutritionColors.Fat)
                }
            }
        }

        // Portion Slider
        item {
            SectionHeader(title = "Portionen anpassen")
            PremiumCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${state.servingMultiplier.toInt()} Portionen", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                    Text("×${String.format("%.1f", scaleFactor)}", style = MaterialTheme.typography.labelLarge, color = accent)
                }
                Spacer(Modifier.height(Spacing.S))
                Slider(
                    value = state.servingMultiplier,
                    onValueChange = { viewModel.setServingMultiplier(it) },
                    valueRange = 1f..8f,
                    steps = 6,
                    colors = SliderDefaults.colors(
                        thumbColor = accent,
                        activeTrackColor = accent,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }
        }

        // Steps
        if (state.steps.isNotEmpty()) {
            item { SectionHeader(title = "Zubereitung") }
            itemsIndexed(state.steps) { index, step ->
                PremiumCard {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(Radius.S))
                                .background(accent.copy(alpha = Alpha.Subtle)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${index + 1}", style = MaterialTheme.typography.titleMedium, color = accent)
                        }
                        Spacer(Modifier.width(Spacing.M))
                        Text(step, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Log + Grocery buttons
        item {
            Spacer(Modifier.height(Spacing.S))

            if (state.isLogged) {
                PremiumCard(glowColor = NutritionColors.SuccessGreen, hasGlow = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = NutritionColors.SuccessGreen, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(Spacing.S))
                        Text("Rezept geloggt!", style = MaterialTheme.typography.titleMedium, color = NutritionColors.SuccessGreen)
                    }
                }
            } else {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.logRecipe(recipe.mealType)
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(Radius.L),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black)
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(IconSize.M))
                    Spacer(Modifier.width(Spacing.S))
                    Text("ALS MAHLZEIT LOGGEN", style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp))
                }
            }
        }

        item { Spacer(Modifier.height(Spacing.Nav)) }
    }
}

@Composable
private fun InfoChip(icon: ImageVector, label: String, value: String) {
    val accent = LocalAccentColor.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = accent, modifier = Modifier.size(IconSize.M))
        Spacer(Modifier.height(Spacing.XS))
        Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
