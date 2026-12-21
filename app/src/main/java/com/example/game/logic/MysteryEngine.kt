package com.example.game.logic

import com.example.game.model.BoardLinkType
import com.example.game.model.ContradictionRule
import com.example.game.model.DifficultyTier
import com.example.game.model.EvidenceReaction
import com.example.game.model.MysteryCase
import com.example.game.model.SuspectProfile
import com.example.game.model.VerdictEvaluation
import com.example.game.model.VerdictSubmission
import kotlin.math.roundToInt

/**
 * Pure rule-based mystery evaluation engine (zero AI, zero randomness).
 */
object MysteryEngine {

    fun evaluateEvidencePresentation(
        mysteryCase: MysteryCase,
        suspect: SuspectProfile,
        evidenceId: String,
        recordedStatementIds: Set<String>,
    ): Pair<EvidenceReaction?, ContradictionRule?> {
        // Prefer reaction that matches both evidence AND an exposed statement contradiction
        val exact = suspect.evidenceReactions.firstOrNull { reaction ->
            reaction.evidenceId == evidenceId &&
                (reaction.requiresStatementId == null || reaction.requiresStatementId in recordedStatementIds)
        }
        val fallbackByEvidence = exact ?: suspect.evidenceReactions.firstOrNull { it.evidenceId == evidenceId }
        val contradiction = fallbackByEvidence?.exposesContradictionId?.let { cId ->
            mysteryCase.contradictions.firstOrNull { it.id == cId }
        }
        return fallbackByEvidence to contradiction
    }

    fun evaluateTimelineAccuracy(
        mysteryCase: MysteryCase,
        orderedEventIds: List<String>,
    ): Pair<Int, Int> {
        val correctOrder = mysteryCase.timeline.sortedBy { it.correctOrder }.map { it.id }
        val matches = correctOrder.indices.count { idx ->
            orderedEventIds.getOrNull(idx) == correctOrder[idx]
        }
        return matches to correctOrder.size
    }

    fun validateBoardLink(
        mysteryCase: MysteryCase,
        fromId: String,
        toId: String,
        type: BoardLinkType,
    ): Boolean {
        return mysteryCase.keyLinks.any { key ->
            ((key.fromId == fromId && key.toId == toId) || (key.fromId == toId && key.toId == fromId)) &&
                key.expectedType == type
        }
    }

    fun countMatchedKeyLinks(
        mysteryCase: MysteryCase,
        links: List<Triple<String, String, BoardLinkType>>,
    ): Int {
        return mysteryCase.keyLinks.count { key ->
            links.any { (a, b, type) ->
                ((key.fromId == a && key.toId == b) || (key.fromId == b && key.toId == a)) &&
                    key.expectedType == type
            }
        }
    }

    fun getNextHint(
        mysteryCase: MysteryCase,
        difficulty: DifficultyTier,
        hintsUsed: Int,
    ): String? {
        if (hintsUsed >= difficulty.maxHints) return null
        return mysteryCase.hints.getOrNull(hintsUsed) ?: mysteryCase.hints.lastOrNull()
    }

    fun evaluateVerdict(
        mysteryCase: MysteryCase,
        submission: VerdictSubmission,
        difficulty: DifficultyTier,
        contradictionsExposedCount: Int,
        timelineMatches: Int,
        matchedLinksCount: Int,
        hintsUsed: Int,
    ): VerdictEvaluation {
        val solution = mysteryCase.solution
        val culpritCorrect = submission.culpritId == solution.culpritId
        val methodCorrect = submission.method == solution.correctMethod
        val motiveCorrect = submission.motive == solution.correctMotive
        val requiredSet = solution.requiredEvidenceIds.toSet()
        val matchedProofCount = submission.proofEvidenceIds.count { it in requiredSet }
        val redHerringPenalty = submission.proofEvidenceIds.count { id ->
            mysteryCase.evidence.firstOrNull { it.id == id }?.isRedHerring == true
        } * 8

        val baseAccuracy = buildList {
            add(if (culpritCorrect) 40 else 0)
            add(if (methodCorrect) 20 else 0)
            add(if (motiveCorrect) 20 else 0)
            val proofRatio = if (requiredSet.isEmpty()) 1f else matchedProofCount.toFloat() / requiredSet.size
            add((proofRatio * 20f).roundToInt())
        }.sum()
        val accuracyPercent = (baseAccuracy - redHerringPenalty).coerceIn(0, 100)

        val deductionQuality = (
            (accuracyPercent * 0.65f) +
                (contradictionsExposedCount * 9f) +
                (matchedLinksCount * 6f) +
                (if (timelineMatches == mysteryCase.timeline.size && mysteryCase.timeline.isNotEmpty()) 10f else timelineMatches * 1.5f) -
                (hintsUsed * 4f)
            ).roundToInt().coerceIn(0, 100)

        val endingKey = when {
            culpritCorrect && methodCorrect && motiveCorrect && matchedProofCount >= requiredSet.size.coerceAtMost(2) ->
                "true_deduction"
            culpritCorrect -> "partial_solve"
            else -> "flawed_accusation"
        }
        val ending = mysteryCase.endings[endingKey] ?: mysteryCase.endings.values.first()

        val rawXp = when (endingKey) {
            "true_deduction" -> mysteryCase.xpReward
            "partial_solve" -> (mysteryCase.xpReward * 0.62f).roundToInt()
            else -> (mysteryCase.xpReward * 0.18f).roundToInt()
        }
        val hintPenalty = hintsUsed * 12
        val xpEarned = ((rawXp * difficulty.xpMultiplier).roundToInt() - hintPenalty).coerceAtLeast(35)

        val feedback = buildList {
            add(if (culpritCorrect) "Culprit match verified." else "Culprit selection does not fit the hardware logs.")
            add(if (methodCorrect) "Breach method confirmed." else "Re-examine how physical access bypassed alarms.")
            add(if (motiveCorrect) "Primary motive established." else "Check sealed documents for the true incentive.")
            add("Core proof matched: $matchedProofCount / ${requiredSet.size}")
            if (redHerringPenalty > 0) add("Note: Included a red herring clue (-$redHerringPenalty% precision).")
            if (contradictionsExposedCount > 0) add("Interrogation contradictions exposed: $contradictionsExposedCount.")
        }

        return VerdictEvaluation(
            ending = ending,
            culpritCorrect = culpritCorrect,
            methodCorrect = methodCorrect,
            motiveCorrect = motiveCorrect,
            matchedProofCount = matchedProofCount,
            requiredProofCount = requiredSet.size,
            accuracyPercent = accuracyPercent,
            deductionQuality = deductionQuality,
            xpEarned = xpEarned,
            feedbackLines = feedback,
        )
    }
}
