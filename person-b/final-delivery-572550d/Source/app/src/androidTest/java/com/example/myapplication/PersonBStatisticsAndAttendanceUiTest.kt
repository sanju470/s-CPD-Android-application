package com.example.myapplication

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.myapplication.events.properties.SignUps
import com.example.myapplication.events.EventStatistics
import com.example.myapplication.events.properties.Event
import com.example.myapplication.events.properties.EventStatus
import com.example.myapplication.events.properties.Participants
import com.example.myapplication.clubs.ClubStatistics
import com.example.myapplication.ui.club.committee.ClubStatisticsPage
import com.example.myapplication.clubs.properties.EventStat
import com.example.myapplication.ui.events.club.ParticipantsPage
import com.example.myapplication.ui.events.club.EventStatisticsPage
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.util.Calendar

/**
 * Real statistics/editor UI exercised with controlled input data and callbacks.
 * This does not verify Firestore persistence, QR verification, or point awards.
 * O3/C7 full journeys remain separate from this component/integration coverage.
 */
class PersonBStatisticsAndAttendanceUiTest {
    @get:Rule val compose = createComposeRule()

    private fun time(month: Int, day: Int): Long = Calendar.getInstance().apply {
        clear()
        set(2026, month - 1, day, 10, 0, 0)
    }.timeInMillis

    private fun event(id: String, month: Int, day: Int) = Event(
        id = id, title = "QA event $id", clubId = "qa-club",
        startTime = time(month, day), endTime = time(month, day) + 3_600_000L,
        status = EventStatus.APPROVED, targetParticipants = 6
    )

    private fun people(): List<SignUps> = (1..5).map { n ->
        SignUps(
            uid = "qa-student-$n", name = "QA Student $n", studentId = "QA00$n",
            course = "Computer Science", isClubMember = n <= 2, attended = n <= 3,
            checkIn = if (n <= 3) time(12, 1) else null,
            checkOut = if (n <= 3) time(12, 1) + 1_500_000L else null
        )
    }

    private fun assertStat(label: String, expected: String) {
        compose.onAllNodesWithText(label)[0].performScrollTo().assertIsDisplayed()
        assertTrue(
            "Expected statistics row '$label' to show '$expected'",
            compose.onAllNodes(hasText(expected) and hasAnySibling(hasText(label)))
                .fetchSemanticsNodes().isNotEmpty()
        )
    }

    // UI-PB-O3-01: literal expected values are independent of the production summary.
    @Test fun eventStatistics_showsViewsSignupsAndActualParticipants() {
        val stats = EventStatistics.summarize(people(), 6)
        compose.setContent {
            MyApplicationTheme { EventStatisticsPage("QA Event", views = 12, stats = stats) }
        }
        assertStat("Views", "12")
        assertStat("Number of Sign Ups", "5")
        assertStat("Number of Participants", "3")
        assertStat("% of Sign Ups Participated", "60%")
    }

    // UI-PB-O3-02: empty data must be readable and must not produce NaN percentages.
    @Test fun eventStatistics_emptyDataShowsZeroCounts() {
        val stats = EventStatistics.summarize(emptyList(), 0)
        compose.setContent {
            MyApplicationTheme { EventStatisticsPage("Empty QA Event", views = 0, stats = stats) }
        }
        assertStat("Views", "0")
        assertStat("Number of Sign Ups", "0")
        assertStat("Number of Participants", "0")
        compose.onAllNodesWithText("NaN", substring = true).assertCountEquals(0)
    }

    // UI-PB-O3-03: exercise the month control, not just a static chart render.
    @Test fun clubStatistics_monthNavigationChangesEventCount() {
        val stats = listOf(
            EventStat(event("nov-a", 11, 10), 2, 1),
            EventStat(event("nov-b", 11, 20), 3, 2),
            EventStat(event("dec-a", 12, 1), 4, 2)
        )
        compose.setContent {
            MyApplicationTheme { ClubStatisticsPage(stats, startYear = 2026, startMonth = 11) }
        }
        compose.onNodeWithText("November 2026").assertIsDisplayed()
        assertStat("Total Events", "2")
        compose.onNodeWithText(">").performClick()
        compose.onNodeWithText("December 2026").assertIsDisplayed()
        assertStat("Total Events", "1")
    }

    // UI-PB-O3-04: expose a possible signup-versus-attendance metric mismatch.
    @Test fun clubStatistics_countsAttendedStudentsRatherThanEverySignup() {
        val e = event("attendance-count", 12, 1)
        val participations = people().map { p ->
            Participants(uid = p.uid, eventId = e.id, attended = p.attended)
        }
        val stats = ClubStatistics.buildEventStats(
            listOf(e), participations, setOf("qa-student-1", "qa-student-2"), time(12, 7)
        )
        compose.setContent {
            MyApplicationTheme { ClubStatisticsPage(stats, startYear = 2026, startMonth = 12) }
        }
        // There is one event, with 5 bookings but only 3 attended flags.
        assertStat("Average number of participants", "3")
    }

    private fun showAttendanceEditor(onSave: (SignUps, String, String, (Boolean, String?) -> Unit) -> Unit) {
        val person = people().first().copy(checkOut = null)
        compose.setContent {
            MyApplicationTheme {
                ParticipantsPage("QA Event", listOf(person), onSaveTimes = onSave)
            }
        }
        compose.onNodeWithText("Participants (1)").performClick()
        compose.onNodeWithText("Edit").performClick()
        compose.onNode(hasSetTextAction() and hasText("Check out"))
            .performTextReplacement("2026-12-01 10:25")
    }

    // UI-PB-C7-01: verifies payload/callback and dialog state only, not a saved record.
    @Test fun attendanceEditor_forwardsCheckoutAndClosesAfterSuccessfulCallback() {
        var capturedUid: String? = null
        var capturedCheckout: String? = null
        showAttendanceEditor { person, _, checkout, done ->
            capturedUid = person.uid
            capturedCheckout = checkout
            done(true, null)
        }
        compose.onNodeWithText("Save").performClick()
        compose.runOnIdle {
            assertEquals("qa-student-1", capturedUid)
            assertEquals("2026-12-01 10:25", capturedCheckout)
        }
        compose.onNodeWithText("Save").assertDoesNotExist()
    }

    // UI-PB-C7-02: save failure remains visible and does not dismiss the edit dialog.
    @Test fun attendanceEditor_keepsDialogAndExplainsRejectedSave() {
        showAttendanceEditor { _, _, _, done -> done(false, "QA save rejected") }
        compose.onNodeWithText("Save").performClick()
        compose.onNodeWithText("QA save rejected").assertIsDisplayed()
        compose.onNodeWithText("Save").assertIsDisplayed()
        compose.onNodeWithText("Check out").assertIsDisplayed()
    }
}
