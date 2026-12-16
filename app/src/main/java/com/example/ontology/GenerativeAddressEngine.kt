package com.example.ontology

import com.example.engine.AstrologyTranslationEngine
import com.example.engine.PlanetBody
import com.example.engine.PlanetaryActivation
import com.example.engine.ZodiacFrame
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Canonical 5 Macro Dimensions from Proportion of Perspective / Generative Address Morphology.
 */
enum class MacroDimension(
    val displayName: String,
    val question: String,
    val shape: String,
    val chainText: String,
    val roleSummary: String,
) {
    MOVEMENT(
        displayName = "Movement",
        question = "WHEN",
        shape = "stacked",
        chainText = "Movement is Energy. Energy is Creation. Creation is Seeing. Seeing is Landscape. Landscape is Environment.",
        roleSummary = "Timed positions, kinetic flux, and environmental dynamics.",
    ),
    EVOLUTION(
        displayName = "Evolution",
        question = "WHY",
        shape = "sideways",
        chainText = "Evolution is Gravity. Gravity is Memory. Memory is Taste. Taste is Love. Love is Light.",
        roleSummary = "Traceable transformations, memory lineage, and directional synthesis.",
    ),
    BEING(
        displayName = "Being",
        question = "WHO",
        shape = "sequence",
        chainText = "Being is Matter. Matter is. Matter is Touch. Touch is Sex. Sex is Survival.",
        roleSummary = "Embodied identity, personality coordinates, and autonomous agency.",
    ),
    DESIGN(
        displayName = "Design",
        question = "WHAT",
        shape = "ternary",
        chainText = "Design is Structure. Structure is Progress. Progress is Smelt. Smelling is Life. Life is Art.",
        roleSummary = "Structural mechanics, Tzolk'in (13x20) cadence, and ternary composition.",
    ),
    SPACE(
        displayName = "Space",
        question = "WHERE",
        shape = "unresolved",
        chainText = "Space is Form. Form is Illusion. Illusion is Hearing. Hearing is Music. Music is Freedom.",
        roleSummary = "Relational topology arising from the other dimensions (shape preserved as unresolved).",
    ),
}

enum class FieldStatus { SUPPLIED, DERIVED, UNRESOLVED }

data class CoordinateProvenance(
    val field: String,
    val value: String?,
    val status: FieldStatus,
    val source: String?,
)

/**
 * Canonical 13-coordinate Generative Address System:
 * [dimension, planetary, zodiac, gate, line, color, tone, base, degree, minute, second, arcAxis, house]
 * Never fabricates unresolved coordinates; preserves explicit provenance.
 */
data class GenerativeAddress(
    val dimension: MacroDimension,
    val planetary: String?,
    val zodiac: String?,
    val gate: Int?,
    val line: Int?,
    val color: Int?,
    val tone: Int?,
    val base: Int?,
    val degree: Int?,
    val minute: Int?,
    val second: Int?,
    val arcAxis: String?,
    val house: Int?,
    val provenance: Map<String, CoordinateProvenance>,
    val isComplete: Boolean,
    val vector5D: List<Double>,
    val epistemicStatus: String,
) {
    fun shortUri(): String {
        val d = dimension.displayName.lowercase()
        val p = planetary?.lowercase()?.replace(" ", "_") ?: "unresolved"
        val g = gate?.let { "g$it" } ?: "g_"
        val l = line?.let { "l$it" } ?: "l_"
        val c = color?.let { "c$it" } ?: "c_"
        val t = tone?.let { "t$it" } ?: "t_"
        val b = base?.let { "b$it" } ?: "b_"
        val z = zodiac?.lowercase()?.take(3) ?: "unk"
        return "pop://$d/$p/$z/$g.$l.$c.$t.$b"
    }

    fun fieldRows(): List<Pair<String, CoordinateProvenance>> =
        COORDINATE_ORDER.map { field ->
            field to (provenance[field] ?: CoordinateProvenance(field, null, FieldStatus.UNRESOLVED, null))
        }

    companion object {
        val COORDINATE_ORDER = listOf(
            "dimension", "planetary", "zodiac", "gate", "line", "color", "tone", "base",
            "degree", "minute", "second", "arcAxis", "house"
        )
    }
}

