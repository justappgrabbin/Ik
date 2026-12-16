package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProfileEntity::class,
        TwinObservationEntity::class,
        KnowledgeArtifactEntity::class,
        SpacetimeLinkEntity::class,
        LabExperimentEntity::class,
        CultivationLogEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class PerspectiveDatabase : RoomDatabase() {
    abstract fun dao(): PerspectiveDao

    companion object {
        @Volatile
        private var instance: PerspectiveDatabase? = null

        fun getInstance(context: Context): PerspectiveDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PerspectiveDatabase::class.java,
                    "perspective_foundation.db",
                ).build().also { instance = it }
            }
    }
}
