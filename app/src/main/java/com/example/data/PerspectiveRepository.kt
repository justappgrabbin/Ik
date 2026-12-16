package com.example.data

import kotlinx.coroutines.flow.Flow

class PerspectiveRepository(private val dao: PerspectiveDao) {
    val profiles: Flow<List<ProfileEntity>> = dao.observeProfiles()
    val twinObservations: Flow<List<TwinObservationEntity>> = dao.observeTwinObservations()
    val knowledgeArtifacts: Flow<List<KnowledgeArtifactEntity>> = dao.observeKnowledgeArtifacts()
    val spacetimeLinks: Flow<List<SpacetimeLinkEntity>> = dao.observeSpacetimeLinks()
    val labExperiments: Flow<List<LabExperimentEntity>> = dao.observeLabExperiments()
    val cultivationLogs: Flow<List<CultivationLogEntity>> = dao.observeCultivationLogs()

    suspend fun saveProfile(profile: ProfileEntity): Long = dao.insertProfile(profile)
    suspend fun updateProfile(profile: ProfileEntity) = dao.updateProfile(profile)
    suspend fun setPrimaryProfile(id: Long) = dao.setPrimaryProfile(id)
    suspend fun deleteProfile(id: Long) = dao.deleteProfile(id)

    suspend fun addTwinObservation(obs: TwinObservationEntity): Long = dao.insertTwinObservation(obs)
    suspend fun deleteTwinObservation(id: Long) = dao.deleteTwinObservation(id)

    suspend fun addKnowledgeArtifact(artifact: KnowledgeArtifactEntity): Long = dao.insertKnowledgeArtifact(artifact)
    suspend fun deleteKnowledgeArtifact(id: Long) = dao.deleteKnowledgeArtifact(id)

    suspend fun addSpacetimeLink(link: SpacetimeLinkEntity): Long = dao.insertSpacetimeLink(link)

    suspend fun saveExperiment(experiment: LabExperimentEntity): Long = dao.insertLabExperiment(experiment)
    suspend fun updateExperiment(experiment: LabExperimentEntity) = dao.updateLabExperiment(experiment)

    suspend fun addCultivationLog(log: CultivationLogEntity): Long = dao.insertCultivationLog(log)
}
