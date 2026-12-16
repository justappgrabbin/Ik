package com.example.ontology

import kotlin.math.min

enum class SpacetimeRelation {
    CONTAINS,
    FOLLOWS,
    EXPRESSES,
    NEAR,
}

data class SpacetimeNode(
    val id: String,
    val label: String,
    val kind: String,
    val addressUri: String,
    val vector5D: List<Double>,
    val observations: Int = 1,
    val artifactIds: Set<String> = emptySet(),
    val updatedAtMs: Long = System.currentTimeMillis(),
)

data class SpacetimeEdge(
    val key: String,
    val sourceId: String,
    val targetId: String,
    val relation: SpacetimeRelation,
    val weight: Double = 1.0,
    val confidence: Double = 0.65,
    val evidenceCount: Int = 1,
    val rationale: String = "",
)

data class ActivationResult(
    val node: SpacetimeNode,
    val score: Double,
    val hop: Int,
    val viaRelations: List<String>,
)

/**
 * Ports Injestion-engine/app/src/main/assets/engine/spacetime.js.
 * Models durable contextual relationships with the 4 canonical spacetime relations
 * (CONTAINS, FOLLOWS, EXPRESSES, NEAR), full provenance, and multi-hop spreading activation.
 */
class SemanticSpacetimeGraph {
    private val nodes = linkedMapOf<String, SpacetimeNode>()
    private val edges = linkedMapOf<String, SpacetimeEdge>()

    @Synchronized
    fun upsertNode(
        id: String,
        label: String,
        kind: String,
        addressUri: String,
        vector5D: List<Double>,
        artifactId: String? = null,
    ): SpacetimeNode {
        val existing = nodes[id]
        val updated = if (existing != null) {
            existing.copy(
                label = label.ifBlank { existing.label },
                kind = kind.ifBlank { existing.kind },
                addressUri = addressUri.ifBlank { existing.addressUri },
                vector5D = vector5D.ifEmpty { existing.vector5D },
                observations = existing.observations + 1,
                artifactIds = if (artifactId != null) existing.artifactIds + artifactId else existing.artifactIds,
                updatedAtMs = System.currentTimeMillis(),
            )
        } else {
            SpacetimeNode(
                id = id,
                label = label,
                kind = kind,
                addressUri = addressUri,
                vector5D = vector5D,
                observations = 1,
                artifactIds = if (artifactId != null) setOf(artifactId) else emptySet(),
            )
        }
        nodes[id] = updated
        return updated
    }

    @Synchronized
    fun link(
        sourceId: String,
        relation: SpacetimeRelation,
        targetId: String,
        weight: Double = 1.0,
        confidence: Double = 0.65,
        rationale: String = "",
    ): SpacetimeEdge? {
        if (sourceId.isBlank() || targetId.isBlank() || sourceId == targetId) return null
        if (!nodes.containsKey(sourceId) || !nodes.containsKey(targetId)) return null
        val key = "$sourceId|${relation.name}|$targetId"
        val existing = edges[key]
        val updated = if (existing != null) {
            existing.copy(
                weight = min(10.0, existing.weight + weight * 0.25),
                confidence = min(0.99, maxOf(existing.confidence, confidence) + 0.04),
                evidenceCount = existing.evidenceCount + 1,
                rationale = rationale.ifBlank { existing.rationale },
            )
        } else {
            SpacetimeEdge(
                key = key,
                sourceId = sourceId,
                targetId = targetId,
                relation = relation,
                weight = weight,
                confidence = confidence,
                evidenceCount = 1,
                rationale = rationale,
            )
        }
        edges[key] = updated
        return updated
    }

    @Synchronized
    fun allNodes(): List<SpacetimeNode> = nodes.values.toList()

    @Synchronized
    fun allEdges(): List<SpacetimeEdge> = edges.values.toList()

    @Synchronized
    fun neighborsOf(nodeId: String): List<SpacetimeEdge> =
        edges.values.filter { it.sourceId == nodeId || it.targetId == nodeId }

    @Synchronized
    fun clear() {
        nodes.clear()
        edges.clear()
    }

    @Synchronized
    fun spreadActivation(query: String, maxHops: Int = 2): List<ActivationResult> {
        val terms = query.lowercase().split(Regex("[^a-z0-9]+")).filter { it.length >= 2 }
        if (terms.isEmpty()) return nodes.values.take(12).map { ActivationResult(it, 0.5, 0, emptyList()) }

        val scores = mutableMapOf<String, Double>()
        val hops = mutableMapOf<String, Int>()
        val paths = mutableMapOf<String, MutableList<String>>()
        val frontier = ArrayDeque<Pair<String, Int>>()

        nodes.values.forEach { n ->
            val hay = "${n.label} ${n.kind} ${n.addressUri}".lowercase()
            val hits = terms.count { hay.contains(it) }
            if (hits > 0) {
                val baseScore = (hits.toDouble() / terms.size.toDouble()) * (1.0 + n.observations * 0.05)
                scores[n.id] = baseScore
                hops[n.id] = 0
                paths[n.id] = mutableListOf("direct")
                frontier.addLast(n.id to 0)
            }
        }

        while (frontier.isNotEmpty()) {
            val (currId, currHop) = frontier.removeFirst()
            if (currHop >= maxHops) continue
            val currScore = scores[currId] ?: continue
            edges.values.filter { it.sourceId == currId || it.targetId == currId }.forEach { edge ->
                val nextId = if (edge.sourceId == currId) edge.targetId else edge.sourceId
                val decayed = currScore * 0.58 * edge.confidence
                if (decayed > (scores[nextId] ?: 0.05)) {
                    scores[nextId] = maxOf(scores[nextId] ?: 0.0, decayed)
                    hops[nextId] = minOf(hops[nextId] ?: Int.MAX_VALUE, currHop + 1)
                    val list = paths.getOrPut(nextId) { mutableListOf() }
                    list += "${edge.relation.name}($currId)"
                    frontier.addLast(nextId to (currHop + 1))
                }
            }
        }

        return scores.entries
            .sortedByDescending { it.value }
            .mapNotNull { (id, sc) ->
                val node = nodes[id] ?: return@mapNotNull null
                ActivationResult(
                    node = node,
                    score = sc,
                    hop = hops[id] ?: 0,
                    viaRelations = paths[id]?.distinct() ?: emptyList(),
                )
            }
    }
}
