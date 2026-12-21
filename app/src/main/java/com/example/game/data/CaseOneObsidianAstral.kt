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

object CaseOneObsidianAstral {
    val caseData = MysteryCase(
        id = "case_01_obsidian_astral",
        code = "MH-001",
        title = "The Obsidian Astral",
        category = "Missing Artifact Mystery",
        baseDifficulty = DifficultyTier.ROOKIE,
        isStoryCase = true,
        synopsis = "During a midnight storm, the priceless Obsidian Astral astrolabe vanished from the Museum Rotunda without triggering the floor pressure alarm.",
        openingBriefing = listOf(
            "23:05 — Museum alarms remained silent, yet the central glass pedestal stands empty.",
            "Only three personnel carried active clearance inside the East Wing after closing.",
            "Inspect the Rotunda and Archive, expose factual contradictions in suspect statements, and verify the theft method.",
        ),
        masterMindNote = "An opening gambit, Investigator. Look closely at who benefits from silence—alarms rarely fail on their own.",
        rooms = listOf(
            SceneRoom(
                id = "c1_rotunda",
                title = "Museum Rotunda",
                subtitle = "Empty pedestal beneath the rain-streaked dome",
                backdrop = SceneBackdrop.MUSEUM,
                hotspots = listOf(
                    CrimeSceneHotspot("h1_case", "Glass Pedestal Base", 0.50f, 0.58f, "ev1_photo"),
                    CrimeSceneHotspot("h1_laser", "Floor Grid Conduit", 0.28f, 0.72f, "ev1_log"),
                    CrimeSceneHotspot("h1_balcony", "Upper Maintenance Arch", 0.74f, 0.34f, "ev1_audio"),
                    CrimeSceneHotspot("h1_blueprint", "Gallery Security Map", 0.22f, 0.38f, "ev1_map"),
                ),
            ),
            SceneRoom(
                id = "c1_archive",
                title = "Curator Vault & Log Desk",
                subtitle = "Insurance filings and independent audit drafts",
                backdrop = SceneBackdrop.INTERROGATION,
                hotspots = listOf(
                    CrimeSceneHotspot("h1_audit", "Sealed Audit Folder", 0.46f, 0.58f, "ev1_audit"),
                    CrimeSceneHotspot("h1_note", "Red-Ink Receipt", 0.76f, 0.48f, "ev1_receipt"),
                    CrimeSceneHotspot("h1_manifest", "Transfer Schedule", 0.24f, 0.52f, "ev1_manifest"),
                ),
            ),
        ),
        evidence = listOf(
            EvidenceItem(
                id = "ev1_photo",
                code = "E-101",
                title = "Pedestal Pressure-Plate Photo",
                type = EvidenceType.PHOTO,
                summary = "Close-up of the empty glass case and brass mounting lip.",
                fullDetails = "The pane was lifted straight upward without glass fracture. Along the southwest corner of the weight sensor sits a translucent wedge.",
                sourceRoomId = "c1_rotunda",
                reliability = 96,
                timestampLabel = "23:18",
                relatedSuspectIds = listOf("s1_elena"),
                zoomClues = listOf(
                    EvidenceZoomClue(
                        id = "z1_shim",
                        label = "Corner Shim",
                        xFraction = 0.64f,
                        yFraction = 0.62f,
                        discoveryText = "A conservator-grade silicone resin shim—the exact material issued exclusively to Dr. Elena Vance's restoration kit.",
                    ),
                    EvidenceZoomClue(
                        id = "z1_dust",
                        label = "Velvet Ring",
                        xFraction = 0.34f,
                        yFraction = 0.42f,
                        discoveryText = "A secondary dust ring proves a slightly lighter replica sat here before tonight's removal.",
                    ),
                ),
                startsDiscovered = true,
            ),
            EvidenceItem(
                id = "ev1_log",
                code = "E-102",
                title = "Service Conduit Keycard Log",
                type = EvidenceType.TIMELINE,
                summary = "Hardware door telemetry from the East Wing service corridor.",
                fullDetails = "Badge #EV-04 (Dr. Elena Vance) accessed the Service Conduit at 22:14 and re-latched at 22:19. Badge #MH-02 (Marcus Hale) stayed at Desk B from 21:50 to 22:35.",
                sourceRoomId = "c1_rotunda",
                reliability = 99,
                timestampLabel = "22:14",
                relatedSuspectIds = listOf("s1_elena", "s1_marcus"),
                zoomClues = listOf(
                    EvidenceZoomClue(
                        id = "z1_override",
                        label = "Override Flag",
                        xFraction = 0.55f,
                        yFraction = 0.38f,
                        discoveryText = "Manual test-mode toggle `CAL-90` was invoked from the conduit panel 90 seconds before the case opened.",
                    ),
                ),
            ),
            EvidenceItem(
                id = "ev1_audio",
                code = "E-103",
                title = "Maintenance Mic Recording",
                type = EvidenceType.RECORDING,
                summary = "Ambient audio loop captured from the upper balcony duct.",
                fullDetails = "At 22:12, a metallic relay clicks followed by ninety seconds of looped static over the security feed.",
                sourceRoomId = "c1_rotunda",
                reliability = 91,
                timestampLabel = "22:12",
                relatedSuspectIds = listOf("s1_marcus", "s1_elena"),
                audioTranscript = "[22:12:04] Soft key-turn click.\n[22:12:19] Voice whisper: 'Ninety seconds on the loop. Hurry.'\n[22:13:02] Rubber-coated lift thud.\n[22:13:48] Freight latch seals.",
            ),
            EvidenceItem(
                id = "ev1_map",
                code = "E-104",
                title = "East Wing Floor Plan",
                type = EvidenceType.MAP,
                summary = "Architectural schematic showing conduit access and blind spots.",
                fullDetails = "Only one corridor bypasses the skylight cameras: the Service Conduit leading directly beneath the central pedestal sensor cabinet.",
                sourceRoomId = "c1_rotunda",
                reliability = 95,
                timestampLabel = "20:00",
                relatedSuspectIds = listOf("s1_elena", "s1_clara"),
            ),
            EvidenceItem(
                id = "ev1_audit",
                code = "E-105",
                title = "Independent Metallurgy Audit",
                type = EvidenceType.DOCUMENT,
                summary = "Urgent email printout ordering X-ray verification at 08:00 tomorrow.",
                fullDetails = "External assessors scheduled a morning scan of the Obsidian Astral. Handwritten margin note by Dr. Vance reads: 'Cancel or delay—alloy ratio won't pass.'",
                sourceRoomId = "c1_archive",
                reliability = 97,
                timestampLabel = "17:40",
                relatedSuspectIds = listOf("s1_elena"),
                zoomClues = listOf(
                    EvidenceZoomClue(
                        id = "z1_margin",
                        label = "Handwritten Note",
                        xFraction = 0.72f,
                        yFraction = 0.72f,
                        discoveryText = "Dr. Vance replaced the authentic bronze-core ring with a cast replica months ago; the morning audit would expose her.",
                    ),
                ),
            ),
            EvidenceItem(
                id = "ev1_receipt",
                code = "E-106",
                title = "Auction Deposit Slip",
                type = EvidenceType.DOCUMENT,
                summary = "Unclaimed escrow receipt bearing Clara Thorne's office stamp.",
                fullDetails = "A $40,000 retainer paid to a Zurich insurer—looks suspicious, but dates to an unrelated Roman coin acquisition approved by the full board.",
                sourceRoomId = "c1_archive",
                reliability = 78,
                timestampLabel = "14:20",
                relatedSuspectIds = listOf("s1_clara"),
                isRedHerring = true,
            ),
            EvidenceItem(
                id = "ev1_manifest",
                code = "E-107",
                title = "Night Shift Transfer Manifest",
                type = EvidenceType.TIMELINE,
                summary = "Signed roster proving crate inspections occurred at 21:00.",
                fullDetails = "Marcus Hale signed off on the sealed gallery crate at 21:00. Crate mass matches intact packaging until 22:15.",
                sourceRoomId = "c1_archive",
                reliability = 92,
                timestampLabel = "21:00",
                relatedSuspectIds = listOf("s1_marcus"),
            ),
        ),
        suspects = listOf(
            SuspectProfile(
                id = "s1_elena",
                name = "Dr. Elena Vance",
                role = "Senior Conservator",
                personality = "Confident Strategist",
                background = "Twelve years managing antiquities restoration. Only staff member certified to handle pressure-mounted pedestals and resin shims.",
                motive = "Conceal an earlier secret swap before tomorrow's 08:00 metallurgy audit.",
                initialReliability = 82,
                accentTag = "CONSERVATOR",
                alibiClaim = "Left the East Wing at 21:30 and never touched the sensor conduit.",
                secretFact = "She staged the heist to fake a theft so the counterfeit piece wouldn't fail the morning X-ray scan.",
                startNodeId = "e_start",
                nodes = mapOf(
                    "e_start" to DialogueNode(
                        id = "e_start",
                        speakerLine = "A tragic breach. I locked the conservation studio at 21:30 and stayed out of the East Wing all night.",
                        recordableStatement = "Dr. Vance claims she left the East Wing at 21:30 and stayed away all night.",
                        statementId = "st_elena_time",
                        choices = listOf(
                            DialogueChoice("ec1", "Ask about the display pedestal mount", "e_pedestal", tag = "Clarify"),
                            DialogueChoice("ec2", "Ask about tomorrow's audit", "e_audit", tag = "Motive"),
                        ),
                    ),
                    "e_pedestal" to DialogueNode(
                        id = "e_pedestal",
                        speakerLine = "Standard museum tension locks. No shim or tool ever sat under that pressure plate when I inspected it at 20:45.",
                        recordableStatement = "Dr. Vance insists no shim or tool was beneath the pressure plate.",
                        statementId = "st_elena_shim",
                        choices = listOf(
                            DialogueChoice("ec3", "Return to her timeline", "e_start", tag = "Back"),
                            DialogueChoice("ec4", "Press on her badge access", "e_badge", tag = "Pressure"),
                        ),
                    ),
                    "e_audit" to DialogueNode(
                        id = "e_audit",
                        speakerLine = "Routine board paperwork. The Obsidian Astral has nothing to fear from an X-ray scan.",
                        choices = listOf(
                            DialogueChoice("ec5", "Ask about the pedestal mount", "e_pedestal", tag = "Clarify"),
                        ),
                    ),
                    "e_badge" to DialogueNode(
                        id = "e_badge",
                        speakerLine = "Check the electronic logs if you like—you won't find my badge near the Service Conduit after nine-thirty.",
                        isEndOfBranch = true,
                        choices = listOf(
                            DialogueChoice("ec6", "Review opening statement", "e_start", tag = "Restart"),
                        ),
                    ),
                    "e_cornered" to DialogueNode(
                        id = "e_cornered",
                        speakerLine = "...Fine. The metallurgy scan would have ruined my career. I slipped a resin shim under the weight sensor and looped the feed for ninety seconds to pull the replica before sunrise.",
                        isEndOfBranch = true,
                    ),
                ),
                evidenceReactions = listOf(
                    EvidenceReaction(
                        evidenceId = "ev1_log",
                        requiresStatementId = "st_elena_time",
                        responseLine = "That badge readout... wait, I must have stepped back for a thermometer check! No—you can see the `CAL-90` test toggle right there.",
                        exposesContradictionId = "con1_badge",
                        unlocksNodeId = "e_cornered",
                        reliabilityShift = -34,
                    ),
                    EvidenceReaction(
                        evidenceId = "ev1_photo",
                        requiresStatementId = "st_elena_shim",
                        responseLine = "Silicone resin? Anyone could purchase clear wedges—still, I concede it matches our conservation drawer stock.",
                        exposesContradictionId = "con1_shim",
                        reliabilityShift = -26,
                    ),
                    EvidenceReaction(
                        evidenceId = "ev1_audit",
                        responseLine = "You read my private margin notes? An alloy discrepancy doesn't automatically prove I touched the lock—prove how I opened it!",
                        reliabilityShift = -14,
                    ),
                ),
                fallbackReaction = "Interesting document, Investigator, though it doesn't contradict my stated departure at 21:30.",
            ),
            SuspectProfile(
                id = "s1_marcus",
                name = "Marcus Hale",
                role = "Night Security Lead",
                personality = "Nervous Insider",
                background = "Former systems technician responsible for desk camera sweeps. Knows the 90-second sensor test loop exists.",
                motive = "Needs overtime income; fears being blamed for negligence.",
                initialReliability = 68,
                accentTag = "SECURITY",
                alibiClaim = "Never left Desk B between 21:50 and 22:35; perimeter stayed green.",
                secretFact = "He casually showed Dr. Vance how to trigger the test loop a week earlier, unaware she'd exploit it.",
                startNodeId = "m_start",
                nodes = mapOf(
                    "m_start" to DialogueNode(
                        id = "m_start",
                        speakerLine = "I swear the perimeter lights stayed green all night! I never left Desk B after 21:50—the console never beeped once.",
                        recordableStatement = "Marcus claims the perimeter feed ran uninterrupted with zero resets.",
                        statementId = "st_marcus_feed",
                        choices = listOf(
                            DialogueChoice("mc1", "Ask how alarms could stay silent", "m_loop", tag = "Clarify"),
                            DialogueChoice("mc2", "Check who knew the test code", "m_code", tag = "Probe"),
                        ),
                    ),
                    "m_loop" to DialogueNode(
                        id = "m_loop",
                        speakerLine = "Only the `CAL-90` maintenance command pauses motion alerts for ninety seconds. It's logged inside the Service Conduit panel.",
                        choices = listOf(
                            DialogueChoice("mc3", "Who else saw that command?", "m_code", tag = "Probe"),
                        ),
                    ),
                    "m_code" to DialogueNode(
                        id = "m_code",
                        speakerLine = "Just me and... okay, Dr. Vance asked about it during last week's humidity sensor check. I thought she was writing a safety report!",
                        isEndOfBranch = true,
                        choices = listOf(
                            DialogueChoice("mc4", "Return to opening", "m_start", tag = "Back"),
                        ),
                    ),
                ),
                evidenceReactions = listOf(
                    EvidenceReaction(
                        evidenceId = "ev1_audio",
                        requiresStatementId = "st_marcus_feed",
                        responseLine = "Ninety seconds of looped static? Oh no—that's the calibration relay! I wasn't even watching the raw duct mic when it fired.",
                        exposesContradictionId = "con1_feed",
                        reliabilityShift = -16,
                    ),
                    EvidenceReaction(
                        evidenceId = "ev1_log",
                        responseLine = "Look—my badge `#MH-02` really did stay at Desk B! The override came from `#EV-04`!",
                        reliabilityShift = 10,
                    ),
                ),
                fallbackReaction = "I only guard the perimeter monitors, Detective. Check the hardware conduit logs.",
            ),
            SuspectProfile(
                id = "s1_clara",
                name = "Clara Thorne",
                role = "Board Treasurer",
                personality = "Evasive Executive",
                background = "Oversees museum acquisitions and overseas insurance policies.",
                motive = "Rumored financial pressure over a delayed Roman coin escrow.",
                initialReliability = 74,
                accentTag = "EXECUTIVE",
                alibiClaim = "Left the museum gala office at 20:15 for a recorded dinner downtown.",
                secretFact = "The $40,000 slip was legitimate escrow for a different artifact—she's embarrassed by board delays, not a thief.",
                startNodeId = "c_start",
                nodes = mapOf(
                    "c_start" to DialogueNode(
                        id = "c_start",
                        speakerLine = "The board expects discretion. I left at 20:15 and haven't set foot in the Rotunda since afternoon.",
                        recordableStatement = "Clara states her Zurich deposit involves a completely separate acquisition.",
                        statementId = "st_clara_escrow",
                        choices = listOf(
                            DialogueChoice("cc1", "Ask about the independent audit", "c_audit", tag = "Motive"),
                        ),
                    ),
                    "c_audit" to DialogueNode(
                        id = "c_audit",
                        speakerLine = "I *requested* tomorrow's metallurgy X-ray! Why on earth would I steal the very piece I demanded we authenticate?",
                        isEndOfBranch = true,
                        choices = listOf(
                            DialogueChoice("cc2", "Return to start", "c_start", tag = "Back"),
                        ),
                    ),
                ),
                evidenceReactions = listOf(
                    EvidenceReaction(
                        evidenceId = "ev1_receipt",
                        responseLine = "That's a pre-approved Roman coin escrow signed by three trustees. A blind alley, Investigator.",
                        reliabilityShift = 8,
                    ),
                ),
                fallbackReaction = "That has nothing to do with treasury authorization. Try questioning the people who touched the glass.",
            ),
        ),
        timeline = listOf(
            TimelineEvent("t1_1", "17:40", "Audit Order Issued", "Board schedules morning metallurgy X-ray of the artifact.", 0),
            TimelineEvent("t1_2", "21:00", "Night Shift Sealed", "Marcus Hale verifies the intact crate and locks gallery doors.", 1),
            TimelineEvent("t1_3", "22:12", "Relay Loop Clicked", "Balcony duct mic records 90-second sensor feed loop.", 2),
            TimelineEvent("t1_4", "22:14", "Service Conduit Opened", "Badge #EV-04 unlocks panel directly under the pedestal.", 3),
            TimelineEvent("t1_5", "23:05", "Empty Case Discovered", "Storm patrol reports the missing Obsidian Astral.", 4),
        ),
        contradictions = listOf(
            ContradictionRule(
                id = "con1_badge",
                suspectId = "s1_elena",
                statementId = "st_elena_time",
                statementText = "Dr. Vance claimed she left the East Wing at 21:30.",
                contradictingEvidenceId = "ev1_log",
                explanation = "Keycard telemetry confirms Badge #EV-04 unlocked the Service Conduit at 22:14.",
            ),
            ContradictionRule(
                id = "con1_shim",
                suspectId = "s1_elena",
                statementId = "st_elena_shim",
                statementText = "Dr. Vance insisted no shim sat beneath the pressure plate.",
                contradictingEvidenceId = "ev1_photo",
                explanation = "Zoom inspection found her restoration kit's silicone resin shim under the weight sensor.",
            ),
            ContradictionRule(
                id = "con1_feed",
                suspectId = "s1_marcus",
                statementId = "st_marcus_feed",
                statementText = "Marcus claimed zero alarm resets occurred.",
                contradictingEvidenceId = "ev1_audio",
                explanation = "The duct recording captures a 90-second looped relay override at 22:12.",
            ),
        ),
        keyLinks = listOf(
            KeyBoardLink("s1_elena", "ev1_log", BoardLinkType.CONTRADICTS, "Badge #EV-04 disproves her 21:30 alibi."),
            KeyBoardLink("ev1_photo", "s1_elena", BoardLinkType.SUPPORTS, "Conservator resin shim ties directly to her kit."),
            KeyBoardLink("ev1_audit", "s1_elena", BoardLinkType.MOTIVE, "Morning X-ray would expose the counterfeit swap."),
        ),
        solution = VerdictSolution(
            culpritId = "s1_elena",
            methodOptions = listOf(
                "Counterweight shim & 90-second sensor loop",
                "Roof skylight rappel with glass cutter",
                "Freight truck hijack at 20:00",
            ),
            correctMethod = "Counterweight shim & 90-second sensor loop",
            motiveOptions = listOf(
                "Cover counterfeit substitution before independent audit",
                "Blackmail the Board Treasurer over escrow fees",
                "Collect ransom from an overseas syndicate",
            ),
            correctMotive = "Cover counterfeit substitution before independent audit",
            requiredEvidenceIds = listOf("ev1_log", "ev1_photo", "ev1_audit"),
        ),
        hints = listOf(
            "Inspect the Pedestal Pressure-Plate Photo and zoom into the lower right corner.",
            "Collect the Service Conduit Keycard Log from the Rotunda floor grid, then confront Dr. Vance.",
            "Read the handwritten margin note on the Independent Metallurgy Audit in the Vault.",
            "Compare badge #EV-04 (22:14) against Dr. Vance's 21:30 departure claim.",
            "Solution lead: Dr. Vance used a counterweight shim & 90-second loop to hide a prior counterfeit swap.",
        ),
        endings = mapOf(
            "true_deduction" to EndingRule(
                id = "true_deduction",
                title = "Ironclad Indictment",
                grade = "S",
                epilogue = "Confronted with badge telemetry, the silicone shim, and the metallurgy margin note, Dr. Elena Vance confesses before morning. The authentic Obsidian Astral is recovered intact from a private storage locker.",
            ),
            "partial_solve" to EndingRule(
                id = "partial_solve",
                title = "Arrest Without Full Proof",
                grade = "B",
                epilogue = "You identified the right culprit, though gaps in the physical proof force prosecutors into a lengthy hearing before securing a plea.",
            ),
            "flawed_accusation" to EndingRule(
                id = "flawed_accusation",
                title = "Cold Trail",
                grade = "C",
                epilogue = "Your accusation targeted the wrong suspect. While the board clears the innocent party, the true culprit slips past the morning audit—review the conduit log and reopen the file.",
            ),
        ),
        xpReward = 260,
    )
}
