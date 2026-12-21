package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MindHunterDao {
    // Profile
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    // Case Progress
    @Query("SELECT * FROM case_progress ORDER BY updatedAtMillis DESC")
    fun observeAllCaseProgress(): Flow<List<CaseProgressEntity>>

    @Query("SELECT * FROM case_progress WHERE caseId = :caseId")
    suspend fun getCaseProgressOnce(caseId: String): CaseProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCaseProgress(progress: CaseProgressEntity)

    // Evidence
    @Query("SELECT * FROM discovered_evidence")
    fun observeAllDiscoveredEvidence(): Flow<List<DiscoveredEvidenceEntity>>

    @Query("SELECT * FROM discovered_evidence WHERE caseId = :caseId AND evidenceId = :evidenceId")
    suspend fun getEvidenceOnce(caseId: String, evidenceId: String): DiscoveredEvidenceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDiscoveredEvidence(entity: DiscoveredEvidenceEntity)

    // Board Nodes & Links
    @Query("SELECT * FROM board_nodes")
    fun observeAllBoardNodes(): Flow<List<BoardNodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBoardNode(node: BoardNodeEntity)

    @Query("DELETE FROM board_nodes WHERE caseId = :caseId AND nodeId = :nodeId")
    suspend fun deleteBoardNode(caseId: String, nodeId: String)

    @Query("SELECT * FROM board_links")
    fun observeAllBoardLinks(): Flow<List<BoardLinkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBoardLink(link: BoardLinkEntity)

    @Query("DELETE FROM board_links WHERE caseId = :caseId AND fromId = :fromId AND toId = :toId")
    suspend fun deleteBoardLink(caseId: String, fromId: String, toId: String)

    // Dialogue Progress
    @Query("SELECT * FROM dialogue_progress")
    fun observeAllDialogueProgress(): Flow<List<DialogueProgressEntity>>

    @Query("SELECT * FROM dialogue_progress WHERE caseId = :caseId AND suspectId = :suspectId")
    suspend fun getDialogueOnce(caseId: String, suspectId: String): DialogueProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDialogueProgress(progress: DialogueProgressEntity)

    // Notes
    @Query("SELECT * FROM investigator_notes ORDER BY createdAtMillis DESC")
    fun observeAllNotes(): Flow<List<InvestigatorNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: InvestigatorNoteEntity)

    @Query("DELETE FROM investigator_notes WHERE id = :id")
    suspend fun deleteNote(id: Int)

    // Generated / Refreshed Cases
    @Query("SELECT * FROM generated_cases ORDER BY createdAtMillis DESC")
    fun observeGeneratedCases(): Flow<List<GeneratedCaseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeneratedCase(entity: GeneratedCaseEntity)

    // Achievements
    @Query("SELECT * FROM achievements")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun unlockAchievement(entity: AchievementEntity)

    // Lab & Master Mind Activities
    @Query("SELECT * FROM completed_activities")
    fun observeCompletedActivities(): Flow<List<CompletedActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCompletedActivity(entity: CompletedActivityEntity)

    // Full Reset (after explicit confirmation dialog)
    @Query("DELETE FROM player_profile")
    suspend fun clearProfile()

    @Query("DELETE FROM case_progress")
    suspend fun clearCaseProgress()

    @Query("DELETE FROM discovered_evidence")
    suspend fun clearEvidence()

    @Query("DELETE FROM board_nodes")
    suspend fun clearBoardNodes()

    @Query("DELETE FROM board_links")
    suspend fun clearBoardLinks()

    @Query("DELETE FROM dialogue_progress")
    suspend fun clearDialogueProgress()

    @Query("DELETE FROM investigator_notes")
    suspend fun clearNotes()

    @Query("DELETE FROM generated_cases")
    suspend fun clearGeneratedCases()

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()

    @Query("DELETE FROM completed_activities")
    suspend fun clearActivities()
}
