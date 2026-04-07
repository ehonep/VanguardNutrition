package com.vanguard.nutrition.ui.screens.grocerylist

import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vanguard.nutrition.data.model.GroceryItem
import com.vanguard.nutrition.ui.components.*
import com.vanguard.nutrition.ui.theme.*

// ═══════════════════════════════════════════════════════════════
// CATEGORY DISPLAY CONFIG
// ═══════════════════════════════════════════════════════════════

private data class CategoryStyle(
    val displayName: String,
    val icon: ImageVector,
    val color: Color
)

private val categoryStyles = mapOf(
    "Gemüse & Obst" to CategoryStyle("Gemüse & Obst", Icons.Default.Eco, Color(0xFF06D6A0)),
    "Fleisch & Fisch" to CategoryStyle("Fleisch & Fisch", Icons.Default.SetMeal, Color(0xFFE94560)),
    "Milchprodukte" to CategoryStyle("Milchprodukte", Icons.Default.Icecream, Color(0xFF00B4D8)),
    "Getreide & Hülsenfrüchte" to CategoryStyle("Getreide & Hülsenfrüchte", Icons.Default.Grain, Color(0xFFF59E0B)),
    "Gewürze & Öle" to CategoryStyle("Gewürze & Öle", Icons.Default.Spa, Color(0xFFA855F7)),
    "Sonstiges" to CategoryStyle("Sonstiges", Icons.Default.ShoppingBag, Color(0xFF8E8E9D))
)

private fun getCategoryStyle(category: String): CategoryStyle {
    return categoryStyles[category] ?: CategoryStyle(category, Icons.Default.ShoppingBag, Color(0xFF8E8E9D))
}

private val categorySortOrder = listOf(
    "Gemüse & Obst", "Fleisch & Fisch", "Milchprodukte",
    "Getreide & Hülsenfrüchte", "Gewürze & Öle", "Sonstiges"
)

// ═══════════════════════════════════════════════════════════════
// SCREEN
// ═══════════════════════════════════════════════════════════════

