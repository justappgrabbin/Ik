package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.compute.PipelineExecutionResult
import com.example.compute.PrimitiveComputationEngine
import com.example.compute.PrimitiveProbeResult
import com.example.cultivation.EpistemicEvidenceState
import com.example.cultivation.ObservationDimension
import com.example.data.CultivationLogEntity
import com.example.data.KnowledgeArtifactEntity
import com.example.data.LabExperimentEntity
import com.example.data.PerspectiveDatabase
import com.example.data.PerspectiveRepository
import com.example.data.ProfileEntity
import com.example.data.SpacetimeLinkEntity
import com.example.data.TwinObservationEntity
import com.example.engine.BirthInput
import com.example.engine.FourChartSynthesis
import com.example.engine.FourChartSynthesisEngine
import com.example.engine.InspectorTarget
import com.example.engine.NodeCalculationMode
import com.example.engine.PlanetBody
import com.example.engine.ResonanceEngine
import com.example.engine.ResonanceMatchResult
import com.example.engine.ZodiacFrame
import com.example.ontology.ActivationResult
import com.example.ontology.BantuClassification
import com.example.ontology.BantuMorphologyEngine
import com.example.ontology.DimensionalArrangement
import com.example.ontology.GenerativeAddress
import com.example.ontology.GenerativeAddressEngine
import com.example.ontology.MacroDimension
import com.example.ontology.SemanticSpacetimeGraph
import com.example.ontology.SpacetimeNode
import com.example.ontology.SpacetimeRelation
import com.example.swarm.AgentObservation
import com.example.swarm.StableFormation
import com.example.swarm.SwarmIntelligenceEngine
import com.example.swarm.SwarmParticle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface SynthesisUiState {
    data object NeedsOnboarding : SynthesisUiState
    data object Calculating : SynthesisUiState
    data class Ready(val synthesis: FourChartSynthesis) : SynthesisUiState
    data class Error(val message: String) : SynthesisUiState
}

data class PerspectiveUiState(
    val profiles: List<ProfileEntity> = emptyList(),
    val primaryProfile: ProfileEntity? = null,
    val synthesisState: SynthesisUiState = SynthesisUiState.NeedsOnboarding,
    val selectedFrame: ZodiacFrame = ZodiacFrame.TROPICAL,
    val inspectorTarget: InspectorTarget? = null,
    val showSubstructure: Boolean = false,
    val twinObservations: List<TwinObservationEntity> = emptyList(),
    val knowledgeArtifacts: List<KnowledgeArtifactEntity> = emptyList(),
    val labExperiments: List<LabExperimentEntity> = emptyList(),
    val cultivationLogs: List<CultivationLogEntity> = emptyList(),
    val spacetimeNodes: List<SpacetimeNode> = emptyList(),
    val spacetimeEdgeCount: Int = 0,
    val searchQuery: String = "",
    val searchResults: List<ActivationResult> = emptyList(),
    val selectedAddress: GenerativeAddress? = null,
    val selectedArrangements: List<DimensionalArrangement> = emptyList(),
    val lastBantuClassification: BantuClassification? = null,
    val swarmParticles: List<SwarmParticle> = emptyList(),
    val swarmFormations: List<StableFormation> = emptyList(),
    val swarmTick: Int = 0,
    val agentObservations: List<AgentObservation> = emptyList(),
    val resonanceMatches: List<ResonanceMatchResult> = emptyList(),
    val probeResults: List<PrimitiveProbeResult> = emptyList(),
    val pipelineResult: PipelineExecutionResult? = null,
    val showProfileEditor: Boolean = false,
    val statusBanner: String? = null,
)

class PerspectiveViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = PerspectiveRepository(PerspectiveDatabase.getInstance(application).dao())
    private val spacetime = SemanticSpacetimeGraph()
    private val swarm = SwarmIntelligenceEngine()

    private val _uiState = MutableStateFlow(
        PerspectiveUiState(
            probeResults = PrimitiveComputationEngine.runAllSelfProbes(),
        )
    )
    val uiState: StateFlow<PerspectiveUiState> = _uiState.asStateFlow()

    init {
        observeLocalStore()
    }

    private fun observeLocalStore() {
        viewModelScope.launch {
            combine(
                repo.profiles,
                repo.twinObservations,
                repo.knowledgeArtifacts,
                repo.spacetimeLinks,
                repo.labExperiments,
                repo.cultivationLogs,
            ) { values ->
                @Suppress("UNCHECKED_CAST")
                val profiles = values[0] as List<ProfileEntity>
                @Suppress("UNCHECKED_CAST")
                val observations = values[1] as List<TwinObservationEntity>
                @Suppress("UNCHECKED_CAST")
                val artifacts = values[2] as List<KnowledgeArtifactEntity>
                @Suppress("UNCHECKED_CAST")
                val links = values[3] as List<SpacetimeLinkEntity>
                @Suppress("UNCHECKED_CAST")
                val experiments = values[4] as List<LabExperimentEntity>
                @Suppress("UNCHECKED_CAST")
                val cultLogs = values[5] as List<CultivationLogEntity>
                StoreSnapshot(profiles, observations, artifacts, links, experiments, cultLogs)
            }.collect { snap ->
                val primary = snap.profiles.firstOrNull { it.isPrimary } ?: snap.profiles.firstOrNull()
                val prevPrimaryId = _uiState.value.primaryProfile?.id
                _uiState.update { cur ->
                    cur.copy(
                        profiles = snap.profiles,
                        primaryProfile = primary,
                        twinObservations = snap.observations,
                        knowledgeArtifacts = snap.artifacts,
                        labExperiments = snap.experiments,
                        cultivationLogs = snap.cultLogs,
                    )
                }
                if (primary == null) {
                    _uiState.update { it.copy(synthesisState = SynthesisUiState.NeedsOnboarding) }
                } else if (
                    primary.id != prevPrimaryId ||
                    _uiState.value.synthesisState is SynthesisUiState.NeedsOnboarding
                ) {
                    recomputeFourChartsAndEcosystem(primary, snap)
                } else {
                    rebuildSpacetimeAndSwarm(primary, snap, (_uiState.value.synthesisState as? SynthesisUiState.Ready)?.synthesis)
                }
            }
        }
    }

    private data class StoreSnapshot(
        val profiles: List<ProfileEntity>,
        val observations: List<TwinObservationEntity>,
        val artifacts: List<KnowledgeArtifactEntity>,
        val links: List<SpacetimeLinkEntity>,
        val experiments: List<LabExperimentEntity>,
        val cultLogs: List<CultivationLogEntity>,
    )

    private fun recomputeFourChartsAndEcosystem(primary: ProfileEntity, snap: StoreSnapshot) {
        viewModelScope.launch {
            _uiState.update { it.copy(synthesisState = SynthesisUiState.Calculating) }
            try {
                val synthesis = withContext(Dispatchers.Default) {
                    val input = BirthInput(
                        name = primary.name,
                        birthDate = primary.birthDate,
                        birthTime = primary.birthTime,
                        timezoneId = primary.timezoneId,
                        utcOffsetMinutes = primary.utcOffsetMinutes,
                        nodeMode = NodeCalculationMode.fromWire(primary.nodeMode),
                        placeLabel = primary.placeLabel.ifBlank { null },
                    )
                    FourChartSynthesisEngine.calculateFourCharts(input, getApplication())
                }
                val sunAct = synthesis.tropical.personalityActivations.first { it.body == PlanetBody.SUN }
                val sunAddr = GenerativeAddressEngine.fromPlanetaryActivation(sunAct, MacroDimension.BEING, ZodiacFrame.TROPICAL)
                _uiState.update { cur ->
                    cur.copy(
                        synthesisState = SynthesisUiState.Ready(synthesis),
                        selectedAddress = cur.selectedAddress ?: sunAddr,
                        selectedArrangements = cur.selectedArrangements.ifEmpty {
                            GenerativeAddressEngine.throughAllDimensions(sunAddr, swarm.tickCount)
                        },
                    )
                }
                rebuildSpacetimeAndSwarm(primary, snap, synthesis)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(synthesisState = SynthesisUiState.Error(e.message ?: "Unable to calculate birth charts"))
                }
            }
        }
    }

    private suspend fun rebuildSpacetimeAndSwarm(
        primary: ProfileEntity,
        snap: StoreSnapshot,
        synthesis: FourChartSynthesis?,
    ) {
        withContext(Dispatchers.Default) {
            spacetime.clear()
            if (synthesis != null) {
                val twinId = "twin:${primary.id}"
                spacetime.upsertNode(
                    id = twinId,
                    label = "${primary.name} Digital Twin",
                    kind = "digital_twin",
                    addressUri = "pop://being/twin/${primary.id}",
                    vector5D = synthesis.baseline5DVector,
                )

                val frameDims = listOf(
                    ZodiacFrame.TROPICAL to MacroDimension.BEING,
                    ZodiacFrame.DRACONIC_MEAN to MacroDimension.DESIGN,
                    ZodiacFrame.DRACONIC_TRUE to MacroDimension.MOVEMENT,
                    ZodiacFrame.SIDEREAL_FAGAN to MacroDimension.EVOLUTION,
                )
                frameDims.forEach { (frame, dim) ->
                    val chart = synthesis.chartsByFrame.getValue(frame)
                    val sun = chart.personalityActivations.first { it.body == PlanetBody.SUN }
                    val addr = GenerativeAddressEngine.fromPlanetaryActivation(sun, dim, frame)
                    val nid = "frame:${frame.id}"
                    spacetime.upsertNode(
                        id = nid,
                        label = "${frame.shortLabel} Sun G${sun.gate}.${sun.line}",
                        kind = "calculated_chart",
                        addressUri = addr.shortUri(),
                        vector5D = addr.vector5D,
                    )
                    spacetime.link(twinId, SpacetimeRelation.EXPRESSES, nid, weight = 1.4, confidence = 0.85, rationale = frame.roleTitle)
                    swarm.spawnOrUpdate(
                        id = nid,
                        label = "${frame.shortLabel} G${sun.gate}",
                        kind = "chart_anchor",
                        addressUri = addr.shortUri(),
                        position5D = addr.vector5D,
                        tags = listOf("gate_${sun.gate}", dim.displayName.lowercase(), frame.id),
                        resonance = 0.72,
                    )
                }

                synthesis.invariantGates.take(6).forEach { gate ->
                    val gid = "gate:$gate"
                    val gAddr = GenerativeAddressEngine.addressForConcept(
                        text = "Invariant Gate $gate structure",
                        kind = "invariant_gate",
                        nounClass = com.example.ontology.BantuNounClass.TEXT,
                        tokens = listOf("gate", gate.toString(), "invariant"),
                        preferredDimension = MacroDimension.DESIGN,
                    )
                    spacetime.upsertNode(gid, "Invariant Gate $gate", "gate_invariant", gAddr.shortUri(), gAddr.vector5D)
                    spacetime.link(twinId, SpacetimeRelation.CONTAINS, gid, weight = 1.2, confidence = 0.88, rationale = "Cross-frame invariant")
                }
            }

            snap.artifacts.forEach { art ->
                val vec = art.vector5DCsv.split(",").mapNotNull { it.toDoubleOrNull() }.ifEmpty {
                    listOf(0.4, 0.4, 0.4, 0.4, 0.4)
                }
                spacetime.upsertNode(art.nodeId, art.title, art.kind, art.addressUri, vec, artifactId = "art:${art.id}")
                spacetime.link("twin:${primary.id}", SpacetimeRelation.CONTAINS, art.nodeId, weight = 1.0, confidence = 0.75, rationale = "Ingested artifact")
                swarm.spawnOrUpdate(
                    id = art.nodeId,
                    label = art.title,
                    kind = art.kind,
                    addressUri = art.addressUri,
                    position5D = vec,
                    tags = listOf("gate_${art.gate}", art.macroDimension.lowercase(), art.nounClassCode.ifBlank { "text" }),
                    resonance = 0.56,
                )
            }

            snap.observations.forEach { obs ->
                val oid = "obs:${obs.id}"
                val vec = listOf(0.42, 0.64, 0.72, 0.48, 0.52)
                spacetime.upsertNode(oid, obs.title, "empirical_observation", obs.linkedAddressUri, vec)
                spacetime.link("twin:${primary.id}", SpacetimeRelation.FOLLOWS, oid, weight = 1.3, confidence = 0.9, rationale = obs.observationCategory)
                obs.linkedGate?.let { g ->
                    if (spacetime.allNodes().any { it.id == "gate:$g" }) {
                        spacetime.link(oid, SpacetimeRelation.NEAR, "gate:$g", weight = 1.1, confidence = 0.82, rationale = "Gate $g empirical check")
                    }
                }
                swarm.spawnOrUpdate(
                    id = oid,
                    label = obs.title,
                    kind = "observation",
                    addressUri = obs.linkedAddressUri,
                    position5D = vec,
                    tags = listOf(obs.observationCategory.lowercase(), "empirical"),
                    resonance = (0.55 + obs.deltaScore * 0.3).coerceIn(0.3, 0.95),
                )
            }

            snap.experiments.forEach { exp ->
                val eid = "exp:${exp.id}"
                val vec = listOf(0.38, 0.76, 0.45, 0.82, 0.58)
                spacetime.upsertNode(eid, exp.title, "science_experiment", exp.addressUri, vec)
                spacetime.link("twin:${primary.id}", SpacetimeRelation.EXPRESSES, eid, weight = 1.1, confidence = 0.8, rationale = exp.evidenceState)
                swarm.spawnOrUpdate(
                    id = eid,
                    label = exp.title,
                    kind = "experiment",
                    addressUri = exp.addressUri,
                    position5D = vec,
                    tags = listOf(exp.evidenceState.lowercase(), "lab"),
                    resonance = 0.64,
                )
            }

            snap.links.forEach { l ->
                val rel = runCatching { SpacetimeRelation.valueOf(l.relation) }.getOrDefault(SpacetimeRelation.NEAR)
                spacetime.link(l.sourceId, rel, l.targetId, l.weight, l.confidence, l.rationale)
            }

            swarm.step(2, spacetime)

            val matches = if (synthesis != null && snap.profiles.size > 1) {
                val selfBeacon = ResonanceEngine.beaconFromCharts(
                    userId = primary.id.toString(),
                    displayName = primary.name,
                    tropicalChart = synthesis.tropical,
                    allFrameCharts = synthesis.chartsByFrame,
                    locationCity = primary.placeLabel.ifBlank { primary.timezoneId },
                    goalsAndDreams = primary.goalsAndDreams.ifBlank { synthesis.tropical.incarnationCross.formatted },
                    energeticOffering = primary.energeticOffering.ifBlank { synthesis.tropical.type.name },
                    seekingSupport = primary.seekingSupport.ifBlank { synthesis.tropical.authority.name },
                )
                snap.profiles.filter { it.id != primary.id }.map { peer ->
                    val peerInput = BirthInput(
                        name = peer.name,
                        birthDate = peer.birthDate,
                        birthTime = peer.birthTime,
                        timezoneId = peer.timezoneId,
                        utcOffsetMinutes = peer.utcOffsetMinutes,
                        nodeMode = NodeCalculationMode.fromWire(peer.nodeMode),
                        placeLabel = peer.placeLabel.ifBlank { null },
                    )
                    val peerSyn = FourChartSynthesisEngine.calculateFourCharts(peerInput, getApplication())
                    val peerBeacon = ResonanceEngine.beaconFromCharts(
                        userId = peer.id.toString(),
                        displayName = peer.name,
                        tropicalChart = peerSyn.tropical,
                        allFrameCharts = peerSyn.chartsByFrame,
                        locationCity = peer.placeLabel.ifBlank { peer.timezoneId },
                        goalsAndDreams = peer.goalsAndDreams.ifBlank { peerSyn.tropical.incarnationCross.formatted },
                        energeticOffering = peer.energeticOffering.ifBlank { peerSyn.tropical.type.name },
                        seekingSupport = peer.seekingSupport.ifBlank { peerSyn.tropical.authority.name },
                    )
                    ResonanceEngine.scoreMatch(selfBeacon, peerBeacon, isLocalCircle = true, context = getApplication())
                }.sortedByDescending { it.totalScore }
            } else {
                emptyList()
            }

            val query = _uiState.value.searchQuery
            val results = spacetime.spreadActivation(query)
            val nodes = spacetime.allNodes()
            val edgeCount = spacetime.allEdges().size
            val particles = swarm.snapshotParticles()
            val formations = swarm.snapshotFormations()
            val agentObs = swarm.generateAgentObservations(spacetime)

            _uiState.update { cur ->
                cur.copy(
                    spacetimeNodes = nodes,
                    spacetimeEdgeCount = edgeCount,
                    searchResults = results,
                    swarmParticles = particles,
                    swarmFormations = formations,
                    swarmTick = swarm.tickCount,
                    agentObservations = agentObs,
                    resonanceMatches = matches,
                )
            }
        }
    }

    fun saveProfile(
        name: String,
        birthDate: String,
        birthTime: String,
        timezoneId: String,
        utcOffsetMinutes: Int,
        placeLabel: String,
        goals: String,
        offering: String,
        seeking: String,
        makePrimary: Boolean,
    ) {
        viewModelScope.launch {
            val isFirst = _uiState.value.profiles.isEmpty() || makePrimary
            val id = repo.saveProfile(
                ProfileEntity(
                    name = name.trim().ifBlank { "Explorer" },
                    birthDate = birthDate.trim(),
                    birthTime = birthTime.trim(),
                    timezoneId = timezoneId.trim().ifBlank { "UTC" },
                    utcOffsetMinutes = utcOffsetMinutes,
                    placeLabel = placeLabel.trim(),
                    goalsAndDreams = goals.trim(),
                    energeticOffering = offering.trim(),
                    seekingSupport = seeking.trim(),
                    isPrimary = isFirst,
                )
            )
            if (isFirst) repo.setPrimaryProfile(id)
            _uiState.update { it.copy(showProfileEditor = false, statusBanner = "Profile saved and 4-chart synthesis updated.") }
        }
    }

    fun selectPrimaryProfile(id: Long) {
        viewModelScope.launch { repo.setPrimaryProfile(id) }
    }

    fun toggleProfileEditor(open: Boolean) {
        _uiState.update { it.copy(showProfileEditor = open) }
    }

    fun selectFrame(frame: ZodiacFrame) {
        val syn = (_uiState.value.synthesisState as? SynthesisUiState.Ready)?.synthesis
        val addr = syn?.chartsByFrame?.get(frame)?.personalityActivations?.firstOrNull { it.body == PlanetBody.SUN }?.let { sun ->
            val dim = when (frame) {
                ZodiacFrame.TROPICAL -> MacroDimension.BEING
                ZodiacFrame.DRACONIC_MEAN -> MacroDimension.DESIGN
                ZodiacFrame.DRACONIC_TRUE -> MacroDimension.MOVEMENT
                ZodiacFrame.SIDEREAL_FAGAN -> MacroDimension.EVOLUTION
            }
            GenerativeAddressEngine.fromPlanetaryActivation(sun, dim, frame)
        }
        _uiState.update {
            it.copy(
                selectedFrame = frame,
                inspectorTarget = null,
                selectedAddress = addr ?: it.selectedAddress,
                selectedArrangements = addr?.let { a -> GenerativeAddressEngine.throughAllDimensions(a, swarm.tickCount) }
                    ?: it.selectedArrangements,
            )
        }
    }

    fun selectInspector(target: InspectorTarget?) {
        _uiState.update { it.copy(inspectorTarget = target) }
    }

    fun toggleSubstructure() {
        _uiState.update { it.copy(showSubstructure = !it.showSubstructure) }
    }

    fun addEmpiricalObservation(
        category: ObservationDimension,
        title: String,
        detail: String,
        gate: Int?,
        deltaScore: Double,
    ) {
        val primary = _uiState.value.primaryProfile ?: return
        if (title.isBlank()) return
        viewModelScope.launch {
            val bantu = BantuMorphologyEngine.classifyInput("$title $detail")
            val addr = GenerativeAddressEngine.addressForConcept(
                text = "$title $detail",
                kind = category.label,
                nounClass = bantu.nounClass,
                tokens = bantu.tokens,
                neighborCount = 1,
                preferredDimension = MacroDimension.EVOLUTION,
            )
            repo.addTwinObservation(
                TwinObservationEntity(
                    profileId = primary.id,
                    observationCategory = category.name,
                    title = title.trim(),
                    detail = detail.trim(),
                    linkedAddressUri = addr.shortUri(),
                    linkedGate = gate,
                    deltaScore = deltaScore.coerceIn(-1.0, 1.0),
                )
            )
            _uiState.update { it.copy(statusBanner = "Empirical observation recorded separately from chart baseline.") }
        }
    }

    fun logCultivationChoice(
        layerNumber: Int,
        osName: String,
        chosenAction: String,
        reflection: String,
        outcomeVerdict: String,
    ) {
        val primary = _uiState.value.primaryProfile ?: return
        viewModelScope.launch {
            repo.addCultivationLog(
                CultivationLogEntity(
                    profileId = primary.id,
                    layerNumber = layerNumber,
                    osName = osName,
                    chosenAction = chosenAction,
                    reflection = reflection.trim(),
                    outcomeVerdict = outcomeVerdict,
                )
            )
            val delta = when (outcomeVerdict) {
                "Aligned" -> 0.75
                "Friction" -> -0.35
                else -> 0.1
            }
            repo.addTwinObservation(
                TwinObservationEntity(
                    profileId = primary.id,
                    observationCategory = ObservationDimension.OBSERVED_BEHAVIOR.name,
                    title = "$osName: $chosenAction ($outcomeVerdict)",
                    detail = reflection.ifBlank { "Cultivation protocol outcome recorded." },
                    linkedAddressUri = "pop://being/cultivation/layer$layerNumber",
                    linkedGate = null,
                    deltaScore = delta,
                )
            )
            _uiState.update { it.copy(statusBanner = "$osName outcome recorded into Digital Twin & Spacetime.") }
        }
    }

    fun ingestKnowledgeArtifact(
        title: String,
        rawContent: String,
        kind: String,
        preferredDimension: MacroDimension?,
    ) {
        if (rawContent.isBlank()) return
        viewModelScope.launch {
            val cleanTitle = title.trim().ifBlank { rawContent.trim().take(36) }
            val bantu = BantuMorphologyEngine.classifyInput(rawContent)
            val neighbors = spacetime.spreadActivation(rawContent, 1).size
            val address = GenerativeAddressEngine.addressForConcept(
                text = "$cleanTitle $rawContent",
                kind = kind,
                nounClass = bantu.nounClass,
                tokens = bantu.tokens,
                neighborCount = neighbors,
                preferredDimension = preferredDimension,
            )
            val nodeId = "art:${System.currentTimeMillis()}"
            val unresolved = address.provenance.values.count { it.status == com.example.ontology.FieldStatus.UNRESOLVED }
            repo.addKnowledgeArtifact(
                KnowledgeArtifactEntity(
                    nodeId = nodeId,
                    title = cleanTitle,
                    rawContent = rawContent.trim(),
                    kind = kind,
                    nounClassCode = bantu.nounClass.prefixLabel,
                    coarseSignature = bantu.coarseSignature,
                    addressUri = address.shortUri(),
                    macroDimension = address.dimension.displayName,
                    gate = address.gate ?: 41,
                    line = address.line ?: 1,
                    unresolvedCount = unresolved,
                    vector5DCsv = address.vector5D.joinToString(","),
                )
            )
            _uiState.update {
                it.copy(
                    selectedAddress = address,
                    selectedArrangements = GenerativeAddressEngine.throughAllDimensions(address, swarm.tickCount),
                    lastBantuClassification = bantu,
                    statusBanner = "Ingested under Bantu Class ${bantu.nounClass.displayName} -> ${address.shortUri()}",
                )
            }
        }
    }

    fun inspectAddressForArtifact(artifact: KnowledgeArtifactEntity) {
        val dim = MacroDimension.entries.firstOrNull { it.displayName == artifact.macroDimension } ?: MacroDimension.BEING
        val bantu = BantuMorphologyEngine.classifyInput(artifact.rawContent)
        val addr = GenerativeAddressEngine.addressForConcept(
            text = "${artifact.title} ${artifact.rawContent}",
            kind = artifact.kind,
            nounClass = bantu.nounClass,
            tokens = bantu.tokens,
            neighborCount = 1,
            preferredDimension = dim,
        )
        _uiState.update {
            it.copy(
                selectedAddress = addr,
                selectedArrangements = GenerativeAddressEngine.throughAllDimensions(addr, swarm.tickCount),
                lastBantuClassification = bantu,
            )
        }
    }

    fun updateSearchQuery(query: String) {
        val results = spacetime.spreadActivation(query, maxHops = 2)
        _uiState.update { it.copy(searchQuery = query, searchResults = results) }
    }

    fun createLabExperiment(
        title: String,
        question: String,
        hypothesis: String,
        pipeline: String,
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val bantu = BantuMorphologyEngine.classifyInput("$title $question $hypothesis")
            val addr = GenerativeAddressEngine.addressForConcept(
                text = "$title $hypothesis",
                kind = "science_experiment",
                nounClass = bantu.nounClass,
                tokens = bantu.tokens,
                preferredDimension = MacroDimension.DESIGN,
            )
            repo.saveExperiment(
                LabExperimentEntity(
                    title = title.trim(),
                    question = question.trim(),
                    hypothesis = hypothesis.trim(),
                    program = "Proportion of Perspective / Stellar Lab",
                    evidenceState = EpistemicEvidenceState.PREDICTED.name,
                    observationLog = "",
                    primitivePipeline = pipeline.trim(),
                    addressUri = addr.shortUri(),
                )
            )
            _uiState.update { it.copy(statusBanner = "Experiment created in Predicted state.") }
        }
    }

    fun appendExperimentObservation(experiment: LabExperimentEntity, newObservation: String, nextState: EpistemicEvidenceState) {
        if (newObservation.isBlank()) return
        viewModelScope.launch {
            val updatedLog = buildString {
                if (experiment.observationLog.isNotBlank()) {
                    append(experiment.observationLog)
                    append("\n")
                }
                append("[${nextState.label}] ${newObservation.trim()}")
            }
            repo.updateExperiment(
                experiment.copy(
                    evidenceState = nextState.name,
                    observationLog = updatedLog,
                    updatedAtMs = System.currentTimeMillis(),
                )
            )
        }
    }

    fun runPrimitivePipeline(primitiveIds: List<String>, input: String) {
        if (primitiveIds.isEmpty()) return
        val res = PrimitiveComputationEngine.executePipeline(primitiveIds, input)
        _uiState.update { it.copy(pipelineResult = res) }
    }

    fun runSelfProbes() {
        val probes = PrimitiveComputationEngine.runAllSelfProbes()
        _uiState.update { it.copy(probeResults = probes) }
    }

    fun stepSwarm(iterations: Int = 4) {
        viewModelScope.launch(Dispatchers.Default) {
            swarm.step(iterations, spacetime)
            val particles = swarm.snapshotParticles()
            val formations = swarm.snapshotFormations()
            val agentObs = swarm.generateAgentObservations(spacetime)
            _uiState.update { cur ->
                cur.copy(
                    swarmParticles = particles,
                    swarmFormations = formations,
                    swarmTick = swarm.tickCount,
                    agentObservations = agentObs,
                    selectedArrangements = cur.selectedAddress?.let {
                        GenerativeAddressEngine.throughAllDimensions(it, swarm.tickCount)
                    } ?: cur.selectedArrangements,
                )
            }
        }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }
}
