package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AchievementEntity
import com.example.data.local.AppSettings
import com.example.data.local.BoardLinkEntity
import com.example.data.local.BoardNodeEntity
import com.example.data.local.CaseProgressEntity
import com.example.data.local.CompletedActivityEntity
import com.example.data.local.DialogueProgressEntity
import com.example.data.local.DiscoveredEvidenceEntity
import com.example.data.local.InvestigatorNoteEntity
import com.example.data.local.MindHunterDatabase
import com.example.data.local.MindHunterRepository
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.SettingsDataStore
import com.example.game.data.CaseVault
import com.example.game.data.DeterministicCaseGenerator
import com.example.game.logic.MysteryEngine
import com.example.game.logic.SoundEffectsPlayer
import com.example.game.model.BoardLinkType
import com.example.game.model.DifficultyTier
import com.example.game.model.GameMode
import com.example.game.model.GraphicsQuality
import com.example.game.model.HqWing
import com.example.game.model.InvestigatorRank
import com.example.game.model.MysteryCase
import com.example.game.model.VerdictEvaluation
import com.example.game.model.VerdictSubmission
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ToastBanner(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val message: String,
    val isContradiction: Boolean = false,
    val isSuccess: Boolean = false,
)

data class MindHunterUiState(
    val initialized: Boolean = false,
    val destination: AppDestination = AppDestination.Hq,
    val backStack: List<AppDestination> = emptyList(),
    val profile: PlayerProfileEntity = PlayerProfileEntity(),
    val settings: AppSettings = AppSettings(),
    val selectedMode: GameMode = GameMode.STORY,
    val selectedDifficulty: DifficultyTier = DifficultyTier.ROOKIE,
    val selectedHqWing: HqWing = HqWing.MAIN_ROOM,
    val allCases: List<MysteryCase> = CaseVault.storyCases,
    val caseProgressMap: Map<String, CaseProgressEntity> = emptyMap(),
    val discoveredEvidenceMap: Map<String, List<DiscoveredEvidenceEntity>> = emptyMap(),
    val boardNodesMap: Map<String, List<BoardNodeEntity>> = emptyMap(),
    val boardLinksMap: Map<String, List<BoardLinkEntity>> = emptyMap(),
    val dialoguesMap: Map<String, List<DialogueProgressEntity>> = emptyMap(),
    val notes: List<InvestigatorNoteEntity> = emptyList(),
    val unlockedAchievementIds: Set<String> = emptySet(),
    val completedActivitiesMap: Map<String, CompletedActivityEntity> = emptyMap(),
    val activeCaseId: String = CaseVault.storyCases.first().id,
    val activeEvidenceViewerId: String? = null,
    val activeHintText: String? = null,
    val briefingCase: MysteryCase? = null,
    val latestVerdict: VerdictEvaluation? = null,
    val contradictionFlashTitle: String? = null,
    val toast: ToastBanner? = null,
    val timeRemainingSeconds: Int? = null,
    val showResetConfirm: Boolean = false,
) {
    val rank: InvestigatorRank get() = InvestigatorRank.forXp(profile.xp)
    val nextRank: InvestigatorRank? get() = InvestigatorRank.nextForXp(profile.xp)
    val storyCasesSolvedCount: Int
        get() = CaseVault.storyCases.count { caseProgressMap[it.id]?.status == "SOLVED" }
    val refreshUnlocked: Boolean
        get() = storyCasesSolvedCount >= CaseVault.storyCases.size || profile.refreshGeneration > 0
    val activeCase: MysteryCase
        get() = allCases.firstOrNull { it.id == activeCaseId } ?: CaseVault.storyCases.first()
}

