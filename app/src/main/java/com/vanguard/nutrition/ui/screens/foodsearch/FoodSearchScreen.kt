package com.vanguard.nutrition.ui.screens.foodsearch

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vanguard.nutrition.data.model.Food
import com.vanguard.nutrition.data.model.MealType
import com.vanguard.nutrition.ui.components.*
import com.vanguard.nutrition.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodSearchScreen(
    mealType: MealType = MealType.LUNCH,
    onNavigateBack: () -> Unit = {},
    onNavigateToBarcode: () -> Unit = {},
    viewModel: FoodSearchViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val accent = LocalAccentColor.current
    val haptic = LocalHapticFeedback.current
    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    // Auto-focus search field
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Column(modifier = Modifier.fillMaxSize()) {
        // ═══════════════════════════════════════════════════════
        // TOP BAR
        // ═══════════════════════════════════════════════════════
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.M, vertical = Spacing.S),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.Default.ArrowBack, "Zurück")
            }
            Text(
                text = "MAHLZEIT LOGGEN",
                style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 2.sp),
                color = accent,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onNavigateToBarcode) {
                Icon(Icons.Default.QrCodeScanner, "Barcode", tint = accent)
            }
        }

        // ═══════════════════════════════════════════════════════
        // SEARCH BAR
        // ═══════════════════════════════════════════════════════
        OutlinedTextField(
            value = state.query,
            onValueChange = { viewModel.search(it) },
            placeholder = { Text("Lebensmittel suchen...") },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = accent) },
            trailingIcon = {
                if (state.query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.search("") }) {
                        Icon(Icons.Default.Clear, "Löschen")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(Radius.L),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accent,
                unfocusedBorderColor = accent.copy(alpha = 0.3f),
                cursorColor = accent
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.M)
                .focusRequester(focusRequester)
        )

        Spacer(modifier = Modifier.height(Spacing.S))

        // ═══════════════════════════════════════════════════════
        // QUICK ACTIONS ROW
        // ═══════════════════════════════════════════════════════
        LazyRow(
            contentPadding = PaddingValues(horizontal = Spacing.M),
            horizontalArrangement = Arrangement.spacedBy(Spacing.S)
        ) {
            item {
                QuickChip("Schnell-Eingabe", Icons.Default.Add) {
                    viewModel.toggleQuickAdd()
                }
            }
            item {
                QuickChip("Gestern kopieren", Icons.Default.ContentCopy) {
                    viewModel.copyYesterday(mealType)
                }
            }
            item {
                QuickChip("Favoriten", Icons.Default.Favorite) {
                    viewModel.showFavorites()
                }
            }
            item {
                QuickChip("Letzte", Icons.Default.History) {
                    viewModel.showRecent()
                }
            }
            item {
                QuickChip("Templates", Icons.Default.BookmarkBorder) {
                    viewModel.showTemplates()
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.S))

        // ═══════════════════════════════════════════════════════
        // QUICK ADD PANEL
        // ═══════════════════════════════════════════════════════
        AnimatedVisibility(visible = state.showQuickAdd) {
            PremiumCard(
                hasGlow = true,
                modifier = Modifier.padding(horizontal = Spacing.M)
            ) {
                Text("SCHNELL-EINGABE", style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp), color = accent)
                Spacer(modifier = Modifier.height(Spacing.M))

                OutlinedTextField(
                    value = state.quickAddName,
                    onValueChange = { viewModel.updateQuickAddName(it) },
                    label = { Text("Beschreibung") },
                    placeholder = { Text("z.B. Döner, Schnitzel mit Pommes...") },
                    singleLine = true,
                    shape = RoundedCornerShape(Radius.M),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = accent, cursorColor = accent)
                )

                Spacer(modifier = Modifier.height(Spacing.S))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.S)
                ) {
                    QuickAddField("kcal", state.quickAddCalories, Modifier.weight(1f)) { viewModel.updateQuickAddCal(it) }
                    QuickAddField("Protein", state.quickAddProtein, Modifier.weight(1f)) { viewModel.updateQuickAddProtein(it) }
                    QuickAddField("Carbs", state.quickAddCarbs, Modifier.weight(1f)) { viewModel.updateQuickAddCarbs(it) }
                    QuickAddField("Fett", state.quickAddFat, Modifier.weight(1f)) { viewModel.updateQuickAddFat(it) }
                }

                Spacer(modifier = Modifier.height(Spacing.M))

                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.logQuickAdd(mealType)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Radius.L),
                    colors = ButtonDefaults.buttonColors(containerColor = accent)
                ) {
                    Text("LOGGEN", color = Color.Black, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // SEARCH RESULTS / FAVORITES / RECENT
        // ═══════════════════════════════════════════════════════
        LazyColumn(
            contentPadding = PaddingValues(horizontal = Spacing.M, vertical = Spacing.S),
            verticalArrangement = Arrangement.spacedBy(Spacing.S),
            modifier = Modifier.weight(1f)
        ) {
            // Section header
            if (state.results.isNotEmpty()) {
                item {
                    Text(
                        text = when (state.activeTab) {
                            SearchTab.SEARCH -> "${state.results.size} ERGEBNISSE"
                            SearchTab.FAVORITES -> "FAVORITEN"
                            SearchTab.RECENT -> "LETZTE EINTRÄGE"
                            SearchTab.TEMPLATES -> "MEINE TEMPLATES"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(state.results, key = { it.id }) { food ->
                FoodResultCard(
                    food = food,
                    isFavorite = state.favoriteIds.contains(food.id),
                    onSelect = { viewModel.selectFood(food) },
                    onToggleFavorite = { viewModel.toggleFavorite(food) }
                )
            }

            if (state.results.isEmpty() && state.query.isNotEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = Spacing.XXL),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.SearchOff, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(Spacing.M))
                            Text("Nichts gefunden", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Versuche Schnell-Eingabe oder Barcode-Scanner", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // FOOD DETAIL / PORTION BOTTOM SHEET
        // ═══════════════════════════════════════════════════════
        AnimatedVisibility(
            visible = state.selectedFood != null,
            enter = slideInVertically { it },
            exit = slideOutVertically { it }
        ) {
            state.selectedFood?.let { food ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = DarkColors.SurfaceElevated,
                    shape = RoundedCornerShape(topStart = Radius.XXL, topEnd = Radius.XXL)
                ) {
                    Column(modifier = Modifier.padding(Spacing.L)) {
                        // Drag handle
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(40.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f))
                        )

                        Spacer(modifier = Modifier.height(Spacing.M))

                        Text(food.name, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                        if (food.brand.isNotEmpty()) {
                            Text(food.brand, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Spacer(modifier = Modifier.height(Spacing.L))

                        // Portion slider
                        Text("MENGE", style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp), color = accent)
                        Spacer(modifier = Modifier.height(Spacing.S))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${state.portionG.toInt()}g",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.width(Spacing.M))
                            // Quick portion buttons
                            listOf(50, 100, 150, 200, 300).forEach { g ->
                                Surface(
                                    onClick = { viewModel.setPortion(g.toFloat()) },
                                    shape = RoundedCornerShape(Radius.S),
                                    color = if (state.portionG.toInt() == g) accent else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                ) {
                                    Text(
                                        "${g}g",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (state.portionG.toInt() == g) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Slider(
                            value = state.portionG,
                            onValueChange = { viewModel.setPortion(it) },
                            valueRange = 10f..1000f,
                            steps = 0,
                            colors = SliderDefaults.colors(
                                thumbColor = accent,
                                activeTrackColor = accent,
                                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )

                        Spacer(modifier = Modifier.height(Spacing.M))

                        // Calculated macros for portion
                        val factor = state.portionG / 100f
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            MacroColumn("kcal", (food.caloriesPer100g * factor).toInt().toString(), NutritionColors.Calories)
                            MacroColumn("Protein", "${(food.proteinPer100g * factor).toInt()}g", NutritionColors.Protein)
                            MacroColumn("Carbs", "${(food.carbsPer100g * factor).toInt()}g", NutritionColors.Carbs)
                            MacroColumn("Fett", "${(food.fatPer100g * factor).toInt()}g", NutritionColors.Fat)
                            MacroColumn("Ballaststoffe", "${(food.fiberPer100g * factor).toInt()}g", NutritionColors.Fiber)
                        }

                        Spacer(modifier = Modifier.height(Spacing.L))

                        // Meal type selector
                        Text("MAHLZEIT", style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp), color = accent)
                        Spacer(modifier = Modifier.height(Spacing.S))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.S)) {
                            val types = listOf(
                                MealType.BREAKFAST to "Frühstück",
                                MealType.LUNCH to "Mittag",
                                MealType.DINNER to "Abend",
                                MealType.SNACK to "Snack",
                                MealType.PRE_WORKOUT to "Pre-WO",
                                MealType.POST_WORKOUT to "Post-WO"
                            )
                            items(types) { (type, label) ->
                                Surface(
                                    onClick = { viewModel.setMealType(type) },
                                    shape = RoundedCornerShape(Radius.M),
                                    color = if (state.selectedMealType == type) accent else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (state.selectedMealType == type) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(Spacing.L))

                        // Save as template toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Als Template speichern", style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = state.saveAsTemplate,
                                onCheckedChange = { viewModel.setSaveAsTemplate(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = accent)
                            )
                        }

                        Spacer(modifier = Modifier.height(Spacing.M))

                        // LOG BUTTON
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.logSelectedFood()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(Radius.L),
                            colors = ButtonDefaults.buttonColors(containerColor = accent)
                        ) {
                            Icon(Icons.Default.Check, null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(Spacing.S))
                            Text(
                                "LOGGEN  •  ${(food.caloriesPer100g * factor).toInt()} kcal",
                                color = Color.Black,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// HELPER COMPOSABLES
// ═══════════════════════════════════════════════════════════════

@Composable
private fun FoodResultCard(
    food: Food,
    isFavorite: Boolean,
    onSelect: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    PremiumCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelect()
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(food.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
                if (food.brand.isNotEmpty()) {
                    Text(food.brand, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.S)) {
                    MacroChip("${food.caloriesPer100g.toInt()} kcal", NutritionColors.Calories)
                    MacroChip("P ${food.proteinPer100g.toInt()}g", NutritionColors.Protein)
                    MacroChip("K ${food.carbsPer100g.toInt()}g", NutritionColors.Carbs)
                    MacroChip("F ${food.fatPer100g.toInt()}g", NutritionColors.Fat)
                }
                Text("pro 100g", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            IconButton(onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggleFavorite()
            }) {
                Icon(
                    if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorit",
                    tint = if (isFavorite) NutritionColors.ErrorRed else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun QuickChip(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    val accent = LocalAccentColor.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(Radius.Full),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, accent.copy(alpha = Alpha.Subtle))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onBackground)
        }
    }
}

@Composable
private fun QuickAddField(label: String, value: String, modifier: Modifier, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(Radius.M),
        modifier = modifier,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LocalAccentColor.current,
            cursorColor = LocalAccentColor.current
        )
    )
}

@Composable
private fun MacroColumn(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = color.copy(alpha = 0.7f))
    }
}
