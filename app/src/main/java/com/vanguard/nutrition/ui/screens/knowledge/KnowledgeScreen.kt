package com.vanguard.nutrition.ui.screens.knowledge

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vanguard.nutrition.data.model.KnowledgeCategory
import com.vanguard.nutrition.ui.components.*
import com.vanguard.nutrition.ui.theme.*

@Composable
fun KnowledgeScreen(
    onNavigateToTopic: (String) -> Unit = {},
    viewModel: KnowledgeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val accent = LocalAccentColor.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Spacing.L, vertical = Spacing.M),
        verticalArrangement = Arrangement.spacedBy(Spacing.M)
    ) {
        // Header
        item {
            Text(
                text = "WISSEN",
                style = MaterialTheme.typography.displaySmall.copy(letterSpacing = 4.sp),
                color = accent
            )
            Text(
                text = "Auf Basis neuester wissenschaftlicher Studien",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Overall progress
        item {
            PremiumCard(hasGlow = state.overallProgress >= 1f) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("GESAMTFORTSCHRITT", style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp), color = accent)
                        Spacer(modifier = Modifier.height(Spacing.XS))
                        Text(
                            text = "${(state.overallProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            "${state.completedTopics} / ${state.totalTopics} Module",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    CircularProgressIndicator(
                        progress = { state.overallProgress },
                        modifier = Modifier.size(64.dp),
                        strokeWidth = 6.dp,
                        color = accent,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        // Categories
        state.categories.forEach { category ->
            item {
                SectionHeader(
                    title = category.name,
                    color = accent
                )
            }

            items(category.topics) { topic ->
                KnowledgeTopicCard(
                    title = topic.title,
                    description = topic.summary,
                    progress = if (topic.isCompleted) 1f else 0f,
                    icon = getCategoryIcon(category.id),
                    isCompleted = topic.isCompleted,
                    onClick = { onNavigateToTopic(topic.id) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(Spacing.Nav)) }
    }
}

private fun getCategoryIcon(categoryId: String): ImageVector = when (categoryId) {
    "basics" -> Icons.Default.School
    "macros" -> Icons.Default.PieChart
    "micros" -> Icons.Default.Biotech
    "timing" -> Icons.Default.Schedule
    "supplements" -> Icons.Default.Medication
    "gut_health" -> Icons.Default.Spa
    "myths" -> Icons.Default.Psychology
    "advanced" -> Icons.Default.Science
    else -> Icons.Default.MenuBook
}
