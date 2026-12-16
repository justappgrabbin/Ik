package com.example.cultivation

/**
 * Ports automind-resonance-network/automind/resonance/cultivation.py & stellar_lab.py.
 * Maintains the 6 Cultivation OS layers and strict epistemic boundary states
 * between Calculated Potential and Empirical Observation.
 */
data class CultivationProtocol(
    val layerNumber: Int,
    val osName: String,
    val title: String,
    val targetOption: String,
    val alternativeOption: String,
    val prompt: String,
)

enum class EpistemicEvidenceState(val label: String, val rank: Int) {
    PREDICTED("Predicted", 1),
    OBSERVED("Observed", 2),
    REPLICATED("Replicated", 3),
    GENERALIZED("Generalized", 4),
    ESTABLISHED("Established", 5),
}

enum class ObservationDimension(val label: String) {
    OBSERVED_BEHAVIOR("Observed Behavior"),
    DEVELOPED_CAPABILITY("Developed Capability"),
    ENVIRONMENTAL_INFLUENCE("Environmental Influence"),
    EMERGING_INTEREST("Emerging Interest"),
    INDIVIDUAL_GROWTH("Individual Growth"),
}

object CultivationCatalog {
    val protocols: List<CultivationProtocol> = listOf(
        CultivationProtocol(
            layerNumber = 1,
            osName = "Body OS",
            title = "Baseline before demand",
            targetOption = "Take a brief walk",
            alternativeOption = "Take a water & breath pause",
            prompt = "Before focused cognitive demand, choose a brief walk or a grounding water pause.",
        ),
        CultivationProtocol(
            layerNumber = 2,
            osName = "Crisis OS",
            title = "Space before impulse",
            targetOption = "Write a private note before responding",
            alternativeOption = "Take three slow breaths before responding",
            prompt = "Before answering pressure or making a commitment, create space with a note or three breaths.",
        ),
        CultivationProtocol(
            layerNumber = 3,
            osName = "Time OS",
            title = "One protected block",
            targetOption = "Work in one deep morning block",
            alternativeOption = "Work in one deep afternoon block",
            prompt = "Protect one single uninterrupted focus block for your highest-leverage work.",
        ),
        CultivationProtocol(
            layerNumber = 4,
            osName = "Relationship OS",
            title = "Signal before pressure",
            targetOption = "Clarify capacity in writing",
            alternativeOption = "Discuss alignment in live conversation",
            prompt = "When a commitment feels uncertain, surface capacity explicitly before friction compounds.",
        ),
        CultivationProtocol(
            layerNumber = 5,
            osName = "Decision OS",
            title = "Decisions with a holding period",
            targetOption = "List reversible options first",
            alternativeOption = "List non-negotiable constraints first",
            prompt = "Honoring your inner authority, separate reversible experiments from fixed constraints.",
        ),
        CultivationProtocol(
            layerNumber = 6,
            osName = "Identity OS",
            title = "Self-defined direction",
            targetOption = "Record your next step privately",
            alternativeOption = "Test your direction with a trusted peer",
            prompt = "Keep your blueprint as a hypothesis: articulate the next step in your own words.",
        ),
    )
}
