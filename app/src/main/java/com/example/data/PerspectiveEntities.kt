package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val birthDate: String,
    val birthTime: String,
    val timezoneId: String,
    val utcOffsetMinutes: Int,
    val nodeMode: String = "true",
    val placeLabel: String = "",
    val goalsAndDreams: String = "",
    val energeticOffering: String = "",
    val seekingSupport: String = "",
    val isPrimary: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "twin_observations")
data class TwinObservationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val observationCategory: String, // ObservationDimension.name
    val title: String,
    val detail: String,
    val linkedAddressUri: String,
    val linkedGate: Int?,
    val deltaScore: Double, // -1.0..+1.0 alignment with calculated baseline
    val createdAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "knowledge_artifacts")
data class KnowledgeArtifactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nodeId: String,
    val title: String,
    val rawContent: String,
    val kind: String,
    val nounClassCode: String,
    val coarseSignature: String,
    val addressUri: String,
    val macroDimension: String,
    val gate: Int,
    val line: Int,
    val unresolvedCount: Int,
    val vector5DCsv: String,
    val createdAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "spacetime_links")
data class SpacetimeLinkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceId: String,
    val relation: String, // CONTAINS, FOLLOWS, EXPRESSES, NEAR
    val targetId: String,
    val weight: Double = 1.0,
    val confidence: Double = 0.7,
    val rationale: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "lab_experiments")
data class LabExperimentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val question: String,
    val hypothesis: String,
    val program: String,
    val evidenceState: String, // EpistemicEvidenceState.name
    val observationLog: String,
    val primitivePipeline: String,
    val addressUri: String,
    val updatedAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "cultivation_logs")
data class CultivationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val layerNumber: Int,
    val osName: String,
    val chosenAction: String,
    val reflection: String,
    val outcomeVerdict: String, // Aligned / Friction / Inconclusive
    val createdAtMs: Long = System.currentTimeMillis(),
)
