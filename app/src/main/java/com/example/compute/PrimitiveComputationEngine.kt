package com.example.compute

import com.example.engine.AstrologyTranslationEngine
import com.example.ontology.BantuMorphologyEngine
import kotlin.math.abs

data class PrimitiveProbeResult(
    val primitiveId: String,
    val sourceAttribution: String,
    val description: String,
    val inputSample: String,
    val expectedSample: String,
    val actualOutput: String,
    val passed: Boolean,
)

data class PrimitiveStepResult(
    val primitiveId: String,
    val output: String,
    val notes: String,
)

data class PipelineExecutionResult(
    val initialInput: String,
    val steps: List<PrimitiveStepResult>,
    val finalOutput: String,
)

/**
 * Ports Experiential-swarm/source/dual-swarm/primitives.mjs, hextemporal.mjs, hexcodec.mjs,
 * and Automind-wb/PrimitiveComposer.kt into pure Kotlin composable primitives with self-probes.
 */
object PrimitiveComputationEngine {

    val availablePrimitives: List<String> = listOf(
        "Tokenizer",
        "Lexer",
        "BantuCoarse",
        "Retrograde",
        "ATO_XNOR",
        "Comparator",
        "Resolver",
        "TemporalGate",
        "HexCodecPack",
        "HexagramXOR",
        "WalshHadamard8x8",
    )

    fun describePrimitive(id: String): String = when (id) {
        "Tokenizer" -> "Splits input into canonical lowercase lexical & symbolic tokens (reading.js)."
        "Lexer" -> "Tags each token with structural kind [word | num | sym]."
        "BantuCoarse" -> "Polymorphic coarse signature via Bantu noun class (Text, Music, Image, Video)."
        "Retrograde" -> "Reversive structural inversion preserving token/note sequence."
        "ATO_XNOR" -> "Klein (1983) XNOR star bitvector equivalence: input format '1100|1010'."
        "Comparator" -> "Ternary comparator (-1, 0, +1): input format '3|1'."
        "Resolver" -> "DISEMINER transitive closure over dependency links: 'a->b,b->c|a->c'."
        "TemporalGate" -> "Order-sensitive state automaton (a->b = GFP, b->a = null): 'a b'."
        "HexCodecPack" -> "Bit-packs 5D address [dim,planet,house,sec,pos] into integer codec: '0,0,1,0,5'."
        "HexagramXOR" -> "Computes 6-bit Boolean XOR Hamming delta between two gates: '13|49'."
        "WalshHadamard8x8" -> "8x8 Walsh-Hadamard block transform returning dominant hexagram pattern (1..63)."
        else -> "Custom primitive."
    }

    fun executeSingle(id: String, input: String): PrimitiveStepResult {
        val trimmed = input.trim()
        val output = when (id) {
            "Tokenizer" -> tokenize(trimmed).joinToString(" ")
            "Lexer" -> tokenize(trimmed).joinToString(", ") { tok ->
                val kind = when {
                    tok.all { it.isDigit() } -> "num"
                    tok.all { it.isLetter() || it == '_' } -> "word"
                    else -> "sym"
                }
                "[$tok:$kind]"
            }
            "BantuCoarse" -> {
                val b = BantuMorphologyEngine.classifyInput(trimmed)
                "${b.nounClass.displayName} (${b.resolvedAllomorphs["Coarse"]}): ${b.coarseSignature}"
            }
            "Retrograde" -> trimmed.split(Regex("\\s+")).filter { it.isNotEmpty() }.reversed().joinToString(" ")
            "ATO_XNOR" -> {
                val parts = trimmed.split("|", ",", " ").filter { it.isNotBlank() }
                val a = parts.getOrNull(0) ?: "1100"
                val b = parts.getOrNull(1) ?: "1010"
                atoXnor(a, b)
            }
            "Comparator" -> {
                val nums = Regex("-?\\d+(?:\\.\\d+)?").findAll(trimmed).map { it.value.toDouble() }.toList()
                val a = nums.getOrNull(0) ?: 0.0
                val b = nums.getOrNull(1) ?: 0.0
                ternaryCompare(a, b).toString()
            }
            "Resolver" -> {
                val sections = trimmed.split("|")
                val linksRaw = sections.getOrNull(0).orEmpty()
                val askRaw = sections.getOrNull(1) ?: linksRaw
                val links = parsePairs(linksRaw)
                val asks = parsePairs(askRaw)
                val res = resolveClosure(links, asks)
                if (res.possible) "possible=true (closure verified)" else "possible=false missing=${res.missing}"
            }
            "TemporalGate" -> {
                val events = trimmed.split(Regex("[\\s,]+")).filter { it.isNotEmpty() }
                runTemporalGate(events) ?: "null"
            }
            "HexCodecPack" -> {
                val nums = Regex("\\d+").findAll(trimmed).map { it.value.toInt() }.toList()
                val dim = nums.getOrNull(0) ?: 0
                val planet = nums.getOrNull(1) ?: 0
                val house = nums.getOrNull(2) ?: 1
                val sec = nums.getOrNull(3) ?: 0
                val pos = nums.getOrNull(4) ?: 5
                val packed = packAddress(dim, planet, house, sec, pos)
                val unpacked = unpackAddress(packed)
                "packed=$packed -> unpacked=${unpacked.joinToString(",")}"
            }
            "HexagramXOR" -> {
                val gates = Regex("\\d+").findAll(trimmed).map { it.value.toInt().coerceIn(1, 64) }.toList()
                val g1 = gates.getOrNull(0) ?: 13
                val g2 = gates.getOrNull(1) ?: 49
                val b1 = AstrologyTranslationEngine.booleanInfoForGate(g1)
                val b2 = AstrologyTranslationEngine.booleanInfoForGate(g2)
                val delta = AstrologyTranslationEngine.compareGatesBoolean(g1, g2, com.example.engine.ZodiacFrame.DRACONIC_MEAN)
                "G$g1(${b1.binaryBottomToTop}) XOR G$g2(${b2.binaryBottomToTop}) = ${delta.xorMask} (Hamming=${delta.hammingDistance}, flipped=${delta.flippedLines})"
            }
            "WalshHadamard8x8" -> {
                val dominant = dominantWalshPattern(trimmed)
                "dominantPattern=H$dominant (64-basis Walsh-Hadamard)"
            }
            else -> trimmed
        }
        return PrimitiveStepResult(
            primitiveId = id,
            output = output,
            notes = describePrimitive(id),
        )
    }

