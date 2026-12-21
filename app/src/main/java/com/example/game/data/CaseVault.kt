package com.example.game.data

import com.example.game.model.AchievementDef
import com.example.game.model.LabPuzzle
import com.example.game.model.LabPuzzleType
import com.example.game.model.DifficultyTier
import com.example.game.model.MasterMindStage
import com.example.game.model.MysteryCase
import com.example.game.model.TutorialStep

object CaseVault {

    val storyCases: List<MysteryCase> = listOf(
        CaseOneObsidianAstral.caseData,
        CaseTwoGlassMeridian.caseData,
        CaseThreeNinthWard.caseData,
    )

    val labPuzzles: List<LabPuzzle> = listOf(
        LabPuzzle(
            id = "lab_cipher_shift3",
            code = "LAB-01",
            type = LabPuzzleType.CIPHER,
            title = "Caesar Intercept — Vault Door",
            difficulty = DifficultyTier.ROOKIE,
            prompt = "A scrap recovered from the conduit uses a fixed +3 Caesar shift. Decode the single target location word.",
            clueBlock = "ENCODED: SLHU QLQH  ->  (Apply -3 to each letter)\nHINT: S - 3 = P, L - 3 = I",
            options = listOf("PIER NINE", "PORT WEST", "ROOM FIVE", "WEST GATE"),
            correctOptionIndex = 0,
            explanation = "Shifting each letter back 3 places turns SLHU QLQH into PIER NINE.",
            xpReward = 70,
        ),
        LabPuzzle(
            id = "lab_alibi_01",
            code = "LAB-02",
            type = LabPuzzleType.ALIBI_MATRIX,
            title = "Elevator Keycard Elimination",
            difficulty = DifficultyTier.ANALYST,
            prompt = "Three staff claim alibis at 22:15. Which single person MUST have triggered the basement latch?",
            clueBlock = "• Only Badge A or B holds basement clearance.\n• Camera 4 confirms Badge B exited the building at 21:58.\n• Latch fired internally at 22:15 while exterior door stayed bolted.",
            options = listOf("Holder of Badge A", "Holder of Badge B", "Holder of Badge C", "Remote intruder"),
            correctOptionIndex = 0,
            explanation = "Badge C lacks clearance and Badge B was outside prior to 22:15 with the exterior bolted—leaving only Badge A.",
            xpReward = 85,
        ),
        LabPuzzle(
            id = "lab_timeline_01",
            code = "LAB-03",
            type = LabPuzzleType.TIMELINE_GAP,
            title = "Missing Four-Minute Window",
            difficulty = DifficultyTier.INVESTIGATOR,
            prompt = "Which event logically belongs between the Power Drop and the Glass Sensor Reset?",
            clueBlock = "1. 22:00 — Night lock verified\n2. 22:09 — Power drop (4 min blackout)\n3. [ ??? ]\n4. 22:14 — Sensor loop re-armed\n5. 22:20 — Guard checks hallway",
            options = listOf(
                "22:11 — Mechanical latch opened manually",
                "21:45 — Delivery van arrived at dock",
                "22:32 — Emergency siren tested",
                "23:00 — Shift change signed",
            ),
            correctOptionIndex = 0,
            explanation = "Only 22:11 falls inside the 22:09–22:14 blackout window and precedes the sensor reset.",
            xpReward = 95,
        ),
        LabPuzzle(
            id = "lab_pattern_01",
            code = "LAB-04",
            type = LabPuzzleType.PATTERN_MATCH,
            title = "Alloy Residue Match",
            difficulty = DifficultyTier.ANALYST,
            prompt = "Spectrometer readings show a stolen frame left Cu 68%, Sn 12%, Zn 20%. Which workshop tray matches?",
            clueBlock = "SAMPLE: High copper (68), low tin (12), zinc trace (20)\nTRAY 1: Pb 90%, Sn 10%\nTRAY 2: Cu 67%, Sn 13%, Zn 20%\nTRAY 3: Fe 88%, C 12%\nTRAY 4: Al 95%, Mg 5%",
            options = listOf("Tray 2 — Architectural Brass/Bronze", "Tray 1 — Lead Solder", "Tray 3 — Carbon Steel", "Tray 4 — Frame Aluminum"),
            correctOptionIndex = 0,
            explanation = "Tray 2 matches the sample's copper/tin/zinc ratios within 1% tolerance.",
            xpReward = 80,
        ),
        LabPuzzle(
            id = "lab_cipher_shift7",
            code = "LAB-05",
            type = LabPuzzleType.CIPHER,
            title = "Shift-7 Liaison Header",
            difficulty = DifficultyTier.ELITE,
            prompt = "The Master Mind used a Shift-7 forward cipher (+7). Decode the four-letter clearance prefix.",
            clueBlock = "ENCODED: JYVV\nReverse -7: J(10)->C(3), Y(25)->R(18), V(22)->O(15), V(22)->O(15)",
            options = listOf("CROO (Cross prefix)", "ARCH", "ZERO", "VANE"),
            correctOptionIndex = 0,
            explanation = "Subtracting 7 from each letter position in JYVV decodes directly to CROO—the shifted header prefix tied to Deputy Liaison Cross.",
            xpReward = 120,
        ),
        LabPuzzle(
            id = "lab_alibi_02",
            code = "LAB-06",
            type = LabPuzzleType.ALIBI_MATRIX,
            title = "Two-Room Witness Paradox",
            difficulty = DifficultyTier.MASTER_DETECTIVE,
            prompt = "Exactly ONE statement below is false. Which conclusion is mathematically forced?",
            clueBlock = "• Nora says: 'Leo was in the Study.'\n• Leo says: 'I was not in the Study.'\n• Tariq says: 'The door stayed locked; Nora was with me in the Hall.'",
            options = listOf(
                "Either Nora or Leo is lying; Tariq's statement must be true",
                "Tariq is definitely lying",
                "All three are telling the truth",
                "Both Nora and Tariq are lying",
            ),
            correctOptionIndex = 0,
            explanation = "Nora and Leo directly contradict each other, so the single false statement must belong to one of those two—forcing Tariq's claim to be true.",
            xpReward = 140,
        ),
    )