private data class PersistentSnapshot(
    val profile: PlayerProfileEntity,
    val progress: List<CaseProgressEntity>,
    val evidence: List<DiscoveredEvidenceEntity>,
    val nodes: List<BoardNodeEntity>,
    val links: List<BoardLinkEntity>,
    val dialogues: List<DialogueProgressEntity>,
    val notes: List<InvestigatorNoteEntity>,
    val generated: List<com.example.data.local.GeneratedCaseEntity>,
    val achievements: List<AchievementEntity>,
    val activities: List<CompletedActivityEntity>,
    val settings: AppSettings,
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val database = MindHunterDatabase.getInstance(application)
    private val settingsStore = SettingsDataStore(application)
    private val repository = MindHunterRepository(database.dao(), settingsStore)
    private val sfx = SoundEffectsPlayer()

    private val _transient = MutableStateFlow(MindHunterUiState())
    private var timerJob: Job? = null

    private val dbSnapshot = combine(
        combine(
            repository.profile,
            repository.allCaseProgress,
            repository.allEvidence,
            repository.allBoardNodes,
            repository.allBoardLinks,
        ) { profile, progress, evidence, nodes, links ->
            listOf(profile, progress, evidence, nodes, links)
        },
        combine(
            repository.allDialogues,
            repository.allNotes,
            repository.generatedCases,
            repository.achievements,
            repository.completedActivities,
            repository.settings,
        ) { arr ->
            arr
        },
    ) { left, right ->
        @Suppress("UNCHECKED_CAST")
        PersistentSnapshot(
            profile = left[0] as PlayerProfileEntity,
            progress = left[1] as List<CaseProgressEntity>,
            evidence = left[2] as List<DiscoveredEvidenceEntity>,
            nodes = left[3] as List<BoardNodeEntity>,
            links = left[4] as List<BoardLinkEntity>,
            dialogues = right[0] as List<DialogueProgressEntity>,
            notes = right[1] as List<InvestigatorNoteEntity>,
            generated = right[2] as List<com.example.data.local.GeneratedCaseEntity>,
            achievements = right[3] as List<AchievementEntity>,
            activities = right[4] as List<CompletedActivityEntity>,
            settings = right[5] as AppSettings,
        )
    }

    val uiState: StateFlow<MindHunterUiState> = combine(dbSnapshot, _transient) { snap, local ->
        val reconstructedGenerated = snap.generated.map { gen ->
            val tier = DifficultyTier.entries.firstOrNull { it.name == gen.difficultyName } ?: DifficultyTier.ANALYST
            DeterministicCaseGenerator.generateCase(
                seed = gen.seed,
                caseId = gen.caseId,
                code = gen.code,
                difficulty = tier,
                packGeneration = gen.packGeneration,
                isDaily = gen.isDaily,
            )
        }
        val mergedCases = CaseVault.storyCases + reconstructedGenerated
        val resolvedActiveId = if (mergedCases.any { it.id == local.activeCaseId }) {
            local.activeCaseId
        } else {
            snap.profile.lastActiveCaseId.takeIf { id -> mergedCases.any { it.id == id } }
                ?: CaseVault.storyCases.first().id
        }

        sfx.configure(snap.settings.soundEnabled, snap.settings.soundVolume)

        local.copy(
            initialized = true,
            profile = snap.profile,
            settings = snap.settings,
            allCases = mergedCases,
            caseProgressMap = snap.progress.associateBy { it.caseId },
            discoveredEvidenceMap = snap.evidence.groupBy { it.caseId },
            boardNodesMap = snap.nodes.groupBy { it.caseId },
            boardLinksMap = snap.links.groupBy { it.caseId },
            dialoguesMap = snap.dialogues.groupBy { it.caseId },
            notes = snap.notes,
            unlockedAchievementIds = snap.achievements.map { it.achievementId }.toSet(),
            completedActivitiesMap = snap.activities.associateBy { it.activityId },
            activeCaseId = resolvedActiveId,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MindHunterUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    // Navigation helpers
    fun navigateTo(dest: AppDestination, clearStack: Boolean = false) {
        sfx.playTap()
        _transient.update { state ->
            val newStack = if (clearStack || dest == state.destination) {
                emptyList()
            } else {
                (state.backStack + state.destination).takeLast(12)
            }
            val newCaseId = when (dest) {
                is AppDestination.Investigation -> dest.caseId
                is AppDestination.Interrogation -> dest.caseId
                else -> state.activeCaseId
            }
            state.copy(
                destination = dest,
                backStack = newStack,
                activeCaseId = newCaseId,
                activeHintText = null,
            )
        }
    }

    fun navigateBack(): Boolean {
        val current = _transient.value
        if (current.activeEvidenceViewerId != null) {
            _transient.update { it.copy(activeEvidenceViewerId = null) }
            return true
        }
        if (current.briefingCase != null) {
            _transient.update { it.copy(briefingCase = null) }
            return true
        }
        if (current.latestVerdict != null) {
            _transient.update { it.copy(latestVerdict = null) }
            return true
        }
        if (current.backStack.isEmpty()) {
            if (current.destination != AppDestination.Hq) {
                _transient.update { it.copy(destination = AppDestination.Hq) }
                return true
            }
            return false
        }
        val prev = current.backStack.last()
        _transient.update {
            it.copy(
                destination = prev,
                backStack = it.backStack.dropLast(1),
                activeHintText = null,
            )
        }
        return true
    }

    fun selectHqWing(wing: HqWing) {
        sfx.playTap()
        _transient.update { it.copy(selectedHqWing = wing) }
    }

    fun performHqWingAction(wing: HqWing) {
        val state = uiState.value
        if (state.profile.xp < wing.unlockXp) {
            showToast("Wing Locked", "Earn ${wing.unlockXp} XP to unlock ${wing.title}.")
            return
        }
        when (wing) {
            HqWing.MAIN_ROOM -> navigateTo(AppDestination.Investigation(state.activeCaseId))
            HqWing.BRIEFING_ROOM -> navigateTo(AppDestination.Cases, clearStack = true)
            HqWing.INTERROGATION -> navigateTo(AppDestination.Interrogation(state.activeCaseId))
            HqWing.EVIDENCE_LAB -> navigateTo(AppDestination.EvidenceLab)
            HqWing.CASE_ARCHIVE -> navigateTo(AppDestination.Profile, clearStack = true)
            HqWing.INTELLIGENCE_CENTER -> navigateTo(AppDestination.MasterMind)
            HqWing.INVESTIGATOR_OFFICE -> navigateTo(AppDestination.Profile, clearStack = true)
        }
    }

    fun selectMode(mode: GameMode) {
        sfx.playTap()
        _transient.update { it.copy(selectedMode = mode) }
    }

    fun selectDifficulty(tier: DifficultyTier) {
        sfx.playTap()
        _transient.update { it.copy(selectedDifficulty = tier) }
    }

    fun showCaseBriefing(mysteryCase: MysteryCase) {
        _transient.update { it.copy(briefingCase = mysteryCase) }
    }

    fun dismissBriefing() {
        _transient.update { it.copy(briefingCase = null) }
    }

    fun launchCase(mysteryCase: MysteryCase, mode: GameMode = uiState.value.selectedMode, difficulty: DifficultyTier = uiState.value.selectedDifficulty, replay: Boolean = false) {
        viewModelScope.launch {
            if (replay) {
                repository.replayCase(mysteryCase, mode, difficulty)
            } else {
                repository.startOrResumeCase(mysteryCase, mode, difficulty)
            }
            if (mode == GameMode.TIME_CHALLENGE) {
                startChallengeTimer(mysteryCase.id, difficulty.timeLimitSeconds)
            } else {
                stopTimer()
            }
            _transient.update {
                it.copy(
                    briefingCase = null,
                    activeCaseId = mysteryCase.id,
                    latestVerdict = null,
                    activeHintText = null,
                )
            }
            navigateTo(AppDestination.Investigation(mysteryCase.id))
        }
    }

    fun launchDailyCase() {
        viewModelScope.launch {
            val daily = repository.ensureDailyCase()
            _transient.update { it.copy(selectedMode = GameMode.DAILY) }
            showCaseBriefing(daily)
        }
    }

    fun refreshCasePack() {
        viewModelScope.launch {
            val pack = repository.refreshCasePack()
            sfx.playVerdictSuccess()
            showToast(
                "Case Vault Refreshed",
                "3 new deterministic cases generated offline (Pack #${pack.firstOrNull()?.packGeneration ?: 1}).",
                isSuccess = true,
            )
            _transient.update { it.copy(selectedMode = GameMode.ENDLESS) }
        }
    }

    private fun startChallengeTimer(caseId: String, totalSeconds: Int) {
        timerJob?.cancel()
        _transient.update { it.copy(timeRemainingSeconds = totalSeconds) }
        timerJob = viewModelScope.launch {
            var remaining = totalSeconds
            while (remaining > 0) {
                delay(1_000L)
                remaining -= 1
                _transient.update { it.copy(timeRemainingSeconds = remaining) }
                if (remaining % 10 == 0) {
                    repository.saveElapsedSeconds(caseId, totalSeconds - remaining)
                }
            }
            showToast("Time Expired", "The trail cooled—submit your best deduction now!", isContradiction = true)
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
        _transient.update { it.copy(timeRemainingSeconds = null) }
    }

    // Scene & Evidence actions
    fun discoverEvidence(caseId: String, evidenceId: String, normX: Float, normY: Float) {
        viewModelScope.launch {
            val isNew = repository.discoverEvidence(caseId, evidenceId, normX, normY)
            if (isNew) {
                sfx.playClueFound()
                val title = uiState.value.allCases.firstOrNull { it.id == caseId }
                    ?.evidence?.firstOrNull { it.id == evidenceId }?.title ?: "Clue"
                showToast("Evidence Logged (+20 XP)", "$title added to board & dossier.", isSuccess = true)
            }
            _transient.update { it.copy(activeEvidenceViewerId = evidenceId) }
        }
    }

    fun openEvidenceViewer(caseId: String, evidenceId: String) {
        viewModelScope.launch {
            repository.markEvidenceInspected(caseId, evidenceId)
        }
        _transient.update { it.copy(activeEvidenceViewerId = evidenceId) }
    }

    fun closeEvidenceViewer() {
        _transient.update { it.copy(activeEvidenceViewerId = null) }
    }

    fun discoverZoomSecret(caseId: String, evidenceId: String, secretId: String, discoveryText: String) {
        viewModelScope.launch {
            val isNew = repository.discoverZoomSecret(caseId, evidenceId, secretId)
            if (isNew) {
                sfx.playContradiction()
                showToast("Hidden Detail Uncovered (+30 XP)", discoveryText, isSuccess = true)
            }
        }
    }

    fun saveLastRoom(caseId: String, roomId: String) {
        viewModelScope.launch { repository.saveLastRoom(caseId, roomId) }
    }

    fun requestHint(mysteryCase: MysteryCase) {
        viewModelScope.launch {
            val progress = uiState.value.caseProgressMap[mysteryCase.id]
            val difficulty = progress?.difficultyName?.let { name ->
                DifficultyTier.entries.firstOrNull { it.name == name }
            } ?: uiState.value.selectedDifficulty
            val used = progress?.hintsUsed ?: 0
            val hint = MysteryEngine.getNextHint(mysteryCase, difficulty, used)
            if (hint == null) {
                showToast("No Hints Left", "All ${difficulty.maxHints} hints used for ${difficulty.label} tier.")
            } else {
                repository.recordHintUsed(mysteryCase.id)
                _transient.update { it.copy(activeHintText = hint) }
            }
        }
    }

    fun dismissHint() {
        _transient.update { it.copy(activeHintText = null) }
    }

    // Interrogation actions
    fun chooseDialogueOption(caseId: String, suspectId: String, nextNodeId: String) {
        viewModelScope.launch {
            val mysteryCase = uiState.value.allCases.firstOrNull { it.id == caseId } ?: return@launch
            val suspect = mysteryCase.suspects.firstOrNull { it.id == suspectId } ?: return@launch
            val node = suspect.nodes[nextNodeId] ?: return@launch
            val prev = uiState.value.dialoguesMap[caseId]?.firstOrNull { it.suspectId == suspectId }
                ?: DialogueProgressEntity(caseId, suspectId, suspect.startNodeId, suspect.initialReliability)
            val statements = prev.recordedStatementIdsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
            node.statementId?.let { statements.add(it) }
            sfx.playTap()
            repository.saveDialogueState(
                prev.copy(
                    currentNodeId = nextNodeId,
                    recordedStatementIdsCsv = statements.joinToString(","),
                ),
                exposedNewContradiction = false,
            )
        }
    }

    fun presentEvidenceToSuspect(caseId: String, suspectId: String, evidenceId: String): Pair<String, Boolean> {
        val mysteryCase = uiState.value.allCases.firstOrNull { it.id == caseId }
            ?: return "Case unavailable." to false
        val suspect = mysteryCase.suspects.firstOrNull { it.id == suspectId }
            ?: return "Suspect unavailable." to false
        val prev = uiState.value.dialoguesMap[caseId]?.firstOrNull { it.suspectId == suspectId }
            ?: DialogueProgressEntity(caseId, suspectId, suspect.startNodeId, suspect.initialReliability)

        val statements = prev.recordedStatementIdsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        suspect.nodes[prev.currentNodeId]?.statementId?.let { statements.add(it) }

        val (reaction, contradiction) = MysteryEngine.evaluateEvidencePresentation(
            mysteryCase = mysteryCase,
            suspect = suspect,
            evidenceId = evidenceId,
            recordedStatementIds = statements,
        )

        val responseText = reaction?.responseLine ?: suspect.fallbackReaction
        val exposedSet = prev.exposedContradictionIdsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        val isNewContradiction = contradiction != null && exposedSet.add(contradiction.id)
        val newNodeId = reaction?.unlocksNodeId ?: prev.currentNodeId
        val newReliability = (prev.reliability + (reaction?.reliabilityShift ?: 0)).coerceIn(10, 100)

        viewModelScope.launch {
            repository.saveDialogueState(
                prev.copy(
                    currentNodeId = newNodeId,
                    reliability = newReliability,
                    recordedStatementIdsCsv = statements.joinToString(","),
                    exposedContradictionIdsCsv = exposedSet.joinToString(","),
                    cornered = prev.cornered || (reaction?.unlocksNodeId != null),
                ),
                exposedNewContradiction = isNewContradiction,
            )
        }

        if (isNewContradiction && contradiction != null) {
            sfx.playContradiction()
            _transient.update { it.copy(contradictionFlashTitle = contradiction.explanation) }
            showToast("Contradiction Exposed (+45 XP)", contradiction.explanation, isContradiction = true)
        } else if (contradiction != null) {
            showToast("Known Contradiction", contradiction.explanation, isContradiction = true)
        }
        return responseText to (contradiction != null)
    }

    fun dismissContradictionFlash() {
        _transient.update { it.copy(contradictionFlashTitle = null) }
    }

    // Investigation Board actions
    fun updateBoardNodePosition(caseId: String, nodeId: String, nodeKind: String, normX: Float, normY: Float) {
        viewModelScope.launch {
            repository.saveBoardNodePosition(caseId, nodeId, nodeKind, normX, normY)
        }
    }

    fun addBoardLink(mysteryCase: MysteryCase, fromId: String, toId: String, type: BoardLinkType) {
        viewModelScope.launch {
            val matched = repository.saveBoardLink(mysteryCase, fromId, toId, type)
            sfx.playLinkCreated()
            if (matched) {
                showToast("Verified Link (+15 XP)", "That ${type.label.lowercase()} thread aligns with case facts!", isSuccess = true)
            } else {
                showToast("Thread Pinned", "Connected with ${type.label} tag. Double-check against evidence.")
            }
        }
    }

    fun removeBoardLink(caseId: String, fromId: String, toId: String) {
        viewModelScope.launch { repository.removeBoardLink(caseId, fromId, toId) }
    }

    fun saveTimelineOrder(mysteryCase: MysteryCase, orderedIds: List<String>, verifyNow: Boolean) {
        viewModelScope.launch {
            val (matches, total) = MysteryEngine.evaluateTimelineAccuracy(mysteryCase, orderedIds)
            val perfect = verifyNow && matches == total
            repository.saveTimelineOrder(mysteryCase.id, orderedIds, perfect)
            if (verifyNow) {
                if (perfect) {
                    sfx.playVerdictSuccess()
                    showToast("Timeline Verified (+50 XP)", "All $total chronological events locked in order!", isSuccess = true)
                } else {
                    showToast("Timeline Check", "$matches of $total events are in the exact slot. Check timestamps!")
                }
            }
        }
    }

    // Notes
    fun addNote(caseId: String, evidenceId: String?, title: String, body: String) {
        viewModelScope.launch {
            repository.addNote(caseId, evidenceId, title, body)
            sfx.playTap()
            showToast("Note Saved", "Saved locally to case dossier.")
        }
    }

    fun deleteNote(noteId: Int) {
        viewModelScope.launch { repository.deleteNote(noteId) }
    }

    // Verdict submission
    fun submitVerdict(mysteryCase: MysteryCase, submission: VerdictSubmission) {
        viewModelScope.launch {
            stopTimer()
            val state = uiState.value
            val progress = state.caseProgressMap[mysteryCase.id]
            val difficulty = progress?.difficultyName?.let { n ->
                DifficultyTier.entries.firstOrNull { it.name == n }
            } ?: state.selectedDifficulty

            val contradictionsCount = state.dialoguesMap[mysteryCase.id]
                .orEmpty()
                .flatMap { it.exposedContradictionIdsCsv.split(",") }
                .filter { it.isNotBlank() }
                .distinct()
                .size

            val orderedIds = progress?.timelineOrderCsv?.split(",")?.filter { it.isNotBlank() }.orEmpty()
            val (timelineMatches, _) = MysteryEngine.evaluateTimelineAccuracy(mysteryCase, orderedIds)

            val linkTriples = state.boardLinksMap[mysteryCase.id].orEmpty().map {
                Triple(it.fromId, it.toId, BoardLinkType.entries.firstOrNull { t -> t.name == it.linkType } ?: BoardLinkType.SUPPORTS)
            }
            val matchedLinks = MysteryEngine.countMatchedKeyLinks(mysteryCase, linkTriples)

            val eval = repository.saveVerdict(
                mysteryCase = mysteryCase,
                submission = submission,
                difficulty = difficulty,
                contradictionsExposedCount = contradictionsCount,
                timelineMatches = timelineMatches,
                matchedLinksCount = matchedLinks,
                hintsUsed = progress?.hintsUsed ?: 0,
            )
            sfx.playVerdictSuccess()
            _transient.update { it.copy(latestVerdict = eval) }
        }
    }

    fun dismissVerdict() {
        _transient.update { it.copy(latestVerdict = null) }
    }

    // Evidence Lab & Master Mind
    fun submitLabAnswer(puzzleId: String, correct: Boolean, xpReward: Int) {
        viewModelScope.launch {
            repository.completeLabPuzzle(puzzleId, correct, xpReward)
            if (correct) sfx.playClueFound() else sfx.playContradiction()
        }
    }

    fun submitMasterMindStage(stageId: String, correct: Boolean, xpReward: Int) {
        viewModelScope.launch {
            repository.completeMasterMindStage(stageId, correct, xpReward)
            if (correct) sfx.playVerdictSuccess() else sfx.playContradiction()
        }
    }

    // Settings & Reset
    fun setSoundEnabled(enabled: Boolean) = viewModelScope.launch { repository.setSoundEnabled(enabled) }
    fun setSoundVolume(volume: Float) = viewModelScope.launch { repository.setSoundVolume(volume) }
    fun setReducedMotion(enabled: Boolean) = viewModelScope.launch { repository.setReducedMotion(enabled) }
    fun setHapticsEnabled(enabled: Boolean) = viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    fun setGraphicsQuality(quality: GraphicsQuality) = viewModelScope.launch { repository.setGraphicsQuality(quality) }
    fun completeTutorial() = viewModelScope.launch {
        repository.setTutorialCompleted(true)
        navigateBack()
    }

    fun requestResetProgress() {
        _transient.update { it.copy(showResetConfirm = true) }
    }

    fun cancelResetProgress() {
        _transient.update { it.copy(showResetConfirm = false) }
    }

    fun confirmResetProgress() {
        viewModelScope.launch {
            stopTimer()
            repository.resetAllProgress()
            _transient.update {
                MindHunterUiState(
                    initialized = true,
                    destination = AppDestination.Hq,
                    toast = ToastBanner(title = "Progress Reset", message = "All local data cleared. Starting fresh at Trainee rank."),
                )
            }
        }
    }

    fun dismissToast() {
        _transient.update { it.copy(toast = null) }
    }

    private fun showToast(title: String, message: String, isContradiction: Boolean = false, isSuccess: Boolean = false) {
        _transient.update {
            it.copy(
                toast = ToastBanner(
                    title = title,
                    message = message,
                    isContradiction = isContradiction,
                    isSuccess = isSuccess,
                )
            )
        }
    }

    override fun onCleared() {
        stopTimer()
        sfx.release()
        super.onCleared()
    }
}