data class ChainStep(
    val from: String,
    val to: String,
    val hold: Boolean,
)

data class DimensionalArrangement(
    val dimension: MacroDimension,
    val shape: String,
    val steps: List<ChainStep>,
    val terms: List<String>,
    val rotatedFields: List<String>,
    val tzolkinTone: Int?,
    val tzolkinSign: Int?,
    val layers: List<String>,
    val unresolvedNote: String?,
)

object GenerativeAddressEngine {

    private val ZODIAC_SIGNS = listOf(
        "Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo",
        "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces"
    )

    private val GATE_WHEEL = listOf(
        41, 19, 13, 49, 30, 55, 37, 63, 22, 36, 25, 17, 21, 51, 42, 3,
        27, 24, 2, 23, 8, 20, 16, 35, 45, 12, 15, 52, 39, 53, 62, 56,
        31, 33, 7, 4, 29, 59, 40, 64, 47, 6, 46, 18, 48, 57, 32, 50,
        28, 44, 1, 43, 14, 34, 9, 5, 26, 11, 10, 58, 38, 54, 61, 60
    )

    fun fromPlanetaryActivation(
        activation: PlanetaryActivation,
        dimension: MacroDimension,
        frame: ZodiacFrame,
        house: Int? = null,
    ): GenerativeAddress {
        val normLon = ((activation.lonDeg % 360.0) + 360.0) % 360.0
        val signIndex = (normLon / 30.0).toInt().coerceIn(0, 11)
        val degInSign = normLon % 30.0
        val deg = floor(degInSign).toInt()
        val minFloat = (degInSign - deg) * 60.0
        val min = floor(minFloat).toInt().coerceIn(0, 59)
        val sec = floor((minFloat - min) * 60.0).toInt().coerceIn(0, 59)
        val arcAxis = when {
            activation.retrograde -> "Diagonal-Retrograde"
            activation.line <= 3 -> "Horizontal-Lower"
            else -> "Vertical-Upper"
        }

        val vec = vectorFromGate(activation.gate, activation.line, dimension)
        return buildValidatedAddress(
            dimension = dimension,
            planetary = activation.body.displayName,
            zodiac = ZODIAC_SIGNS[signIndex],
            gate = activation.gate,
            line = activation.line,
            color = activation.color,
            tone = activation.tone,
            base = activation.base,
            degree = deg,
            minute = min,
            second = sec,
            arcAxis = arcAxis,
            house = house,
            source = "EphemerisEngine (${frame.shortLabel})",
            vector5D = vec,
            epistemicStatus = "Calculated astronomical coordinate in ${frame.label}",
        )
    }