@Composable
fun GroceryListScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: GroceryListViewModel = hiltViewModel()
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

    val items = state.items

    // Group items: unchecked first, then checked — both grouped by category
    val uncheckedByCategory = items
        .filter { !it.isChecked }
        .groupBy { it.category }
        .toSortedMap(compareBy { categorySortOrder.indexOf(it).let { i -> if (i == -1) 999 else i } })

    val checkedByCategory = items
        .filter { it.isChecked }
        .groupBy { it.category }
        .toSortedMap(compareBy { categorySortOrder.indexOf(it).let { i -> if (i == -1) 999 else i } })

    val boughtCount = items.count { it.isChecked }
    val totalCount = items.size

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
                        text = "EINKAUFSLISTE",
                        style = MaterialTheme.typography.displaySmall.copy(letterSpacing = 4.sp),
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
        // PROGRESS OVERVIEW
        // ═══════════════════════════════════════════════════════
        item {
            PremiumCard(hasGlow = boughtCount == totalCount && totalCount > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "FORTSCHRITT",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                            color = accent
                        )
                        Spacer(modifier = Modifier.height(Spacing.XS))
                        Text(
                            text = "$boughtCount / $totalCount",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Artikel eingekauft",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    CircularProgressIndicator(
                        progress = { if (totalCount > 0) boughtCount.toFloat() / totalCount else 0f },
                        modifier = Modifier.size(56.dp),
                        strokeWidth = 5.dp,
                        color = if (boughtCount == totalCount && totalCount > 0) NutritionColors.SuccessGreen else accent,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // ACTION BUTTONS
        // ═══════════════════════════════════════════════════════
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.M)
            ) {
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.generateFromMealPlan()
                    },
                    enabled = !state.isGenerating,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(Radius.L),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        accent.copy(alpha = Alpha.Border)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = accent)
                ) {
                    if (state.isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(IconSize.S),
                            strokeWidth = 2.dp,
                            color = accent
                        )
                    } else {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(IconSize.S)
                        )
                    }
                    Spacer(modifier = Modifier.width(Spacing.XS))
                    Text(
                        text = "AUS PLAN",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp)
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.clearList()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(Radius.L),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        NutritionColors.ErrorRed.copy(alpha = Alpha.Border)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = NutritionColors.ErrorRed
                    )
                ) {
                    Icon(
                        Icons.Default.DeleteSweep,
                        contentDescription = null,
                        modifier = Modifier.size(IconSize.S)
                    )
                    Spacer(modifier = Modifier.width(Spacing.XS))
                    Text(
                        text = "LEEREN",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp)
                    )
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // EMPTY STATE
        // ═══════════════════════════════════════════════════════
        if (items.isEmpty() && !state.isGenerating) {
            item {
                PremiumCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(Modifier.height(Spacing.L))
                        Icon(
                            Icons.Default.ShoppingCart,
                            null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = Alpha.Medium),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(Spacing.M))
                        Text(
                            "Keine Artikel",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(Spacing.XS))
                        Text(
                            "Generiere eine Liste aus deinem Wochenplan",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = Alpha.Medium)
                        )
                        Spacer(Modifier.height(Spacing.L))
                    }
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // UNCHECKED ITEMS BY CATEGORY
        // ═══════════════════════════════════════════════════════
        uncheckedByCategory.forEach { (category, categoryItems) ->
            val style = getCategoryStyle(category)
            item {
                SectionHeader(title = style.displayName, color = style.color)
            }
            item {
                PremiumCard(glowColor = style.color) {
                    categoryItems.forEachIndexed { index, item ->
                        if (index > 0) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = Alpha.Subtle),
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                        GroceryItemRow(
                            item = item,
                            onToggle = { toggled ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.toggleItem(toggled)
                            }
                        )
                    }
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // CHECKED ITEMS (strikethrough, grouped)
        // ═══════════════════════════════════════════════════════
        if (checkedByCategory.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Eingekauft",
                    color = NutritionColors.SuccessGreen
                )
            }

            checkedByCategory.forEach { (category, categoryItems) ->
                val style = getCategoryStyle(category)
                item {
                    PremiumCard(
                        glowColor = NutritionColors.SuccessGreen,
                        hasGlow = false
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = Spacing.XS)
                        ) {
                            Icon(
                                imageVector = style.icon,
                                contentDescription = null,
                                tint = style.color.copy(alpha = Alpha.Medium),
                                modifier = Modifier.size(IconSize.S)
                            )
                            Spacer(modifier = Modifier.width(Spacing.S))
                            Text(
                                text = style.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        categoryItems.forEachIndexed { index, item ->
                            if (index > 0) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = Alpha.Subtle),
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                            GroceryItemRow(
                                item = item,
                                onToggle = { toggled ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.toggleItem(toggled)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Bottom spacing
        item { Spacer(modifier = Modifier.height(Spacing.Nav)) }
    }
}

// ═══════════════════════════════════════════════════════════════
// GROCERY ITEM ROW
// ═══════════════════════════════════════════════════════════════

@Composable
private fun GroceryItemRow(
    item: GroceryItem,
    onToggle: (GroceryItem) -> Unit
) {
    val accent = LocalAccentColor.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(item) }
            .padding(vertical = Spacing.S),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Checkbox(
                checked = item.isChecked,
                onCheckedChange = { onToggle(item) },
                colors = CheckboxDefaults.colors(
                    checkedColor = NutritionColors.SuccessGreen,
                    uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    checkmarkColor = Color.Black
                )
            )
            Spacer(modifier = Modifier.width(Spacing.S))
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyLarge.copy(
                    textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (item.isChecked)
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = Alpha.Medium)
                else
                    MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = "${formatGroceryAmount(item.amount)} ${item.unit}",
            style = MaterialTheme.typography.titleSmall,
            color = if (item.isChecked)
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = Alpha.Medium)
            else
                accent
        )
    }
}

private fun formatGroceryAmount(amount: Float): String {
    return if (amount == amount.toInt().toFloat()) {
        amount.toInt().toString()
    } else {
        String.format("%.1f", amount)
    }
}
