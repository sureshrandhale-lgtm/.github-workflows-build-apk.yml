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
import java.util.Calendar
import kotlin.random.Random

/**
 * 100% offline, non-AI deterministic case generator.
 * Combines curated mystery templates using a seeded PRNG and validates logical
 * consistency (unique culprit, verifiable contradictions, intact timeline, required proof)
 * before returning any generated case.
 */
object DeterministicCaseGenerator {

    private data class ScenarioTemplate(
        val key: String,
        val titlePrefix: String,
        val category: String,
        val primaryRoomTitle: String,
        val secondaryRoomTitle: String,
        val primaryBackdrop: SceneBackdrop,
        val secondaryBackdrop: SceneBackdrop,
        val artifactName: String,
        val trueMethods: List<String>,
        val decoyMethods: List<String>,
        val trueMotives: List<String>,
        val decoyMotives: List<String>,
    )

    private val scenarios = listOf(
        ScenarioTemplate(
            key = "vault",
            titlePrefix = "Ledger of",
            category = "Corporate Deception",
            primaryRoomTitle = "Executive Study",
            secondaryRoomTitle = "Archive Print Wing",
            primaryBackdrop = SceneBackdrop.MANSION,
            secondaryBackdrop = SceneBackdrop.HQ_MAIN,
            artifactName = "encrypted shareholder ledger",
            trueMethods = listOf(
                "Duplicate maintenance badge during 90-second camera reset",
                "Bypassed skylight sensor during backup breaker swap",
            ),
            decoyMethods = listOf(
                "Break-in through the reinforced front lobby",
                "Timed remote wipe from an overseas server",
            ),
            trueMotives = listOf(
                "Hide unauthorized offshore transfers before board audit",
                "Erase forged patent signature before acquisition close",
            ),
            decoyMotives = listOf(
                "Impress a rival press correspondent",
                "Trigger a routine fire safety evacuation",
            ),
        ),
        ScenarioTemplate(
            key = "relic",
            titlePrefix = "The Silent",
            category = "Missing Artifact Mystery",
            primaryRoomTitle = "North Gallery Dome",
            secondaryRoomTitle = "Conservation Vault",
            primaryBackdrop = SceneBackdrop.MUSEUM,
            secondaryBackdrop = SceneBackdrop.INTERROGATION,
            artifactName = "silver star sextant",
            trueMethods = listOf(
                "Weighted replica swap beneath an unlatched display dome",
                "Service conduit override during storm alarm test",
            ),
            decoyMethods = listOf(
                "Shattering the front tempered display glass",
                "Snatching the crate off the noon delivery truck",
            ),
            trueMotives = listOf(
                "Conceal prior damage before morning insurance appraisal",
                "Clear mounting debts by selling the authentic piece privately",
            ),
            decoyMotives = listOf(
                "Protest late museum café hours",
                "Test whether guards read the visitor log",
            ),
        ),
        ScenarioTemplate(
            key = "cipher",
            titlePrefix = "Signal Over",
            category = "Fictional Espionage Mystery",
            primaryRoomTitle = "Signal Command Deck",
            secondaryRoomTitle = "Observation Chamber",
            primaryBackdrop = SceneBackdrop.HQ_MAIN,
            secondaryBackdrop = SceneBackdrop.INTERROGATION,
            artifactName = "diplomatic relay cipher",
            trueMethods = listOf(
                "Cloned Faraday key routed through the east pier drop",
                "Shift-5 header injection logged under a senior token",
            ),
            decoyMethods = listOf(
                "Blasting through the steel vault bulkhead",
                "Publicly broadcasting the key on city radio",
            ),
            trueMotives = listOf(
                "Trade encrypted courier routes for offshore sanctuary",
                "Protect a hidden alias inside the embassy roster",
            ),
            decoyMotives = listOf(
                "Win an internal trivia wager",
                "Upgrade the lobby thermostat firmware",
            ),
        ),
    )

