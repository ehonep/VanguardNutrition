package com.vanguard.nutrition.ui.screens.fridge

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vanguard.nutrition.ui.components.*
import com.vanguard.nutrition.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FridgeScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToRecipe: (Long) -> Unit = {},
    viewModel: FridgeViewModel = hiltViewModel()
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "KÜHLSCHRANK",
                        style = MaterialTheme.typography.displaySmall.copy(letterSpacing = 4.sp),
                        color = accent
                    )
                    Text(
                        "Was hast du zu Hause?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.Close, "Schliessen", tint = MaterialTheme.colorScheme.onBackground)
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // SEARCH BAR
        // ═══════════════════════════════════════════════════════
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.updateSearch(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Zutat suchen oder eingeben...") },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = accent) },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSearch("") }) {
                            Icon(Icons.Default.Clear, null)
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (state.searchResults.isEmpty() && state.searchQuery.length >= 2) {
                            viewModel.addCustomItem(state.searchQuery)
                        }
                    }
                ),
                shape = RoundedCornerShape(Radius.L),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    cursorColor = accent,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                singleLine = true
            )
        }

        // Search results dropdown
        if (state.searchResults.isNotEmpty()) {
            item {
                PremiumCard {
                    state.searchResults.forEachIndexed { index, food ->
                        if (index > 0) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = Alpha.Subtle),
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.addToFridge(food)
                                }
                                .padding(vertical = Spacing.S, horizontal = Spacing.XS),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    food.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    food.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(Icons.Default.Add, null, tint = accent, modifier = Modifier.size(IconSize.M))
                        }
                    }
                }
            }
        }

        // Custom add hint
        if (state.searchQuery.length >= 2 && state.searchResults.isEmpty() && !state.isSearching) {
            item {
                PremiumCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.addCustomItem(state.searchQuery)
                            }
                            .padding(vertical = Spacing.S),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, null, tint = accent)
                        Spacer(Modifier.width(Spacing.S))
                        Text(
                            "\"${state.searchQuery}\" hinzufügen",
                            style = MaterialTheme.typography.bodyLarge,
                            color = accent
                        )
                    }
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // FRIDGE CONTENTS
        // ═══════════════════════════════════════════════════════
        if (state.fridgeItems.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(title = "Im Kühlschrank (${state.fridgeItems.size})")
                    TextButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.clearFridge()
                    }) {
                        Text("Leeren", color = NutritionColors.ErrorRed, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.S)
                ) {
                    items(state.fridgeItems, key = { it.id }) { item ->
                        InputChip(
                            selected = true,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.removeFromFridge(item)
                            },
                            label = { Text(item.name, maxLines = 1) },
                            trailingIcon = {
                                Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp))
                            },
                            colors = InputChipDefaults.inputChipColors(
                                selectedContainerColor = accent.copy(alpha = Alpha.Subtle),
                                selectedLabelColor = accent
                            ),
                            shape = RoundedCornerShape(Radius.L)
                        )
                    }
                }
            }

            // ═══════════════════════════════════════════════════
            // SMART SUGGESTION ("Hast du auch...?")
            // ═══════════════════════════════════════════════════
            if (state.suggestedIngredient != null) {
                item {
                    PremiumCard(glowColor = NutritionColors.Calories, hasGlow = true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Lightbulb,
                                null,
                                tint = NutritionColors.Calories,
                                modifier = Modifier.size(IconSize.M)
                            )
                            Spacer(Modifier.width(Spacing.M))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Hast du auch ${state.suggestedIngredient}?",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    "+${state.suggestedIngredientRecipeCount} weitere Rezepte möglich",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(Spacing.S))
                            FilledIconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.acceptSuggestion()
                                },
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = NutritionColors.SuccessGreen
                                ),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Check, null, tint = Color.Black, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(Spacing.XS))
                            FilledIconButton(
                                onClick = { viewModel.dismissSuggestion() },
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Close, null, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }

            // ═══════════════════════════════════════════════════
            // FIND RECIPES BUTTON
            // ═══════════════════════════════════════════════════
            if (!state.showResults) {
                item {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.findRecipes()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(Radius.L),
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black)
                    ) {
                        Icon(Icons.Default.RestaurantMenu, null, modifier = Modifier.size(IconSize.M))
                        Spacer(Modifier.width(Spacing.S))
                        Text(
                            "REZEPTE FINDEN",
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp)
                        )
                    }
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // EMPTY STATE
        // ═══════════════════════════════════════════════════════
        if (state.fridgeItems.isEmpty()) {
            item {
                PremiumCard {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.L),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Kitchen,
                            null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = Alpha.Medium),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(Spacing.M))
                        Text(
                            "Dein Kühlschrank ist leer",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(Spacing.XS))
                        Text(
                            "Füge Zutaten hinzu und finde passende Rezepte",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = Alpha.Medium)
                        )
                    }
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // MATCHING RECIPES
        // ═══════════════════════════════════════════════════════
        if (state.showResults && state.matchingRecipes.isNotEmpty()) {
            item {
                SectionHeader(title = "Passende Rezepte (${state.matchingRecipes.size})")
            }

            items(state.matchingRecipes) { match ->
                PremiumCard(
                    glowColor = when {
                        match.matchPercent == 100 -> NutritionColors.SuccessGreen
                        match.matchPercent >= 75 -> accent
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    hasGlow = match.matchPercent >= 75
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onNavigateToRecipe(match.recipe.id)
                            }
                    ) {
                        // Title row with match badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                match.recipe.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(Spacing.S))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(Radius.S))
                                    .background(
                                        when {
                                            match.matchPercent == 100 -> NutritionColors.SuccessGreen
                                            match.matchPercent >= 75 -> accent
                                            match.matchPercent >= 50 -> NutritionColors.Calories
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    )
                                    .padding(horizontal = Spacing.S, vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "${match.matchPercent}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(Modifier.height(Spacing.XS))

                        // Macros
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.S)) {
                            MacroChip("${match.recipe.totalCalories.toInt()} kcal", NutritionColors.Calories)
                            MacroChip("P ${match.recipe.totalProtein.toInt()}g", NutritionColors.Protein)
                            MacroChip("${match.recipe.prepTimeMin + match.recipe.cookTimeMin} Min", accent)
                        }

                        // Missing ingredients
                        if (match.missingIngredients.isNotEmpty()) {
                            Spacer(Modifier.height(Spacing.S))
                            Text(
                                "Fehlt: ${match.missingIngredients.joinToString(", ") { it.replaceFirstChar { c -> c.uppercase() } }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = NutritionColors.WarningAmber
                            )
                        }

                        if (match.matchPercent == 100) {
                            Spacer(Modifier.height(Spacing.XS))
                            Text(
                                "Alle Zutaten vorhanden!",
                                style = MaterialTheme.typography.labelMedium,
                                color = NutritionColors.SuccessGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (state.showResults && state.matchingRecipes.isEmpty() && state.fridgeItems.isNotEmpty()) {
            item {
                PremiumCard {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.M),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.SearchOff,
                            null,
                            tint = NutritionColors.WarningAmber,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.height(Spacing.S))
                        Text(
                            "Keine passenden Rezepte gefunden",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Füge mehr Zutaten hinzu",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = Alpha.Medium)
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(Spacing.Nav)) }
    }
}
