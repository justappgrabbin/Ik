package com.example.swarm

import com.example.ontology.MacroDimension
import com.example.ontology.SemanticSpacetimeGraph
import kotlin.math.abs
import kotlin.math.sqrt

enum class SwarmParticleState(val label: String) {
    EXPLORING("Exploring"),
    BONDED("Bonded"),
    CRYSTALLIZED("Crystallized"),
}

data class SwarmParticle(
    val id: String,
    val label: String,
    val kind: String,
    val addressUri: String,
    val position5D: List<Double>, // [Movement, Evolution, Being, Design, Space]
    val velocity5D: List<Double>,
    val energy: Double,
    val mass: Double,
    val resonance: Double,
    val state: SwarmParticleState,
    val clusterId: String?,
    val tags: List<String>,
    val stableTicks: Int,
)

data class StableFormation(
    val id: String,
    val label: String,
    val dominantDimension: MacroDimension,
    val memberIds: List<String>,
    val centroid5D: List<Double>,
    val coherence: Double,
)

data class AgentObservation(
    val agentName: String,
    val roleDimension: MacroDimension,
    val insight: String,
    val targetAddress: String,
    val confidence: Double,
)

/**
 * Ports Injestion-engine/app/src/main/assets/engine/swarm.js and Semantic-state-space/swarmSim.ts.
 * Distributed 5D computational swarm substrate operating on Ontological Addresses and Semantic Spacetime.
 */
class SwarmIntelligenceEngine(private val maxParticles: Int = 96) {

    private val particles = linkedMapOf<String, SwarmParticle>()
    private val formations = linkedMapOf<String, StableFormation>()
    var tickCount: Int = 0
        private set

    @Synchronized
    fun spawnOrUpdate(
        id: String,
        label: String,
        kind: String,
        addressUri: String,
        position5D: List<Double>,
        tags: List<String>,
        resonance: Double = 0.52,
    ): SwarmParticle {
        val existing = particles[id]
        if (existing != null) {
            val blended = (0 until 5).map { d ->
                val cur = existing.position5D.getOrElse(d) { 0.5 }
                val tgt = position5D.getOrElse(d) { 0.5 }
                (cur * 0.65 + tgt * 0.35).coerceIn(0.04, 0.96)
            }
            val updated = existing.copy(
                label = label,
                addressUri = addressUri,
                position5D = blended,
                energy = (existing.energy + 0.2).coerceAtMost(2.0),
                mass = existing.mass + 0.15,
                resonance = (existing.resonance + 0.08).coerceAtMost(1.0),
                tags = (existing.tags + tags).distinct().take(12),
            )
            particles[id] = updated
            return updated
        }

        if (particles.size >= maxParticles) {
            val evictKey = particles.values
                .filter { it.state != SwarmParticleState.CRYSTALLIZED }
                .minByOrNull { it.energy + it.resonance }
                ?.id
            if (evictKey != null) particles.remove(evictKey)
        }

        val pos = if (position5D.size == 5) {
            position5D.map { it.coerceIn(0.04, 0.96) }
        } else {
            listOf(0.4, 0.4, 0.5, 0.4, 0.35)
        }
        val vel = listOf(
            ((id.length % 7) - 3) * 0.008,
            ((id.firstOrNull()?.code ?: 65) % 5 - 2) * 0.007,
            0.005,
            -0.004,
            0.006,
        )
        val created = SwarmParticle(
            id = id,
            label = label,
            kind = kind,
            addressUri = addressUri,
            position5D = pos,
            velocity5D = vel,
            energy = 1.0,
            mass = 1.0,
            resonance = resonance.coerceIn(0.2, 0.98),
            state = SwarmParticleState.EXPLORING,
            clusterId = null,
            tags = tags.distinct().take(12),
            stableTicks = 0,
        )
        particles[id] = created
        return created
    }