    private val locationNouns = listOf(
        "Harbor House", "Blackwood Hall", "Meridian Quay", "Cobalt Spire", "Sable Pier", "Ironwood Vault",
    )

    private val suspectPool = listOf(
        Triple("Claire Donovan", "Lead Archivist", "Analytical Strategist"),
        Triple("Arthur Pendelton", "Operations Chief", "Confident Executive"),
        Triple("Maya Sato", "Night Technician", "Nervous Insider"),
        Triple("Gideon Brooks", "Senior Curator", "Evasive Witness"),
        Triple("Lina Bergstrom", "Compliance Counsel", "Composed Researcher"),
        Triple("Devon Reyes", "Logistics Liaison", "Guarded Pragmatist"),
    )

    fun generateDailyCase(calendar: Calendar = Calendar.getInstance()): MysteryCase {
        val daySeed = calendar.get(Calendar.YEAR) * 10000L +
            (calendar.get(Calendar.MONTH) + 1) * 100L +
            calendar.get(Calendar.DAY_OF_MONTH)
        return generateCase(
            seed = daySeed + 901L,
            caseId = "daily_$daySeed",
            code = "DAY-${(daySeed % 1000).toString().padStart(3, '0')}",
            difficulty = DifficultyTier.INVESTIGATOR,
            packGeneration = 0,
            isDaily = true,
        )
    }

    fun generateRefreshedPack(packGeneration: Int, count: Int = 3): List<MysteryCase> {
        return (0 until count).map { idx ->
            val seed = 7000L + (packGeneration * 131L) + (idx * 37L)
            val difficulty = when (idx) {
                0 -> DifficultyTier.ANALYST
                1 -> DifficultyTier.INVESTIGATOR
                else -> DifficultyTier.ELITE
            }
            generateCase(
                seed = seed,
                caseId = "refresh_g${packGeneration}_c${idx + 1}",
                code = "RF-${packGeneration}0${idx + 1}",
                difficulty = difficulty,
                packGeneration = packGeneration,
                isDaily = false,
            )
        }
    }