    /**
     * Derives an ontological Generative Address for any ingested concept, text, reflection,
     * experiment, or signal based on intrinsic structure, Bantu noun class, and spacetime signals.
     * Unresolved astronomical fields (e.g., house if not astrological) remain explicitly UNRESOLVED.
     */
    fun addressForConcept(
        text: String,
        kind: String,
        nounClass: BantuNounClass,
        tokens: List<String>,
        neighborCount: Int = 0,
        preferredDimension: MacroDimension? = null,
    ): GenerativeAddress {
        val dim = preferredDimension ?: inferDimension(text, kind, nounClass)
        val clean = text.trim()
        val seed = clean.fold(17) { acc, ch -> (acc * 31 + ch.code) and 0x7FFFFFFF }
        val gate = GATE_WHEEL[seed % GATE_WHEEL.size]
        val line = (tokens.size % 6) + 1
        val color = (clean.length % 6) + 1
        val tone = ((neighborCount + 1) % 6).let { if (it == 0) 6 else it }
        val base = ((dim.ordinal + nounClass.ordinal) % 5) + 1
        val zodiac = ZODIAC_SIGNS[(seed / 64) % 12]
        val deg = seed % 30
        val min = (clean.length * 7) % 60
        val sec = (tokens.size * 13) % 60
        val arcAxis = when (dim) {
            MacroDimension.MOVEMENT -> "Vertical"
            MacroDimension.EVOLUTION -> "Diagonal"
            MacroDimension.BEING -> "Horizontal"
            MacroDimension.DESIGN -> "Ternary"
            MacroDimension.SPACE -> null // explicitly unresolved shape
        }

        val vMovement = ((tokens.count { it in MOVEMENT_WORDS } * 0.18) + (if (dim == MacroDimension.MOVEMENT) 0.45 else 0.18)).coerceIn(0.08, 0.96)
        val vEvolution = ((tokens.count { it in EVOLUTION_WORDS } * 0.18) + (if (dim == MacroDimension.EVOLUTION) 0.45 else 0.22)).coerceIn(0.08, 0.96)
        val vBeing = ((tokens.count { it in BEING_WORDS } * 0.18) + (if (dim == MacroDimension.BEING) 0.45 else 0.20)).coerceIn(0.08, 0.96)
        val vDesign = ((tokens.count { it in DESIGN_WORDS } * 0.18) + (if (nounClass != BantuNounClass.TEXT) 0.35 else 0.22)).coerceIn(0.08, 0.96)
        val vSpace = ((neighborCount * 0.14) + (if (dim == MacroDimension.SPACE) 0.42 else 0.18)).coerceIn(0.08, 0.96)

        val vec = listOf(vMovement, vEvolution, vBeing, vDesign, vSpace).map {
            (it * 1000.0).roundToInt() / 1000.0
        }

        return buildValidatedAddress(
            dimension = dim,
            planetary = "Semantic-${nounClass.prefixLabel}",
            zodiac = zodiac,
            gate = gate,
            line = line,
            color = color,
            tone = tone,
            base = base,
            degree = deg,
            minute = min,
            second = sec,
            arcAxis = arcAxis,
            house = if (neighborCount > 0) ((neighborCount - 1) % 12) + 1 else null,
            source = "BantuMorphology(${nounClass.displayName}) + Ontology5D",
            vector5D = vec,
            epistemicStatus = "Derived semantic coordinate ($kind); missing geometric fields preserved as unresolved",
        )
    }

    fun buildValidatedAddress(
        dimension: MacroDimension,
        planetary: String?,
        zodiac: String?,
        gate: Int?,
        line: Int?,
        color: Int?,
        tone: Int?,
        base: Int?,
        degree: Int?,
        minute: Int?,
        second: Int?,
        arcAxis: String?,
        house: Int?,
        source: String,
        vector5D: List<Double>,
        epistemicStatus: String,
    ): GenerativeAddress {
        val rawMap = mapOf(
            "dimension" to dimension.displayName,
            "planetary" to planetary,
            "zodiac" to zodiac,
            "gate" to gate?.coerceIn(1, 64)?.toString(),
            "line" to line?.coerceIn(1, 6)?.toString(),
            "color" to color?.coerceIn(1, 6)?.toString(),
            "tone" to tone?.coerceIn(1, 6)?.toString(),
            "base" to base?.coerceIn(1, 5)?.toString(),
            "degree" to degree?.coerceIn(0, 359)?.toString(),
            "minute" to minute?.coerceIn(0, 59)?.toString(),
            "second" to second?.coerceIn(0, 59)?.toString(),
            "arcAxis" to arcAxis,
            "house" to house?.coerceIn(1, 12)?.toString(),
        )
        val prov = GenerativeAddress.COORDINATE_ORDER.associateWith { field ->
            val v = rawMap[field]
            if (v.isNullOrBlank()) {
                CoordinateProvenance(field, null, FieldStatus.UNRESOLVED, null)
            } else {
                CoordinateProvenance(field, v, FieldStatus.SUPPLIED, source)
            }
        }
        val complete = prov.values.all { it.status != FieldStatus.UNRESOLVED }
        return GenerativeAddress(
            dimension = dimension,
            planetary = rawMap["planetary"],
            zodiac = rawMap["zodiac"],
            gate = gate?.coerceIn(1, 64),
            line = line?.coerceIn(1, 6),
            color = color?.coerceIn(1, 6),
            tone = tone?.coerceIn(1, 6),
            base = base?.coerceIn(1, 5),
            degree = degree?.coerceIn(0, 359),
            minute = minute?.coerceIn(0, 59),
            second = second?.coerceIn(0, 59),
            arcAxis = arcAxis,
            house = house?.coerceIn(1, 12),
            provenance = prov,
            isComplete = complete,
            vector5D = vector5D,
            epistemicStatus = epistemicStatus,
        )
    }

