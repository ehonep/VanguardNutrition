package com.vanguard.nutrition.ui.screens.topicdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vanguard.nutrition.data.model.KnowledgeTopic
import com.vanguard.nutrition.data.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ═══════════════════════════════════════════════════════════════
// STATE
// ═══════════════════════════════════════════════════════════════

data class TopicDetailState(
    val topic: KnowledgeTopic? = null,
    val isCompleted: Boolean = false
)

// ═══════════════════════════════════════════════════════════════
// VIEW MODEL
// ═══════════════════════════════════════════════════════════════

@HiltViewModel
class TopicDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val topicId: String = savedStateHandle.get<String>("topicId") ?: ""

    private val _state = MutableStateFlow(TopicDetailState())
    val state = _state.asStateFlow()

    init {
        loadTopic()
    }

    private fun loadTopic() {
        viewModelScope.launch {
            val topic = KnowledgeDatabase.allTopics.find { it.id == topicId }
            userPreferences.completedTopics.collect { completed ->
                _state.value = TopicDetailState(
                    topic = topic,
                    isCompleted = topicId in completed
                )
            }
        }
    }

    fun markAsCompleted() {
        viewModelScope.launch {
            userPreferences.markTopicCompleted(topicId)
        }
    }

    // ═══════════════════════════════════════════════════════════════
    // HARDCODED KNOWLEDGE DATABASE — 15 EVIDENCE-BASED TOPICS
    // ═══════════════════════════════════════════════════════════════

    companion object KnowledgeDatabase {

        val allTopics: List<KnowledgeTopic> = listOf(

            // ─────────────────────────────────────────────────────
            // 1. MAKRONÄHRSTOFFE VERSTEHEN
            // ─────────────────────────────────────────────────────
            KnowledgeTopic(
                id = "makros_basics",
                title = "Makronährstoffe verstehen",
                summary = "Was sind Proteine, Kohlenhydrate und Fette? Ihre Funktionen und Kalorien pro Gramm.",
                difficulty = "beginner",
                studyRefs = listOf(
                    "Jéquier E. (2002), Pathways to Obesity, Int J Obes Relat Metab Disord",
                    "Dietary Guidelines for Americans 2020–2025, U.S. Department of Agriculture",
                    "Helms ER et al. (2014), A systematic review of dietary protein during caloric restriction, Int J Sport Nutr Exerc Metab"
                ),
                content = """
## Einleitung

Makronährstoffe — kurz Makros — sind die drei grossen Nährstoffgruppen, die unserem Körper Energie liefern: Proteine, Kohlenhydrate und Fette. Jeder einzelne Makronährstoff hat spezifische Funktionen, die weit über die reine Energiebereitstellung hinausgehen. Das Verständnis dieser Grundlagen ist der erste Schritt zu einer evidenzbasierten Ernährung.

## Protein — Der Baustein

Protein liefert 4 Kilokalorien (kcal) pro Gramm. Es besteht aus Aminosäuren, von denen 9 essentiell sind — der Körper kann sie nicht selbst herstellen. Protein ist unverzichtbar für den Aufbau und Erhalt von Muskelmasse, die Produktion von Enzymen und Hormonen sowie die Immunfunktion. Für Sportler liegt der optimale Bedarf bei 1.6–2.2 g pro Kilogramm Körpergewicht pro Tag.

• Enthält 4 kcal pro Gramm
• 9 essentielle Aminosäuren müssen über die Nahrung aufgenommen werden
• Höchster thermischer Effekt aller Makros (20–30 % der Kalorien werden bei der Verdauung verbraucht)
• Beste Quellen: Eier, Poulet, Fisch, Magerquark, Hülsenfrüchte, Tofu

## Kohlenhydrate — Der Treibstoff

Kohlenhydrate liefern ebenfalls 4 kcal pro Gramm und sind der primäre Energielieferant für hochintensive Aktivitäten. Sie werden als Glykogen in Muskeln und Leber gespeichert. Man unterscheidet zwischen einfachen Kohlenhydraten (Zucker) und komplexen Kohlenhydraten (Stärke, Ballaststoffe). Komplexe Kohlenhydrate sorgen für eine langsamere Blutzuckerreaktion und längere Sättigung.

• Enthält 4 kcal pro Gramm
• Hauptenergielieferant für das Gehirn und hochintensives Training
• Glykogenspeicher in Muskeln (ca. 400 g) und Leber (ca. 100 g)
• Beste Quellen: Haferflocken, Reis, Kartoffeln, Vollkornprodukte, Obst

## Fette — Der Regulator

Fette sind mit 9 kcal pro Gramm der energiedichteste Makronährstoff. Sie sind essentiell für die Hormonproduktion (insbesondere Testosteron), die Aufnahme fettlöslicher Vitamine (A, D, E, K), die Zellmembranintegrität und die Gehirnfunktion. Ein Minimum von 0.5 g pro Kilogramm Körpergewicht pro Tag ist notwendig, um hormonelle Funktionen aufrechtzuerhalten.

• Enthält 9 kcal pro Gramm
• Essentiell für Hormonproduktion und Vitaminabsorption
• Omega-3 und Omega-6 sind essentielle Fettsäuren
• Beste Quellen: Olivenöl, Avocado, Nüsse, fetter Fisch, Eier

## Zusammenfassung

Die optimale Makroverteilung hängt von Zielen, Trainingsphase und individuellen Faktoren ab. Als Faustregel gilt: Protein zuerst festlegen (1.6–2.2 g/kg), dann Fett (0.7–1.2 g/kg), und den Rest mit Kohlenhydraten auffüllen. Diese flexible Verteilung ermöglicht es, den Ernährungsplan an Training und Alltag anzupassen.
""".trimIndent()
            ),

            // ─────────────────────────────────────────────────────
            // 2. PROTEIN-TIMING & MPS
            // ─────────────────────────────────────────────────────
            KnowledgeTopic(
                id = "protein_timing",
                title = "Protein-Timing & MPS",
                summary = "Muscle Protein Synthesis, 4 Mahlzeiten optimal, 1.6–2.2 g/kg, Leucin-Schwelle 2.5 g.",
                difficulty = "intermediate",
                studyRefs = listOf(
                    "Schoenfeld BJ, Aragon AA (2018), How much protein can the body use in a single meal?, J Int Soc Sports Nutr",
                    "Morton RW et al. (2018), A systematic review of protein supplementation, Br J Sports Med",
                    "Areta JL et al. (2013), Timing and distribution of protein ingestion during prolonged recovery, J Physiol"
                ),
                content = """
## Was ist Muskelproteinsynthese (MPS)?

Die Muskelproteinsynthese (MPS) ist der biologische Prozess, bei dem der Körper neue Muskelproteine aufbaut. Muskelwachstum findet statt, wenn die MPS die Muskelproteinabbaurate (MPB) übersteigt — man spricht von einer positiven Netto-Proteinbilanz. Training und Proteinzufuhr sind die beiden stärksten Stimuli für die MPS.

## Die Leucin-Schwelle

Leucin ist die wichtigste Aminosäure für die Aktivierung der MPS über den mTOR-Signalweg. Forschungen zeigen, dass eine Schwelle von ca. 2.5 g Leucin pro Mahlzeit erreicht werden muss, um die MPS maximal zu stimulieren. Dies entspricht etwa 25–40 g hochwertigem Protein — abhängig von der Proteinquelle.

• 2.5 g Leucin pro Mahlzeit ist die Schwelle
• 25 g Whey-Protein liefern ca. 2.7 g Leucin
• 30 g Poulet-Brust liefern ca. 2.5 g Leucin
• Pflanzliche Quellen benötigen oft 35–40 g für dieselbe Leucin-Menge

## Optimale Verteilung: 4 Mahlzeiten

Die Studie von Areta et al. (2013) zeigte, dass 4 Mahlzeiten mit je 20 g Protein (alle 3 Stunden) die MPS über 12 Stunden um 31 % stärker stimulierten als 2 grosse Mahlzeiten à 40 g oder 8 kleine à 10 g. Die aktuelle Empfehlung lautet daher: 3–5 proteinhaltige Mahlzeiten pro Tag, gleichmässig verteilt.

• 4 Mahlzeiten à 30–40 g Protein sind ideal
• Alle 3–5 Stunden eine proteinreiche Mahlzeit
• Post-Workout-Protein innerhalb von 2 Stunden
• 30–40 g Casein vor dem Schlafen verlängert die nächtliche MPS

## Gesamtmenge pro Tag: 1.6–2.2 g/kg

Die Meta-Analyse von Morton et al. (2018) mit über 1800 Probanden zeigte eindeutig: Der optimale Bereich für Muskelaufbau liegt bei 1.6–2.2 g Protein pro Kilogramm Körpergewicht pro Tag. Mehr als 2.2 g/kg bringt keine zusätzlichen Vorteile für die MPS, schadet aber auch nicht.

• Minimum für Muskelaufbau: 1.6 g/kg/Tag
• Sweet Spot: 1.8–2.0 g/kg/Tag
• Im Kaloriendefizit: oberes Ende, 2.0–2.4 g/kg
• Übergewichtige: Berechnung basierend auf fettfreier Masse

## Praktische Umsetzung

Für einen 80 kg schweren Sportler bedeutet das 128–176 g Protein pro Tag, aufgeteilt auf 4 Mahlzeiten à 32–44 g. Ein typischer Tag könnte so aussehen: Frühstück (4 Eier + Haferflocken = 30 g), Mittagessen (Poulet + Reis = 40 g), Pre-Workout-Snack (Quark = 25 g), Abendessen (Lachs + Gemüse = 35 g), vor dem Schlafen (Casein-Shake = 35 g).
""".trimIndent()
            ),

            // ─────────────────────────────────────────────────────
            // 3. CARB-CYCLING ERKLÄRT
            // ─────────────────────────────────────────────────────
            KnowledgeTopic(
                id = "carb_cycling",
                title = "Carb-Cycling erklärt",
                summary = "Trainingstag vs. Ruhetag, Glykogen-Steuerung, Insulinsensitivität.",
                difficulty = "advanced",
                studyRefs = listOf(
                    "Impey SG et al. (2018), Fuel for the Work Required, J Sports Sci",
                    "Bartlett JD et al. (2015), Carbohydrate availability and exercise training adaptation, J Sci Med Sport",
                    "Marquet LA et al. (2016), Enhanced Endurance Performance by Periodization of CHO Intake, Med Sci Sports Exerc"
                ),
                content = """
## Was ist Carb-Cycling?

Carb-Cycling ist eine Ernährungsstrategie, bei der die Kohlenhydratzufuhr je nach Trainingsbelastung variiert wird. An Trainingstagen werden mehr Kohlenhydrate konsumiert, um die Leistung zu unterstützen und die Glykogenspeicher aufzufüllen. An Ruhetagen wird die Kohlenhydratzufuhr reduziert, um die Fettverbrennung zu fördern.

## Das Prinzip: Fuel for the Work Required

Das moderne Konzept basiert auf dem Prinzip «Fuel for the Work Required» — man passt die Energiezufuhr an den tatsächlichen Bedarf an. An Tagen mit hoher körperlicher Aktivität braucht der Körper mehr Glykogen, das aus Kohlenhydraten stammt. An Ruhetagen ist der Bedarf geringer.

• Trainingstag (hoch): 4–7 g KH/kg Körpergewicht
• Moderater Tag: 3–5 g KH/kg Körpergewicht
• Ruhetag (niedrig): 1–3 g KH/kg Körpergewicht
• Protein bleibt konstant bei 1.8–2.2 g/kg

## Glykogen und Leistung

Muskelglykogen ist der primäre Energielieferant bei hochintensivem Training. Die Muskeln können ca. 400 g Glykogen speichern, die Leber weitere 100 g. Niedrige Glykogenspeicher führen zu reduzierter Trainingsleistung, erhöhter Erschöpfung und gesteigertem Muskelabbau. Deshalb ist eine ausreichende Kohlenhydratzufuhr vor und nach dem Training essentiell.

## Insulinsensitivität

Ein weiterer Vorteil des Carb-Cyclings ist die Verbesserung der Insulinsensitivität. Wenn Kohlenhydrate periodisch reduziert werden, reagiert der Körper sensibler auf Insulin — das bedeutet, Kohlenhydrate werden effizienter in die Muskeln anstatt ins Fettgewebe eingelagert.

• Training verbessert die Insulinsensitivität der Muskeln für 24–48 Stunden
• Hohe KH-Zufuhr am Trainingstag nutzt dieses Fenster optimal
• Niedrige KH-Zufuhr am Ruhetag fördert die Fettoxidation

## Praktisches Beispiel (80 kg Sportler)

Trainingstag (4 g/kg = 320 g KH): Haferflocken zum Frühstück, Reis zum Mittag, Banane als Snack, Kartoffeln zum Abendessen. Ruhetag (2 g/kg = 160 g KH): Gemüse-Omelette zum Frühstück, Salat mit Poulet zum Mittag, Lachs mit Gemüse am Abend. Protein (2 g/kg = 160 g) und Fett (1 g/kg = 80 g) bleiben an beiden Tagen konstant.

## Wer profitiert am meisten?

Carb-Cycling ist besonders effektiv für Sportler in der Definitionsphase, die Muskelmasse erhalten und gleichzeitig Fett reduzieren möchten. Für Anfänger ist eine einfache, gleichmässige Makroverteilung zunächst ausreichend.
""".trimIndent()
            ),

            // ─────────────────────────────────────────────────────
            // 4. KALORIENDEFIZIT RICHTIG SETZEN
            // ─────────────────────────────────────────────────────
            KnowledgeTopic(
                id = "calorie_deficit",
                title = "Kaloriendefizit richtig setzen",
                summary = "500 kcal Regel, adaptive Thermogenese, Refeed-Tage und Diätpausen.",
                difficulty = "beginner",
                studyRefs = listOf(
                    "Hall KD et al. (2011), Quantification of the effect of energy imbalance on bodyweight, Lancet",
                    "Trexler ET et al. (2014), Metabolic adaptation to weight loss, J Int Soc Sports Nutr",
                    "Campbell BI et al. (2020), Intermittent Energy Restriction Attenuates the Loss of Fat-Free Mass, J Funct Morphol Kinesiol"
                ),
                content = """
## Grundprinzip: Energiebilanz

Um Körperfett zu verlieren, muss der Körper mehr Energie verbrauchen als er aufnimmt — das ist das Kaloriendefizit. Ein Defizit von ca. 500 kcal pro Tag führt theoretisch zu einem Fettverlust von ca. 0.5 kg pro Woche, da 1 kg Körperfett etwa 7700 kcal enthält.

## Die 500-kcal-Regel und ihre Grenzen

Die oft zitierte «500-kcal-Regel» ist ein vereinfachter Ausgangspunkt, aber nicht linear. Der tatsächliche Gewichtsverlust variiert aufgrund von Wassereinlagerungen, Darminhalt und metabolischer Adaptation. Ein moderates Defizit von 300–500 kcal ist empfehlenswert, um Muskelmasse zu schützen.

• 300–500 kcal Defizit: optimal für Muskelverlust-Minimierung
• 500–750 kcal Defizit: schnellerer Fettabbau, höheres Risiko für Muskelabbau
• Nie mehr als 1000 kcal Defizit: hormonelle Störungen, Leistungseinbruch, Essstörungsrisiko
• Zielrate: 0.5–1.0 % des Körpergewichts pro Woche

## Adaptive Thermogenese

Der Körper passt sich an ein Kaloriendefizit an. Nach mehreren Wochen Diät sinkt der Grundumsatz (BMR) um 10–15 % über das hinaus, was durch den Gewichtsverlust allein erklärbar wäre. Dieser Effekt wird adaptive Thermogenese genannt. Er umfasst reduzierte NEAT (unbewusste Alltagsbewegung), niedrigere Schilddrüsenhormone und gesteigerten Hunger.

• Der Stoffwechsel verlangsamt sich nach 6–8 Wochen Diät
• NEAT kann um 200–400 kcal/Tag sinken (weniger Herumlaufen, Zappeln etc.)
• Schrittezähler hilft, NEAT bewusst aufrechtzuerhalten
• Krafttraining erhält die Muskelmasse und damit den Grundumsatz

## Refeed-Tage und Diätpausen

Refeed-Tage sind geplante Tage mit erhöhter Kohlenhydratzufuhr (auf Erhaltungskalorien). Sie helfen, Leptin-Spiegel vorübergehend zu normalisieren, die psychische Belastung zu reduzieren und die Trainingsleistung zu verbessern. Campbell et al. (2020) zeigten, dass intermittierende Diätpausen (2 Wochen Defizit, 1 Woche Erhaltung) den Verlust an fettfreier Masse signifikant reduzierten.

• 1–2 Refeed-Tage pro Woche mit +500 kcal (hauptsächlich Kohlenhydrate)
• Alle 6–8 Wochen: 1 Woche Diätpause auf Erhaltungskalorien
• Refeed = Kohlenhydrate erhöhen, nicht Fett
• Psychologischer Vorteil: verhindert «Diätmüdigkeit»

## Zusammenfassung

Setze dein Defizit moderat (300–500 kcal), halte Protein hoch (2.0–2.4 g/kg), trainiere mit Gewichten, plane Refeed-Tage ein, und passe das Defizit alle 2–3 Wochen an, wenn der Fortschritt stagniert.
""".trimIndent()
            ),

            // ─────────────────────────────────────────────────────
            // 5. BALLASTSTOFFE & DARMGESUNDHEIT
            // ─────────────────────────────────────────────────────
            KnowledgeTopic(
                id = "fiber_gut",
                title = "Ballaststoffe & Darmgesundheit",
                summary = "30 g/Tag Ziel, Präbiotika, Mikrobiom und Verdauung.",
                difficulty = "beginner",
                studyRefs = listOf(
                    "Reynolds A et al. (2019), Carbohydrate quality and human health, Lancet",
                    "Sonnenburg JL, Bäckhed F (2016), Diet-microbiota interactions, Nature",
                    "McRorie JW, McKeown NM (2017), Understanding the Physics of Functional Fibers, Nutr Rev"
                ),
                content = """
## Was sind Ballaststoffe?

Ballaststoffe sind unverdauliche Kohlenhydrate pflanzlichen Ursprungs. Obwohl der Körper sie nicht als Energiequelle nutzen kann, spielen sie eine zentrale Rolle für die Darmgesundheit, die Blutzuckerregulation und das Sättigungsgefühl. Man unterscheidet zwischen löslichen und unlöslichen Ballaststoffen.

## Lösliche vs. unlösliche Ballaststoffe

Lösliche Ballaststoffe (z. B. Beta-Glucan in Hafer, Pektin in Äpfeln) bilden in Verbindung mit Wasser ein Gel und verlangsamen die Verdauung. Sie senken den Cholesterinspiegel und stabilisieren den Blutzucker. Unlösliche Ballaststoffe (z. B. Cellulose in Gemüse, Weizenkleie) beschleunigen die Darmpassage und beugen Verstopfung vor.

• Löslich: Hafer, Bohnen, Äpfel, Flohsamenschalen, Chiasamen
• Unlöslich: Vollkorngetreide, Nüsse, Gemüse, Leinsamen
• Beide Typen sind wichtig — eine Mischung ist ideal

## Das Mikrobiom: Dein inneres Ökosystem

Im Darm leben ca. 100 Billionen Bakterien — mehr als der Körper Zellen hat. Diese Darmbakterien vergären Ballaststoffe zu kurzkettigen Fettsäuren (SCFA) wie Butyrat, die entzündungshemmend wirken, die Darmbarriere stärken und sogar die Stimmung beeinflussen (Darm-Hirn-Achse).

• Ballaststoffe sind Präbiotika — sie füttern die guten Bakterien
• Butyrat schützt die Darmschleimhaut und reduziert Entzündungen
• Ein vielfältiges Mikrobiom ist mit besserer Gesundheit assoziiert
• Fermentierte Lebensmittel (Joghurt, Kimchi, Sauerkraut) liefern zusätzlich Probiotika

## Empfohlene Menge: 30 g pro Tag

Die Lancet-Meta-Analyse von Reynolds et al. (2019) mit über 135 Millionen Personenjahren zeigte: Menschen, die mindestens 25–30 g Ballaststoffe pro Tag konsumieren, haben ein 15–30 % niedrigeres Risiko für Herz-Kreislauf-Erkrankungen, Typ-2-Diabetes und Darmkrebs.

• Empfehlung: 25–30 g pro Tag (viele schaffen nur 15 g)
• 14 g pro 1000 kcal ist eine gute Faustregel
• Steigerung langsam vornehmen (5 g/Woche), um Blähungen zu vermeiden
• Viel Wasser trinken bei höherer Ballaststoffzufuhr

## Top-Quellen für Ballaststoffe

100 g Haferflocken liefern 10 g Ballaststoffe, 100 g Linsen 8 g, 100 g Brokkoli 3 g, 1 Apfel 4 g, 2 EL Chiasamen 10 g. Eine bewusste Auswahl ballaststoffreicher Lebensmittel bei jeder Mahlzeit macht das Ziel von 30 g leicht erreichbar.
""".trimIndent()
            ),

            // ─────────────────────────────────────────────────────
            // 6. HYDRATION FÜR PERFORMANCE
            // ─────────────────────────────────────────────────────
            KnowledgeTopic(
                id = "hydration",
                title = "Hydration für Performance",
                summary = "35 ml/kg Tagesbedarf, Elektrolyte, Dehydration und Leistung.",
                difficulty = "beginner",
                studyRefs = listOf(
                    "Sawka MN et al. (2007), Exercise and Fluid Replacement, ACSM Position Stand, Med Sci Sports Exerc",
                    "Cheuvront SN, Kenefick RW (2014), Dehydration: Physiology, Assessment, and Performance Effects, Compr Physiol",
                    "Popkin BM et al. (2010), Water, Hydration and Health, Nutr Rev"
                ),
                content = """
## Warum Hydration so wichtig ist

Wasser macht 50–70 % des Körpergewichts aus und ist an nahezu jedem biologischen Prozess beteiligt: Nährstofftransport, Temperaturregulation, Gelenkschmierung, Verdauung und kognitive Funktion. Bereits ein Flüssigkeitsverlust von 2 % des Körpergewichts reduziert die körperliche und mentale Leistungsfähigkeit messbar.

## Täglicher Bedarf: 35 ml pro kg Körpergewicht

Die allgemeine Empfehlung liegt bei 35 ml Wasser pro Kilogramm Körpergewicht pro Tag. Für einen 80 kg schweren Menschen sind das 2.8 Liter. Dieser Wert steigt bei körperlicher Aktivität, Hitze und hoher Proteinzufuhr (Protein-Metabolismus benötigt mehr Wasser).

• Grundbedarf: 35 ml/kg/Tag (80 kg = 2.8 L)
• Training: zusätzlich 500–1000 ml pro Trainingsstunde
• Heisse Tage: zusätzlich 500 ml
• Hohe Proteinzufuhr: zusätzlich 250–500 ml

## Dehydration und Leistungseinbussen

Cheuvront & Kenefick (2014) zeigten in ihrer Übersichtsarbeit, dass bereits 2 % Dehydration die aerobe Leistung um 7–15 % reduziert, die Kraft um 2–5 % sinkt und die kognitive Funktion leidet. Bei 3–4 % Dehydration steigt das Risiko für Hitzekrämpfe, Übelkeit und Schwindel erheblich.

• 1 % Verlust: Durst, leicht erhöhte Herzfrequenz
• 2 % Verlust: Leistungseinbusse, Konzentrationsprobleme
• 3–4 % Verlust: Kopfschmerzen, Krämpfe, Übelkeit
• 5+ % Verlust: medizinischer Notfall möglich

## Elektrolyte: Mehr als nur Wasser

Reines Wasser allein reicht bei intensivem Training nicht aus. Durch Schweiss verliert der Körper Natrium (300–1200 mg/L), Kalium, Magnesium und Chlorid. Bei Training über 60 Minuten oder starkem Schwitzen sollten Elektrolyte ergänzt werden.

• Natrium: 300–600 mg pro Liter Trinkwasser beim Training
• Kalium: unterstützt Muskelkontraktionen
• Magnesium: verhindert Krämpfe
• Elektrolytgetränke oder eine Prise Salz im Wasser

## Praktische Hydrations-Tipps

Trinke direkt nach dem Aufwachen 500 ml Wasser, um das nächtliche Defizit auszugleichen. Verteile die restliche Menge gleichmässig über den Tag. Urinfarbe ist ein einfacher Indikator: hellgelb = gut hydriert, dunkelgelb = mehr trinken. Kaffee und Tee zählen zum Flüssigkeitshaushalt — der diuretische Effekt ist bei regelmässigem Konsum minimal.
""".trimIndent()
            ),

            // ─────────────────────────────────────────────────────
            // 7. VITAMIN D — DAS SONNENVITAMIN
            // ─────────────────────────────────────────────────────
            KnowledgeTopic(
                id = "vitamin_d",
                title = "Vitamin D — Das Sonnenvitamin",
                summary = "Mangel in CH/DE verbreitet, 2000–4000 IU, Knochen und Immunsystem.",
                difficulty = "beginner",
                studyRefs = listOf(
                    "Holick MF (2007), Vitamin D Deficiency, N Engl J Med",
                    "Cashman KD et al. (2016), Vitamin D deficiency in Europe, Am J Clin Nutr",
                    "Martineau AR et al. (2017), Vitamin D supplementation to prevent acute respiratory tract infections, BMJ"
                ),
                content = """
## Was ist Vitamin D?

Vitamin D ist streng genommen kein Vitamin, sondern ein Prohormon, das der Körper unter Einfluss von UVB-Strahlung in der Haut selbst bildet. Es reguliert den Calcium- und Phosphatstoffwechsel, beeinflusst das Immunsystem und spielt eine Rolle bei über 200 Genen. In unseren Breitengraden (Schweiz, Deutschland, Österreich) ist ein Mangel extrem verbreitet.

## Vitamin-D-Mangel in Mitteleuropa

Cashman et al. (2016) zeigten in einer europaweiten Analyse, dass ca. 40 % der Europäer einen Vitamin-D-Mangel haben (< 50 nmol/L). In der Schweiz und Deutschland ist die Situation besonders kritisch: Von Oktober bis März reicht die UV-Strahlung nicht aus, um genügend Vitamin D in der Haut zu produzieren.

• 40 % der Europäer sind mangelhaft versorgt
• In CH/DE von Oktober bis März keine ausreichende UV-Strahlung
• Risikogruppen: Büroarbeiter, dunkle Haut, Ältere, Übergewichtige
• Symptome: Müdigkeit, Knochen-/Muskelschmerzen, häufige Infekte

## Funktionen im Körper

Vitamin D hat weitreichende Funktionen, die über die Knochengesundheit hinausgehen. Es ist essentiell für die Calcium-Absorption im Darm (ohne Vitamin D werden nur 10–15 % des Calciums aufgenommen), die Muskelkraft, die Immunmodulation und die Stimmungsregulation.

• Knochen: Calcium-Absorption, Osteoporose-Prävention
• Muskeln: Kraftentwicklung, Reduktion von Stürzen bei Älteren
• Immunsystem: Martineau et al. (2017) zeigten 12 % weniger Atemwegsinfekte bei Supplementation
• Stimmung: Assoziiert mit saisonaler Depression (SAD)

## Supplementation: 2000–4000 IU

Da die Sonneneinstrahlung in unseren Breitengraden unzuverlässig ist und Nahrungsquellen (fetter Fisch, Eigelb, Pilze) meist nicht ausreichen, ist eine Supplementation für die meisten Menschen empfehlenswert. Der sichere Bereich liegt bei 2000–4000 IU (50–100 µg) pro Tag.

• 2000 IU/Tag: Erhaltungsdosis für die meisten Menschen
• 4000 IU/Tag: bei diagnostiziertem Mangel für 3 Monate
• Einnahme mit einer fetthaltigen Mahlzeit (fettlöslich!)
• Bluttest (25-OH-D): Zielwert 75–125 nmol/L
• Vitamin D3 (Cholecalciferol) ist Vitamin D2 überlegen

## Zusammenfassung

Vitamin D ist das am häufigsten mangelnde Vitamin in Mitteleuropa. Eine tägliche Supplementation von 2000 IU ist für die meisten Menschen in der Schweiz und Deutschland sinnvoll — besonders von Oktober bis April. Ein Bluttest schafft Klarheit über den individuellen Status.
""".trimIndent()
            ),

            // ─────────────────────────────────────────────────────
            // 8. OMEGA-3 FETTSÄUREN
            // ─────────────────────────────────────────────────────
            KnowledgeTopic(
                id = "omega3",
                title = "Omega-3 Fettsäuren",
                summary = "EPA/DHA, 2–3 g/Tag, Entzündungshemmung, Fischöl vs. Algenöl.",
                difficulty = "intermediate",
                studyRefs = listOf(
                    "Calder PC (2017), Omega-3 fatty acids and inflammatory processes, Nutrients",
                    "Swanson D et al. (2012), Omega-3 Fatty Acids EPA and DHA: Health Benefits, Adv Nutr",
                    "Philpott JD et al. (2019), Applications of omega-3 polyunsaturated fatty acid supplementation for sport performance, Res Sports Med"
                ),
                content = """
## Was sind Omega-3 Fettsäuren?

Omega-3 Fettsäuren sind essentielle mehrfach ungesättigte Fettsäuren, die der Körper nicht selbst herstellen kann. Die drei wichtigsten sind: ALA (Alpha-Linolensäure, pflanzlich), EPA (Eicosapentaensäure, marin) und DHA (Docosahexaensäure, marin). EPA und DHA sind die biologisch aktivsten Formen und verantwortlich für die meisten gesundheitlichen Vorteile.

## EPA und DHA: Die Schlüsselspieler

EPA ist primär für die entzündungshemmende Wirkung verantwortlich, während DHA essentiell für die Gehirnfunktion und die Netzhaut ist. Der Körper kann ALA nur in sehr geringem Masse (< 5 %) in EPA und DHA umwandeln — deshalb sind direkte Quellen entscheidend.

• EPA: Entzündungshemmung, Herzgesundheit, Stimmung
• DHA: Gehirnfunktion, Augengesundheit, Zellmembranen
• ALA → EPA-Umwandlung: nur 5–10 %
• ALA → DHA-Umwandlung: unter 1 %

## Entzündungshemmung und Regeneration

Calder (2017) beschrieb detailliert, wie EPA und DHA Entzündungsprozesse modulieren. Sie konkurrieren mit Omega-6-Fettsäuren (Arachidonsäure) um die gleichen Enzyme und produzieren dabei anti-entzündliche Mediatoren (Resolvine, Protektine). Für Sportler bedeutet das: bessere Regeneration, weniger Muskelkater und reduziertes Verletzungsrisiko.

• Omega-3 reduziert den Muskelkater nach dem Training (DOMS)
• Verbessert die Regeneration zwischen Trainingseinheiten
• Optimales Omega-6:Omega-3-Verhältnis: 2:1 bis 4:1 (westliche Ernährung liegt bei 15:1!)
• Chronische Entzündungen werden mit vielen Zivilisationskrankheiten assoziiert

## Dosierung: 2–3 g EPA+DHA pro Tag

Für Sportler und gesundheitsbewusste Menschen empfehlen Experten 2–3 g kombiniertes EPA+DHA pro Tag. Achtung: Ein typisches 1000-mg-Fischölkapsel enthält nur ca. 300 mg EPA+DHA — man braucht also 6–10 Kapseln oder ein Konzentrat.

• 2–3 g EPA+DHA pro Tag für optimale Wirkung
• Fetter Fisch 2–3x/Woche: Lachs, Makrele, Sardinen, Hering
• Fischöl-Konzentrat: auf EPA+DHA-Gehalt achten, nicht Gesamtmenge
• Algenöl: vegane Alternative, liefert DHA und teils EPA

## Fischöl vs. Algenöl

Fischöl ist die klassische Quelle und oft günstiger. Algenöl wird aus Mikroalgen gewonnen und ist die nachhaltigere, vegane Alternative. Qualitätsmerkmale: IFOS-zertifiziert, auf Schwermetalle getestet, triglyceridgebundene Form (bessere Absorption als Ethylester).
""".trimIndent()
            ),

            // ─────────────────────────────────────────────────────
            // 9. KREATIN
            // ─────────────────────────────────────────────────────
            KnowledgeTopic(
                id = "creatine",
                title = "Kreatin — Das bestuntersuchte Supplement",
                summary = "3–5 g/Tag, Wirkung auf Kraft und Muskeln, Loading unnötig, Sicherheit.",
                difficulty = "beginner",
                studyRefs = listOf(
                    "Kreider RB et al. (2017), International Society of Sports Nutrition position stand: safety and efficacy of creatine supplementation, J Int Soc Sports Nutr",
                    "Branch JD (2003), Effect of creatine supplementation on body composition and performance, Int J Sport Nutr Exerc Metab",
                    "Rawson ES, Volek JS (2003), Effects of creatine supplementation and resistance training on muscle strength, J Strength Cond Res"
                ),
                content = """
## Was ist Kreatin?

Kreatin ist eine natürlich vorkommende Substanz, die hauptsächlich in der Leber, den Nieren und der Bauchspeicheldrüse aus den Aminosäuren Arginin, Glycin und Methionin synthetisiert wird. 95 % des Kreatins im Körper befindet sich in der Skelettmuskulatur, davon etwa 60 % als Phosphokreatin. Es ist das am meisten erforschte und effektivste Supplement im Sportbereich.

## Wirkungsweise: ATP-Regeneration

Kreatin spielt eine zentrale Rolle im Energiestoffwechsel. Bei kurzen, intensiven Belastungen (Krafttraining, Sprints) wird ATP (Adenosintriphosphat) schnell verbraucht. Phosphokreatin spendet seine Phosphatgruppe, um ATP blitzschnell zu regenerieren. Mehr Kreatin in den Muskeln = mehr verfügbares Phosphokreatin = mehr Wiederholungen und Kraft.

• Steigert die Maximalkraft um 5–10 %
• Ermöglicht 1–2 zusätzliche Wiederholungen pro Satz
• Erhöht das Trainingsvolumen, was langfristig mehr Muskelaufbau bedeutet
• Verbessert die Regeneration zwischen Sätzen

## Dosierung: 3–5 g pro Tag

Die ISSN-Positionserklärung von Kreider et al. (2017) bestätigt: 3–5 g Kreatin-Monohydrat pro Tag ist die optimale Erhaltungsdosis. Eine Ladephase (20 g/Tag für 5–7 Tage) sättigt die Speicher schneller, ist aber nicht notwendig — bei täglicher Einnahme von 3–5 g sind die Speicher nach 3–4 Wochen voll.

• 3–5 g Kreatin-Monohydrat pro Tag
• Ladephase (20 g/Tag, 5–7 Tage) optional — beschleunigt nur die Sättigung
• Zeitpunkt egal — Hauptsache täglich und konsistent
• Mit einer Mahlzeit einnehmen (leicht verbesserte Absorption mit Kohlenhydraten)

## Sicherheit und Nebenwirkungen

Kreatin ist eines der am besten untersuchten Supplements überhaupt. Über 500 Studien bestätigen die Sicherheit bei empfohlener Dosierung. Die einzige konsistente «Nebenwirkung» ist eine Gewichtszunahme von 1–3 kg durch intramuskuläre Wassereinlagerung — kein Fett, kein subkutanes Wasser.

• Keine negativen Auswirkungen auf Nieren bei gesunden Menschen
• Keine Haarausfallsverbindung in der Literatur bestätigt
• Gewichtszunahme (1–3 kg): intramuskuläres Wasser, kein Fett
• Kreatin-Monohydrat ist die einzige Form mit ausreichender Evidenz

## Zusätzliche Vorteile

Neuere Forschung zeigt Vorteile über den Sport hinaus: verbesserte kognitive Funktion (besonders bei Schlafentzug), neuroprotektive Eigenschaften und potenzielle Vorteile für die Knochengesundheit. Kreatin ist nicht nur für Kraftsportler relevant.
""".trimIndent()
            ),

            // ─────────────────────────────────────────────────────
            // 10. SCHLAF & ERNÄHRUNG
            // ─────────────────────────────────────────────────────
            KnowledgeTopic(
                id = "sleep_nutrition",
                title = "Schlaf & Ernährung",
                summary = "Casein vor dem Schlaf, Tryptophan, melatoninreiche Lebensmittel.",
                difficulty = "intermediate",
                studyRefs = listOf(
                    "Res PT et al. (2012), Protein ingestion before sleep improves postexercise overnight recovery, Med Sci Sports Exerc",
                    "St-Onge MP et al. (2016), Effects of Diet on Sleep Quality, Adv Nutr",
                    "Peuhkuri K et al. (2012), Diet promotes sleep duration and quality, Nutr Res"
                ),
                content = """
## Die Verbindung zwischen Schlaf und Ernährung

Schlaf und Ernährung beeinflussen sich gegenseitig. Schlechter Schlaf erhöht den Ghrelinspiegel (Hungerhormon) und senkt Leptin (Sättigungshormon) — man isst am nächsten Tag durchschnittlich 300–500 kcal mehr. Umgekehrt beeinflusst die Ernährung die Schlafqualität massgeblich.

## Casein vor dem Schlafen

Die Studie von Res et al. (2012) zeigte, dass 40 g Casein-Protein 30 Minuten vor dem Schlafen die Muskelproteinsynthese über Nacht um ca. 22 % steigerte, verglichen mit einem Placebo. Casein wird langsam verdaut und liefert über 6–8 Stunden einen konstanten Aminosäurenstrom.

• 30–40 g Casein vor dem Schlafen
• Alternative: Magerquark (500 g = ca. 35 g Casein-Protein)
• Griechischer Joghurt oder Hüttenkäse sind ebenfalls gut
• Keine negativen Auswirkungen auf Schlafqualität oder Körperfett

## Tryptophan: Die Schlaf-Aminosäure

Tryptophan ist eine essentielle Aminosäure und Vorstufe von Serotonin und Melatonin. Serotonin reguliert die Stimmung, Melatonin den Schlaf-Wach-Rhythmus. Kohlenhydrate verbessern die Tryptophan-Aufnahme ins Gehirn, weshalb eine kohlenhydratreiche Abendmahlzeit den Schlaf fördern kann.

• Tryptophan-reiche Lebensmittel: Truthahn, Poulet, Milch, Bananen, Hafer
• Kohlenhydrate zum Abendessen verbessern die Tryptophan-Verwertung
• Zeitpunkt: 2–3 Stunden vor dem Schlafengehen essen
• Kombination: Magerquark mit Haferflocken und Banane

## Melatonin-Lebensmittel

Einige Lebensmittel enthalten natürliches Melatonin oder fördern dessen Produktion. Sauerkirschen (Montmorency) sind die bekannteste Quelle und zeigten in Studien eine Verbesserung der Schlafdauer um 25–84 Minuten.

• Sauerkirschsaft: signifikant verbesserte Schlafdauer
• Pistazien: höchster Melatoningehalt aller Nüsse
• Milch: enthält Tryptophan und Melatonin (warme Milch traditionell)
• Kiwi: 2 Kiwis vor dem Schlafen verbessern Einschlafzeit

## Was den Schlaf stört

Bestimmte Ernährungsgewohnheiten können den Schlaf erheblich beeinträchtigen. Koffein hat eine Halbwertszeit von 5–6 Stunden — ein Kaffee um 16 Uhr wirkt um 22 Uhr noch zu 50 %. Alkohol beschleunigt zwar das Einschlafen, reduziert aber den REM-Schlaf drastisch.

• Koffein: letzte Tasse spätestens 8 Stunden vor dem Schlafen
• Alkohol: stört den REM-Schlaf und die Regeneration
• Schwere, fettreiche Mahlzeiten: Verdauung belastet den Schlaf
• Zu viel Flüssigkeit: nächtliche Toilettengänge unterbrechen den Schlaf
""".trimIndent()
            ),

            // ─────────────────────────────────────────────────────
            // 11. PRE-WORKOUT ERNÄHRUNG
            // ─────────────────────────────────────────────────────
            KnowledgeTopic(
                id = "pre_workout",
                title = "Pre-Workout Ernährung",
                summary = "2–3 Stunden vorher essen, Kohlenhydrate, Koffein-Dosierung.",
                difficulty = "beginner",
                studyRefs = listOf(
                    "Kerksick CM et al. (2017), ISSN exercise & sports nutrition review update, J Int Soc Sports Nutr",
                    "Goldstein ER et al. (2010), International society of sports nutrition position stand: caffeine and performance, J Int Soc Sports Nutr",
                    "Hargreaves M et al. (2004), Pre-exercise carbohydrate and fat ingestion, J Sports Sci"
                ),
                content = """
## Warum Pre-Workout Ernährung wichtig ist

Die Mahlzeit vor dem Training beeinflusst die Trainingsleistung, die Energieverfügbarkeit und die Regeneration. Ein optimales Pre-Workout-Meal stellt sicher, dass die Glykogenspeicher gefüllt sind, ausreichend Aminosäuren im Blut zirkulieren und der Blutzucker stabil ist.

## Timing: 2–3 Stunden vorher

Eine vollständige Mahlzeit sollte 2–3 Stunden vor dem Training gegessen werden, um eine vollständige Verdauung zu ermöglichen. Trainiert man auf vollen Magen, wird Blut für die Verdauung statt für die Muskeln verwendet. Ein kleiner Snack (z. B. Banane) kann 30–60 Minuten vorher konsumiert werden.

• 2–3 Stunden vorher: vollständige Mahlzeit
• 30–60 Minuten vorher: kleiner, leicht verdaulicher Snack
• Nüchterntraining: für Fettabbau nicht überlegen, aber für Krafttraining nachteilig
• Individuelle Verträglichkeit beachten

## Makroverteilung Pre-Workout

Die ideale Pre-Workout-Mahlzeit enthält Kohlenhydrate als Hauptenergiequelle, moderates Protein und wenig Fett (Fett verlangsamt die Magenentleerung).

• Kohlenhydrate: 1–2 g/kg, 2–3 Stunden vorher
• Protein: 20–30 g für einen stetigen Aminosäurenstrom
• Fett: minimal (< 10 g), da es die Verdauung verlangsamt
• Beispiel: 100 g Reis + 150 g Poulet + wenig Gemüse

## Koffein: Der legale Performance-Booster

Goldstein et al. (2010) bestätigten in der ISSN-Position, dass Koffein die Ausdauerleistung um 2–4 % und die Kraftleistung um 3–5 % steigern kann. Die optimale Dosis liegt bei 3–6 mg pro Kilogramm Körpergewicht, eingenommen 30–60 Minuten vor dem Training.

• 3–6 mg/kg Körpergewicht (80 kg = 240–480 mg)
• 30–60 Minuten vor dem Training einnehmen
• Kaffee (ca. 80–100 mg/Tasse) oder Koffeintabletten
• Toleranz: Bei täglichem Konsum lässt die Wirkung nach — 1 Woche Pause alle 2 Monate

## Praktische Pre-Workout Mahlzeiten

Option A (2–3h vorher): Haferflocken mit Banane und Whey-Protein. Option B (2h vorher): Reis mit Poulet und wenig Gemüse. Option C (1h vorher): Reiswaffel mit Erdnussbutter und Honig. Option D (30 Min. vorher): Banane und ein Espresso. Finde heraus, was für dich am besten funktioniert.
""".trimIndent()
            ),

            // ─────────────────────────────────────────────────────
            // 12. POST-WORKOUT NUTRITION
            // ─────────────────────────────────────────────────────
            KnowledgeTopic(
                id = "post_workout",
                title = "Post-Workout Nutrition",
                summary = "Anaboles Fenster Mythos, Protein + Carbs, optimales Timing.",
                difficulty = "intermediate",
                studyRefs = listOf(
                    "Schoenfeld BJ, Aragon AA, Krieger JW (2013), The effect of protein timing on muscular hypertrophy, J Int Soc Sports Nutr",
                    "Aragon AA, Schoenfeld BJ (2013), Nutrient timing revisited, J Int Soc Sports Nutr",
                    "Kerksick CM et al. (2017), ISSN exercise & sports nutrition review, J Int Soc Sports Nutr"
                ),
                content = """
## Das «Anabole Fenster» — Mythos oder Realität?

Jahrelang galt: «Du musst innerhalb von 30 Minuten nach dem Training einen Proteinshake trinken, sonst war das Training umsonst.» Die aktuelle Forschung zeigt ein differenzierteres Bild. Aragon & Schoenfeld (2013) demonstrierten, dass das anabole Fenster deutlich grösser ist als gedacht — es erstreckt sich über 4–6 Stunden.

## Was die Forschung wirklich sagt

Die Meta-Analyse von Schoenfeld et al. (2013) untersuchte 23 Studien und kam zu dem Schluss: Der wichtigste Faktor ist die Gesamtproteinzufuhr über den Tag, nicht das exakte Timing. Allerdings gibt es einen Kontext, in dem Timing wichtiger wird: Wenn die letzte Mahlzeit mehr als 3–4 Stunden vor dem Training lag.

• Anaboles Fenster: 4–6 Stunden, nicht 30 Minuten
• Gesamtproteinzufuhr > Timing
• Wenn Pre-Workout-Mahlzeit < 2h her: kein Eilen nötig
• Wenn nüchtern trainiert: Post-Workout-Protein dringender

## Optimale Post-Workout-Ernährung

Die ideale Post-Workout-Mahlzeit kombiniert Protein und Kohlenhydrate. Protein liefert Aminosäuren für die Muskelreparatur, Kohlenhydrate füllen die Glykogenspeicher auf und verstärken die Insulinantwort, die den Nährstofftransport in die Muskeln fördert.

• Protein: 25–40 g hochwertiges Protein
• Kohlenhydrate: 0.5–1.0 g/kg Körpergewicht
• Fett: nicht bewusst vermeiden, verlangsamt aber die Absorption leicht
• Timing: innerhalb von 2 Stunden nach dem Training

## Glykogen-Resynthese

Für Sportler, die 2x täglich trainieren oder am nächsten Tag erneut intensive Einheiten haben, ist die Glykogen-Resynthese entscheidend. Die schnellste Auffüllung geschieht mit 1.0–1.2 g KH/kg/h in den ersten 4 Stunden. Die Kombination von Protein und Kohlenhydraten beschleunigt die Glykogensynthese um ca. 40 %.

• 1.0–1.2 g KH/kg/h für maximale Glykogen-Resynthese
• Protein + KH zusammen: 40 % schnellere Auffüllung
• Hochglykämische KH (Reis, Kartoffeln, Brot) bevorzugen
• Für Hobbysportler mit 1 Training/Tag weniger kritisch

## Praktische Post-Workout Mahlzeiten

Direkt nach dem Training: Whey-Protein-Shake mit Banane und Haferflocken. Als richtige Mahlzeit (1–2h nach dem Training): Lachs mit Süsskartoffeln und Gemüse, oder Reis mit Poulet und Salat. Für unterwegs: Proteinriegel mit Fruchtsaft.
""".trimIndent()
            ),

            // ─────────────────────────────────────────────────────
            // 13. STOFFWECHSEL VERSTEHEN
            // ─────────────────────────────────────────────────────
            KnowledgeTopic(
                id = "metabolism",
                title = "Stoffwechsel verstehen",
                summary = "BMR, TDEE, NEAT und metabolische Adaptation erklärt.",
                difficulty = "beginner",
                studyRefs = listOf(
                    "Mifflin MD et al. (1990), A new predictive equation for resting energy expenditure, Am J Clin Nutr",
                    "Levine JA et al. (2005), Interindividual variation in posture allocation, Science",
                    "Rosenbaum M, Leibel RL (2010), Adaptive thermogenesis in humans, Int J Obes"
                ),
                content = """
## Die Komponenten des Energieverbrauchs

Der tägliche Gesamtenergieverbrauch (TDEE — Total Daily Energy Expenditure) setzt sich aus vier Hauptkomponenten zusammen: Grundumsatz (BMR), Nahrungsinduzierte Thermogenese (TEF), Bewegungsthermogenese durch Training (EAT) und Alltagsbewegung (NEAT). Das Verständnis dieser Komponenten ist entscheidend für jede Ernährungsstrategie.

## BMR — Grundumsatz (60–70 % des TDEE)

Der Grundumsatz (Basal Metabolic Rate) ist die Energie, die der Körper in vollständiger Ruhe für lebenswichtige Funktionen benötigt: Herzschlag, Atmung, Zellregeneration, Gehirnaktivität. Er macht den grössten Anteil des TDEE aus und wird hauptsächlich durch Muskelmasse, Alter, Geschlecht und Genetik bestimmt.

• Mifflin-St-Jeor-Formel: Genaueste BMR-Berechnung
• Männer: (10 × Gewicht kg) + (6.25 × Grösse cm) − (5 × Alter) + 5
• Frauen: (10 × Gewicht kg) + (6.25 × Grösse cm) − (5 × Alter) − 161
• Mehr Muskelmasse = höherer BMR

## NEAT — Der unterschätzte Faktor (15–30 % des TDEE)

NEAT (Non-Exercise Activity Thermogenesis) umfasst alle Aktivitäten ausserhalb des geplanten Trainings: Gehen, Stehen, Gestikulieren, Zappeln, Treppensteigen, Kochen, Putzen. Levine et al. (2005) zeigten, dass NEAT zwischen Individuen um bis zu 2000 kcal pro Tag variieren kann — das ist der grösste variable Faktor des TDEE.

• NEAT kann 200–900 kcal/Tag ausmachen
• Variiert stark zwischen Personen und Berufen
• Sinkt unbewusst in der Diät (metabolische Adaptation)
• 10'000 Schritte/Tag = ca. 300–500 kcal zusätzlich
• Stehschreibtisch, Treppen nehmen, zu Fuss gehen

## TEF — Thermischer Effekt der Nahrung (8–15 %)

Der Körper verbraucht Energie bei der Verdauung und Verarbeitung von Nahrung. Protein hat den höchsten thermischen Effekt (20–30 %), gefolgt von Kohlenhydraten (5–10 %) und Fetten (0–3 %). Eine proteinreiche Ernährung erhöht also den Kalorienverbrauch allein durch die Verdauung.

## Metabolische Adaptation

Rosenbaum & Leibel (2010) beschrieben detailliert, wie der Körper auf ein Kaloriendefizit reagiert: Der BMR sinkt über das hinaus, was durch den Gewichtsverlust allein erklärbar wäre, NEAT wird unbewusst reduziert, die Trainingseffizienz steigt (weniger Kalorien pro Aktivität), und hormonelle Veränderungen steigern den Hunger.

• BMR-Reduktion: 10–15 % nach prolongiertem Defizit
• NEAT-Reduktion: 200–400 kcal/Tag weniger Alltagsbewegung
• Gegenstrategien: Protein hoch halten, Krafttraining, Schrittezähler, Refeed-Tage
""".trimIndent()
            ),

            // ─────────────────────────────────────────────────────
            // 14. MIKRONÄHRSTOFFE IM ÜBERBLICK
            // ─────────────────────────────────────────────────────
            KnowledgeTopic(
                id = "micronutrients",
                title = "Mikronährstoffe im Überblick",
                summary = "Vitamine A–K, Mineralien, RDA-Werte und Mangelerscheinungen.",
                difficulty = "intermediate",
                studyRefs = listOf(
                    "Dietary Reference Intakes, Institute of Medicine (IOM), National Academies Press",
                    "Misner B (2006), Food alone may not provide sufficient micronutrients for preventing deficiency, J Int Soc Sports Nutr",
                    "Thomas DT et al. (2016), Nutrition and Athletic Performance, ACSM/AND/DC Joint Position Statement, Med Sci Sports Exerc"
                ),
                content = """
## Was sind Mikronährstoffe?

Mikronährstoffe — Vitamine und Mineralien — werden nur in kleinen Mengen benötigt, sind aber essentiell für nahezu alle Stoffwechselprozesse. Im Gegensatz zu Makronährstoffen liefern sie keine Energie, fungieren aber als Cofaktoren für Enzyme, als Antioxidantien und als Bausteine für Hormone und Gewebe.

## Fettlösliche Vitamine (A, D, E, K)

Fettlösliche Vitamine werden im Fettgewebe und der Leber gespeichert und können bei Überdosierung toxisch sein. Eine ausreichende Fettzufuhr ist für ihre Absorption notwendig.

• Vitamin A (900 µg/Tag): Sehkraft, Immunsystem, Hautgesundheit. Quellen: Leber, Karotten, Süsskartoffeln
• Vitamin D (20 µg/Tag): Knochengesundheit, Immunsystem. Quellen: Sonne, fetter Fisch, Supplementation
• Vitamin E (15 mg/Tag): Antioxidans, Zellschutz. Quellen: Nüsse, Samen, pflanzliche Öle
• Vitamin K (120 µg/Tag): Blutgerinnung, Knochengesundheit. Quellen: Grünes Blattgemüse, Brokkoli

## Wasserlösliche Vitamine (B-Komplex, C)

Wasserlösliche Vitamine werden nicht gespeichert und müssen täglich zugeführt werden. Überschüsse werden über den Urin ausgeschieden.

• B1 Thiamin (1.2 mg): Energiestoffwechsel. Quellen: Vollkorn, Schweinefleisch
• B2 Riboflavin (1.3 mg): Energieproduktion. Quellen: Milch, Eier, Mandeln
• B6 (1.7 mg): Aminosäurestoffwechsel, Neurotransmitter. Quellen: Poulet, Bananen, Kartoffeln
• B12 (2.4 µg): Nervensystem, Blutbildung. Quellen: Fleisch, Fisch, Milch (Veganer: Supplementation!)
• Vitamin C (90 mg): Immunsystem, Kollagensynthese, Eisenabsorption. Quellen: Zitrusfrüchte, Paprika, Brokkoli
• Folat (400 µg): Zellteilung, DNA-Synthese. Quellen: Blattgemüse, Hülsenfrüchte

## Wichtige Mineralien

Mineralien sind anorganische Substanzen, die für Knochenaufbau, Muskelkontraktion, Nervenfunktion und Flüssigkeitshaushalt essentiell sind.

• Calcium (1000 mg): Knochen, Muskelkontraktion. Quellen: Milchprodukte, Brokkoli, Mineralwasser
• Eisen (8–18 mg): Sauerstofftransport. Quellen: Fleisch, Linsen, Spinat (mit Vitamin C kombinieren!)
• Magnesium (400 mg): 300+ Enzymreaktionen. Quellen: Nüsse, Vollkorn, Bananen
• Zink (11 mg): Immunsystem, Testosteron. Quellen: Fleisch, Kürbiskerne, Austern
• Kalium (3400 mg): Blutdruck, Muskelkontraktionen. Quellen: Bananen, Kartoffeln, Avocado

## Sportler und Mikronährstoffe

Thomas et al. (2016) betonten in der ACSM-Position, dass Sportler durch den erhöhten Stoffwechsel und Schweissverluste einen höheren Mikronährstoffbedarf haben. Besonders Eisen, Zink, Magnesium und B-Vitamine werden bei intensivem Training vermehrt verbraucht. Eine abwechslungsreiche Ernährung ist die Basis — gezielte Supplementation (z. B. Vitamin D, Magnesium) kann bei nachgewiesenem Mangel sinnvoll sein.
""".trimIndent()
            ),

            // ─────────────────────────────────────────────────────
            // 15. MEAL PREP GRUNDLAGEN
            // ─────────────────────────────────────────────────────
            KnowledgeTopic(
                id = "meal_prep",
                title = "Meal Prep Grundlagen",
                summary = "Planung, Haltbarkeit, Batch-Cooking und Container-Tipps.",
                difficulty = "beginner",
                studyRefs = listOf(
                    "Ducrot P et al. (2017), Meal planning is associated with food variety, diet quality and body weight status, Int J Behav Nutr Phys Act",
                    "Monsivais P et al. (2014), Time spent on home food preparation and indicators of healthy eating, Am J Prev Med",
                    "Fulkerson JA et al. (2011), A review of associations between family or shared meal frequency and dietary and weight status outcomes, J Nutr Educ Behav"
                ),
                content = """
## Warum Meal Prep?

Meal Prep — die Vorbereitungsplanung und das Vorkochen von Mahlzeiten — ist eine der effektivsten Strategien, um eine gesunde Ernährung konsistent umzusetzen. Ducrot et al. (2017) zeigten in einer Studie mit 40'000 Teilnehmern, dass Personen, die ihre Mahlzeiten planen, eine signifikant höhere Ernährungsqualität aufweisen und ein geringeres Übergewichtsrisiko haben.

## Schritt 1: Wochenplanung

Alles beginnt mit einem Plan. Definiere zunächst deine täglichen Makros (Kalorien, Protein, Kohlenhydrate, Fette), dann wähle Rezepte aus, die zu deinen Zielen passen. Plane 4–5 verschiedene Hauptmahlzeiten für die Woche und kaufe entsprechend ein.

• Sonntag = Planungs- und Einkaufstag
• 4–5 verschiedene Hauptmahlzeiten pro Woche
• Rezepte nach Makros wählen, nicht nur nach Geschmack
• Einkaufsliste nach Kategorien sortieren (Gemüse, Protein, Stärke)

## Schritt 2: Batch-Cooking

Batch-Cooking bedeutet, grössere Mengen auf einmal zu kochen. Bereite Proteinquellen, Kohlenhydrate und Gemüse separat in grossen Mengen vor. So kannst du sie flexibel kombinieren.

• Proteine: 1.5 kg Pouletbrust, 500 g Rinderhack, 12 Eier hart kochen
• Kohlenhydrate: 1 kg Reis, 1 kg Süsskartoffeln, 500 g Haferflocken
• Gemüse: 1 kg Brokkoli, 500 g Paprika, 400 g Spinat
• Saucen/Dressings: Batch von Dressing, Hummus oder Pesto

## Schritt 3: Container und Lagerung

Die richtige Lagerung ist entscheidend für Haltbarkeit und Sicherheit. Glascontainer sind ideal — sie sind mikrowellensicher, geruchsneutral und nachhaltig. Beschrifte jeden Container mit Inhalt und Datum.

• Glascontainer: mikrowellengeeignet, kein BPA
• Im Kühlschrank: 3–4 Tage haltbar
• Im Tiefkühler: 2–3 Monate haltbar
• Reis: maximal 1 Tag im Kühlschrank (Bacillus cereus-Risiko), besser einfrieren
• Poulet: gekocht 3–4 Tage im Kühlschrank, 3 Monate Tiefkühler

## Haltbarkeitsübersicht

Gekochtes Fleisch hält 3–4 Tage im Kühlschrank, gekochter Reis nur 1 Tag (dann einfrieren), gekochtes Gemüse 3–5 Tage, hart gekochte Eier 7 Tage. Immer auf Geruch und Aussehen prüfen. Im Zweifelsfall: wegwerfen.

• Donnerstag = zweiter kleiner Prep-Tag für Frische
• Freitag–Sonntag: frisch kochen oder Resteverwertung
• Tiefkühlgemüse als Back-up: nährstoffreich wie frisch!
• Snacks vorportionieren: Nüsse, Obst, Proteinriegel

## Tipps für den Einstieg

Starte klein — prepte zunächst nur das Mittagessen für 3 Tage. Steigere dich dann auf alle Hauptmahlzeiten. Investiere in gute Container, eine Küchenwaage und gewöhne dir an, alles zu wiegen und zu tracken. Die erste Stunde Meal Prep spart dir unter der Woche 5+ Stunden und zahlreiche Fast-Food-Entscheidungen.
""".trimIndent()
            )
        )
    }
}
