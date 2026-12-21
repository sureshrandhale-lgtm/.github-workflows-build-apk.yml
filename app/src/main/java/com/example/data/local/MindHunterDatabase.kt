package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerProfileEntity::class,
        CaseProgressEntity::class,
        DiscoveredEvidenceEntity::class,
        BoardNodeEntity::class,
        BoardLinkEntity::class,
        DialogueProgressEntity::class,
        InvestigatorNoteEntity::class,
        GeneratedCaseEntity::class,
        AchievementEntity::class,
        CompletedActivityEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class MindHunterDatabase : RoomDatabase() {
    abstract fun dao(): MindHunterDao

    companion object {
        @Volatile
        private var INSTANCE: MindHunterDatabase? = null

        fun getInstance(context: Context): MindHunterDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MindHunterDatabase::class.java,
                    "mind_hunter_offline.db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