    /**
     * Ports dimensions.mjs: walks the dimension's chain, places the gate in the walk
     * (Tzolk'in 13x20 for Design), rotates the 13 coordinate fields, and shapes the layers.
     */
    fun arrangeInDimension(
        address: GenerativeAddress,
        dimension: MacroDimension = address.dimension,
        tick: Int = 0,
    ): DimensionalArrangement {
        val (steps, terms) = walkChain(dimension.chainText)
        val gate = address.gate ?: 41
        val walkIdx = GATE_WHEEL.indexOf(gate).let { if (it < 0) 0 else it }
        val tzolkTone = if (dimension == MacroDimension.DESIGN) ((walkIdx + tick) % 13) + 1 else null
        val tzolkSign = if (dimension == MacroDimension.DESIGN) ((walkIdx + tick) % 20) + 1 else null

        val fields = GenerativeAddress.COORDINATE_ORDER
        val shift = walkIdx % fields.size
        val rotated = List(fields.size) { i -> fields[(i + shift) % fields.size] }
        val prov = address.provenance

        val labelOf: (String) -> String = { f ->
            val v = prov[f]?.value ?: "?"
            "$f=$v"
        }

        val layers = when (dimension.shape) {
            "stacked" -> {
                val n = terms.size.coerceAtLeast(1)
                (0 until n).map { i ->
                    val cols = rotated.indices.filter { it % n == i }.map { labelOf(rotated[it]) }
                    "${terms[i]} -> ${cols.joinToString(", ")}"
                }
            }
            "sideways" -> {
                val n = terms.size.coerceAtLeast(1)
                (0 until n).map { i ->
                    val row = rotated.indices.filter { it % n == i }.map { rotated[it] }
                    val left = row.filterIndexed { idx, _ -> idx % 2 == 0 }.joinToString(", ", transform = labelOf)
                    val right = row.filterIndexed { idx, _ -> idx % 2 == 1 }.joinToString(", ", transform = labelOf)
                    "${terms[i]}: [$left] <-> [$right]"
                }
            }
            "sequence" -> {
                val n = terms.size.coerceAtLeast(1)
                val out = mutableListOf<String>()
                var li = 0
                steps.forEach { step ->
                    if (step.hold) {
                        out += "${step.from} [HOLD] -> repeats layer $li"
                    } else {
                        val slice = rotated.indices.filter { it % n == li }.joinToString(", ") { labelOf(rotated[it]) }
                        out += "${step.from} -> ${step.to}: $slice"
                        li++
                    }
                }
                out
            }
            "ternary" -> {
                rotated.chunked(3).mapIndexed { idx, grp ->
                    val m = grp.getOrNull(0)?.let(labelOf) ?: "—"
                    val z = grp.getOrNull(1)?.let(labelOf) ?: "—"
                    val p = grp.getOrNull(2)?.let(labelOf) ?: "—"
                    "Triad ${idx + 1} (- / 0 / +): $m | $z | $p"
                }
            }
            else -> listOf("Unresolved shape: ${rotated.joinToString(" · ", transform = labelOf)}")
        }

        return DimensionalArrangement(
            dimension = dimension,
            shape = dimension.shape,
            steps = steps,
            terms = terms,
            rotatedFields = rotated,
            tzolkinTone = tzolkTone,
            tzolkinSign = tzolkSign,
            layers = layers,
            unresolvedNote = if (dimension == MacroDimension.SPACE) {
                "Space shape preserved as unresolved per canonical specification (no invented geometry)."
            } else null,
        )
    }