    val masterMindStages: List<MasterMindStage> = listOf(
        MasterMindStage(
            id = "mm_stage_01",
            stageNumber = 1,
            title = "Opening Move: The Silent Door",
            tauntOpening = "So you solved the museum breach. Let us test whether you read facts or merely follow noise.",
            briefing = "A gallery vault opened without forcing the lock. Three facts exist in the guard report.",
            riddleClue = "• Keypad log shows code `4419` succeeded at 22:02.\n• The owner changed the code from `4419` to `8820` at 21:00.\n• Only the local offline backup keypad kept the old code cached.",
            choices = listOf(
                "The burglar used the un-synced local backup keypad",
                "A hacker cracked 8820 remotely via Wi-Fi",
                "The owner lied about changing the code at 21:00",
            ),
            correctIndex = 0,
            successReply = "Crisp deduction. Never invent invisible magic when hardware cache explains the breach.",
            failureReply = "Too hasty. You reached for drama instead of the un-synced keypad right under your nose.",
            xpReward = 110,
        ),
        MasterMindStage(
            id = "mm_stage_02",
            stageNumber = 2,
            title = "Second Gambit: Two Watches",
            tauntOpening = "Time is the easiest witness to forge. Look twice at the wrist before you accuse.",
            briefing = "A witness claims the confrontation happened strictly at 23:00 using a hallway clock.",
            riddleClue = "• Hallway clock lost 12 minutes after Tuesday's power blink.\n• Suspect's ferry ticket scanned at the terminal at 23:10 (synced network time).\n• Ferry terminal is a 10-minute drive from the house.",
            choices = listOf(
                "True time was 23:12—the suspect physically could not reach the ferry",
                "The suspect arrived right on time at 23:00",
                "The ferry ticket must be ignored",
            ),
            correctIndex = 0,
            successReply = "Impressive. Adjusting the drifting clock flips the alibi inside out.",
            failureReply = "Sloppy arithmetic. When the hallway clock runs 12 minutes slow, '23:00' is really 23:12.",
            xpReward = 140,
        ),
        MasterMindStage(
            id = "mm_stage_03",
            stageNumber = 3,
            title = "Third Move: The Poisoned Ink",
            tauntOpening = "You caught Cross with a Shift-7 key. Now solve a drop note I wrote myself.",
            briefing = "Three envelopes await pickup. Only ONE satisfies the authentic courier protocol.",
            riddleClue = "• Authentic note requires an ODD digit sum AND a Midnight Blue seal.\n• Envelope X: Crimson seal, Ref `1042` (sum = 7, odd).\n• Envelope Y: Midnight Blue seal, Ref `2033` (sum = 8, even).\n• Envelope Z: Midnight Blue seal, Ref `1112` (sum = 5, odd).",
            choices = listOf(
                "Envelope Z (Midnight Blue seal, sum = 5)",
                "Envelope X (Crimson seal, sum = 7)",
                "Envelope Y (Midnight Blue seal, sum = 8)",
            ),
            correctIndex = 0,
            successReply = "Exact. Envelope X fails the seal rule and Envelope Y fails parity—only Envelope Z passes both gates.",
            failureReply = "Verify both conditions: Envelope Z alone has a Midnight Blue seal AND an odd digit sum (1+1+1+2 = 5).",
            xpReward = 175,
        ),
        MasterMindStage(
            id = "mm_stage_04",
            stageNumber = 4,
            title = "Endgame: The Empty Chair",
            tauntOpening = "One final test, Detective. Who orchestrated every decoy inside this building?",
            briefing = "Combine all three clues from your campaign to identify the Master Mind's core rule.",
            riddleClue = "• Case 1 (Obsidian Astral): Hidden inside a museum swap.\n• Case 2 (Glass Meridian): Masked by a false merger injunction.\n• Case 3 (Ninth Ward): Concealed behind Sera's benign checksum.\nWhat single method unites all three?",
            choices = listOf(
                "Weaponizing a legitimate parallel event as cover",
                "Always attacking during daytime tours",
                "Destroying all physical evidence with fire",
            ),
            correctIndex = 0,
            successReply = "Checkmate acknowledged... for now. You've earned full clearance to the Refreshed Case Vault. Every mystery from here obeys the same crisp logic.",
            failureReply = "Look closer at the pattern across Cases 1, 2, and 3—every villain hid behind a real, innocent event.",
            xpReward = 240,
        ),
    )

