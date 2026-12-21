package com.example.game.model

enum class DifficultyTier(
    val level: Int,
    val label: String,
    val subtitle: String,
    val maxHints: Int,
    val xpMultiplier: Float,
    val timeLimitSeconds: Int,
) {
    ROOKIE(1, "Rookie", "Clear clues & guided cues", 5, 1.0f, 900),
    ANALYST(2, "Analyst", "Multiple suspects & conflicts", 4, 1.25f, 750),
    INVESTIGATOR(3, "Investigator", "Complex timelines & links", 3, 1.5f, 600),
    ELITE(4, "Elite", "Subtle contradictions & traps", 2, 1.85f, 480),
    MASTER_DETECTIVE(5, "Master Detective", "Full layered deduction", 1, 2.3f, 390),
}

enum class GameMode(val label: String, val tagline: String) {
    STORY("Story Mode", "3 deep handcrafted cases & endings"),
    FREE("Free Investigation", "Explore any unlocked file at your pace"),
    TIME_CHALLENGE("Time Challenge", "Beat the clock before the trail cools"),
    ENDLESS("Endless Mystery", "Rule-based deterministic case engine"),
    MASTER_MIND("Master Mind", "Outwit the scripted rival architect"),
    EVIDENCE_LAB("Evidence Lab", "Sharpen cipher & logic reasoning"),
    DAILY("Daily Case", "Fresh date-seeded offline puzzle"),
}

enum class GraphicsQuality(val label: String, val description: String) {
    HIGH("High", "Full parallax, light sweeps & dust"),
    BALANCED("Balanced", "Smooth parallax, light glow"),
    LOW_MEMORY("Low-Memory", "Crisp static scenes, minimal FX"),
}

enum class SceneBackdrop {
    HQ_MAIN,
    MUSEUM,
    MANSION,
    INTERROGATION,
}

enum class HqWing(
    val id: String,
    val title: String,
    val shortTitle: String,
    val description: String,
    val unlockXp: Int,
    val backdrop: SceneBackdrop,
    val actionLabel: String,
    val equipmentUpgrade: String,
) {
    MAIN_ROOM(
        "main_room",
        "Main Investigation Room",
        "Command Desk",
        "Central nexus for active cases, pinned leads, and HQ alerts.",
        0,
        SceneBackdrop.HQ_MAIN,
        "Open Active Case",
        "Amber Banker Desk Lamp",
    ),
    BRIEFING_ROOM(
        "briefing_room",
        "Case Briefing Room",
        "Briefing",
        "Review Story Mode dossiers, difficulty tiers, and refreshed packs.",
        0,
        SceneBackdrop.HQ_MAIN,
        "Browse Cases",
        "Tactical Glass Projector",
    ),
    INTERROGATION(
        "interrogation",
        "Interrogation Chamber",
        "Interrogate",
        "Cross-examine scripted suspects and present contradicting evidence.",
        0,
        SceneBackdrop.INTERROGATION,
        "Enter Chamber",
        "One-Way Acoustic Glass",
    ),
    EVIDENCE_LAB(
        "evidence_lab",
        "Evidence Analysis Lab",
        "Lab Drills",
        "Decode ciphers, test alibi matrices, and run forensic drills.",
        100,
        SceneBackdrop.MUSEUM,
        "Start Lab Drill",
        "UV Spectrum Magnifier",
    ),
    CASE_ARCHIVE(
        "case_archive",
        "Case Archive Vault",
        "Archive",
        "Inspect solved files, endings discovered, and accuracy records.",
        250,
        SceneBackdrop.INTERROGATION,
        "Open Archive",
        "Indexed Steel Vault",
    ),
    INTELLIGENCE_CENTER(
        "intelligence_center",
        "Intelligence Command",
        "Master Mind",
        "Decode transmissions from the recurring scripted rival, The Master Mind.",
        450,
        SceneBackdrop.HQ_MAIN,
        "Face Rival",
        "Signal Triangulation Array",
    ),
    INVESTIGATOR_OFFICE(
        "investigator_office",
        "Personal Investigator Office",
        "Office",
        "Private study displaying rank insignia, achievements, and field notes.",
        700,
        SceneBackdrop.MANSION,
        "View Dossier",
        "Obsidian Commendation Plaque",
    ),
}

enum class InvestigatorRank(val title: String, val minXp: Int, val badgeCode: String) {
    TRAINEE("Trainee", 0, "R-01"),
    DETECTIVE("Detective", 200, "R-02"),
    SENIOR_DETECTIVE("Senior Detective", 550, "R-03"),
    CHIEF_INVESTIGATOR("Chief Investigator", 1050, "R-04"),
    ELITE_ANALYST("Elite Analyst", 1700, "R-05"),
    MASTER_DETECTIVE("Master Detective", 2600, "R-06");

    companion object {
        fun forXp(xp: Int): InvestigatorRank =
            entries.lastOrNull { xp >= it.minXp } ?: TRAINEE

        fun nextForXp(xp: Int): InvestigatorRank? =
            entries.firstOrNull { xp < it.minXp }
    }
}

enum class EvidenceType(val label: String) {
    DOCUMENT("Document"),
    PHOTO("Photograph"),
    RECORDING("Recording"),
    TIMELINE("Log Entry"),
    STATEMENT("Statement"),
    MAP("Floor Plan"),
    OBJECT("Physical Object"),
}

enum class BoardLinkType(val label: String) {
    SUPPORTS("Supports"),
    CONTRADICTS("Contradicts"),
    TIMELINE("Timeline"),
    MOTIVE("Motive"),
}

