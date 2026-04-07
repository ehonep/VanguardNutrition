package com.vanguard.nutrition.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vanguard.nutrition.ui.components.*
import com.vanguard.nutrition.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val accent = LocalAccentColor.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.L)
    ) {
        Spacer(modifier = Modifier.height(Spacing.M))

        // Header
        Row(modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.Default.ArrowBack, "Zurück", tint = MaterialTheme.colorScheme.onBackground)
            }
            Spacer(modifier = Modifier.width(Spacing.S))
            Text(
                text = "EINSTELLUNGEN",
                style = MaterialTheme.typography.displaySmall.copy(letterSpacing = 4.sp),
                color = accent
            )
        }

        Spacer(modifier = Modifier.height(Spacing.L))

        // ═══════════════════════════════════════════════════════
        // PROFILE
        // ═══════════════════════════════════════════════════════
        SectionHeader(title = "Profil")
        PremiumCard {
            SettingsRow("Name", state.userName)
            SettingsRow("Alter", "${state.age} Jahre")
            SettingsRow("Grösse", "${state.heightCm.toInt()} cm")
            SettingsRow("Gewicht", "${state.weightKg} kg")
            SettingsRow("Ziel", state.goalName)
            SettingsRow("Aktivität", state.activityName)
            SettingsRow("Kalorien-Ziel", "${state.targetCalories} kcal")
        }

        Spacer(modifier = Modifier.height(Spacing.L))

        // ═══════════════════════════════════════════════════════
        // APPEARANCE
        // ═══════════════════════════════════════════════════════
        SectionHeader(title = "Erscheinungsbild")
        PremiumCard {
            Text(
                text = "AKZENTFARBE",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                color = accent
            )
            Spacer(modifier = Modifier.height(Spacing.M))
            AccentColorSelector(
                selectedColor = accent,
                onColorSelected = { viewModel.setAccentColor(it) }
            )
            Spacer(modifier = Modifier.height(Spacing.L))
            ToggleRow(
                label = "Dunkles Design",
                checked = state.darkTheme,
                onCheckedChange = { viewModel.setDarkTheme(it) }
            )
        }

        Spacer(modifier = Modifier.height(Spacing.L))

        // ═══════════════════════════════════════════════════════
        // NOTIFICATIONS
        // ═══════════════════════════════════════════════════════
        SectionHeader(title = "Benachrichtigungen")
        PremiumCard {
            ToggleRow("Mahlzeit-Erinnerungen", state.mealReminders) { viewModel.setMealReminders(it) }
            ToggleRow("Wasser-Erinnerungen", state.waterReminders) { viewModel.setWaterReminders(it) }
            ToggleRow("Wöchentliches Review", state.weeklyReview) { viewModel.setWeeklyReview(it) }
        }

        Spacer(modifier = Modifier.height(Spacing.L))

        // ═══════════════════════════════════════════════════════
        // INTEGRATIONS
        // ═══════════════════════════════════════════════════════
        SectionHeader(title = "Verbindungen")
        PremiumCard {
            IntegrationRow("Apple Health / Health Connect", state.healthConnected)
            IntegrationRow("Vanguard Prime (Routinen)", state.primeConnected)
            IntegrationRow("Hypertrophy App (Training)", state.hypertrophyConnected)
        }

        Spacer(modifier = Modifier.height(Spacing.L))

        // ═══════════════════════════════════════════════════════
        // LANGUAGE
        // ═══════════════════════════════════════════════════════
        SectionHeader(title = "Sprache")
        PremiumCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("de" to "Deutsch", "en" to "English").forEach { (code, name) ->
                    Surface(
                        onClick = { viewModel.setLanguage(code) },
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(Radius.M),
                        color = if (state.language == code) accent else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (state.language == code) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = Spacing.L, vertical = Spacing.M)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.L))

        // ═══════════════════════════════════════════════════════
        // DATA
        // ═══════════════════════════════════════════════════════
        SectionHeader(title = "Daten")
        PremiumCard {
            ActionRow("Backup erstellen", Icons.Default.CloudUpload) { viewModel.createBackup() }
            ActionRow("Backup wiederherstellen", Icons.Default.CloudDownload) { viewModel.restoreBackup() }
            ActionRow("CSV exportieren", Icons.Default.FileDownload) { viewModel.exportCSV() }
        }

        Spacer(modifier = Modifier.height(Spacing.L))

        // App info
        Text(
            text = "Vanguard Nutrition v1.0.0",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Science-backed. AI-powered.",
            style = MaterialTheme.typography.labelSmall,
            color = accent
        )

        Spacer(modifier = Modifier.height(Spacing.Nav + Spacing.L))
    }
}

@Composable
private fun SettingsRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.XS),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun IntegrationRow(name: String, isConnected: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.S),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Text(name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
        Text(
            text = if (isConnected) "Verbunden" else "Nicht verbunden",
            style = MaterialTheme.typography.labelSmall,
            color = if (isConnected) NutritionColors.SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ActionRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    val accent = LocalAccentColor.current
    Surface(
        onClick = onClick,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Spacing.M),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(Spacing.M))
            Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
        }
    }
}
