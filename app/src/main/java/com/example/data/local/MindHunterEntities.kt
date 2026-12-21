package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val xp: Int = 0,
    val refreshGeneration: Int = 0,
    val casesSolvedTotal: Int = 0,
    val bestAccuracyPercent: Int = 0,
    val lastActiveCaseId: String = "case_01_obsidian_astral",
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "case_progress")
data class CaseProgressEntity(
    @PrimaryKey val caseId: String,
    val status: String, // ACTIVE, SOLVED
    val mode: String, // STORY, FREE, TIME_CHALLENGE, ENDLESS, DAILY
    val difficultyName: String,
    val hintsUsed: Int = 0,
    val elapsedSeconds: Int = 0,
    val endingId: String? = null,
    val endingTitle: String? = null,
    val endingGrade: String? = null,
    val accuracyPercent: Int = 0,
    val deductionQuality: Int = 0,
    val xpAwarded: Int = 0,
    val timelineVerified: Boolean = false,
    val timelineOrderCsv: String = "",
    val lastRoomId: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "discovered_evidence", primaryKeys = ["caseId", "evidenceId"])
data class DiscoveredEvidenceEntity(
    val caseId: String,
    val evidenceId: String,
    val inspected: Boolean = false,
    val zoomSecretIdsCsv: String = "",
    val discoveredAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "board_nodes", primaryKeys = ["caseId", "nodeId"])
data class BoardNodeEntity(
    val caseId: String,
    val nodeId: String,
    val nodeKind: String, // EVIDENCE or SUSPECT
    val normX: Float,
    val normY: Float,
)

@Entity(tableName = "board_links", primaryKeys = ["caseId", "fromId", "toId"])
data class BoardLinkEntity(
    val caseId: String,
    val fromId: String,
    val toId: String,
    val linkType: String, // SUPPORTS, CONTRADICTS, TIMELINE, MOTIVE
    val isValidatedMatch: Boolean = false,
)

@Entity(tableName = "dialogue_progress", primaryKeys = ["caseId", "suspectId"])
data class DialogueProgressEntity(
    val caseId: String,
    val suspectId: String,
    val currentNodeId: String,
    val reliability: Int,
    val recordedStatementIdsCsv: String = "",
    val exposedContradictionIdsCsv: String = "",
    val cornered: Boolean = false,
)

@Entity(tableName = "investigator_notes")
data class InvestigatorNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val caseId: String,
    val evidenceId: String?,
    val title: String,
    val body: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "generated_cases")
data class GeneratedCaseEntity(
    @PrimaryKey val caseId: String,
    val seed: Long,
    val code: String,
    val difficultyName: String,
    val packGeneration: Int,
    val isDaily: Boolean,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val achievementId: String,
    val unlockedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "completed_activities")
data class CompletedActivityEntity(
    @PrimaryKey val activityId: String, // lab puzzle ID or master mind stage ID
    val activityType: String, // LAB or MASTER_MIND
    val solvedCorrectly: Boolean,
    val xpEarned: Int,
    val completedAtMillis: Long = System.currentTimeMillis(),
)
