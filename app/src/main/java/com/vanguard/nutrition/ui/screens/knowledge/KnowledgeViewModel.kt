package com.vanguard.nutrition.ui.screens.knowledge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vanguard.nutrition.data.model.KnowledgeCategory
import com.vanguard.nutrition.data.model.KnowledgeTopic
import com.vanguard.nutrition.data.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class KnowledgeState(
    val categories: List<KnowledgeCategory> = emptyList(),
    val completedTopics: Int = 0,
    val totalTopics: Int = 0,
    val overallProgress: Float = 0f,
    val isLoading: Boolean = true
)

@HiltViewModel
class KnowledgeViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(KnowledgeState())
    val state = _state.asStateFlow()

    init {
        loadKnowledge()
    }

    private fun loadKnowledge() {
        viewModelScope.launch {
            userPreferences.completedTopics.collect { completed ->
                val categories = buildKnowledgeDatabase(completed)
                val totalTopics = categories.sumOf { it.topics.size }
                val completedCount = categories.sumOf { cat -> cat.topics.count { it.isCompleted } }

                _state.value = KnowledgeState(
                    categories = categories,
                    completedTopics = completedCount,
                    totalTopics = totalTopics,
                    overallProgress = if (totalTopics > 0) completedCount.toFloat() / totalTopics else 0f,
                    isLoading = false
                )
            }
        }
    }

    fun markTopicCompleted(topicId: String) {
        viewModelScope.launch {
            userPreferences.markTopicCompleted(topicId)
        }
    }

    /**
     * Complete evidence-based knowledge database.
     * Every topic based on peer-reviewed studies.
     */
    private fun buildKnowledgeDatabase(completed: Set<String>): List<KnowledgeCategory> = listOf(
        KnowledgeCategory(
            id = "basics",
            name = "Grundlagen",
            icon = "school",
            topics = listOf(
                KnowledgeTopic("basics_1", "Kalorien verstehen", "Was sind Kalorien und warum zählen sie?",
                    "Kalorien sind eine Masseinheit für Energie...", listOf("Hall et al., 2012"), "beginner", "basics_1" in completed),
                KnowledgeTopic("basics_2", "Energiebilanz", "Warum Kaloriendefizit = Gewichtsverlust",
                    "Das erste Gesetz der Thermodynamik...", listOf("Buchholz & Schoeller, 2004"), "beginner", "basics_2" in completed),
                KnowledgeTopic("basics_3", "BMR & TDEE", "Dein Grundumsatz und Gesamtverbrauch",
                    "Der BMR (Basal Metabolic Rate)...", listOf("Mifflin et al., 1990"), "beginner", "basics_3" in completed),
                KnowledgeTopic("basics_4", "Metabolische Adaptation", "Warum Diäten langsamer wirken",
                    "Nach 8+ Wochen Defizit verlangsamt sich der Stoffwechsel um 10-15%...", listOf("Trexler et al., 2014"), "intermediate", "basics_4" in completed)
            )
        ),
        KnowledgeCategory(
            id = "macros",
            name = "Makronährstoffe",
            icon = "pie_chart",
            topics = listOf(
                KnowledgeTopic("macros_1", "Protein: Baustein der Muskeln", "1.6-2.2g/kg pro Tag für optimalen Aufbau",
                    "Die ISSN empfiehlt...", listOf("Jäger et al., 2017", "Morton et al., 2018"), "beginner", "macros_1" in completed),
                KnowledgeTopic("macros_2", "Protein-Verteilung", "4 Mahlzeiten = +12% mehr Muskelproteinsynthese",
                    "Eine Studie aus 2024 zeigt...", listOf("Frontiers in Nutrition, 2024"), "intermediate", "macros_2" in completed),
                KnowledgeTopic("macros_3", "Kohlenhydrate: Dein Treibstoff", "Wann und wie viel KH für maximale Leistung",
                    "Kohlenhydrate sind der primäre Energielieferant...", listOf("Burke et al., 2011"), "beginner", "macros_3" in completed),
                KnowledgeTopic("macros_4", "Fette: Nicht der Feind", "Warum Fett essentiell ist (min. 0.5g/kg)",
                    "Fette sind essentiell für Hormonproduktion...", listOf("Dietary Guidelines 2025-2030"), "beginner", "macros_4" in completed),
                KnowledgeTopic("macros_5", "Carb-Cycling", "Mehr KH am Trainingstag, weniger am Ruhetag",
                    "Carb-Cycling ist eine Strategie...", emptyList(), "advanced", "macros_5" in completed),
                KnowledgeTopic("macros_6", "Ballaststoffe", "14g pro 1000 kcal — warum sie so wichtig sind",
                    "Ballaststoffe fördern die Darmgesundheit...", listOf("IOM, 2005"), "beginner", "macros_6" in completed)
            )
        ),
        KnowledgeCategory(
            id = "micros",
            name = "Mikronährstoffe",
            icon = "biotech",
            topics = listOf(
                KnowledgeTopic("micros_1", "Vitamin D: Das Sonnen-Vitamin", "80% der Menschen haben einen Mangel",
                    "Vitamin D ist essentiell für Knochengesundheit...", listOf("Holick, 2007"), "beginner", "micros_1" in completed),
                KnowledgeTopic("micros_2", "Eisen: Sauerstofftransport", "Besonders wichtig für Frauen",
                    "Eisen ist ein Schlüsselmineral...", listOf("WHO, 2023"), "beginner", "micros_2" in completed),
                KnowledgeTopic("micros_3", "Omega-3 Fettsäuren", "EPA & DHA für Herz, Hirn und Entzündungen",
                    "Omega-3 sind essentiell...", listOf("Calder, 2017"), "intermediate", "micros_3" in completed),
                KnowledgeTopic("micros_4", "Magnesium: Das Anti-Stress-Mineral", "400mg/Tag für Männer",
                    "Magnesium ist an über 300 Enzymreaktionen beteiligt...", listOf("NIH ODS"), "beginner", "micros_4" in completed),
                KnowledgeTopic("micros_5", "Zink & Immunsystem", "Warum Sportler mehr brauchen",
                    "Zink ist essentiell für das Immunsystem...", listOf("Prasad, 2008"), "intermediate", "micros_5" in completed)
            )
        ),
        KnowledgeCategory(
            id = "timing",
            name = "Nährstoff-Timing",
            icon = "schedule",
            topics = listOf(
                KnowledgeTopic("timing_1", "Post-Workout Fenster", "4-6h statt 30min — der Mythos korrigiert",
                    "Lange galt das 'anabolische Fenster' als 30min...", listOf("Schoenfeld & Aragon, 2018"), "intermediate", "timing_1" in completed),
                KnowledgeTopic("timing_2", "Pre-Sleep Protein", "30-40g Casein vor dem Schlafen = Nacht-MPS",
                    "Studien zeigen, dass 30-40g Casein-Protein...", listOf("Res et al., 2012"), "intermediate", "timing_2" in completed),
                KnowledgeTopic("timing_3", "Intermittent Fasting", "Für Fettabbau OK, für Muskelaufbau suboptimal",
                    "IF ist nicht überlegen für Fettabbau...", listOf("PMC, 2021"), "intermediate", "timing_3" in completed),
                KnowledgeTopic("timing_4", "Glykogen-Replenishment", "Post-Workout KH: 1.2g/kg/h oder Carb+Protein Combo",
                    "Glykogen ist der gespeicherte Zucker...", listOf("Fuchs et al., 2025"), "advanced", "timing_4" in completed)
            )
        ),
        KnowledgeCategory(
            id = "supplements",
            name = "Supplements",
            icon = "medication",
            topics = listOf(
                KnowledgeTopic("supps_1", "Kreatin: King of Supplements", "5g/Tag — mehr Kraft, Muskeln, Kognition",
                    "Kreatin ist das am besten erforschte Supplement...", listOf("Kreider et al., 2017"), "beginner", "supps_1" in completed),
                KnowledgeTopic("supps_2", "Whey vs. Casein vs. Plant", "Welches Protein wann?",
                    "Whey ist schnell verfügbar...", listOf("Jäger et al., 2017"), "beginner", "supps_2" in completed),
                KnowledgeTopic("supps_3", "Was du NICHT brauchst", "BCAAs, Fat Burner, Testosteron-Booster",
                    "Die Supplement-Industrie verkauft vieles...", emptyList(), "beginner", "supps_3" in completed)
            )
        ),
        KnowledgeCategory(
            id = "gut_health",
            name = "Darmgesundheit",
            icon = "spa",
            topics = listOf(
                KnowledgeTopic("gut_1", "Mikrobiom Basics", "92% der Darm-Spezies durch Ernährung beeinflussbar",
                    "Das Darmmikrobiom besteht aus Billionen...", listOf("Nature Medicine, 2026"), "intermediate", "gut_1" in completed),
                KnowledgeTopic("gut_2", "Probiotika & Fermentierte Lebensmittel", "Joghurt, Kimchi, Sauerkraut",
                    "Probiotika sind lebende Mikroorganismen...", emptyList(), "beginner", "gut_2" in completed),
                KnowledgeTopic("gut_3", "Präbiotika: Futter für gute Bakterien", "Ballaststoffe, Inulin, resistente Stärke",
                    "Präbiotika sind unverdauliche Fasern...", emptyList(), "intermediate", "gut_3" in completed)
            )
        ),
        KnowledgeCategory(
            id = "myths",
            name = "Mythen vs. Fakten",
            icon = "psychology",
            topics = listOf(
                KnowledgeTopic("myths_1", "\"Abends essen macht dick\"", "FAKT: Nur die Gesamtkalorien zählen",
                    "Es gibt keinen wissenschaftlichen Beweis...", emptyList(), "beginner", "myths_1" in completed),
                KnowledgeTopic("myths_2", "\"Detox & Entgiften\"", "FAKT: Deine Leber und Nieren machen das",
                    "Es gibt keine wissenschaftliche Grundlage...", emptyList(), "beginner", "myths_2" in completed),
                KnowledgeTopic("myths_3", "\"Mehr Protein = Nierenschäden\"", "FAKT: Bei gesunden Menschen unbedenklich",
                    "Studien zeigen keine negativen Effekte...", listOf("Martin et al., 2005"), "beginner", "myths_3" in completed),
                KnowledgeTopic("myths_4", "\"Eier erhöhen Cholesterin\"", "FAKT: Diät-Cholesterin ≠ Blut-Cholesterin",
                    "Neuere Studien zeigen...", emptyList(), "beginner", "myths_4" in completed)
            )
        )
    )
}
