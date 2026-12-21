package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.BoardLinkEntity
import com.example.data.local.BoardNodeEntity
import com.example.data.local.MindHunterDatabase
import com.example.data.local.MindHunterRepository
import com.example.data.local.SettingsDataStore
import com.example.game.data.CaseVault
import com.example.game.model.BoardLinkType
import com.example.game.model.DifficultyTier
import com.example.game.model.GameMode
import com.example.game.model.VerdictSubmission
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun appNameMatchesMindHunter() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Mind Hunter", context.getString(R.string.app_name))
    }

    @Test
    fun offlineRoomPersistenceSavesAcrossReopenAndReset() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = context.getDatabasePath("test_mind_hunter_persist.db")
        if (dbFile.exists()) dbFile.delete()

        val db1 = Room.databaseBuilder(context, MindHunterDatabase::class.java, dbFile.name)
            .allowMainThreadQueries()
            .build()
        val settings = SettingsDataStore(context)
        val repo1 = MindHunterRepository(db1.dao(), settings)

        repo1.ensureInitialized()
        val c1 = CaseVault.storyCases.first()
        repo1.discoverEvidence(c1.id, "ev1_log", 0.42f, 0.55f)
        repo1.saveBoardNodePosition(c1.id, "ev1_log", "EVIDENCE", 0.66f, 0.72f)
        val matched = repo1.saveBoardLink(c1, "s1_elena", "ev1_log", BoardLinkType.CONTRADICTS)
        assertTrue("Key contradiction link should validate true", matched)
        repo1.addNote(c1.id, "ev1_log", "Badge Check", "EV-04 logged at 22:14.")

        repo1.saveVerdict(
            mysteryCase = c1,
            submission = VerdictSubmission(
                culpritId = c1.solution.culpritId,
                method = c1.solution.correctMethod,
                motive = c1.solution.correctMotive,
                proofEvidenceIds = c1.solution.requiredEvidenceIds.toSet(),
            ),
            difficulty = DifficultyTier.ROOKIE,
            contradictionsExposedCount = 1,
            timelineMatches = c1.timeline.size,
            matchedLinksCount = 1,
            hintsUsed = 0,
        )
        val xpBeforeClose = db1.dao().getProfileOnce()!!.xp
        assertTrue("XP should increase after discovering clue and solving case", xpBeforeClose >= 250)
        db1.close()

        // Reopen DB to simulate app close and reopen
        val db2 = Room.databaseBuilder(context, MindHunterDatabase::class.java, dbFile.name)
            .allowMainThreadQueries()
            .build()
        val repo2 = MindHunterRepository(db2.dao(), settings)

        val restoredProfile = db2.dao().getProfileOnce()!!
        assertEquals(xpBeforeClose, restoredProfile.xp)
        assertEquals(1, restoredProfile.casesSolvedTotal)

        val restoredNodes = db2.dao().observeAllBoardNodes().first()
        val movedNode = restoredNodes.first { it.caseId == c1.id && it.nodeId == "ev1_log" }
        assertEquals(0.66f, movedNode.normX, 0.001f)

        val restoredLinks = db2.dao().observeAllBoardLinks().first()
        assertTrue(restoredLinks.any { it.caseId == c1.id && it.isValidatedMatch })

        val restoredNotes = db2.dao().observeAllNotes().first()
        assertTrue(restoredNotes.any { it.title == "Badge Check" })

        // Verify refresh case pack generates 3 solvable persisted cases
        val refreshed = repo2.refreshCasePack()
        assertEquals(3, refreshed.size)
        assertEquals(3, db2.dao().observeGeneratedCases().first().size)

        // Verify reset clears progress cleanly
        repo2.resetAllProgress()
        val postReset = db2.dao().getProfileOnce()!!
        assertEquals(0, postReset.xp)
        assertEquals(0, postReset.casesSolvedTotal)
        assertEquals(0, postReset.refreshGeneration)
        db2.close()
        dbFile.delete()
    }
}
