package com.example.game.data

import com.example.game.model.BoardLinkType
import com.example.game.model.ContradictionRule
import com.example.game.model.CrimeSceneHotspot
import com.example.game.model.DialogueChoice
import com.example.game.model.DialogueNode
import com.example.game.model.DifficultyTier
import com.example.game.model.EndingRule
import com.example.game.model.EvidenceItem
import com.example.game.model.EvidenceReaction
import com.example.game.model.EvidenceType
import com.example.game.model.EvidenceZoomClue
import com.example.game.model.KeyBoardLink
import com.example.game.model.MysteryCase
import com.example.game.model.SceneBackdrop
import com.example.game.model.SceneRoom
import com.example.game.model.SuspectProfile
import com.example.game.model.TimelineEvent
import com.example.game.model.VerdictSolution

object CaseThreeNinthWard {
    val caseData = MysteryCase(
        id = "case_03_ninth_ward",
        code = "MH-003",
        title = "Cipher of the Ninth Ward",
        category = "Espionage & Master Mind Conspiracy",
        baseDifficulty = DifficultyTier.ELITE,
        isStoryCase = true,
        synopsis = "An encrypted witness list leaked from HQ itself. Every trail converges on a Pier 9 dead-drop—and a chilling note signed by The Master Mind.",
        openingBriefing = listOf(
            "00:18 — An unauthorized Faraday vault transfer executed while HQ was locked down.",
            "Only senior clearance can invoke a Shift-7 override header on archive payloads.",
            "Crack the internal mole before the Pier 9 ferry departs. Solving all three Story cases unlocks the Refresh Case Vault!",
        ),
        masterMindNote = "Welcome to my parlor, Investigator. One of your own wears two uniforms—watch the cipher shift, not the decoy checksum.",
        rooms = listOf(
            SceneRoom(
                id = "c3_command",
                title = "Command Signal Room",
                subtitle = "Tactical wall humming with intercepted dead-drop telemetry",
                backdrop = SceneBackdrop.HQ_MAIN,
                hotspots = listOf(
                    CrimeSceneHotspot("h3_tape", "Intercept Cipher Tape", 0.64f, 0.42f, "ev3_tape"),
                    CrimeSceneHotspot("h3_checksum", "Checksum Audit Log", 0.34f, 0.56f, "ev3_checksum"),
                    CrimeSceneHotspot("h3_note", "Master Mind Calling Card", 0.78f, 0.68f, "ev3_card"),
                ),
            ),
            SceneRoom(
                id = "c3_archive",
                title = "Restricted Interrogation Vault",
                subtitle = "Biometric receipt stubs and courier ledger",
                backdrop = SceneBackdrop.INTERROGATION,
                hotspots = listOf(
                    CrimeSceneHotspot("h3_receipt", "Faraday Receipt Stub", 0.48f, 0.58f, "ev3_receipt"),
                    CrimeSceneHotspot("h3_ledger", "Offshore Shell Account", 0.24f, 0.46f, "ev3_ledger"),
                    CrimeSceneHotspot("h3_manifest", "Pier 9 Ferry Roster", 0.74f, 0.38f, "ev3_ferry"),
                ),
            ),
        ),
        evidence = listOf(
            EvidenceItem(
                id = "ev3_receipt",
                code = "E-301",
                title = "Faraday Transfer Receipt",
                type = EvidenceType.TIMELINE,
                summary = "Hardware token log from the Pier 9 offsite vault.",
                fullDetails = "Biometric token `VC-09` (Deputy Liaison Victor Cross) completed an encrypted drive drop at **00:18** while HQ logs marked him 'On Premise'.",
                sourceRoomId = "c3_archive",
                reliability = 99,
                timestampLabel = "00:18",
                relatedSuspectIds = listOf("s3_victor"),
                zoomClues = listOf(
                    EvidenceZoomClue(
                        id = "z3_dual",
                        label = "Dual-Key Signature",
                        xFraction = 0.58f,
                        yFraction = 0.44f,
                        discoveryText = "Token `VC-09` used a cloned secondary key issued strictly inside Victor Cross's office safe.",
                    ),
                ),
                startsDiscovered = true,
            ),
            EvidenceItem(
                id = "ev3_tape",
                code = "E-302",
                title = "Decoded Intercept Tape",
                type = EvidenceType.RECORDING,
                summary = "Captured radio burst transmitted toward Pier 9 at 00:09.",
                fullDetails = "Header fails standard Shift-3 decryption. Applying **Shift-7** reveals: `PIER NINE — TRANSFER CONFIRMED — CROSS`.",
                sourceRoomId = "c3_command",
                reliability = 98,
                timestampLabel = "00:09",
                relatedSuspectIds = listOf("s3_victor", "s3_sera"),
                audioTranscript = "[00:09:12] Carrier pulse: 'Shift-7 override accepted.'\n[00:09:20] Cipher payload: 'WPALY UPUL — JYVVZ'\n[00:09:28] Reply beacon: 'Master Mind vessel holds ten minutes.'",
                zoomClues = listOf(
                    EvidenceZoomClue(
                        id = "z3_shift",
                        label = "Header Flag S-7",
                        xFraction = 0.36f,
                        yFraction = 0.52f,
                        discoveryText = "Shift-7 cipher keys belong exclusively to Deputy Liaison clearance—never cryptographers or couriers.",
                    ),
                ),
            ),
            EvidenceItem(
                id = "ev3_ledger",
                code = "E-303",
                title = "Ninth Ward Wire Transfer",
                type = EvidenceType.DOCUMENT,
                summary = "Encrypted offshore payout triggered by tonight's witness list.",
                fullDetails = "Deposit routed through an entity linked to `The Master Mind` paying $1.2M to beneficiary code `V.C. / EXIT-09`.",
                sourceRoomId = "c3_archive",
                reliability = 96,
                timestampLabel = "00:15",
                relatedSuspectIds = listOf("s3_victor"),
            ),
            EvidenceItem(
                id = "ev3_checksum",
                code = "E-304",
                title = "Routine Checksum Report",
                type = EvidenceType.TIMELINE,
                summary = "Cryptographer Sera Lin's midnight integrity test.",
                fullDetails = "Read-only hash verification lasted 14 seconds with **zero bytes exported**. Sera's alarm triggered because someone else hijacked the header.",
                sourceRoomId = "c3_command",
                reliability = 93,
                timestampLabel = "23:55",
                relatedSuspectIds = listOf("s3_sera"),
                isRedHerring = true,
            ),
            EvidenceItem(
                id = "ev3_card",
                code = "E-305",
                title = "Master Mind Calling Card",
                type = EvidenceType.OBJECT,
                summary = "Matte midnight card slid beneath the Signal Room glass.",
                fullDetails = "Etched in amber foil: 'Check the difference between 3 and 7, Detective. Your Deputy already priced your loyalty.'",
                sourceRoomId = "c3_command",
                reliability = 88,
                timestampLabel = "00:22",
                relatedSuspectIds = listOf("s3_victor"),
            ),
            EvidenceItem(
                id = "ev3_ferry",
                code = "E-306",
                title = "Pier 9 Night Ferry Roster",
                type = EvidenceType.MAP,
                summary = "Dock manifest listing outbound passenger vessels.",
                fullDetails = "Berth 4 departed at 00:40 holding one reserved cabin under diplomatic courier alias `V. Crest`.",
                sourceRoomId = "c3_archive",
                reliability = 91,
                timestampLabel = "00:40",
                relatedSuspectIds = listOf("s3_victor", "s3_henrik"),
            ),
        ),
        suspects = listOf(
            SuspectProfile(
                id = "s3_victor",
                name = "Director Victor Cross",
                role = "Deputy Liaison",
                personality = "Unpredictable Antagonist",
                background = "Senior oversight officer handling interagency witness archives. Trusted architect of HQ security protocol.",
                motive = "Sell the Ninth Ward witness list to finance his disappearance under The Master Mind's network.",
                initialReliability = 88,
                accentTag = "LIAISON",
                alibiClaim = "Never left the 4th floor briefing suite and never authorized a Shift-7 override.",
                secretFact = "He is the internal broker who cloned the biometric key and fed dead-drop coordinates to The Master Mind.",
                startNodeId = "v_start",
                nodes = mapOf(
                    "v_start" to DialogueNode(
                        id = "v_start",
                        speakerLine = "Careful where you point that badge, Detective. My courier token stayed locked in my 4th-floor safe all evening.",
                        recordableStatement = "Victor claims his token VC-09 never left HQ tonight.",
                        statementId = "st_victor_token",
                        choices = listOf(
                            DialogueChoice("vc1", "Ask which cipher shift was compromised", "v_cipher", tag = "Technical"),
                            DialogueChoice("vc2", "Ask about Sera Lin's midnight alert", "v_blame", tag = "Probe"),
                        ),
                    ),
                    "v_cipher" to DialogueNode(
                        id = "v_cipher",
                        speakerLine = "Standard Shift-3 routine rotation. Shift-7 hasn't been authorized in over a year—check the junior analysts.",
                        recordableStatement = "Victor insists only Shift-3 rotation ran, denying any Shift-7 override.",
                        statementId = "st_victor_shift",
                        choices = listOf(
                            DialogueChoice("vc3", "Return to token alibi", "v_start", tag = "Back"),
                        ),
                    ),
                    "v_blame" to DialogueNode(
                        id = "v_blame",
                        speakerLine = "Sera ran an unscheduled checksum at 23:55. Looks open-and-shut to me.",
                        choices = listOf(
                            DialogueChoice("vc4", "Press him on Shift-7 keys", "v_cipher", tag = "Challenge"),
                        ),
                    ),
                    "v_cornered" to DialogueNode(
                        id = "v_cornered",
                        speakerLine = "Bravo, Investigator... you outplayed my cover cleanly. The Master Mind promised a ghosted exit—but remember, catching the broker never catches the Architect.",
                        isEndOfBranch = true,
                    ),
                ),
                evidenceReactions = listOf(
                    EvidenceReaction(
                        evidenceId = "ev3_receipt",
                        requiresStatementId = "st_victor_token",
                        responseLine = "That Pier 9 receipt—impossible! Who pulled the hardware stub from the Faraday tray?",
                        exposesContradictionId = "con3_token",
                        reliabilityShift = -35,
                    ),
                    EvidenceReaction(
                        evidenceId = "ev3_tape",
                        requiresStatementId = "st_victor_shift",
                        responseLine = "`Shift-7 override accepted`... You actually cracked the header. Fine, the game inside HQ is finished.",
                        exposesContradictionId = "con3_shift",
                        unlocksNodeId = "v_cornered",
                        reliabilityShift = -45,
                    ),
                    EvidenceReaction(
                        evidenceId = "ev3_ledger",
                        responseLine = "An offshore payout isn't admissible without the drop key—or did you find both?",
                        reliabilityShift = -24,
                    ),
                ),
                fallbackReaction = "Bring admissible proof before challenging the Deputy Liaison.",
            ),
            SuspectProfile(
                id = "s3_sera",
                name = "Sera Lin",
                role = "Signal Cryptographer",
                personality = "Analytical Researcher",
                background = "Designed HQ's nightly checksum monitor. Detected the anomaly within seconds.",
                motive = "Blamed early by Victor because her integrity scan ran at 23:55.",
                initialReliability = 86,
                accentTag = "CRYPTO",
                alibiClaim = "Ran a read-only checksum at 23:55 that exported zero bytes.",
                secretFact = "She intercepted the Shift-7 burst and secretly saved the calling card for you.",
                startNodeId = "sl_start",
                nodes = mapOf(
                    "sl_start" to DialogueNode(
                        id = "sl_start",
                        speakerLine = "Yes, I ran the 23:55 checksum—read-only, zero bytes left my rack. Check the report before believing Cross.",
                        recordableStatement = "Sera confirms zero bytes were exported during her midnight checksum.",
                        statementId = "st_sera_check",
                        choices = listOf(
                            DialogueChoice("slc1", "Ask who holds Shift-7 clearance", "sl_shift", tag = "Clearance"),
                        ),
                    ),
                    "sl_shift" to DialogueNode(
                        id = "sl_shift",
                        speakerLine = "Only the Deputy Liaison. My terminal is hard-capped at Shift-3.",
                        isEndOfBranch = true,
                    ),
                ),
                evidenceReactions = listOf(
                    EvidenceReaction(
                        evidenceId = "ev3_checksum",
                        responseLine = "Zero bytes exported—see? Someone wants you chasing my shadow.",
                        reliabilityShift = 10,
                    ),
                    EvidenceReaction(
                        evidenceId = "ev3_tape",
                        responseLine = "Thank you for finding that tape! That proves a Shift-7 key signed the Pier 9 broadcast.",
                        reliabilityShift = 12,
                    ),
                ),
                fallbackReaction = "Compare clearance levels on the tape header. The math never lies.",
            ),
            SuspectProfile(
                id = "s3_henrik",
                name = "Henrik Dal",
                role = "Archive Courier",
                personality = "Nervous Witness",
                background = "Transports physical Faraday sleeves between HQ and docks.",
                motive = "Signed out a blank pouch unaware it carried a cloned biometric token.",
                initialReliability = 72,
                accentTag = "COURIER",
                alibiClaim = "Left the blank transfer sleeve at the 4th-floor drop box at 23:30.",
                secretFact = "He saw a gloved hand booking a ticket under `V. Crest` on the Pier 9 ferry manifest.",
                startNodeId = "h_start",
                nodes = mapOf(
                    "h_start" to DialogueNode(
                        id = "h_start",
                        speakerLine = "I only carried an empty Faraday sleeve to the 4th floor—nobody tells me what goes inside!",
                        choices = listOf(
                            DialogueChoice("hc1", "Ask about Pier 9 departures", "h_ferry", tag = "Route"),
                        ),
                    ),
                    "h_ferry" to DialogueNode(
                        id = "h_ferry",
                        speakerLine = "Berth 4 held a rush cabin under `V. Crest`. Same monogram as the Liaison's briefcase!",
                        isEndOfBranch = true,
                    ),
                ),
                evidenceReactions = listOf(
                    EvidenceReaction(
                        evidenceId = "ev3_ferry",
                        responseLine = "That's the exact berth I walked past at 23:45!",
                        reliabilityShift = 10,
                    ),
                ),
                fallbackReaction = "I just haul the pouches, Inspector—ask the brass who signs the keys.",
            ),
        ),
        timeline = listOf(
            TimelineEvent("t3_1", "23:30", "Blank Sleeve Delivered", "Henrik leaves the empty Faraday pouch on Floor 4.", 0),
            TimelineEvent("t3_2", "23:55", "Benign Checksum Run", "Sera Lin runs a zero-export integrity sweep.", 1),
            TimelineEvent("t3_3", "00:09", "Shift-7 Burst Sent", "Encoded intercept broadcasts Pier 9 rendezvous.", 2),
            TimelineEvent("t3_4", "00:15", "Offshore Wire Cleared", "Master Mind escrow transfers $1.2M to EXIT-09.", 3),
            TimelineEvent("t3_5", "00:18", "Pier 9 Drop Signed", "Token VC-09 authenticates the Faraday transfer.", 4),
        ),
        contradictions = listOf(
            ContradictionRule(
                id = "con3_token",
                suspectId = "s3_victor",
                statementId = "st_victor_token",
                statementText = "Victor claimed token VC-09 never left HQ.",
                contradictingEvidenceId = "ev3_receipt",
                explanation = "Biometric receipt proves VC-09 signed the Pier 9 Faraday drop at 00:18.",
            ),
            ContradictionRule(
                id = "con3_shift",
                suspectId = "s3_victor",
                statementId = "st_victor_shift",
                statementText = "Victor insisted only Shift-3 rotation ran.",
                contradictingEvidenceId = "ev3_tape",
                explanation = "Intercept tape decoded only under Shift-7 Deputy Liaison clearance.",
            ),
        ),
        keyLinks = listOf(
            KeyBoardLink("s3_victor", "ev3_receipt", BoardLinkType.CONTRADICTS, "VC-09 biometric drop disproves his 4th-floor alibi."),
            KeyBoardLink("ev3_tape", "s3_victor", BoardLinkType.SUPPORTS, "Shift-7 key belongs solely to Deputy Liaison."),
            KeyBoardLink("ev3_ledger", "s3_victor", BoardLinkType.MOTIVE, "EXIT-09 offshore wire funds his escape."),
        ),
        solution = VerdictSolution(
            culpritId = "s3_victor",
            methodOptions = listOf(
                "Dual-key biometric clone routed through Pier 9 dead-drop",
                "Sera Lin remote terminal data exfiltration",
                "Physical vault break-in through roof duct",
            ),
            correctMethod = "Dual-key biometric clone routed through Pier 9 dead-drop",
            motiveOptions = listOf(
                "Sell Ninth Ward witness list to finance disappearance under Master Mind",
                "Expose Sera Lin's security audit error",
                "Sabotage Henrik Dal's courier contract",
            ),
            correctMotive = "Sell Ninth Ward witness list to finance disappearance under Master Mind",
            requiredEvidenceIds = listOf("ev3_receipt", "ev3_tape", "ev3_ledger"),
        ),
        hints = listOf(
            "Verify Sera Lin's Checksum Report first—zero bytes exported clears her completely.",
            "Zoom into the Decoded Intercept Tape header to see which Shift key is required.",
            "Confront Victor Cross with both the Faraday Transfer Receipt (VC-09) and the Intercept Tape.",
            "Link the Ninth Ward Wire Transfer (`EXIT-09`) to establish financial motive.",
            "Solution lead: Director Victor Cross cloned a dual-key biometric token and sold the list via Pier 9 for The Master Mind.",
        ),
        endings = mapOf(
            "true_deduction" to EndingRule(
                id = "true_deduction",
                title = "Master Mind Outwitted",
                grade = "S+",
                epilogue = "Pier 9 is sealed before Berth 4 can sail. Victor Cross is arrested with the cloned VC-09 token, and the witness list stays intact. A new amber seal flashes in your archive: Case Pack Refresh is now unlocked for endless offline investigations!",
            ),
            "partial_solve" to EndingRule(
                id = "partial_solve",
                title = "Broker Caught, Shadow Escapes",
                grade = "B",
                epilogue = "Cross faces charges for treason, though gaps in the wire trail allow one courier vessel to slip beyond port radar.",
            ),
            "flawed_accusation" to EndingRule(
                id = "flawed_accusation",
                title = "Ninth Ward Compromised",
                grade = "C",
                epilogue = "Arresting the innocent analyst bought Cross the exact ten minutes he needed at Pier 9. Re-examine the Shift-7 tape header and try again.",
            ),
        ),
        xpReward = 520,
    )
}
