package com.vanguard.nutrition.ui.screens.situationalhelp

import androidx.compose.animation.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vanguard.nutrition.ui.components.*
import com.vanguard.nutrition.ui.theme.*

// ═══════════════════════════════════════════════════════════════
// DATA MODELS
// ═══════════════════════════════════════════════════════════════

data class SituationAdvice(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val advice: String,
    val recommendations: List<String>,
    val avoid: List<String>,
    val macroAdjustment: String
)

// ═══════════════════════════════════════════════════════════════
// ADVICE DATA
// ═══════════════════════════════════════════════════════════════

private fun situationData() = listOf(
    SituationAdvice(
        id = "invited",
        title = "Eingeladen zum Essen",
        icon = Icons.Default.Groups,
        color = Color(0xFF06D6A0),
        advice = "Soziale Events sind wichtig — stress dich nicht wegen perfekter Makros. Iss vorher eine proteinreiche Kleinigkeit, damit du nicht ausgehungert ankommst. Wähle am Buffet zuerst Protein und Gemüse, dann Beilagen. Ein Dessert ist absolut okay — geniesse es bewusst.",
        recommendations = listOf(
            "Vorher: Magerquark oder Proteinshake",
            "Salat als Vorspeise wählen",
            "Grilliertes Fleisch oder Fisch bevorzugen",
            "Wasser zwischen den Gängen trinken",
            "Kleine Portion Dessert — langsam essen"
        ),
        avoid = listOf(
            "Nicht hungrig ankommen",
            "Paniertes und Frittiertes meiden",
            "Keinen Brotkorb als Vorspeise",
            "Alkohol auf 1–2 Gläser limitieren"
        ),
        macroAdjustment = "Mittagessen leichter halten: −300 kcal, mehr Protein (+20g). Abend flexibel geniessen."
    ),
    SituationAdvice(
        id = "restaurant",
        title = "Restaurant",
        icon = Icons.Default.Restaurant,
        color = Color(0xFFF59E0B),
        advice = "Restaurants kochen oft mit mehr Fett und grösseren Portionen. Studien zeigen, dass Restaurantmahlzeiten durchschnittlich 200–300 kcal mehr enthalten als erwartet. Bestelle smart: Frage nach Zubereitungsart und bitte um Saucen separat.",
        recommendations = listOf(
            "Gegrilltes statt Gebratenes bestellen",
            "Sauce separat — selbst dosieren",
            "Gemüse als Beilage statt Pommes",
            "Vorspeise: Suppe oder Salat",
            "Wasser statt Softdrinks"
        ),
        avoid = listOf(
            "Vorsicht bei «knusprig» = frittiert",
            "Rahmig/cremig = viel Fett",
            "Brot mit Butter vor dem Essen",
            "All-you-can-eat wenn möglich vermeiden"
        ),
        macroAdjustment = "Plane +200 kcal ein. Vormittags Protein-Focus (Eier, Quark), Kohlenhydrate sparen für Restaurant."
    ),
    SituationAdvice(
        id = "travel",
        title = "Unterwegs / Reise",
        icon = Icons.Default.Flight,
        color = Color(0xFF3B82F6),
        advice = "Unterwegs ist Vorbereitung alles. Packe proteinreiche Snacks ein und plane Tankstellen-Stops mit Bedacht. Flughäfen und Bahnhöfe haben zunehmend gesündere Optionen. Hydration ist besonders bei Flugreisen kritisch — die Kabinenluft dehydriert.",
        recommendations = listOf(
            "Proteinriegel & Nüsse einpacken",
            "Hartgekochte Eier vorbereiten",
            "Beef Jerky als Notfall-Protein",
            "Obst: Äpfel & Bananen reisen gut",
            "Refillbare Wasserflasche mitnehmen"
        ),
        avoid = listOf(
            "Tankstellen-Snacks (Chips, Süsses)",
            "Fast-Food am Flughafen",
            "Softdrinks im Flugzeug",
            "Alkohol auf Reisen — dehydriert extra"
        ),
        macroAdjustment = "Flexible Makros: Focus auf Protein (min. 1.6g/kg). Kohlenhydrate & Fett situativ anpassen."
    ),
    SituationAdvice(
        id = "cheat",
        title = "Cheat Day",
        icon = Icons.Default.Celebration,
        color = Color(0xFFE94560),
        advice = "Geplante Refeeds sind wissenschaftlich sinnvoll: Sie boosten Leptin, regulieren Schilddrüsenhormone und helfen mental. Ein Cheat Day ist KEIN Versagen — er ist Strategie. Fokus auf Kohlenhydrate statt Fett für maximalen hormonellen Effekt.",
        recommendations = listOf(
            "Kohlenhydrat-fokussiert essen (Pasta, Reis, Brot)",
            "Protein weiterhin hoch halten",
            "Lieblingsessen bewusst geniessen",
            "Vorher und nachher normal essen",
            "Training am gleichen Tag = bessere Verwertung"
        ),
        avoid = listOf(
            "Nicht in Binge-Eating verfallen",
            "Nicht 2 Tage daraus machen",
            "Keine Schuldgefühle — ist geplant!",
            "Am nächsten Tag nicht kompensieren/fasten"
        ),
        macroAdjustment = "Protein: Normal (min. 2g/kg). Kohlenhydrate: +100-150g. Fett: Normal halten. Kalorien: +500–800 kcal OK."
    ),
    SituationAdvice(
        id = "no_time",
        title = "Keine Zeit zum Kochen",
        icon = Icons.Default.Timer,
        color = Color(0xFFFF6B35),
        advice = "Meal-Prep ist die Lösung, aber wenn das nicht geht: Es gibt schnelle, hochwertige Optionen. 5-Minuten-Mahlzeiten können trotzdem makro-konform sein. Investiere 10 Minuten am Sonntagabend, um die Woche zu planen.",
        recommendations = listOf(
            "Griechischer Joghurt + Haferflocken + Beeren",
            "Dose Thunfisch + Vollkornbrot + Tomaten",
            "Tiefkühl-Gemüse + Fertig-Reis + Poulet",
            "Proteinshake + Banane + Nüsse",
            "Rührei (3 Min) + Avocado + Toast"
        ),
        avoid = listOf(
            "Fertigpizza als Standard-Lösung",
            "Döner/Kebab bei jedem «keine Zeit»",
            "Nur Snacks statt Mahlzeiten",
            "Mahlzeiten komplett auslassen"
        ),
        macroAdjustment = "Priorität: Protein sicherstellen. 30g pro Mahlzeit Minimum. Rest flexibel."
    ),
    SituationAdvice(
        id = "sick",
        title = "Krank / Erkältet",
        icon = Icons.Default.LocalHospital,
        color = Color(0xFF00B4D8),
        advice = "Bei Krankheit braucht der Körper Energie zur Heilung. Kalorienbedarf steigt bei Fieber um 7% pro Grad. Protein ist essentiell für Immunzellen. Nicht hungern — aber auch nicht zwingen. Vitamin C, Zink und Flüssigkeit sind jetzt prioritär.",
        recommendations = listOf(
            "Hühnersuppe (anti-entzündlich, wissenschaftlich belegt)",
            "Ingwer-Zitronen-Tee mit Honig",
            "Leichtes Protein: Eier, Joghurt, Poulet",
            "Vitamin-C-reich: Orangen, Peperoni, Kiwi",
            "Zink: Kürbiskerne, Linsen, Rindfleisch"
        ),
        avoid = listOf(
            "Milchprodukte bei Verschleimung",
            "Schweres, fettiges Essen",
            "Alkohol — schwächt Immunsystem",
            "Training — Körper braucht Ruhe"
        ),
        macroAdjustment = "Kalorien: Maintenance oder leichter Überschuss. Protein: 2g/kg beibehalten. Kein Defizit bei Krankheit!"
    ),
    SituationAdvice(
        id = "late_night",
        title = "Late Night Hunger",
        icon = Icons.Default.NightsStay,
        color = Color(0xFF6366F1),
        advice = "Spätes Essen ist NICHT per se schlecht — aktuelle Forschung widerlegt den Mythos. Entscheidend ist die Gesamtbilanz, nicht die Uhrzeit. Casein-reiches Protein vor dem Schlafen kann sogar die Regeneration fördern. Vermeide nur grosse, fettige Mahlzeiten.",
        recommendations = listOf(
            "Magerquark (Casein = langsames Protein)",
            "Hüttenkäse mit Beeren",
            "Proteinpudding",
            "Kleine Handvoll Mandeln (20g)",
            "Kamillentee zur Beruhigung"
        ),
        avoid = listOf(
            "Grosse Kohlenhydrat-Mengen",
            "Fettiges Fast-Food",
            "Koffein nach 18 Uhr",
            "Süssigkeiten — Blutzucker-Achterbahn"
        ),
        macroAdjustment = "Max 200–300 kcal. Focus: 20–30g Casein-Protein. Wenig Kohlenhydrate, wenig Fett."
    ),
    SituationAdvice(
        id = "missed_training",
        title = "Training verpasst",
        icon = Icons.Default.FitnessCenter,
        color = Color(0xFFEC4899),
        advice = "Ein verpasstes Training ist kein Grund, die Ernährung zu ändern. Dein Körper regeneriert und baut auch an Ruhetagen. Reduziere Kohlenhydrate leicht, da der Energiebedarf geringer ist, aber behalte Protein und Fett bei.",
        recommendations = listOf(
            "Protein gleich hoch lassen (2g/kg)",
            "Kohlenhydrate um 30–50g reduzieren",
            "Mehr Gemüse für Sättigung",
            "Spaziergang statt komplett inaktiv",
            "Extra Wasser trinken"
        ),
        avoid = listOf(
            "Kein radikales Kaloriendefizit",
            "Kein Kompensations-Training am nächsten Tag",
            "Nicht «Weil ich nicht trainiert habe»-Mentalität",
            "Keine Schuldgefühle — Rest Days sind wichtig"
        ),
        macroAdjustment = "Kalorien: −200 bis −300 kcal. Kohlenhydrate: −30g. Protein & Fett: Unverändert."
    )
)