data class CrimeSceneHotspot(
    val id: String,
    val label: String,
    val xFraction: Float, // 0.12..0.88
    val yFraction: Float, // 0.18..0.82
    val evidenceId: String,
    val minDifficulty: Int = 1,
)

data class SceneRoom(
    val id: String,
    val title: String,
    val subtitle: String,
    val backdrop: SceneBackdrop,
    val hotspots: List<CrimeSceneHotspot>,
)

data class EvidenceZoomClue(
    val id: String,
    val label: String,
    val xFraction: Float,
    val yFraction: Float,
    val discoveryText: String,
)

data class EvidenceItem(
    val id: String,
    val code: String,
    val title: String,
    val type: EvidenceType,
    val summary: String,
    val fullDetails: String,
    val sourceRoomId: String,
    val reliability: Int, // 0..100 factual reliability indicator
    val timestampLabel: String,
    val relatedSuspectIds: List<String> = emptyList(),
    val zoomClues: List<EvidenceZoomClue> = emptyList(),
    val audioTranscript: String? = null,
    val isRedHerring: Boolean = false,
    val startsDiscovered: Boolean = false,
)

data class TimelineEvent(
    val id: String,
    val timeLabel: String,
    val title: String,
    val description: String,
    val correctOrder: Int,
)

data class DialogueChoice(
    val id: String,
    val prompt: String,
    val nextNodeId: String,
    val requiresEvidenceId: String? = null,
    val tag: String = "Question",
)

data class DialogueNode(
    val id: String,
    val speakerLine: String,
    val recordableStatement: String? = null,
    val statementId: String? = null,
    val choices: List<DialogueChoice> = emptyList(),
    val isEndOfBranch: Boolean = false,
)

data class EvidenceReaction(
    val evidenceId: String,
    val requiresStatementId: String? = null,
    val responseLine: String,
    val exposesContradictionId: String? = null,
    val unlocksNodeId: String? = null,
    val reliabilityShift: Int = 0,
)

data class SuspectProfile(
    val id: String,
    val name: String,
    val role: String,
    val personality: String,
    val background: String,
    val motive: String,
    val initialReliability: Int,
    val accentTag: String,
    val alibiClaim: String,
    val startNodeId: String,
    val nodes: Map<String, DialogueNode>,
    val evidenceReactions: List<EvidenceReaction>,
    val fallbackReaction: String,
    val secretFact: String,
)

data class ContradictionRule(
    val id: String,
    val suspectId: String,
    val statementId: String,
    val statementText: String,
    val contradictingEvidenceId: String,
    val explanation: String,
)

data class KeyBoardLink(
    val fromId: String,
    val toId: String,
    val expectedType: BoardLinkType,
    val rationale: String,
)

data class VerdictSolution(
    val culpritId: String,
    val methodOptions: List<String>,
    val correctMethod: String,
    val motiveOptions: List<String>,
    val correctMotive: String,
    val requiredEvidenceIds: List<String>,
)

data class EndingRule(
    val id: String,
    val title: String,
    val grade: String,
    val epilogue: String,
)

data class MysteryCase(
    val id: String,
    val code: String,
    val title: String,
    val category: String,
    val baseDifficulty: DifficultyTier,
    val isStoryCase: Boolean,
    val isGenerated: Boolean = false,
    val packGeneration: Int = 0,
    val seed: Long = 0L,
    val synopsis: String,
    val openingBriefing: List<String>,
    val masterMindNote: String? = null,
    val rooms: List<SceneRoom>,
    val suspects: List<SuspectProfile>,
    val evidence: List<EvidenceItem>,
    val timeline: List<TimelineEvent>,
    val contradictions: List<ContradictionRule>,
    val keyLinks: List<KeyBoardLink>,
    val solution: VerdictSolution,
    val hints: List<String>,
    val endings: Map<String, EndingRule>,
    val xpReward: Int,
)

enum class LabPuzzleType(val label: String) {
    CIPHER("Cipher Decode"),
    ALIBI_MATRIX("Alibi Elimination"),
    TIMELINE_GAP("Timeline Repair"),
    PATTERN_MATCH("Forensic Match"),
}

data class LabPuzzle(
    val id: String,
    val code: String,
    val type: LabPuzzleType,
    val title: String,
    val difficulty: DifficultyTier,
    val prompt: String,
    val clueBlock: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String,
    val xpReward: Int,
)

data class MasterMindStage(
    val id: String,
    val stageNumber: Int,
    val title: String,
    val tauntOpening: String,
    val briefing: String,
    val riddleClue: String,
    val choices: List<String>,
    val correctIndex: Int,
    val successReply: String,
    val failureReply: String,
    val xpReward: Int,
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val iconTag: String,
)

data class TutorialStep(
    val number: Int,
    val title: String,
    val subtitle: String,
    val details: String,
    val tip: String,
)

data class VerdictSubmission(
    val culpritId: String,
    val method: String,
    val motive: String,
    val proofEvidenceIds: Set<String>,
)

data class VerdictEvaluation(
    val ending: EndingRule,
    val culpritCorrect: Boolean,
    val methodCorrect: Boolean,
    val motiveCorrect: Boolean,
    val matchedProofCount: Int,
    val requiredProofCount: Int,
    val accuracyPercent: Int,
    val deductionQuality: Int,
    val xpEarned: Int,
    val feedbackLines: List<String>,
)