    val achievements: List<AchievementDef> = listOf(
        AchievementDef("ach_first_clue", "Keen Observer", "Discover your first crime-scene clue.", "EYE"),
        AchievementDef("ach_zoom_secret", "Macro Forensic", "Uncover a hidden detail using image zoom.", "ZOOM"),
        AchievementDef("ach_first_contra", "Fact Breaker", "Expose a factual contradiction during interrogation.", "BOLT"),
        AchievementDef("ach_board_link", "Thread Weaver", "Connect two clues or suspects on the Investigation Board.", "LINK"),
        AchievementDef("ach_timeline_perfect", "Chronologist", "Verify a complete case timeline with 100% accuracy.", "TIME"),
        AchievementDef("ach_case_01", "Rotunda Closed", "Solve Case 1: The Obsidian Astral.", "SHIELD"),
        AchievementDef("ach_case_02", "Mirage Shattered", "Solve Case 2: Glass Meridian.", "KEY"),
        AchievementDef("ach_case_03", "Ninth Ward Secured", "Solve Case 3: Cipher of the Ninth Ward.", "STAR"),
        AchievementDef("ach_refresh_vault", "Vault Refreshed", "Generate and open a refreshed deterministic mystery pack.", "REFRESH"),
        AchievementDef("ach_master_mind", "Mind Over Shadow", "Defeat a stage against The Master Mind.", "CROWN"),
        AchievementDef("ach_lab_ace", "Forensic Scholar", "Solve 3 puzzles inside the Evidence Lab.", "LAB"),
        AchievementDef("ach_perfect_grade", "S-Rank Deduction", "Earn an S or S+ ending on any mystery case.", "TROPHY"),
    )

    val tutorialSteps: List<TutorialStep> = listOf(
        TutorialStep(
            number = 1,
            title = "Explore 3D-Depth Crime Scenes",
            subtitle = "Drag to tilt parallax & tap glowing markers",
            details = "Every HQ wing and crime scene uses layered depth art. Drag across the room to shift perspective, then tap amber/electric-blue markers to collect documents, recordings, maps, and physical clues.",
            tip = "Tip: Some cases have multiple rooms—use the room switcher pills above the scene.",
        ),
        TutorialStep(
            number = 2,
            title = "Inspect & Zoom Evidence",
            subtitle = "Uncover hidden details inside photographs & logs",
            details = "Open any evidence card to pinch/double-tap zoom, read audio transcripts, inspect reliability ratings, and write personal investigator notes. Tap amber hotspots inside zoomed photos to expose hidden sub-clues.",
            tip = "Tip: Zoomed secrets unlock stronger dialogue leverage during interrogation.",
        ),
        TutorialStep(
            number = 3,
            title = "Cross-Examine Suspects",
            subtitle = "Branching dialogues & Present Evidence",
            details = "Suspects are strictly scripted characters with fixed knowledge and consistent alibis—no AI chatbots. Ask questions to record statements, then tap 'Present Evidence' with a contradicting clue to shatter false claims.",
            tip = "Tip: Track factual contradictions rather than guessing from personality tone.",
        ),
        TutorialStep(
            number = 4,
            title = "Build the Investigation Board",
            subtitle = "Drag pins, zoom wall & weave clue threads",
            details = "Drag evidence and suspect cards across the tactical wall, pinch or use zoom buttons to navigate, and link pairs as Supports, Contradicts, Timeline, or Motive. Complete the Timeline Builder tab to verify exact event order.",
            tip = "Tip: Check 'Missing Links' counter on the board to see what connects directly to the solution.",
        ),
        TutorialStep(
            number = 5,
            title = "Submit Your Final Deduction",
            subtitle = "Multiple endings based on proof quality",
            details = "Select the culprit, theft/deception method, motive, and supporting evidence. Strong proof earns an S/S+ 'True Deduction' ending; weak proof yields Partial Solve or Flawed Accusation.",
            tip = "Tip: Solving all 3 deep Story cases unlocks Refresh Case Pack for endless offline cases!",
        ),
        TutorialStep(
            number = 6,
            title = "100% Offline & Progress Safety",
            subtitle = "Zero AI, zero APIs, auto-saved locally",
            details = "Every clue, note, pin position, XP rank, and refreshed mystery saves automatically in local storage on your device. Adjust Graphics Quality, Sound FX, and Reduced Motion anytime in Settings.",
            tip = "Tip: Stuck on a puzzle? Use the Hint icon inside any active case—hints scale with your chosen difficulty.",
        ),
    )

    fun getStoryCaseById(id: String): MysteryCase? = storyCases.firstOrNull { it.id == id }
}