    fun throughAllDimensions(address: GenerativeAddress, tick: Int = 0): List<DimensionalArrangement> =
        MacroDimension.entries.map { arrangeInDimension(address, it, tick) }

    private fun walkChain(text: String): Pair<List<ChainStep>, List<String>> {
        val norm: (String) -> String = { w ->
            w.lowercase().removeSuffix("ing").removeSuffix("t")
        }
        val steps = mutableListOf<ChainStep>()
        val terms = mutableListOf<String>()
        text.split(".").map { it.trim() }.filter { it.isNotEmpty() }.forEach { sentence ->
            val parts = sentence.split(Regex("\\s+is\\s*"), limit = 2)
            val from = parts[0].trim()
            val to = parts.getOrNull(1)?.trim().orEmpty()
            if (terms.isEmpty()) terms += from
            val isNew = to.isNotEmpty() && terms.none { norm(it) == norm(to) }
            steps += ChainStep(from = from, to = to.ifEmpty { from }, hold = !isNew)
            if (isNew) terms += to
        }
        return steps to terms
    }

    private fun inferDimension(text: String, kind: String, nounClass: BantuNounClass): MacroDimension {
        val lower = text.lowercase()
        return when {
            nounClass == BantuNounClass.MUSIC || kind.contains("space", true) -> MacroDimension.SPACE
            kind.contains("experiment", true) || lower.contains("hypothesis") || lower.contains("pattern") -> MacroDimension.DESIGN
            lower.contains("time") || lower.contains("energy") || lower.contains("action") || lower.contains("move") -> MacroDimension.MOVEMENT
            lower.contains("learn") || lower.contains("memory") || lower.contains("evolve") || lower.contains("why") -> MacroDimension.EVOLUTION
            else -> MacroDimension.BEING
        }
    }

    private fun vectorFromGate(gate: Int, line: Int, dim: MacroDimension): List<Double> {
        val info = AstrologyTranslationEngine.booleanInfoForGate(gate)
        val yangRatio = info.yangCount / 6.0
        val lineRatio = line / 6.0
        val m = (if (dim == MacroDimension.MOVEMENT) 0.55 else 0.25) + yangRatio * 0.35
        val e = (if (dim == MacroDimension.EVOLUTION) 0.55 else 0.25) + (info.loShuPairSum / 18.0) * 0.35
        val b = (if (dim == MacroDimension.BEING) 0.55 else 0.25) + lineRatio * 0.35
        val d = (if (dim == MacroDimension.DESIGN) 0.55 else 0.25) + (1.0 - yangRatio) * 0.35
        val s = (if (dim == MacroDimension.SPACE) 0.55 else 0.25) + ((gate % 12) / 12.0) * 0.35
        return listOf(m, e, b, d, s).map { (it.coerceIn(0.05, 0.98) * 1000.0).roundToInt() / 1000.0 }
    }

    private val MOVEMENT_WORDS = setOf("move", "energy", "action", "flow", "pulse", "time", "transit", "shift", "walk", "kinetic")
    private val EVOLUTION_WORDS = setOf("learn", "memory", "adapt", "evolve", "grow", "history", "taste", "love", "light", "pattern")
    private val BEING_WORDS = setOf("self", "identity", "body", "feel", "somatic", "being", "presence", "voice", "awareness", "matter")
    private val DESIGN_WORDS = setOf("structure", "system", "gate", "channel", "design", "code", "logic", "model", "formula", "graph")
}