    fun executePipeline(primitiveIds: List<String>, initialInput: String): PipelineExecutionResult {
        var current = initialInput
        val steps = mutableListOf<PrimitiveStepResult>()
        primitiveIds.forEach { id ->
            val res = executeSingle(id, current)
            steps += res
            current = res.output
        }
        return PipelineExecutionResult(
            initialInput = initialInput,
            steps = steps,
            finalOutput = current,
        )
    }

    fun tokenize(input: String): List<String> =
        Regex("""[A-Za-z_][A-Za-z0-9_]*|\d+|[=+\-*/;:|]""")
            .findAll(input.lowercase())
            .map { it.value }
            .toList()

    fun atoXnor(a: String, b: String): String {
        val len = minOf(a.length, b.length)
        if (len == 0) return ""
        return buildString {
            for (i in 0 until len) {
                append(if (a[i] == b[i]) '1' else '0')
            }
        }
    }

    fun ternaryCompare(a: Double, b: Double): Int = when {
        a > b -> 1
        a < b -> -1
        else -> 0
    }

    data class ClosureResult(val possible: Boolean, val missing: List<Pair<String, String>>)

    fun resolveClosure(links: List<Pair<String, String>>, asks: List<Pair<String, String>>): ClosureResult {
        val adj = mutableMapOf<String, MutableSet<String>>()
        links.forEach { (u, v) -> adj.getOrPut(u) { mutableSetOf() }.add(v) }
        val reachable = mutableMapOf<String, Set<String>>()
        adj.keys.forEach { start ->
            val seen = mutableSetOf<String>()
            val q = ArrayDeque<String>()
            adj[start]?.forEach { q.addLast(it); seen.add(it) }
            while (q.isNotEmpty()) {
                val curr = q.removeFirst()
                adj[curr]?.forEach { nxt ->
                    if (seen.add(nxt)) q.addLast(nxt)
                }
            }
            reachable[start] = seen
        }
        val missing = asks.filter { (u, v) -> v !in (reachable[u] ?: emptySet()) }
        return ClosureResult(possible = missing.isEmpty(), missing = missing)
    }

    fun runTemporalGate(events: List<String>): String? {
        // Order-sensitive automaton from hextemporal.mjs: a -> RFP, then b -> GFP; b before a -> null
        var state = 0
        var out: String? = null
        for (e in events) {
            when {
                state == 0 && e == "a" -> { state = 1; out = "RFP" }
                state == 1 && e == "b" -> { state = 2; out = "GFP" }
                else -> { state = -1; out = null }
            }
        }
        return out
    }

    fun packAddress(dim: Int, planet: Int, house: Int, sec: Int, pos: Int): Int {
        // Canonical bit-packed hexcodec address (dimension 0..4, planet 0..12, house 1..12, sec 0..59, pos 0..5)
        val p = pos.coerceIn(0, 7)
        val s = sec.coerceIn(0, 63)
        val h = (house - 1).coerceIn(0, 15)
        val pl = planet.coerceIn(0, 15)
        val d = dim.coerceIn(0, 7)
        return (d shl 17) or (pl shl 13) or (h shl 9) or (s shl 3) or p
    }

