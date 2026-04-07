package com.vanguard.nutrition.ui.screens.topicdetail

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vanguard.nutrition.ui.components.*
import com.vanguard.nutrition.ui.theme.*

// ═══════════════════════════════════════════════════════════════
// TOPIC DETAIL SCREEN
// ═══════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicDetailScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: TopicDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val accent = LocalAccentColor.current
    val topic = state.topic

    if (topic == null) {
        // Loading or topic not found
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = accent)
        }
        return
    }

    val isCompleted = state.isCompleted
    val difficultyInfo = parseDifficulty(topic.difficulty)
    val contentSections = parseMarkdownContent(topic.content)

    val buttonColor by animateColorAsState(
        targetValue = if (isCompleted) NutritionColors.SuccessGreen else accent,
        animationSpec = tween(400),
        label = "buttonColor"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Spacing.L, vertical = Spacing.M),
        verticalArrangement = Arrangement.spacedBy(Spacing.M)
    ) {
        // ═══════════════════════════════════════════════════════
        // TOP BAR
        // ═══════════════════════════════════════════════════════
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
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Zurueck",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                if (isCompleted) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = NutritionColors.SuccessGreen,
                            modifier = Modifier.size(IconSize.S)
                        )
                        Spacer(modifier = Modifier.width(Spacing.XS))
                        Text(
                            text = "Gelesen",
                            style = MaterialTheme.typography.labelMedium,
                            color = NutritionColors.SuccessGreen
                        )
                    }
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // DIFFICULTY BADGE + TITLE
        // ═══════════════════════════════════════════════════════
        item {
            DifficultyBadge(
                label = difficultyInfo.first,
                color = difficultyInfo.second
            )
            Spacer(modifier = Modifier.height(Spacing.S))
            Text(
                text = topic.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(Spacing.XS))
            Text(
                text = topic.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ═══════════════════════════════════════════════════════
        // ARTICLE CONTENT SECTIONS
        // ═══════════════════════════════════════════════════════
        items(contentSections) { section ->
            when (section) {
                is ContentBlock.Heading -> {
                    Text(
                        text = section.text,
                        style = MaterialTheme.typography.headlineSmall,
                        color = accent,
                        modifier = Modifier.padding(top = Spacing.S)
                    )
                }

                is ContentBlock.Paragraph -> {
                    PremiumCard {
                        RichText(
                            text = section.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                is ContentBlock.BulletList -> {
                    PremiumCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(Radius.M))
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                )
                                .padding(Spacing.M)
                        ) {
                            section.items.forEach { item ->
                                Row(
                                    modifier = Modifier.padding(vertical = Spacing.XS),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 10.dp)
                                            .size(6.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(accent)
                                    )
                                    Spacer(modifier = Modifier.width(Spacing.M))
                                    RichText(
                                        text = item,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // STUDIEN SECTION
        // ═══════════════════════════════════════════════════════
        if (topic.studyRefs.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Studien",
                    color = NutritionColors.InfoBlue
                )
            }

            item {
                PremiumCard(glowColor = NutritionColors.InfoBlue) {
                    topic.studyRefs.forEachIndexed { index, ref ->
                        if (index > 0) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline.copy(
                                    alpha = Alpha.Subtle
                                ),
                                modifier = Modifier.padding(vertical = Spacing.S)
                            )
                        }
                        StudyReferenceItem(reference = ref, index = index + 1)
                    }
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // MARK AS COMPLETED BUTTON
        // ═══════════════════════════════════════════════════════
        item {
            Spacer(modifier = Modifier.height(Spacing.S))
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (!isCompleted) {
                        viewModel.markAsCompleted()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(Radius.L),
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor,
                    contentColor = Color.Black
                ),
                enabled = !isCompleted
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.MenuBook,
                    contentDescription = null,
                    modifier = Modifier.size(IconSize.M)
                )
                Spacer(modifier = Modifier.width(Spacing.S))
                Text(
                    text = if (isCompleted) "ALS GELESEN MARKIERT" else "ALS GELESEN MARKIEREN",
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp)
                )
            }
        }

        // Bottom spacing for nav bar
        item { Spacer(modifier = Modifier.height(Spacing.Nav)) }
    }
}

// ═══════════════════════════════════════════════════════════════
// DIFFICULTY BADGE
// ═══════════════════════════════════════════════════════════════

@Composable
private fun DifficultyBadge(
    label: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(Radius.Full))
            .background(color.copy(alpha = Alpha.Subtle))
            .padding(horizontal = Spacing.M, vertical = Spacing.XS)
    ) {
        Icon(
            imageVector = when {
                label.contains("Anfänger", ignoreCase = true) -> Icons.Default.School
                label.contains("Fortgeschritten", ignoreCase = true) -> Icons.Default.TrendingUp
                else -> Icons.Default.Science
            },
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(IconSize.S)
        )
        Spacer(modifier = Modifier.width(Spacing.XS))
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp),
            color = color
        )
    }
}

