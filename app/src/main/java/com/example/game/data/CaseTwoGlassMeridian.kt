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

object CaseTwoGlassMeridian {
    val caseData = MysteryCase(
        id = "case_02_glass_meridian",
        code = "MH-002",
        title = "Glass Meridian",
        category = "Corporate Deception & Secret Identity",
        baseDifficulty = DifficultyTier.INVESTIGATOR,
        isStoryCase = true,
        synopsis = "An irreplaceable patent-origin ledger vanished from the Mercer cliffside study during a coastal brownout, exposing a decade-old stolen identity.",
        openingBriefing = listOf(
            "22:58 — Lightning tripped the backup breaker for six minutes inside Glass Meridian House.",
            "Only the locked mahogany drawer holding the original 2016 patent ledger was forced.",
            "Distinguish legal corporate maneuvering from the true thief's paper trail.",
        ),
        masterMindNote = "Paper forgets nothing, Investigator. Compare who wanted to delay the deal with who wanted the past burned.",
        rooms = listOf(
            SceneRoom(
                id = "c2_study",
                title = "Cliffside Study",
                subtitle = "Walnut desk overlooking the storm-swept bay",
                backdrop = SceneBackdrop.MANSION,
                hotspots = listOf(
                    CrimeSceneHotspot("h2_caliper", "Brass Calipers", 0.56f, 0.56f, "ev2_caliper"),
                    CrimeSceneHotspot("h2_hatch", "Upper Window Latch", 0.72f, 0.30f, "ev2_hatch"),
                    CrimeSceneHotspot("h2_passport", "Leather Folio", 0.34f, 0.64f, "ev2_passport"),
                    CrimeSceneHotspot("h2_ledger", "Scorched Drawer Liner", 0.44f, 0.76f, "ev2_ledger"),
                ),
            ),
            SceneRoom(
                id = "c2_office",
                title = "Glass Wing Print Room",
                subtitle = "Network printer buffer and caretaker log",
                backdrop = SceneBackdrop.HQ_MAIN,
                hotspots = listOf(
                    CrimeSceneHotspot("h2_spool", "Printer Spool Tape", 0.62f, 0.46f, "ev2_spool"),
                    CrimeSceneHotspot("h2_phone", "Storm Outage Call Log", 0.34f, 0.56f, "ev2_call"),
                    CrimeSceneHotspot("h2_gate", "Gatehouse Camera Note", 0.80f, 0.62f, "ev2_gate"),
                ),
            ),
        ),
        evidence = listOf(
            EvidenceItem(
                id = "ev2_caliper",
                code = "E-201",
                title = "Muddy Brass Calipers",
                type = EvidenceType.OBJECT,
                summary = "Drafting tool left beside the forced desk drawer.",
                fullDetails = "Coastal salt-moss clings to the hinge pins—the exact residue lining the exterior roof hatch above the study.",
                sourceRoomId = "c2_study",
                reliability = 98,
                timestampLabel = "23:32",
                relatedSuspectIds = listOf("s2_julian"),
                zoomClues = listOf(
                    EvidenceZoomClue(
                        id = "z2_initial",
                        label = "Engraved Hinge",
                        xFraction = 0.46f,
                        yFraction = 0.50f,
                        discoveryText = "Micro-engraving reads `J.M. / A.V. 2016`—tying Julian Mercer directly to the vanished engineer Adrian Vale.",
                    ),
                ),
                startsDiscovered = true,
            ),
            EvidenceItem(
                id = "ev2_hatch",
                code = "E-202",
                title = "Roof Hatch Moisture Log",
                type = EvidenceType.TIMELINE,
                summary = "Smart-humidity sensor perched inside the upper study skylight.",
                fullDetails = "Relative humidity spiked from 42% to 88% between 22:59 and 23:04—proving entry occurred from the wet roof hatch during the brownout.",
                sourceRoomId = "c2_study",
                reliability = 97,
                timestampLabel = "22:59",
                relatedSuspectIds = listOf("s2_julian", "s2_tomasz"),
            ),
            EvidenceItem(
                id = "ev2_passport",
                code = "E-203",
                title = "Blind-Embossed Passport Foil",
                type = EvidenceType.PHOTO,
                summary = "Carbon-transfer imprint recovered inside Julian's unlocked folio.",
                fullDetails = "Under oblique light, a recessed seal reads `ADRIAN VALE — TRANSIT PERMIT` dated two weeks after the 2016 patent filing.",
                sourceRoomId = "c2_study",
                reliability = 99,
                timestampLabel = "2016",
                relatedSuspectIds = listOf("s2_julian"),
                zoomClues = listOf(
                    EvidenceZoomClue(
                        id = "z2_seal",
                        label = "Embossed Crest",
                        xFraction = 0.58f,
                        yFraction = 0.36f,
                        discoveryText = "Matches the exact corner crimp of Julian Mercer's active executive passport sleeve.",
                    ),
                ),
            ),
            EvidenceItem(
                id = "ev2_ledger",
                code = "E-204",
                title = "Carbon Ledger Backing Sheet",
                type = EvidenceType.DOCUMENT,
                summary = "Underlying transfer sheet spared from the stolen ledger.",
                fullDetails = "Inverted text shows the 2016 Meridian Blueprint was originally authored and signed solely by `A. Vale`, later overwritten with `J. Mercer`.",
                sourceRoomId = "c2_study",
                reliability = 96,
                timestampLabel = "2016",
                relatedSuspectIds = listOf("s2_julian"),
            ),
            EvidenceItem(
                id = "ev2_spool",
                code = "E-205",
                title = "Restored Printer Spool",
                type = EvidenceType.DOCUMENT,
                summary = "Deleted print job queued from Nadia Kowalski's laptop at 22:25.",
                fullDetails = "An emergency *court injunction draft* intended to freeze tomorrow's merger legally until provenance audits conclude. Not a theft plan.",
                sourceRoomId = "c2_office",
                reliability = 89,
                timestampLabel = "22:25",
                relatedSuspectIds = listOf("s2_nadia"),
                isRedHerring = true,
            ),
            EvidenceItem(
                id = "ev2_call",
                code = "E-206",
                title = "Storm Outage Call Transcript",
                type = EvidenceType.RECORDING,
                summary = "Recorded intercom call from the lower terrace gatehouse.",
                fullDetails = "Caretaker Tomasz Reed stayed on hold with the coastal utility desk from 22:55 until 23:09.",
                sourceRoomId = "c2_office",
                reliability = 94,
                timestampLabel = "22:55",
                relatedSuspectIds = listOf("s2_tomasz"),
                audioTranscript = "[22:55:11] Tomasz: 'Main breaker popped again on the cliff wing.'\n[23:01:40] Operator: 'Line voltage stabilizing—hold please.'\n[23:08:52] Tomasz: 'Back online now. Thanks.'",
            ),
            EvidenceItem(
                id = "ev2_gate",
                code = "E-207",
                title = "Terrace Key Pegboard Photo",
                type = EvidenceType.MAP,
                summary = "Inventory photo of exterior roof-hatch maintenance keys.",
                fullDetails = "Only the spare *architect's brass key* was missing from Hook #3 prior to the storm.",
                sourceRoomId = "c2_office",
                reliability = 90,
                timestampLabel = "21:30",
                relatedSuspectIds = listOf("s2_julian", "s2_tomasz"),
            ),
        ),
        suspects = listOf(
            SuspectProfile(
                id = "s2_julian",
                name = "Julian Mercer",
                role = "Chief Architect",
                personality = "Analytical Researcher",
                background = "Founder of Glass Meridian Architecture. Never photographed in public prior to 2017.",
                motive = "Erase the 2016 patent-origin ledger proving he appropriated Adrian Vale's identity and blueprints.",
                initialReliability = 85,
                accentTag = "ARCHITECT",
                alibiClaim = "Watched the storm from the covered South Terrace between 22:40 and 23:20.",
                secretFact = "He is not merely Adrian Vale's colleague—he adopted Mercer's identity after seizing the original patent archive.",
                startNodeId = "j_start",
                nodes = mapOf(
                    "j_start" to DialogueNode(
                        id = "j_start",
                        speakerLine = "I remained dry on the South Terrace through the entire brownout—22:40 to 23:20. Check the hallway locks.",
                        recordableStatement = "Julian insists he remained on the covered South Terrace and never entered the wet study roof.",
                        statementId = "st_julian_terrace",
                        choices = listOf(
                            DialogueChoice("jc1", "Ask about the missing 2016 ledger", "j_ledger", tag = "Motive"),
                            DialogueChoice("jc2", "Ask if he knows Adrian Vale", "j_vale", tag = "Identity"),
                        ),
                    ),
                    "j_ledger" to DialogueNode(
                        id = "j_ledger",
                        speakerLine = "Old drafting history. Every signature on the Meridian patents has always belonged to Julian Mercer.",
                        choices = listOf(
                            DialogueChoice("jc3", "Ask about Adrian Vale", "j_vale", tag = "Identity"),
                        ),
                    ),
                    "j_vale" to DialogueNode(
                        id = "j_vale",
                        speakerLine = "Adrian Vale? Never met the man. If someone dropped that name, it's corporate sabotage by Nadia.",
                        recordableStatement = "Julian denies ever knowing or possessing documents tied to Adrian Vale.",
                        statementId = "st_julian_vale",
                        choices = listOf(
                            DialogueChoice("jc4", "Return to alibi", "j_start", tag = "Back"),
                        ),
                    ),
                    "j_cornered" to DialogueNode(
                        id = "j_cornered",
                        speakerLine = "...You traced the embossing. When the real investor died in debt, I stepped into the blueprint firm and burried Adrian Vale's ledger. Tonight I dropped through the roof hatch to erase the last original page.",
                        isEndOfBranch = true,
                    ),
                ),
                evidenceReactions = listOf(
                    EvidenceReaction(
                        evidenceId = "ev2_caliper",
                        requiresStatementId = "st_julian_terrace",
                        responseLine = "Salt-moss on my calipers? I... never climbed onto that roof tonight! How did you spot the hinge engraving?",
                        exposesContradictionId = "con2_caliper",
                        reliabilityShift = -30,
                    ),
                    EvidenceReaction(
                        evidenceId = "ev2_passport",
                        requiresStatementId = "st_julian_vale",
                        responseLine = "Where did you pull that foil transfer from? That folio was supposed to be blank!",
                        exposesContradictionId = "con2_passport",
                        unlocksNodeId = "j_cornered",
                        reliabilityShift = -40,
                    ),
                    EvidenceReaction(
                        evidenceId = "ev2_ledger",
                        responseLine = "An old backing sheet... even without the top ledger, the carbon impression survived.",
                        reliabilityShift = -22,
                    ),
                ),
                fallbackReaction = "Speculative. Bring me physical linkage inside the study before accusing the homeowner.",
            ),
            SuspectProfile(
                id = "s2_nadia",
                name = "Nadia Kowalski",
                role = "Executive Counsel",
                personality = "Confident Executive",
                background = "Lead attorney overseeing tomorrow's acquisition valuation.",
                motive = "Suspected friction over blocking the merger.",
                initialReliability = 72,
                accentTag = "COUNSEL",
                alibiClaim = "Prepared legal filings in the Glass Wing Print Room until 23:10.",
                secretFact = "She tried to freeze the merger with a lawful injunction because she suspected fraud—not steal the ledger.",
                startNodeId = "n_start",
                nodes = mapOf(
                    "n_start" to DialogueNode(
                        id = "n_start",
                        speakerLine = "I'm a lawyer, not a cat burglar. I stayed in the Print Room drafting documents—never once touched the study.",
                        recordableStatement = "Nadia claims she never printed anything to disrupt the merger.",
                        statementId = "st_nadia_print",
                        choices = listOf(
                            DialogueChoice("nc1", "Ask why she questioned Julian", "n_doubt", tag = "Probe"),
                        ),
                    ),
                    "n_doubt" to DialogueNode(
                        id = "n_doubt",
                        speakerLine = "Julian's pre-2017 tax history is a complete ghost. I wanted the deal delayed until we checked provenance.",
                        isEndOfBranch = true,
                    ),
                ),
                evidenceReactions = listOf(
                    EvidenceReaction(
                        evidenceId = "ev2_spool",
                        requiresStatementId = "st_nadia_print",
                        responseLine = "Fine—I queued an injunction to stop the sale legally! Why would I steal the very ledger I needed as court evidence?",
                        exposesContradictionId = "con2_spool",
                        reliabilityShift = -8,
                    ),
                ),
                fallbackReaction = "Keep looking above the study—Julian keeps secrets in his personal brass kit.",
            ),
            SuspectProfile(
                id = "s2_tomasz",
                name = "Tomasz Reed",
                role = "Estate Caretaker",
                personality = "Evasive Witness",
                background = "Manages backup generators and roof maintenance.",
                motive = "Worried he'd be fired if keys went missing.",
                initialReliability = 76,
                accentTag = "CARETAKER",
                alibiClaim = "On the phone with the utility provider at the gatehouse from 22:55 to 23:09.",
                secretFact = "He noticed the architect's roof-hatch key missing before dinner but stayed quiet out of fear.",
                startNodeId = "t_start",
                nodes = mapOf(
                    "t_start" to DialogueNode(
                        id = "t_start",
                        speakerLine = "Power went down at 22:58 and I was stuck on hold with the coastal utility the whole time.",
                        choices = listOf(
                            DialogueChoice("tc1", "Ask about the roof hatch keys", "t_keys", tag = "Access"),
                        ),
                    ),
                    "t_keys" to DialogueNode(
                        id = "t_keys",
                        speakerLine = "I keep all keys on Hook #3—wait, the architect's spare *was* gone at 21:30. Only Mr. Mercer borrows that one.",
                        isEndOfBranch = true,
                    ),
                ),
                evidenceReactions = listOf(
                    EvidenceReaction(
                        evidenceId = "ev2_call",
                        responseLine = "See? Timestamped and recorded. I never climbed up to the study.",
                        reliabilityShift = 12,
                    ),
                    EvidenceReaction(
                        evidenceId = "ev2_gate",
                        responseLine = "Right there on Hook #3—missing before the rain even started.",
                        reliabilityShift = 6,
                    ),
                ),
                fallbackReaction = "I just keep the breakers humming, Detective.",
            ),
        ),
        timeline = listOf(
            TimelineEvent("t2_1", "21:30", "Roof Key Missing", "Spare architect's key vanishes from Hook #3.", 0),
            TimelineEvent("t2_2", "22:25", "Injunction Queued", "Nadia drafts a legal freeze in the Print Room.", 1),
            TimelineEvent("t2_3", "22:55", "Utility Call Placed", "Tomasz calls power desk from the lower gatehouse.", 2),
            TimelineEvent("t2_4", "22:59", "Hatch Humidity Spike", "Wet roof hatch opens into the dark study during brownout.", 3),
            TimelineEvent("t2_5", "23:32", "Calipers Recovered", "Salt-moss drafting tool found beside the forced drawer.", 4),
        ),
        contradictions = listOf(
            ContradictionRule(
                id = "con2_caliper",
                suspectId = "s2_julian",
                statementId = "st_julian_terrace",
                statementText = "Julian claimed he stayed dry on the South Terrace.",
                contradictingEvidenceId = "ev2_caliper",
                explanation = "His engraved calipers hold fresh roof-hatch salt-moss inside the study.",
            ),
            ContradictionRule(
                id = "con2_passport",
                suspectId = "s2_julian",
                statementId = "st_julian_vale",
                statementText = "Julian denied ever knowing Adrian Vale.",
                contradictingEvidenceId = "ev2_passport",
                explanation = "The embossed transit seal for Adrian Vale matches Julian's own leather folio.",
            ),
            ContradictionRule(
                id = "con2_spool",
                suspectId = "s2_nadia",
                statementId = "st_nadia_print",
                statementText = "Nadia denied printing merger-disruption documents.",
                contradictingEvidenceId = "ev2_spool",
                explanation = "Printer spool confirms an injunction draft—establishing a legal motive, not theft.",
            ),
        ),
        keyLinks = listOf(
            KeyBoardLink("ev2_hatch", "ev2_caliper", BoardLinkType.TIMELINE, "Roof hatch opened at 22:59; salt-moss matches calipers."),
            KeyBoardLink("s2_julian", "ev2_passport", BoardLinkType.CONTRADICTS, "Folio seal links directly to Adrian Vale."),
            KeyBoardLink("ev2_ledger", "s2_julian", BoardLinkType.MOTIVE, "Carbon sheet exposes the rewritten 2016 patent."),
        ),
        solution = VerdictSolution(
            culpritId = "s2_julian",
            methodOptions = listOf(
                "Window-latch bypass via the study roof hatch during power brownout",
                "Front gate bribery with forged courier pass",
                "Remote digital wipe from the Print Room",
            ),
            correctMethod = "Window-latch bypass via the study roof hatch during power brownout",
            motiveOptions = listOf(
                "Destroy patent-origin ledger proving stolen Adrian Vale identity",
                "Frame Tomasz Reed to avoid paying severance",
                "Delay the merger for higher share valuation",
            ),
            correctMotive = "Destroy patent-origin ledger proving stolen Adrian Vale identity",
            requiredEvidenceIds = listOf("ev2_caliper", "ev2_passport", "ev2_ledger"),
        ),
        hints = listOf(
            "Inspect the Brass Calipers in the study and zoom directly into the center hinge.",
            "Examine the Leather Folio to uncover the blind-embossed transit seal.",
            "Don't get misled by Nadia's printer spool—ask yourself why a lawyer would steal her own court proof.",
            "Pair the Roof Hatch Moisture Log (22:59) with Julian's dry South Terrace alibi.",
            "Solution lead: Julian Mercer bypassed the roof hatch during the brownout to destroy proof he took Adrian Vale's identity.",
        ),
        endings = mapOf(
            "true_deduction" to EndingRule(
                id = "true_deduction",
                title = "Identity Unmasked",
                grade = "S",
                epilogue = "Julian Mercer's decade-long facade collapses under the carbon backing sheet, embossed seal, and roof-hatch trace. Nadia's injunction freezes the acquisition, restoring rightful credit to Adrian Vale's estate.",
            ),
            "partial_solve" to EndingRule(
                id = "partial_solve",
                title = "Guilty Verdict, Sealed Records",
                grade = "B",
                epilogue = "You cornered Mercer, though missing key physical records leaves portions of the 2016 corporate transfer tied up in appeal.",
            ),
            "flawed_accusation" to EndingRule(
                id = "flawed_accusation",
                title = "Decoy Taken",
                grade = "C",
                epilogue = "The wrong suspect is detained while the real architect shreds the ledger abroad. Re-examine the salt-moss calipers and embossed folio.",
            ),
        ),
        xpReward = 380,
    )
}
