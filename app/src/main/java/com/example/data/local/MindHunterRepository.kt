package com.example.data.local

import com.example.game.data.CaseVault
import com.example.game.data.DeterministicCaseGenerator
import com.example.game.logic.MysteryEngine
import com.example.game.model.BoardLinkType
import com.example.game.model.DifficultyTier
import com.example.game.model.GameMode
import com.example.game.model.GraphicsQuality
import com.example.game.model.MysteryCase
import com.example.game.model.VerdictEvaluation
import com.example.game.model.VerdictSubmission
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MindHunterRepository(
    private val dao: MindHunterDao,
    private val settingsStore: SettingsDataStore,
) {
    val profile: Flow<PlayerProfileEntity> = dao.observeProfile().map { it ?: PlayerProfileEntity() }
    val allCaseProgress: Flow<List<CaseProgressEntity>> = dao.observeAllCaseProgress()
    val allEvidence: Flow<List<DiscoveredEvidenceEntity>> = dao.observeAllDiscoveredEvidence()
    val allBoardNodes: Flow<List<BoardNodeEntity>> = dao.observeAllBoardNodes()
    val allBoardLinks: Flow<List<BoardLinkEntity>> = dao.observeAllBoardLinks()
    val allDialogues: Flow<List<DialogueProgressEntity>> = dao.observeAllDialogueProgress()
    val allNotes: Flow<List<InvestigatorNoteEntity>> = dao.observeAllNotes()
    val generatedCases: Flow<List<GeneratedCaseEntity>> = dao.observeGeneratedCases()
    val achievements: Flow<List<AchievementEntity>> = dao.observeAchievements()
    val completedActivities: Flow<List<CompletedActivityEntity>> = dao.observeCompletedActivities()
    val settings: Flow<AppSettings> = settingsStore.settingsFlow

    suspend fun ensureInitialized() {
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(PlayerProfileEntity())
        }
        // Always ensure starter evidence for Story Case 1 is ready on cold start
        val c1 = CaseVault.storyCases.first()
        if (dao.getCaseProgressOnce(c1.id) == null) {
            seedCaseStartState(c1, GameMode.STORY, c1.baseDifficulty)
        }
    }

    suspend fun startOrResumeCase(
        mysteryCase: MysteryCase,
        mode: GameMode,
        difficulty: DifficultyTier,
    ) {
        val existing = dao.getCaseProgressOnce(mysteryCase.id)
        if (existing == null) {
            seedCaseStartState(mysteryCase, mode, difficulty)
        } else {
            dao.upsertCaseProgress(
                existing.copy(
                    mode = mode.name,
                    difficultyName = difficulty.name,
                    updatedAtMillis = System.currentTimeMillis(),
                )
            )
        }
        val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(
            profile.copy(
                lastActiveCaseId = mysteryCase.id,
                updatedAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun replayCase(mysteryCase: MysteryCase, mode: GameMode, difficulty: DifficultyTier) {
        val shuffledOrder = mysteryCase.timeline.shuffled().joinToString(",") { it.id }
        dao.upsertCaseProgress(
            CaseProgressEntity(
                caseId = mysteryCase.id,
                status = "ACTIVE",
                mode = mode.name,
                difficultyName = difficulty.name,
                hintsUsed = 0,
                elapsedSeconds = 0,
                timelineVerified = false,
                timelineOrderCsv = shuffledOrder,
                lastRoomId = mysteryCase.rooms.firstOrNull()?.id.orEmpty(),
            )
        )
        seedCasePinsAndStarters(mysteryCase)
        val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(profile.copy(lastActiveCaseId = mysteryCase.id, updatedAtMillis = System.currentTimeMillis()))
    }

    private suspend fun seedCaseStartState(
        mysteryCase: MysteryCase,
        mode: GameMode,
        difficulty: DifficultyTier,
    ) {
        // Scramble timeline initially so player actually solves the ordering puzzle
        val timelineIds = mysteryCase.timeline.map { it.id }
        val scrambled = if (timelineIds.size >= 2) {
            timelineIds.drop(1) + timelineIds.first()
        } else timelineIds
        dao.upsertCaseProgress(
            CaseProgressEntity(
                caseId = mysteryCase.id,
                status = "ACTIVE",
                mode = mode.name,
                difficultyName = difficulty.name,
                timelineOrderCsv = scrambled.joinToString(","),
                lastRoomId = mysteryCase.rooms.firstOrNull()?.id.orEmpty(),
            )
        )
        seedCasePinsAndStarters(mysteryCase)
    }

    private suspend fun seedCasePinsAndStarters(mysteryCase: MysteryCase) {
        mysteryCase.evidence.filter { it.startsDiscovered }.forEach { ev ->
            dao.upsertDiscoveredEvidence(DiscoveredEvidenceEntity(mysteryCase.id, ev.id, inspected = false))
            dao.upsertBoardNode(BoardNodeEntity(mysteryCase.id, ev.id, "EVIDENCE", 0.24f, 0.34f))
        }
        mysteryCase.suspects.forEachIndexed { idx, suspect ->
            val normX = when (idx) {
                0 -> 0.50f
                1 -> 0.78f
                else -> 0.26f
            }
            val normY = when (idx) {
                0 -> 0.24f
                1 -> 0.62f
                else -> 0.72f
            }
            dao.upsertBoardNode(BoardNodeEntity(mysteryCase.id, suspect.id, "SUSPECT", normX, normY))
            if (dao.getDialogueOnce(mysteryCase.id, suspect.id) == null) {
                dao.upsertDialogueProgress(
                    DialogueProgressEntity(
                        caseId = mysteryCase.id,
                        suspectId = suspect.id,
                        currentNodeId = suspect.startNodeId,
                        reliability = suspect.initialReliability,
                    )
                )
            }
        }
    }

    suspend fun discoverEvidence(caseId: String, evidenceId: String, normX: Float = 0.52f, normY: Float = 0.50f): Boolean {
        val existing = dao.getEvidenceOnce(caseId, evidenceId)
        if (existing != null) return false
        dao.upsertDiscoveredEvidence(DiscoveredEvidenceEntity(caseId, evidenceId, inspected = false))
        dao.upsertBoardNode(BoardNodeEntity(caseId, evidenceId, "EVIDENCE", normX, normY))
        grantXp(20)
        dao.unlockAchievement(AchievementEntity("ach_first_clue"))
        return true
    }

    suspend fun markEvidenceInspected(caseId: String, evidenceId: String) {
        val current = dao.getEvidenceOnce(caseId, evidenceId)
            ?: DiscoveredEvidenceEntity(caseId, evidenceId, inspected = true)
        dao.upsertDiscoveredEvidence(current.copy(inspected = true))
    }

    suspend fun discoverZoomSecret(caseId: String, evidenceId: String, secretId: String): Boolean {
        val current = dao.getEvidenceOnce(caseId, evidenceId)
            ?: DiscoveredEvidenceEntity(caseId, evidenceId, inspected = true)
        val set = current.zoomSecretIdsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (!set.add(secretId)) return false
        dao.upsertDiscoveredEvidence(
            current.copy(
                inspected = true,
                zoomSecretIdsCsv = set.joinToString(","),
            )
        )
        grantXp(30)
        dao.unlockAchievement(AchievementEntity("ach_zoom_secret"))
        return true
    }

    suspend fun saveBoardNodePosition(caseId: String, nodeId: String, nodeKind: String, normX: Float, normY: Float) {
        dao.upsertBoardNode(
            BoardNodeEntity(
                caseId = caseId,
                nodeId = nodeId,
                nodeKind = nodeKind,
                normX = normX.coerceIn(0.08f, 0.92f),
                normY = normY.coerceIn(0.08f, 0.92f),
            )
        )
    }

    suspend fun saveBoardLink(mysteryCase: MysteryCase, fromId: String, toId: String, type: BoardLinkType): Boolean {
        if (fromId == toId) return false
        val ordered = if (fromId < toId) fromId to toId else toId to fromId
        val matched = MysteryEngine.validateBoardLink(mysteryCase, ordered.first, ordered.second, type)
        dao.upsertBoardLink(
            BoardLinkEntity(
                caseId = mysteryCase.id,
                fromId = ordered.first,
                toId = ordered.second,
                linkType = type.name,
                isValidatedMatch = matched,
            )
        )
        dao.unlockAchievement(AchievementEntity("ach_board_link"))
        if (matched) grantXp(15)
        return matched
    }

    suspend fun removeBoardLink(caseId: String, fromId: String, toId: String) {
        val ordered = if (fromId < toId) fromId to toId else toId to fromId
        dao.deleteBoardLink(caseId, ordered.first, ordered.second)
    }

    suspend fun saveDialogueState(progress: DialogueProgressEntity, exposedNewContradiction: Boolean) {
        dao.upsertDialogueProgress(progress)
        if (exposedNewContradiction) {
            grantXp(45)
            dao.unlockAchievement(AchievementEntity("ach_first_contra"))
        }
    }

    suspend fun saveTimelineOrder(caseId: String, orderedIds: List<String>, verifiedPerfect: Boolean) {
        val existing = dao.getCaseProgressOnce(caseId) ?: return
        val wasVerified = existing.timelineVerified
        dao.upsertCaseProgress(
            existing.copy(
                timelineOrderCsv = orderedIds.joinToString(","),
                timelineVerified = verifiedPerfect || wasVerified,
                updatedAtMillis = System.currentTimeMillis(),
            )
        )
        if (verifiedPerfect && !wasVerified) {
            grantXp(50)
            dao.unlockAchievement(AchievementEntity("ach_timeline_perfect"))
        }
    }

    suspend fun recordHintUsed(caseId: String) {
        val existing = dao.getCaseProgressOnce(caseId) ?: return
        dao.upsertCaseProgress(
            existing.copy(
                hintsUsed = existing.hintsUsed + 1,
                updatedAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun saveElapsedSeconds(caseId: String, elapsedSeconds: Int) {
        val existing = dao.getCaseProgressOnce(caseId) ?: return
        dao.upsertCaseProgress(existing.copy(elapsedSeconds = elapsedSeconds))
    }

    suspend fun saveLastRoom(caseId: String, roomId: String) {
        val existing = dao.getCaseProgressOnce(caseId) ?: return
        dao.upsertCaseProgress(existing.copy(lastRoomId = roomId))
    }

    suspend fun addNote(caseId: String, evidenceId: String?, title: String, body: String) {
        if (body.isBlank()) return
        dao.insertNote(
            InvestigatorNoteEntity(
                caseId = caseId,
                evidenceId = evidenceId,
                title = title.ifBlank { "Field Observation" },
                body = body.trim(),
            )
        )
    }

    suspend fun deleteNote(noteId: Int) = dao.deleteNote(noteId)

    suspend fun saveVerdict(
        mysteryCase: MysteryCase,
        submission: VerdictSubmission,
        difficulty: DifficultyTier,
        contradictionsExposedCount: Int,
        timelineMatches: Int,
        matchedLinksCount: Int,
        hintsUsed: Int,
    ): VerdictEvaluation {
        val eval = MysteryEngine.evaluateVerdict(
            mysteryCase = mysteryCase,
            submission = submission,
            difficulty = difficulty,
            contradictionsExposedCount = contradictionsExposedCount,
            timelineMatches = timelineMatches,
            matchedLinksCount = matchedLinksCount,
            hintsUsed = hintsUsed,
        )
        val existing = dao.getCaseProgressOnce(mysteryCase.id)
        val wasSolved = existing?.status == "SOLVED"
        val isSolvedNow = eval.culpritCorrect
        val newBestAccuracy = maxOf(existing?.accuracyPercent ?: 0, eval.accuracyPercent)
        dao.upsertCaseProgress(
            (existing ?: CaseProgressEntity(
                caseId = mysteryCase.id,
                status = "ACTIVE",
                mode = if (mysteryCase.isStoryCase) GameMode.STORY.name else GameMode.ENDLESS.name,
                difficultyName = difficulty.name,
            )).copy(
                status = if (isSolvedNow || wasSolved) "SOLVED" else "ACTIVE",
                endingId = eval.ending.id,
                endingTitle = eval.ending.title,
                endingGrade = eval.ending.grade,
                accuracyPercent = newBestAccuracy,
                deductionQuality = maxOf(existing?.deductionQuality ?: 0, eval.deductionQuality),
                xpAwarded = maxOf(existing?.xpAwarded ?: 0, eval.xpEarned),
                updatedAtMillis = System.currentTimeMillis(),
            )
        )

        val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
        val deltaXp = if (!wasSolved) eval.xpEarned else maxOf(0, eval.xpEarned - (existing?.xpAwarded ?: 0))
        dao.upsertProfile(
            profile.copy(
                xp = profile.xp + deltaXp,
                casesSolvedTotal = if (isSolvedNow && !wasSolved) profile.casesSolvedTotal + 1 else profile.casesSolvedTotal,
                bestAccuracyPercent = maxOf(profile.bestAccuracyPercent, eval.accuracyPercent),
                updatedAtMillis = System.currentTimeMillis(),
            )
        )

        if (isSolvedNow) {
            when (mysteryCase.id) {
                "case_01_obsidian_astral" -> dao.unlockAchievement(AchievementEntity("ach_case_01"))
                "case_02_glass_meridian" -> dao.unlockAchievement(AchievementEntity("ach_case_02"))
                "case_03_ninth_ward" -> dao.unlockAchievement(AchievementEntity("ach_case_03"))
            }
            if (eval.ending.grade.startsWith("S")) {
                dao.unlockAchievement(AchievementEntity("ach_perfect_grade"))
            }
        }
        return eval
    }

    suspend fun completeLabPuzzle(puzzleId: String, correct: Boolean, xpReward: Int) {
        dao.upsertCompletedActivity(
            CompletedActivityEntity(
                activityId = puzzleId,
                activityType = "LAB",
                solvedCorrectly = correct,
                xpEarned = if (correct) xpReward else 15,
            )
        )
        grantXp(if (correct) xpReward else 15)
        if (correct) {
            dao.unlockAchievement(AchievementEntity("ach_lab_ace"))
        }
    }

    suspend fun completeMasterMindStage(stageId: String, correct: Boolean, xpReward: Int) {
        dao.upsertCompletedActivity(
            CompletedActivityEntity(
                activityId = stageId,
                activityType = "MASTER_MIND",
                solvedCorrectly = correct,
                xpEarned = if (correct) xpReward else 20,
            )
        )
        grantXp(if (correct) xpReward else 20)
        if (correct) {
            dao.unlockAchievement(AchievementEntity("ach_master_mind"))
        }
    }

    suspend fun refreshCasePack(): List<MysteryCase> {
        val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
        val nextGen = profile.refreshGeneration + 1
        val pack = DeterministicCaseGenerator.generateRefreshedPack(nextGen, count = 3)
        pack.forEach { c ->
            dao.insertGeneratedCase(
                GeneratedCaseEntity(
                    caseId = c.id,
                    seed = c.seed,
                    code = c.code,
                    difficultyName = c.baseDifficulty.name,
                    packGeneration = c.packGeneration,
                    isDaily = false,
                )
            )
            seedCaseStartState(c, GameMode.ENDLESS, c.baseDifficulty)
        }
        dao.upsertProfile(
            profile.copy(
                refreshGeneration = nextGen,
                lastActiveCaseId = pack.first().id,
                updatedAtMillis = System.currentTimeMillis(),
            )
        )
        dao.unlockAchievement(AchievementEntity("ach_refresh_vault"))
        return pack
    }

    suspend fun ensureDailyCase(): MysteryCase {
        val daily = DeterministicCaseGenerator.generateDailyCase()
        dao.insertGeneratedCase(
            GeneratedCaseEntity(
                caseId = daily.id,
                seed = daily.seed,
                code = daily.code,
                difficultyName = daily.baseDifficulty.name,
                packGeneration = 0,
                isDaily = true,
            )
        )
        if (dao.getCaseProgressOnce(daily.id) == null) {
            seedCaseStartState(daily, GameMode.DAILY, daily.baseDifficulty)
        }
        return daily
    }

    suspend fun grantXp(amount: Int) {
        val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(
            profile.copy(
                xp = profile.xp + amount.coerceAtLeast(0),
                updatedAtMillis = System.currentTimeMillis(),
            )
        )
    }

    // Settings
    suspend fun setSoundEnabled(enabled: Boolean) = settingsStore.setSoundEnabled(enabled)
    suspend fun setSoundVolume(volume: Float) = settingsStore.setSoundVolume(volume)
    suspend fun setReducedMotion(enabled: Boolean) = settingsStore.setReducedMotion(enabled)
    suspend fun setHapticsEnabled(enabled: Boolean) = settingsStore.setHapticsEnabled(enabled)
    suspend fun setGraphicsQuality(quality: GraphicsQuality) = settingsStore.setGraphicsQuality(quality)
    suspend fun setTutorialCompleted(completed: Boolean) = settingsStore.setTutorialCompleted(completed)

    suspend fun resetAllProgress() {
        dao.clearProfile()
        dao.clearCaseProgress()
        dao.clearEvidence()
        dao.clearBoardNodes()
        dao.clearBoardLinks()
        dao.clearDialogueProgress()
        dao.clearNotes()
        dao.clearGeneratedCases()
        dao.clearAchievements()
        dao.clearActivities()
        settingsStore.setTutorialCompleted(false)
        ensureInitialized()
    }
}