    @Synchronized
    fun step(iterations: Int, spacetime: SemanticSpacetimeGraph): List<StableFormation> {
        val steps = iterations.coerceIn(1, 12)
        val newlyCrystallized = mutableListOf<StableFormation>()

        repeat(steps) {
            tickCount++
            val list = particles.values.toList()
            if (list.size < 2) return@repeat

            val forces = mutableMapOf<String, DoubleArray>()
            list.forEach { forces[it.id] = DoubleArray(5) }

            for (i in list.indices) {
                for (j in i + 1 until list.size) {
                    val a = list[i]
                    val b = list[j]
                    val dist = dist5D(a.position5D, b.position5D).coerceAtLeast(0.02)
                    val sharedTags = a.tags.intersect(b.tags.toSet()).size
                    val linked = spacetime.neighborsOf(a.id).any { it.sourceId == b.id || it.targetId == b.id }
                    val affinity = (if (linked) 0.45 else 0.0) + (sharedTags * 0.14)

                    val strength = when {
                        affinity > 0.15 && dist > 0.12 -> affinity * 0.035 // attract coupled concepts
                        dist < 0.09 -> -0.022 / dist // short-range Pauli exclusion
                        else -> 0.0
                    }
                    if (strength != 0.0) {
                        val fa = forces.getValue(a.id)
                        val fb = forces.getValue(b.id)
                        for (d in 0 until 5) {
                            val dir = (b.position5D[d] - a.position5D[d]) / dist
                            fa[d] += dir * strength
                            fb[d] -= dir * strength
                        }
                    }
                }
            }

            list.forEach { p ->
                val f = forces.getValue(p.id)
                val newVel = (0 until 5).map { d ->
                    ((p.velocity5D[d] + f[d]) * 0.84).coerceIn(-0.06, 0.06)
                }
                val newPos = (0 until 5).map { d ->
                    (p.position5D[d] + newVel[d]).coerceIn(0.04, 0.96)
                }
                val speed = sqrt(newVel.sumOf { it * it })
                val neighbors = list.filter { it.id != p.id && dist5D(newPos, it.position5D) < 0.24 }
                val nextStable = if (neighbors.isNotEmpty() && speed < 0.025) p.stableTicks + 1 else maxOf(0, p.stableTicks - 1)
                val nextRes = if (neighbors.isNotEmpty()) (p.resonance + 0.015).coerceAtMost(0.99) else (p.resonance * 0.995).coerceAtLeast(0.25)
                val nextState = when {
                    nextStable >= 4 && neighbors.size >= 2 -> SwarmParticleState.CRYSTALLIZED
                    neighbors.isNotEmpty() -> SwarmParticleState.BONDED
                    else -> SwarmParticleState.EXPLORING
                }
                val cluster = if (nextState != SwarmParticleState.EXPLORING && neighbors.isNotEmpty()) {
                    "cluster-${(listOf(p.id) + neighbors.map { it.id }).sorted().first()}"
                } else null

                particles[p.id] = p.copy(
                    position5D = newPos,
                    velocity5D = newVel,
                    resonance = nextRes,
                    state = nextState,
                    clusterId = cluster,
                    stableTicks = nextStable,
                )
            }

            // Detect emergent formations
            val grouped = particles.values
                .filter { it.clusterId != null && it.state != SwarmParticleState.EXPLORING }
                .groupBy { it.clusterId!! }
            grouped.forEach { (cid, members) ->
                if (members.size >= 2) {
                    val centroid = (0 until 5).map { d -> members.map { it.position5D[d] }.average() }
                    val domIdx = centroid.indices.maxByOrNull { centroid[it] } ?: 0
                    val formation = StableFormation(
                        id = cid,
                        label = members.take(3).joinToString(" · ") { it.label },
                        dominantDimension = MacroDimension.entries[domIdx],
                        memberIds = members.map { it.id },
                        centroid5D = centroid,
                        coherence = members.map { it.resonance }.average(),
                    )
                    if (!formations.containsKey(cid)) newlyCrystallized += formation
                    formations[cid] = formation
                }
            }
        }
        return newlyCrystallized
    }

    @Synchronized
    fun generateAgentObservations(spacetime: SemanticSpacetimeGraph): List<AgentObservation> {
        val all = particles.values.toList()
        if (all.isEmpty()) return emptyList()

        val obs = mutableListOf<AgentObservation>()
        val topResonant = all.maxByOrNull { it.resonance }
        if (topResonant != null) {
            obs += AgentObservation(
                agentName = "Twin Observer",
                roleDimension = MacroDimension.BEING,
                insight = "Highest experiential resonance clustered around '${topResonant.label}' (${(topResonant.resonance * 100).toInt()}% coherence).",
                targetAddress = topResonant.addressUri,
                confidence = topResonant.resonance,
            )
        }
        val topDesign = all.maxByOrNull { it.position5D.getOrElse(3) { 0.0 } }
        if (topDesign != null) {
            obs += AgentObservation(
                agentName = "Structure Synthesizer",
                roleDimension = MacroDimension.DESIGN,
                insight = "Structural Design attractor identified at '${topDesign.label}' — ready for primitive pipeline translation.",
                targetAddress = topDesign.addressUri,
                confidence = topDesign.position5D.getOrElse(3) { 0.5 },
            )
        }
        val topFormation = formations.values.maxByOrNull { it.coherence }
        if (topFormation != null) {
            obs += AgentObservation(
                agentName = "Swarm Coordinator",
                roleDimension = topFormation.dominantDimension,
                insight = "Formation '${topFormation.label}' stabilized across ${topFormation.memberIds.size} nodes in ${topFormation.dominantDimension.displayName} (${topFormation.dominantDimension.question}).",
                targetAddress = "pop://swarm/${topFormation.id}",
                confidence = topFormation.coherence,
            )
        } else {
            val edgeCount = spacetime.allEdges().size
            obs += AgentObservation(
                agentName = "Swarm Coordinator",
                roleDimension = MacroDimension.SPACE,
                insight = "${all.size} active particles navigating $edgeCount Spacetime edges; step swarm to crystallize formations.",
                targetAddress = "pop://space/mesh",
                confidence = 0.62,
            )
        }
        return obs
    }

    @Synchronized
    fun snapshotParticles(): List<SwarmParticle> = particles.values.toList()

    @Synchronized
    fun snapshotFormations(): List<StableFormation> = formations.values.toList()

    @Synchronized
    fun clear() {
        particles.clear()
        formations.clear()
        tickCount = 0
    }

    private fun dist5D(a: List<Double>, b: List<Double>): Double {
        var sq = 0.0
        for (i in 0 until 5) {
            val d = a.getOrElse(i) { 0.5 } - b.getOrElse(i) { 0.5 }
            sq += d * d
        }
        return sqrt(sq)
    }
}
