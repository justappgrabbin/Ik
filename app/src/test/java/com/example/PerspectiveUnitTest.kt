package com.example

import com.example.compute.PrimitiveComputationEngine
import com.example.ontology.BantuMorphologyEngine
import com.example.ontology.BantuNounClass
import com.example.ontology.FieldStatus
import com.example.ontology.GenerativeAddressEngine
import com.example.ontology.MacroDimension
import com.example.ontology.SemanticSpacetimeGraph
import com.example.ontology.SpacetimeRelation
import com.example.swarm.SwarmIntelligenceEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PerspectiveUnitTest {

    @Test
    fun primitiveSelfProbesAllPass() {
        val probes = PrimitiveComputationEngine.runAllSelfProbes()
        assertTrue("Expected self-probes to be non-empty", probes.isNotEmpty())
        probes.forEach { probe ->
            assertTrue("Probe ${probe.primitiveId} failed: ${probe.actualOutput}", probe.passed)
        }
    }

    @Test
    fun bantuNounClassAndAddressPreservesUnresolvedFields() {
        val music = BantuMorphologyEngine.classifyInput("C4 E4 G4")
        assertEquals(BantuNounClass.MUSIC, music.nounClass)
        assertEquals("100010010000", music.coarseSignature)
        assertEquals("M.Coarse", music.resolvedAllomorphs["Coarse"])

        val addr = GenerativeAddressEngine.addressForConcept(
            text = "Harmonic resonance interval",
            kind = "music_theory",
            nounClass = music.nounClass,
            tokens = music.tokens,
            neighborCount = 0,
            preferredDimension = MacroDimension.SPACE,
        )
        assertEquals(MacroDimension.SPACE, addr.dimension)
        assertEquals(FieldStatus.UNRESOLVED, addr.provenance["arcAxis"]?.status)
        assertEquals(FieldStatus.UNRESOLVED, addr.provenance["house"]?.status)

        val arrangements = GenerativeAddressEngine.throughAllDimensions(addr, tick = 2)
        assertEquals(5, arrangements.size)
        val designArr = arrangements.first { it.dimension == MacroDimension.DESIGN }
        assertTrue(designArr.tzolkinTone != null && designArr.tzolkinSign != null)
    }

    @Test
    fun semanticSpacetimeSpreadingActivationAndSwarmStep() {
        val graph = SemanticSpacetimeGraph()
        graph.upsertNode("n1", "BodyGraph Twin", "digital_twin", "pop://being/twin", listOf(0.5, 0.5, 0.7, 0.6, 0.4))
        graph.upsertNode("n2", "Gate 34 Power", "invariant_gate", "pop://design/gate34", listOf(0.52, 0.48, 0.68, 0.62, 0.42))
        graph.upsertNode("n3", "Energy Action Hypothesis", "experiment", "pop://design/exp", listOf(0.51, 0.49, 0.69, 0.61, 0.41))
        graph.link("n1", SpacetimeRelation.CONTAINS, "n2", 1.2, 0.9, "Defined center")
        graph.link("n2", SpacetimeRelation.EXPRESSES, "n3", 1.1, 0.85, "Tested in lab")

        val hits = graph.spreadActivation("BodyGraph", maxHops = 2)
        assertTrue("Expected multi-hop retrieval to reach n2 and n3", hits.any { it.node.id == "n3" })

        val swarm = SwarmIntelligenceEngine()
        graph.allNodes().forEach { n ->
            swarm.spawnOrUpdate(n.id, n.label, n.kind, n.addressUri, n.vector5D, listOf("shared"))
        }
        swarm.step(6, graph)
        assertEquals(3, swarm.snapshotParticles().size)
        assertTrue("Expected emergent swarm formation", swarm.snapshotFormations().isNotEmpty())
    }
}
