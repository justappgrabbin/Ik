package com.example.engine

import android.content.Context
import kotlin.math.roundToInt

data class FrameBooleanComparison(
    val targetFrame: ZodiacFrame,
    val personalitySunDelta: AstrologyTranslationEngine.BooleanDelta,
    val designSunDelta: AstrologyTranslationEngine.BooleanDelta,
    val sharedGateCount: Int,
    val sharedChannelCount: Int,
)

data class FourChartSynthesis(
    val input: BirthInput,
    val chartsByFrame: Map<ZodiacFrame, CalculatedChart>,
    val tropical: CalculatedChart,
    val draconicMean: CalculatedChart,
    val draconicTrue: CalculatedChart,
    val siderealFagan: CalculatedChart,
    val invariantGates: List<Int>,
    val invariantCenters: List<CenterId>,
    val frameComparisons: List<FrameBooleanComparison>,
    val baseline5DVector: List<Double>, // [Movement, Evolution, Being, Design, Space]
    val multidimensionalSummary: String,
    val epistemicBoundaryNote: String,
)

object FourChartSynthesisEngine {

    fun calculateFourCharts(
        input: BirthInput,
        context: Context,
    ): FourChartSynthesis {
        val tropical = BodyGraphAnalyzer.calculateChartInFrame(input, ZodiacFrame.TROPICAL, context)
        val dracMean = BodyGraphAnalyzer.calculateChartInFrame(input, ZodiacFrame.DRACONIC_MEAN, context)
        val dracTrue = BodyGraphAnalyzer.calculateChartInFrame(input, ZodiacFrame.DRACONIC_TRUE, context)
        val sidereal = BodyGraphAnalyzer.calculateChartInFrame(input, ZodiacFrame.SIDEREAL_FAGAN, context)

        val charts = linkedMapOf(
            ZodiacFrame.TROPICAL to tropical,
            ZodiacFrame.DRACONIC_MEAN to dracMean,
            ZodiacFrame.DRACONIC_TRUE to dracTrue,
            ZodiacFrame.SIDEREAL_FAGAN to sidereal,
        )

        val gateFrequencies = mutableMapOf<Int, Int>()
        val centerFrequencies = mutableMapOf<CenterId, Int>()
        charts.values.forEach { chart ->
            chart.allActivatedGateNumbers.forEach { g ->
                gateFrequencies[g] = (gateFrequencies[g] ?: 0) + 1
            }
            chart.definedCenters.forEach { c ->
                centerFrequencies[c] = (centerFrequencies[c] ?: 0) + 1
            }
        }

        val invariantGates = gateFrequencies.filterValues { it >= 3 }.keys.sorted()
        val invariantCenters = centerFrequencies.filterValues { it >= 3 }.keys.toList()

        val tropPSun = tropical.personalityActivations.first { it.body == PlanetBody.SUN }.gate
        val tropDSun = tropical.designActivations.first { it.body == PlanetBody.SUN }.gate

        val comparisons = listOf(ZodiacFrame.DRACONIC_MEAN, ZodiacFrame.DRACONIC_TRUE, ZodiacFrame.SIDEREAL_FAGAN).map { frame ->
            val target = charts.getValue(frame)
            val targetPSun = target.personalityActivations.first { it.body == PlanetBody.SUN }.gate
            val targetDSun = target.designActivations.first { it.body == PlanetBody.SUN }.gate
            val sharedGates = tropical.allActivatedGateNumbers.intersect(target.allActivatedGateNumbers).size
            val tropCh = tropical.definedChannels.map { it.id }.toSet()
            val targCh = target.definedChannels.map { it.id }.toSet()
            FrameBooleanComparison(
                targetFrame = frame,
                personalitySunDelta = AstrologyTranslationEngine.compareGatesBoolean(tropPSun, targetPSun, frame),
                designSunDelta = AstrologyTranslationEngine.compareGatesBoolean(tropDSun, targetDSun, frame),
                sharedGateCount = sharedGates,
                sharedChannelCount = tropCh.intersect(targCh).size,
            )
        }

        // Compute normalized 5D Ontological State Vector [Movement, Evolution, Being, Design, Space]
        // from structural chart properties (strictly labeled as calculated baseline).
        val movement = ((tropical.motorCenterCount / 4.0) * 0.65 + (dracTrue.motorCenterCount / 4.0) * 0.35)
            .coerceIn(0.12, 0.96)
        val avgHamming = comparisons.map { it.personalitySunDelta.hammingDistance / 6.0 }.average()
        val evolution = (0.35 + avgHamming * 0.55).coerceIn(0.15, 0.95)
        val being = ((tropical.definedCenters.size / 9.0) * 0.7 + (invariantCenters.size / 9.0) * 0.3)
            .coerceIn(0.12, 0.95)
        val design = ((dracMean.definedChannels.size.coerceAtMost(8) / 8.0) * 0.6 +
            (tropical.definedChannels.size.coerceAtMost(8) / 8.0) * 0.4).coerceIn(0.15, 0.95)
        val space = (((tropical.undefinedCenters.size + sidereal.undefinedCenters.size) / 18.0) * 0.75 + 0.15)
            .coerceIn(0.15, 0.95)

        val vector = listOf(movement, evolution, being, design, space).map {
            (it * 1000.0).roundToInt() / 1000.0
        }

        val summary = buildString {
            append("${tropical.type.name} (${tropical.profile.code}) · ${tropical.authority.name}. ")
            append("Across 4 zodiac frames, ${invariantGates.size} gates remain structurally invariant ")
            if (invariantGates.isNotEmpty()) {
                append("(${invariantGates.take(6).joinToString(", ") { "G$it" }}) ")
            }
            append("while Sun shifts from G$tropPSun (Tropical) -> G${dracMean.personalityActivations.first { it.body == PlanetBody.SUN }.gate} (Draconic Mean) -> G${dracTrue.personalityActivations.first { it.body == PlanetBody.SUN }.gate} (Draconic True) -> G${sidereal.personalityActivations.first { it.body == PlanetBody.SUN }.gate} (Fagan Sidereal).")
        }

        return FourChartSynthesis(
            input = input,
            chartsByFrame = charts,
            tropical = tropical,
            draconicMean = dracMean,
            draconicTrue = dracTrue,
            siderealFagan = sidereal,
            invariantGates = invariantGates,
            invariantCenters = invariantCenters,
            frameComparisons = comparisons,
            baseline5DVector = vector,
            multidimensionalSummary = summary,
            epistemicBoundaryNote = "Calculated Potential Only: This 4-chart synthesis models astronomical coordinate baselines and hypothesis tendencies. Observed behavior, developed capabilities, and empirical evidence remain stored separately.",
        )
    }
}