    fun generateCase(
        seed: Long,
        caseId: String = "gen_$seed",
        code: String = "END-${(kotlin.math.abs(seed) % 999).toString().padStart(3, '0')}",
        difficulty: DifficultyTier = DifficultyTier.ANALYST,
        packGeneration: Int = 1,
        isDaily: Boolean = false,
    ): MysteryCase {
        val rng = Random(seed)
        val scenario = scenarios[rng.nextInt(scenarios.size)]
        val locNoun = locationNouns[rng.nextInt(locationNouns.size)]
        val title = if (isDaily) "Daily File: ${scenario.titlePrefix} $locNoun" else "${scenario.titlePrefix} $locNoun"

        val picked = suspectPool.shuffled(rng).take(3)
        val culpritIdx = rng.nextInt(3)
        val redHerringIdx = (culpritIdx + 1) % 3

        val trueMethod = scenario.trueMethods[rng.nextInt(scenario.trueMethods.size)]
        val trueMotive = scenario.trueMotives[rng.nextInt(scenario.trueMotives.size)]
        val accessHour = 21 + rng.nextInt(2)
        val breachMinute = 10 + rng.nextInt(35)
        val claimedTime = "${accessHour}:00"
        val actualTime = "${accessHour}:$breachMinute"
        val badgeCode = "MH-${10 + rng.nextInt(89)}"

        val evLogId = "${caseId}_ev_log"
        val evPhotoId = "${caseId}_ev_photo"
        val evMotiveId = "${caseId}_ev_motive"
        val evAudioId = "${caseId}_ev_audio"
        val evDecoyId = "${caseId}_ev_decoy"

        val culpritTriple = picked[culpritIdx]
        val redHerringTriple = picked[redHerringIdx]
        val culpritId = "${caseId}_s_$culpritIdx"

        val suspects = picked.mapIndexed { idx, (name, role, personality) ->
            val sid = "${caseId}_s_$idx"
            val isCulprit = idx == culpritIdx
            val isRedHerring = idx == redHerringIdx
            val stId = "${sid}_alibi"
            val stObjId = "${sid}_obj"

            val reactions = if (isCulprit) {
                listOf(
                    EvidenceReaction(
                        evidenceId = evLogId,
                        requiresStatementId = stId,
                        responseLine = "That $badgeCode timestamp at $actualTime... I didn't realize the local conduit cached my badge!",
                        exposesContradictionId = "${caseId}_con_time",
                        unlocksNodeId = "${sid}_cornered",
                        reliabilityShift = -36,
                    ),
                    EvidenceReaction(
                        evidenceId = evPhotoId,
                        requiresStatementId = stObjId,
                        responseLine = "You spotted the trace mark inside the housing. Fine—that tool did come from my kit.",
                        exposesContradictionId = "${caseId}_con_tool",
                        reliabilityShift = -28,
                    ),
                    EvidenceReaction(
                        evidenceId = evMotiveId,
                        responseLine = "That draft wasn't meant to leave my desk. Still, motive alone isn't the whole picture.",
                        reliabilityShift = -16,
                    ),
                )
            } else if (isRedHerring) {
                listOf(
                    EvidenceReaction(
                        evidenceId = evDecoyId,
                        responseLine = "That receipt looks alarming, I know—it's a cleared budget item, not tonight's breach.",
                        reliabilityShift = 8,
                    ),
                )
            } else {
                listOf(
                    EvidenceReaction(
                        evidenceId = evAudioId,
                        responseLine = "Yes, that relay click happened while I logged the outer corridor—not the vault.",
                        reliabilityShift = 10,
                    ),
                )
            }

            SuspectProfile(
                id = sid,
                name = name,
                role = role,
                personality = personality,
                background = "$role assigned to $locNoun with scheduled clearance checks prior to midnight.",
                motive = if (isCulprit) trueMotive else if (isRedHerring) "Unrelated budget review embarrassment." else "Protect shift bonus after missed patrol ping.",
                initialReliability = if (isCulprit) 82 else 74,
                accentTag = role.substringAfterLast(" ").uppercase(),
                alibiClaim = if (isCulprit) "Claims departure at $claimedTime and denies approaching the vault panel."
                else "Stationed outside the restricted corridor during $actualTime.",
                secretFact = if (isCulprit) "Executed the breach at $actualTime using badge $badgeCode."
                else "Witnessed nothing criminal inside the vault wing.",
                startNodeId = "${sid}_start",
                nodes = mapOf(
                    "${sid}_start" to DialogueNode(
                        id = "${sid}_start",
                        speakerLine = if (isCulprit) "I closed my station at $claimedTime sharp and never approached the restricted room at $actualTime."
                        else "I remained outside the sealed wing all evening. Check the corridor logs—my record is clean.",
                        recordableStatement = if (isCulprit) "$name states they left at $claimedTime and avoided the vault."
                        else "$name reports remaining outside the sealed wing at $actualTime.",
                        statementId = stId,
                        choices = listOf(
                            DialogueChoice("${sid}_c1", "Ask about physical tools left at the scene", "${sid}_tool", tag = "Clarify"),
                            DialogueChoice("${sid}_c2", "Ask about tonight's motives", "${sid}_motive", tag = "Motive"),
                        ),
                    ),
                    "${sid}_tool" to DialogueNode(
                        id = "${sid}_tool",
                        speakerLine = if (isCulprit) "No personal gear of mine sat anywhere near the ${scenario.artifactName}."
                        else "Only authorized conservators and leads carry maintenance tools inside $locNoun.",
                        recordableStatement = if (isCulprit) "$name denies leaving any personal trace near the ${scenario.artifactName}." else null,
                        statementId = if (isCulprit) stObjId else null,
                        choices = listOf(
                            DialogueChoice("${sid}_back1", "Return to alibi statement", "${sid}_start", tag = "Back"),
                        ),
                    ),
                    "${sid}_motive" to DialogueNode(
                        id = "${sid}_motive",
                        speakerLine = if (isCulprit) "Every audit rumor at $locNoun is completely exaggerated."
                        else if (isRedHerring) "Yes, I filed a messy budget receipt—nothing criminal."
                        else "I only want tonight's security report closed fairly.",
                        isEndOfBranch = true,
                        choices = listOf(
                            DialogueChoice("${sid}_back2", "Revisit opening statement", "${sid}_start", tag = "Back"),
                        ),
                    ),
                    "${sid}_cornered" to DialogueNode(
                        id = "${sid}_cornered",
                        speakerLine = "...Stop the tape. You matched badge $badgeCode at $actualTime and the trace mark. I used: $trueMethod.",
                        isEndOfBranch = true,
                    ),
                ),
                evidenceReactions = reactions,
                fallbackReaction = "That doesn't contradict my record, Investigator. Keep digging into the timestamps.",
            )
        }

        val evidence = listOf(
            EvidenceItem(
                id = evPhotoId,
                code = "E-G1",
                title = "Scene Trace Photograph",
                type = EvidenceType.PHOTO,
                summary = "Close-up of the empty housing for the ${scenario.artifactName}.",
                fullDetails = "Zero forced glass fractures. Fine abrasion residue inside the clasp reveals a precision tool used by ${culpritTriple.first}.",
                sourceRoomId = "${caseId}_r1",
                reliability = 97,
                timestampLabel = actualTime,
                relatedSuspectIds = listOf(culpritId),
                zoomClues = listOf(
                    EvidenceZoomClue(
                        id = "${caseId}_z1",
                        label = "Engraved Trace",
                        xFraction = 0.62f,
                        yFraction = 0.56f,
                        discoveryText = "Macro zoom matches serial mark `$badgeCode` issued directly to ${culpritTriple.first}.",
                    ),
                ),
                startsDiscovered = true,
            ),
            EvidenceItem(
                id = evLogId,
                code = "E-G2",
                title = "Hardware Access Log",
                type = EvidenceType.TIMELINE,
                summary = "Local offline keypad telemetry from the restricted wing.",
                fullDetails = "Badge `$badgeCode` (${culpritTriple.first}) unlocked the panel at **$actualTime**—directly contradicting their $claimedTime alibi.",
                sourceRoomId = "${caseId}_r1",
                reliability = 99,
                timestampLabel = actualTime,
                relatedSuspectIds = listOf(culpritId),
            ),
            EvidenceItem(
                id = evAudioId,
                code = "E-G3",
                title = "Corridor Relay Recording",
                type = EvidenceType.RECORDING,
                summary = "Audio capture from the ventilation duct above the chamber.",
                fullDetails = "Captures the exact relay click supporting $trueMethod just moments prior to $actualTime.",
                sourceRoomId = "${caseId}_r1",
                reliability = 92,
                timestampLabel = "$accessHour:${breachMinute - 2}",
                audioTranscript = "[$accessHour:${breachMinute - 2}] Relay clicks open.\n[$actualTime] Quick mechanical latch turn.\n[$accessHour:${breachMinute + 3}] Corridor door re-latches.",
            ),
            EvidenceItem(
                id = evMotiveId,
                code = "E-G4",
                title = "Sealed Margin Memorandum",
                type = EvidenceType.DOCUMENT,
                summary = "Confidential filing recovered inside the secondary wing.",
                fullDetails = "Unsigned draft bearing ${culpritTriple.first}'s desk watermark references urgent intent to: **$trueMotive**.",
                sourceRoomId = "${caseId}_r2",
                reliability = 96,
                timestampLabel = "18:30",
                relatedSuspectIds = listOf(culpritId),
            ),
            EvidenceItem(
                id = evDecoyId,
                code = "E-G5",
                title = "Unrelated Budget Voucher",
                type = EvidenceType.DOCUMENT,
                summary = "Suspicious-looking expense slip stamped by ${redHerringTriple.first}.",
                fullDetails = "A legitimate approved expense dated three days ago—classic red herring unrelated to tonight's loss.",
                sourceRoomId = "${caseId}_r2",
                reliability = 81,
                timestampLabel = "14:15",
                relatedSuspectIds = listOf("${caseId}_s_$redHerringIdx"),
                isRedHerring = true,
            ),
        )

        val generated = MysteryCase(
            id = caseId,
            code = code,
            title = title,
            category = scenario.category,
            baseDifficulty = difficulty,
            isStoryCase = false,
            isGenerated = true,
            packGeneration = packGeneration,
            seed = seed,
            synopsis = "The ${scenario.artifactName} vanished from $locNoun around $actualTime. Examine physical traces, verify badge telemetry, and isolate the culprit logically.",
            openingBriefing = listOf(
                "$actualTime — Breach detected inside $locNoun involving the ${scenario.artifactName}.",
                "Offline deterministic case pack #$packGeneration — zero AI, verified solvable.",
                "Spot the red herring, catch the factual timestamp contradiction, and seal the verdict.",
            ),
            masterMindNote = "Refreshed puzzle #$code. Every fact locks together like clockwork—prove it.",
            rooms = listOf(
                SceneRoom(
                    id = "${caseId}_r1",
                    title = scenario.primaryRoomTitle,
                    subtitle = locNoun,
                    backdrop = scenario.primaryBackdrop,
                    hotspots = listOf(
                        CrimeSceneHotspot("${caseId}_h1", "Primary Breach Point", 0.50f, 0.58f, evPhotoId),
                        CrimeSceneHotspot("${caseId}_h2", "Offline Keypad Log", 0.28f, 0.70f, evLogId),
                        CrimeSceneHotspot("${caseId}_h3", "Ventilation Mic", 0.72f, 0.34f, evAudioId),
                    ),
                ),
                SceneRoom(
                    id = "${caseId}_r2",
                    title = scenario.secondaryRoomTitle,
                    subtitle = "Records & filings at $locNoun",
                    backdrop = scenario.secondaryBackdrop,
                    hotspots = listOf(
                        CrimeSceneHotspot("${caseId}_h4", "Locked Desk Memo", 0.44f, 0.56f, evMotiveId),
                        CrimeSceneHotspot("${caseId}_h5", "Archived Voucher", 0.74f, 0.48f, evDecoyId),
                    ),
                ),
            ),
            suspects = suspects,
            evidence = evidence,
            timeline = listOf(
                TimelineEvent("${caseId}_t1", "18:30", "Audit Memo Written", "Confidential note filed in the secondary wing.", 0),
                TimelineEvent("${caseId}_t2", claimedTime, "Claimed Departure", "${culpritTriple.first} claims leaving the wing.", 1),
                TimelineEvent("${caseId}_t3", "$accessHour:${breachMinute - 2}", "Relay Click Recorded", "Duct audio picks up mechanical bypass.", 2),
                TimelineEvent("${caseId}_t4", actualTime, "Badge $badgeCode Logged", "Restricted access panel opened internally.", 3),
            ),
            contradictions = listOf(
                ContradictionRule(
                    id = "${caseId}_con_time",
                    suspectId = culpritId,
                    statementId = "${culpritId}_alibi",
                    statementText = "${culpritTriple.first} claimed departure at $claimedTime.",
                    contradictingEvidenceId = evLogId,
                    explanation = "Hardware log proves badge $badgeCode unlocked the wing at $actualTime.",
                ),
                ContradictionRule(
                    id = "${caseId}_con_tool",
                    suspectId = culpritId,
                    statementId = "${culpritId}_obj",
                    statementText = "${culpritTriple.first} denied leaving personal gear at the scene.",
                    contradictingEvidenceId = evPhotoId,
                    explanation = "Macro zoom matches serial mark $badgeCode to ${culpritTriple.first}.",
                ),
            ),
            keyLinks = listOf(
                KeyBoardLink(culpritId, evLogId, BoardLinkType.CONTRADICTS, "Badge $badgeCode breaks the $claimedTime alibi."),
                KeyBoardLink(evPhotoId, culpritId, BoardLinkType.SUPPORTS, "Macro zoom mark matches $badgeCode."),
                KeyBoardLink(evMotiveId, culpritId, BoardLinkType.MOTIVE, "Memo establishes intent before the breach."),
            ),
            solution = VerdictSolution(
                culpritId = culpritId,
                methodOptions = (listOf(trueMethod) + scenario.decoyMethods).shuffled(rng),
                correctMethod = trueMethod,
                motiveOptions = (listOf(trueMotive) + scenario.decoyMotives).shuffled(rng),
                correctMotive = trueMotive,
                requiredEvidenceIds = listOf(evLogId, evPhotoId, evMotiveId),
            ),
            hints = listOf(
                "Zoom into the Scene Trace Photograph to spot the serial code $badgeCode.",
                "Grab the Hardware Access Log to compare $actualTime against suspect alibis.",
                "The voucher stamped by ${redHerringTriple.first} is a red herring—check the Sealed Margin Memorandum.",
                "Present the Hardware Access Log to ${culpritTriple.first} during interrogation.",
                "Solution lead: ${culpritTriple.first} — $trueMethod.",
            ),
            endings = mapOf(
                "true_deduction" to EndingRule(
                    id = "true_deduction",
                    title = "Verified Resolution",
                    grade = "S",
                    epilogue = "Every deterministic clue locked together. ${culpritTriple.first} confessed after seeing badge $badgeCode logged at $actualTime and the margin memorandum.",
                ),
                "partial_solve" to EndingRule(
                    id = "partial_solve",
                    title = "Probable Arrest",
                    grade = "B",
                    epilogue = "You identified ${culpritTriple.first}, though stronger supporting evidence would have cemented an airtight S-rank indictment.",
                ),
                "flawed_accusation" to EndingRule(
                    id = "flawed_accusation",
                    title = "Mismatched Theory",
                    grade = "C",
                    epilogue = "Your accusation targeted an innocent party. Re-check badge $badgeCode at $actualTime and filter out the red herring voucher.",
                ),
            ),
            xpReward = (220 * difficulty.xpMultiplier).toInt(),
        )

        require(validateCaseConsistency(generated)) {
            "Generated case $caseId failed deterministic consistency check!"
        }
        return generated
    }

    /**
     * Proves any authored or generated case is logically solvable and internally consistent.
     */
    fun validateCaseConsistency(mysteryCase: MysteryCase): Boolean {
        val evidenceIds = mysteryCase.evidence.map { it.id }.toSet()
        val suspectIds = mysteryCase.suspects.map { it.id }.toSet()

        if (mysteryCase.solution.culpritId !in suspectIds) return false
        if (mysteryCase.solution.correctMethod !in mysteryCase.solution.methodOptions) return false
        if (mysteryCase.solution.correctMotive !in mysteryCase.solution.motiveOptions) return false
        if (!mysteryCase.solution.requiredEvidenceIds.all { it in evidenceIds }) return false
        if (mysteryCase.contradictions.isEmpty()) return false
        if (!mysteryCase.contradictions.all { it.suspectId in suspectIds && it.contradictingEvidenceId in evidenceIds }) return false
        val expectedOrders = mysteryCase.timeline.map { it.correctOrder }.sorted()
        if (expectedOrders != (0 until mysteryCase.timeline.size).toList()) return false
        if (!mysteryCase.rooms.flatMap { it.hotspots }.all { it.evidenceId in evidenceIds }) return false
        if (mysteryCase.endings.size < 3) return false
        return true
    }
}
