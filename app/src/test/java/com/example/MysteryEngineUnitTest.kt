package com.example

import com.example.game.data.CaseVault
import com.example.game.data.DeterministicCaseGenerator
import com.example.game.logic.MysteryEngine
import com.example.game.model.BoardLinkType
import com.example.game.model.DifficultyTier
import com.example.game.model.VerdictSubmission
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MysteryEngineUnitTest {

    @Test
    fun allThreeStoryCasesAreLogicallyConsistentAndSolvable() {
        assertEquals(3, CaseVault.storyCases.size)
        CaseVault.storyCases.forEach { storyCase ->
            assertTrue(
                "Story case ${storyCase.id} failed consistency validation",
                DeterministicCaseGenerator.validateCaseConsistency(storyCase),
            )
            // Verify every suspect's dialogue choices point to valid nodes
            storyCase.suspects.forEach { suspect ->
                assertNotNull("Missing start node for ${suspect.name}", suspect.nodes[suspect.startNodeId])
                suspect.nodes.values.forEach { node ->
                    node.choices.forEach { choice ->
                        assertNotNull(
                            "Broken branch ${choice.nextNodeId} in ${suspect.name}",
                            suspect.nodes[choice.nextNodeId],
                        )
                    }
                }
            }
        }
    }

    @Test
    fun contradictionDetectionWorksAcrossAllStoryCases() {
        CaseVault.storyCases.forEach { mc ->
            mc.contradictions.forEach { rule ->
                val suspect = mc.suspects.first { it.id == rule.suspectId }
                val (reaction, contradiction) = MysteryEngine.evaluateEvidencePresentation(
                    mysteryCase = mc,
                    suspect = suspect,
                    evidenceId = rule.contradictingEvidenceId,
                    recordedStatementIds = setOf(rule.statementId),
                )
                assertNotNull("Expected reaction for ${rule.id}", reaction)
                assertNotNull("Expected contradiction for ${rule.id}", contradiction)
                assertEquals(rule.id, contradiction?.id)
            }
        }
    }

    @Test
    fun verdictEvaluationProducesAllThreeEndings() {
        val c1 = CaseVault.storyCases[0]
        val sEval = MysteryEngine.evaluateVerdict(
            mysteryCase = c1,
            submission = VerdictSubmission(
                culpritId = c1.solution.culpritId,
                method = c1.solution.correctMethod,
                motive = c1.solution.correctMotive,
                proofEvidenceIds = c1.solution.requiredEvidenceIds.toSet(),
            ),
            difficulty = DifficultyTier.INVESTIGATOR,
            contradictionsExposedCount = 2,
            timelineMatches = c1.timeline.size,
            matchedLinksCount = c1.keyLinks.size,
            hintsUsed = 0,
        )
        assertEquals("true_deduction", sEval.ending.id)
        assertEquals(100, sEval.accuracyPercent)
        assertTrue(sEval.culpritCorrect && sEval.methodCorrect && sEval.motiveCorrect)

        val partialEval = MysteryEngine.evaluateVerdict(
            mysteryCase = c1,
            submission = VerdictSubmission(
                culpritId = c1.solution.culpritId,
                method = "Wrong method",
                motive = "Wrong motive",
                proofEvidenceIds = emptySet(),
            ),
            difficulty = DifficultyTier.ROOKIE,
            contradictionsExposedCount = 0,
            timelineMatches = 0,
            matchedLinksCount = 0,
            hintsUsed = 1,
        )
        assertEquals("partial_solve", partialEval.ending.id)

        val failEval = MysteryEngine.evaluateVerdict(
            mysteryCase = c1,
            submission = VerdictSubmission(
                culpritId = "s1_clara",
                method = c1.solution.correctMethod,
                motive = c1.solution.correctMotive,
                proofEvidenceIds = emptySet(),
            ),
            difficulty = DifficultyTier.ROOKIE,
            contradictionsExposedCount = 0,
            timelineMatches = 0,
            matchedLinksCount = 0,
            hintsUsed = 0,
        )
        assertEquals("flawed_accusation", failEval.ending.id)
        assertFalse(failEval.culpritCorrect)
    }

    @Test
    fun timelineAndBoardLinkValidationWorkAccurately() {
        val c2 = CaseVault.storyCases[1]
        val exactOrder = c2.timeline.sortedBy { it.correctOrder }.map { it.id }
        val (matches, total) = MysteryEngine.evaluateTimelineAccuracy(c2, exactOrder)
        assertEquals(total, matches)

        val reversed = exactOrder.reversed()
        val (badMatches, _) = MysteryEngine.evaluateTimelineAccuracy(c2, reversed)
        assertTrue(badMatches < total)

        val key = c2.keyLinks.first()
        assertTrue(MysteryEngine.validateBoardLink(c2, key.fromId, key.toId, key.expectedType))
        assertTrue(MysteryEngine.validateBoardLink(c2, key.toId, key.fromId, key.expectedType))
        assertFalse(MysteryEngine.validateBoardLink(c2, key.fromId, key.toId, BoardLinkType.SUPPORTS.takeIf { it != key.expectedType } ?: BoardLinkType.MOTIVE))
    }

    @Test
    fun deterministicCaseRefreshIsRepeatableAndSolvable() {
        val packA = DeterministicCaseGenerator.generateRefreshedPack(packGeneration = 1, count = 3)
        val packB = DeterministicCaseGenerator.generateRefreshedPack(packGeneration = 1, count = 3)
        val packGen2 = DeterministicCaseGenerator.generateRefreshedPack(packGeneration = 2, count = 3)

        assertEquals(packA.map { it.id }, packB.map { it.id })
        assertEquals(packA.map { it.title }, packB.map { it.title })
        assertEquals(packA.map { it.solution.culpritId }, packB.map { it.solution.culpritId })
        assertTrue("Pack 2 should differ from Pack 1", packA.map { it.title } != packGen2.map { it.title })

        (packA + packGen2).forEach { generated ->
            assertTrue("Generated ${generated.id} must validate cleanly", DeterministicCaseGenerator.validateCaseConsistency(generated))
            // Confirm culprit contradiction triggers cleanly
            val rule = generated.contradictions.first()
            val suspect = generated.suspects.first { it.id == rule.suspectId }
            val (_, found) = MysteryEngine.evaluateEvidencePresentation(
                generated,
                suspect,
                rule.contradictingEvidenceId,
                setOf(rule.statementId),
            )
            assertNotNull("Generated contradiction should trigger", found)
        }
    }

    @Test
    fun labPuzzlesMasterMindStagesAndHintsAreValid() {
        CaseVault.labPuzzles.forEach { puzzle ->
            assertTrue(puzzle.correctOptionIndex in puzzle.options.indices)
        }
        CaseVault.masterMindStages.forEach { stage ->
            assertTrue(stage.correctIndex in stage.choices.indices)
        }
        val c1 = CaseVault.storyCases.first()
        assertNotNull(MysteryEngine.getNextHint(c1, DifficultyTier.MASTER_DETECTIVE, 0))
        assertNull(MysteryEngine.getNextHint(c1, DifficultyTier.MASTER_DETECTIVE, 1))
    }
}