// ═══════════════════════════════════════════════════════════════
// SCREEN
// ═══════════════════════════════════════════════════════════════

@Composable
fun SituationalHelpScreen(
    onNavigateBack: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val accent = LocalAccentColor.current

    val situations = remember { situationData() }
    var selectedSituationId by remember { mutableStateOf<String?>(null) }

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
                        text = "ERNÄHRUNGS-HILFE",
                        style = MaterialTheme.typography.displaySmall.copy(letterSpacing = 4.sp),
                        color = accent
                    )
                    Text(
                        text = "Situationsbasierte Empfehlungen",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // SITUATION GRID (2 columns)
        // ═══════════════════════════════════════════════════════
        item {
            SectionHeader(title = "Wähle deine Situation")
        }

        // Render pairs of situations as rows
        val rows = situations.chunked(2)
        items(rows) { rowPair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.M)
            ) {
                rowPair.forEach { situation ->
                    SituationGridCard(
                        situation = situation,
                        isSelected = selectedSituationId == situation.id,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            selectedSituationId = if (selectedSituationId == situation.id) null else situation.id
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                // If odd number, add spacer for alignment
                if (rowPair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // EXPANDED ADVICE SECTION
        // ═══════════════════════════════════════════════════════
        selectedSituationId?.let { selectedId ->
            val situation = situations.find { it.id == selectedId } ?: return@let

            item {
                SectionHeader(title = situation.title, color = situation.color)
            }

            // Main advice
            item {
                PremiumCard(glowColor = situation.color, hasGlow = true) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = situation.color,
                            modifier = Modifier.size(IconSize.M)
                        )
                        Spacer(modifier = Modifier.width(Spacing.M))
                        Text(
                            text = situation.advice,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            // Recommendations
            item {
                PremiumCard(glowColor = NutritionColors.SuccessGreen) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.ThumbUp,
                            contentDescription = null,
                            tint = NutritionColors.SuccessGreen,
                            modifier = Modifier.size(IconSize.M)
                        )
                        Spacer(modifier = Modifier.width(Spacing.S))
                        Text(
                            text = "EMPFEHLUNGEN",
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                            color = NutritionColors.SuccessGreen
                        )
                    }
                    Spacer(modifier = Modifier.height(Spacing.M))
                    situation.recommendations.forEach { rec ->
                        Row(
                            modifier = Modifier.padding(vertical = Spacing.XS),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "✓",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NutritionColors.SuccessGreen
                            )
                            Spacer(modifier = Modifier.width(Spacing.S))
                            Text(
                                text = rec,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            // What to avoid
            item {
                PremiumCard(glowColor = NutritionColors.ErrorRed) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Block,
                            contentDescription = null,
                            tint = NutritionColors.ErrorRed,
                            modifier = Modifier.size(IconSize.M)
                        )
                        Spacer(modifier = Modifier.width(Spacing.S))
                        Text(
                            text = "WAS VERMEIDEN",
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                            color = NutritionColors.ErrorRed
                        )
                    }
                    Spacer(modifier = Modifier.height(Spacing.M))
                    situation.avoid.forEach { item ->
                        Row(
                            modifier = Modifier.padding(vertical = Spacing.XS),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "✗",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NutritionColors.ErrorRed
                            )
                            Spacer(modifier = Modifier.width(Spacing.S))
                            Text(
                                text = item,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            // Macro adjustment
            item {
                PremiumCard(glowColor = accent, hasGlow = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Tune,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(IconSize.M)
                        )
                        Spacer(modifier = Modifier.width(Spacing.S))
                        Text(
                            text = "MAKRO-ANPASSUNG",
                            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.sp),
                            color = accent
                        )
                    }
                    Spacer(modifier = Modifier.height(Spacing.M))
                    Text(
                        text = situation.macroAdjustment,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Bottom spacing
        item { Spacer(modifier = Modifier.height(Spacing.Nav)) }
    }
}

// ═══════════════════════════════════════════════════════════════
// GRID CARD
// ═══════════════════════════════════════════════════════════════

@Composable
private fun SituationGridCard(
    situation: SituationAdvice,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PremiumCard(
        modifier = modifier.clickable(onClick = onClick),
        glowColor = situation.color,
        hasGlow = isSelected
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Spacing.S)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(Radius.M))
                    .background(situation.color.copy(alpha = if (isSelected) Alpha.Medium else Alpha.Subtle)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = situation.icon,
                    contentDescription = situation.title,
                    tint = situation.color,
                    modifier = Modifier.size(IconSize.M)
                )
            }
            Spacer(modifier = Modifier.height(Spacing.S))
            Text(
                text = situation.title,
                style = MaterialTheme.typography.labelMedium,
                color = if (isSelected) situation.color else MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
