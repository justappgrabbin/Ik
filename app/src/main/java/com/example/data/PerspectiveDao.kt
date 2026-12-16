package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PerspectiveDao {

    @Query("SELECT * FROM profiles ORDER BY isPrimary DESC, createdAtMs ASC")
    fun observeProfiles(): Flow<List<ProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: ProfileEntity)

    @Query("UPDATE profiles SET isPrimary = CASE WHEN id = :id THEN 1 ELSE 0 END")
    suspend fun setPrimaryProfile(id: Long)

    @Query("DELETE FROM profiles WHERE id = :id")
    suspend fun deleteProfile(id: Long)

    @Query("SELECT * FROM twin_observations ORDER BY createdAtMs DESC")
    fun observeTwinObservations(): Flow<List<TwinObservationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTwinObservation(obs: TwinObservationEntity): Long

    @Query("DELETE FROM twin_observations WHERE id = :id")
    suspend fun deleteTwinObservation(id: Long)

    @Query("SELECT * FROM knowledge_artifacts ORDER BY createdAtMs DESC")
    fun observeKnowledgeArtifacts(): Flow<List<KnowledgeArtifactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKnowledgeArtifact(artifact: KnowledgeArtifactEntity): Long

    @Query("DELETE FROM knowledge_artifacts WHERE id = :id")
    suspend fun deleteKnowledgeArtifact(id: Long)

    @Query("SELECT * FROM spacetime_links ORDER BY createdAtMs DESC")
    fun observeSpacetimeLinks(): Flow<List<SpacetimeLinkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpacetimeLink(link: SpacetimeLinkEntity): Long

    @Query("SELECT * FROM lab_experiments ORDER BY updatedAtMs DESC")
    fun observeLabExperiments(): Flow<List<LabExperimentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLabExperiment(experiment: LabExperimentEntity): Long

    @Update
    suspend fun updateLabExperiment(experiment: LabExperimentEntity)

    @Query("SELECT * FROM cultivation_logs ORDER BY createdAtMs DESC")
    fun observeCultivationLogs(): Flow<List<CultivationLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCultivationLog(log: CultivationLogEntity): Long
}
