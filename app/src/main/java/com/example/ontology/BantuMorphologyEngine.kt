package com.example.ontology

/**
 * Ports Experiential-swarm/source/dual-swarm/bantu.mjs.
 * Classifies inputs by intrinsic shape into Bantu-style noun classes
 * and resolves polymorphic primitive allomorphs across modalities.
 */
enum class BantuNounClass(
    val prefixCode: String,
    val prefixLabel: String,
    val displayName: String,
    val structuralRule: String,
) {
    TEXT("", "T", "Text / Concept", "Lexical tokens & symbolic dependency structure"),
    MUSIC("M", "M", "Music / Harmonic", "Pitch-class tokens ([A-G][#|b]?\\d, rests r, bars |)"),
    IMAGE("I", "I", "Image / Grid", "8x8 numeric intensity matrix -> Walsh-Hadamard hexagram block"),
    VIDEO("V", "V", "Video / Temporal", "Multi-frame binary sequence -> temporal transition XOR"),
}

data class BantuClassification(
    val nounClass: BantuNounClass,
    val tokens: List<String>,
    val coarseSignature: String,
    val retrogradePreview: String,
    val resolvedAllomorphs: Map<String, String>,
)

object BantuMorphologyEngine {

    private val NOTE_REGEX = Regex("""^([A-G](#|b)?-?\d|r|\|)$""")
    private val BINARY_FRAME_REGEX = Regex("""^[01]{4,}$""")

    fun classifyInput(raw: String): BantuClassification {
        val trimmed = raw.trim()
        val parts = trimmed.split(Regex("\\s+")).filter { it.isNotEmpty() }

        val nounClass = when {
            parts.size >= 2 && parts.all { NOTE_REGEX.matches(it) } -> BantuNounClass.MUSIC
            trimmed.lines().let { lines ->
                lines.size == 8 && lines.all { line ->
                    line.trim().split(Regex("[,\\s]+")).filter { it.isNotEmpty() }.let { row ->
                        row.size == 8 && row.all { it.toIntOrNull() != null }
                    }
                }
            } -> BantuNounClass.IMAGE
            parts.size >= 2 && parts.all { BINARY_FRAME_REGEX.matches(it) && it.length == parts.first().length } ->
                BantuNounClass.VIDEO
            else -> BantuNounClass.TEXT
        }

        val allomorphs = mapOf(
            "Coarse" to resolveAllomorph("Coarse", nounClass),
            "Retrograde" to resolveAllomorph("Retrograde", nounClass),
            "Reducer" to resolveAllomorph("Reducer", nounClass),
            "Encoder" to resolveAllomorph("Encoder", nounClass),
        )

        val coarse = when (nounClass) {
            BantuNounClass.MUSIC -> pitchClassBitmask(parts)
            BantuNounClass.VIDEO -> "frames=${parts.size}, width=${parts.first().length}, delta=${xorDiffCount(parts)}"
            BantuNounClass.IMAGE -> "8x8 block -> 64-basis Walsh-Hadamard tone tier"
            BantuNounClass.TEXT -> parts.take(10).joinToString(" ") { tok ->
                when {
                    tok.all { it.isDigit() } -> "num"
                    tok.any { it.isLetter() } -> "word"
                    else -> "sym"
                }
            }
        }

        val retrograde = when (nounClass) {
            BantuNounClass.IMAGE -> "mirrored-rows(8x8)"
            else -> parts.reversed().take(10).joinToString(" ")
        }

        val normalizedTokens = parts.map { it.lowercase().trim(',', '.', ';', ':', '!', '?') }
            .filter { it.length >= 2 }
            .distinct()

        return BantuClassification(
            nounClass = nounClass,
            tokens = normalizedTokens,
            coarseSignature = coarse,
            retrogradePreview = retrograde,
            resolvedAllomorphs = allomorphs,
        )
    }

    fun resolveAllomorph(root: String, nounClass: BantuNounClass): String {
        val pre = nounClass.prefixCode
        return if (pre.isNotEmpty() && "$pre.$root" in SPECIAL_ALLOMORPHS) {
            "$pre.$root"
        } else {
            root
        }
    }

    private fun pitchClassBitmask(tokens: List<String>): String {
        val pcs = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
        val flatMap = mapOf("Db" to "C#", "Eb" to "D#", "Gb" to "F#", "Ab" to "G#", "Bb" to "A#")
        val active = tokens.mapNotNull { t ->
            val m = Regex("""^([A-G][#b]?)-?\d$""").find(t)?.groupValues?.get(1) ?: return@mapNotNull null
            flatMap[m] ?: m
        }.toSet()
        return pcs.joinToString("") { if (it in active) "1" else "0" }
    }

    private fun xorDiffCount(frames: List<String>): Int {
        var diffs = 0
        for (i in 0 until frames.lastIndex) {
            val a = frames[i]
            val b = frames[i + 1]
            for (j in a.indices) if (a[j] != b[j]) diffs++
        }
        return diffs
    }

    private val SPECIAL_ALLOMORPHS = setOf(
        "M.Coarse", "M.Reducer", "I.Encoder", "I.Decoder", "I.Reducer", "I.Retrograde", "I.Coarse",
        "V.Coarse", "V.Reducer", "V.Retrograde"
    )
}