    fun unpackAddress(packed: Int): List<Int> {
        val pos = packed and 0x7
        val sec = (packed shr 3) and 0x3F
        val house = ((packed shr 9) and 0xF) + 1
        val planet = (packed shr 13) and 0xF
        val dim = (packed shr 17) and 0x7
        return listOf(dim, planet, house, sec, pos)
    }

    fun dominantWalshPattern(seedText: String): Int {
        // Generates an 8x8 ramp/signal block from seedText (or uses ramp if generic) and runs 2D FWHT8.
        val block = Array(8) { y ->
            IntArray(8) { x ->
                if (seedText.equals("ramp", ignoreCase = true) || seedText.isBlank()) {
                    x * 32
                } else {
                    val idx = (y * 8 + x) % seedText.length
                    (seedText[idx].code * (x + 1)) % 256
                }
            }
        }
        val rows = Array(8) { y -> fwht8(block[y].map { it.toDouble() }.toDoubleArray()) }
        val coeffs = DoubleArray(64)
        for (u in 0 until 8) {
            val col = DoubleArray(8) { y -> rows[y][u] }
            val trans = fwht8(col)
            for (v in 0 until 8) {
                coeffs[(v shl 3) or u] = trans[v]
            }
        }
        var best = 1
        for (h in 2 until 64) {
            if (abs(coeffs[h]) > abs(coeffs[best])) best = h
        }
        return best
    }

    private fun fwht8(v: DoubleArray): DoubleArray {
        val a = v.copyOf()
        var step = 1
        while (step < 8) {
            var i = 0
            while (i < 8) {
                for (j in i until i + step) {
                    val x = a[j]
                    val y = a[j + step]
                    a[j] = x + y
                    a[j + step] = x - y
                }
                i += step * 2
            }
            step *= 2
        }
        return a
    }

    private fun parsePairs(raw: String): List<Pair<String, String>> =
        raw.split(",").mapNotNull { seg ->
            val p = seg.split("->").map { it.trim() }
            if (p.size == 2 && p[0].isNotEmpty() && p[1].isNotEmpty()) p[0] to p[1] else null
        }

    fun runAllSelfProbes(): List<PrimitiveProbeResult> {
        val probes = mutableListOf<PrimitiveProbeResult>()

        val tok = executeSingle("Tokenizer", "Gate 34 line 2").output
        probes += PrimitiveProbeResult("Tokenizer", "reading.js", "Lexical tokenization", "Gate 34 line 2", "gate 34 line 2", tok, tok == "gate 34 line 2")

        val ato = executeSingle("ATO_XNOR", "1100|1010").output
        probes += PrimitiveProbeResult("ATO_XNOR", "klein_ato.js", "XNOR equivalence star", "1100|1010", "1001", ato, ato == "1001")

        val cmp = executeSingle("Comparator", "3|1").output
        probes += PrimitiveProbeResult("Comparator", "hexternary.mjs", "Ternary comparator", "3|1", "1", cmp, cmp == "1")

        val resOk = executeSingle("Resolver", "a->b,b->c|a->c").output
        probes += PrimitiveProbeResult("Resolver", "diseminer-engine", "Transitive closure", "a->b,b->c|a->c", "possible=true", resOk, resOk.startsWith("possible=true"))

        val gateOk = executeSingle("TemporalGate", "a b").output
        val gateFail = executeSingle("TemporalGate", "b a").output
        probes += PrimitiveProbeResult("TemporalGate", "hextemporal.mjs", "Order-sensitive automaton", "a b vs b a", "GFP / null", "$gateOk / $gateFail", gateOk == "GFP" && gateFail == "null")

        val hexPack = executeSingle("HexCodecPack", "0,0,1,0,5").output
        probes += PrimitiveProbeResult("HexCodecPack", "hexcodec.mjs", "Bit-packed address codec", "0,0,1,0,5", "packed=5 -> unpacked=0,0,1,0,5", hexPack, hexPack == "packed=5 -> unpacked=0,0,1,0,5")

        val walsh = executeSingle("WalshHadamard8x8", "ramp").output
        probes += PrimitiveProbeResult("WalshHadamard8x8", "hexcodec.mjs", "8x8 Walsh-Hadamard block transform", "ramp", "dominantPattern=H4", walsh, walsh.startsWith("dominantPattern=H4"))

        val music = BantuMorphologyEngine.classifyInput("C4 E4 G4")
        probes += PrimitiveProbeResult("BantuAllomorph", "bantu.mjs", "Music noun class -> M.Coarse", "C4 E4 G4", "100010010000", music.coarseSignature, music.coarseSignature == "100010010000")

        return probes
    }
}