// ═══════════════════════════════════════════════════════════════
// STUDY REFERENCE ITEM
// ═══════════════════════════════════════════════════════════════

@Composable
private fun StudyReferenceItem(reference: String, index: Int) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "[$index]",
            style = MaterialTheme.typography.labelMedium,
            color = NutritionColors.InfoBlue,
            modifier = Modifier.width(28.dp)
        )
        Text(
            text = reference,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

// ═══════════════════════════════════════════════════════════════
// RICH TEXT — Renders **bold** within text
// ═══════════════════════════════════════════════════════════════

@Composable
private fun RichText(
    text: String,
    style: androidx.compose.ui.text.TextStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    val annotated = remember(text) {
        buildAnnotatedString {
            var remaining = text
            while (remaining.isNotEmpty()) {
                val boldStart = remaining.indexOf("**")
                if (boldStart == -1) {
                    append(remaining)
                    break
                }
                // Text before bold
                append(remaining.substring(0, boldStart))
                remaining = remaining.substring(boldStart + 2)

                val boldEnd = remaining.indexOf("**")
                if (boldEnd == -1) {
                    // No closing bold, just append rest
                    append("**")
                    append(remaining)
                    break
                }
                // Bold text
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(remaining.substring(0, boldEnd))
                }
                remaining = remaining.substring(boldEnd + 2)
            }
        }
    }
    Text(
        text = annotated,
        style = style,
        color = color,
        modifier = modifier
    )
}

// ═══════════════════════════════════════════════════════════════
// CONTENT PARSING — Markdown-light parser
// ═══════════════════════════════════════════════════════════════

private sealed class ContentBlock {
    data class Heading(val text: String) : ContentBlock()
    data class Paragraph(val text: String) : ContentBlock()
    data class BulletList(val items: List<String>) : ContentBlock()
}

private fun parseMarkdownContent(content: String): List<ContentBlock> {
    val blocks = mutableListOf<ContentBlock>()
    val lines = content.split("\n")
    val bulletBuffer = mutableListOf<String>()

    fun flushBullets() {
        if (bulletBuffer.isNotEmpty()) {
            blocks.add(ContentBlock.BulletList(bulletBuffer.toList()))
            bulletBuffer.clear()
        }
    }

    var i = 0
    while (i < lines.size) {
        val line = lines[i].trim()
        when {
            line.isEmpty() -> {
                flushBullets()
                i++
            }

            line.startsWith("## ") -> {
                flushBullets()
                blocks.add(ContentBlock.Heading(line.removePrefix("## ").trim()))
                i++
            }

            line.startsWith("• ") || line.startsWith("- ") -> {
                val bulletText = line.removePrefix("• ").removePrefix("- ").trim()
                bulletBuffer.add(bulletText)
                i++
            }

            else -> {
                flushBullets()
                // Collect consecutive non-empty, non-special lines as one paragraph
                val paragraphLines = mutableListOf<String>()
                while (i < lines.size) {
                    val pLine = lines[i].trim()
                    if (pLine.isEmpty() || pLine.startsWith("## ") ||
                        pLine.startsWith("• ") || pLine.startsWith("- ")
                    ) {
                        break
                    }
                    paragraphLines.add(pLine)
                    i++
                }
                if (paragraphLines.isNotEmpty()) {
                    blocks.add(ContentBlock.Paragraph(paragraphLines.joinToString(" ")))
                }
            }
        }
    }
    flushBullets()
    return blocks
}

// ═══════════════════════════════════════════════════════════════
// DIFFICULTY PARSER
// ═══════════════════════════════════════════════════════════════

private fun parseDifficulty(difficulty: String): Pair<String, Color> = when (difficulty) {
    "beginner" -> "Anfänger" to Color(0xFF06D6A0)
    "intermediate" -> "Fortgeschritten" to Color(0xFFF59E0B)
    "advanced" -> "Experte" to Color(0xFFE94560)
    else -> "Anfänger" to Color(0xFF06D6A0)
}
