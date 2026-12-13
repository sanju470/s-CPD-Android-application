package com.example.myapplication

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextClearance
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.clubs.ClubMembers
import com.example.myapplication.clubs.MembershipRole
import com.example.myapplication.clubs.properties.EventStat
import com.example.myapplication.events.properties.Event
import com.example.myapplication.events.properties.EventSession
import com.example.myapplication.events.properties.EventStats
import com.example.myapplication.events.properties.EventStatus
import com.example.myapplication.notifications.properties.ReminderRules
import com.example.myapplication.ui.calendar.CalendarPage
import com.example.myapplication.ui.club.committee.ClubMembersPage
import com.example.myapplication.ui.club.committee.ClubStatisticsPage
import com.example.myapplication.ui.events.club.EventStatisticsPage
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Calendar

/**
 * Person A UATs for the nice-to-have stories C12 (club members and committee), O1 (student calendar),
 * O2 (committee calendar) and O3 (club and event statistics), written against MDP build 4745745.
 * Screen tests use controlled data (evidence level: UI). Server-side rules and the Firebase loading done by
 * the ViewModels are not exercised; C12-05 is BLOCKED for that reason.
 */
@RunWith(AndroidJUnit4::class)
class PersonANiceToHaveUatTest {

    @get:Rule
    val composeRule = createComposeRule()

    // ---------- fixtures ----------

    private fun people(): List<ClubMembers> = listOf(
        ClubMembers("u1", "Alex Tan", "20619586", MembershipRole.COMMITTEE, "President", isPresident = true),
        ClubMembers("u2", "Bernice Song", "20595032", MembershipRole.COMMITTEE, "Treasurer"),
        ClubMembers("u3", "Lily Johnson", "20617074", MembershipRole.MEMBER),
        ClubMembers("u4", "Mary Lin", "20617075", MembershipRole.MEMBER)
    )

    /** Today at the given hour, so the event is in the month the calendar opens on. */
    private fun todayAt(hour: Int): Long {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, hour); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun eventOn(id: String, clubId: String, title: String, venue: String, start: Long, hours: Long = 2L): Event {
        val end = start + hours * PersonAUatTestHelpers.HOUR_MS
        return Event(
            id = id, clubId = clubId, title = title, startTime = start, endTime = end,
            sessions = listOf(EventSession(start, end)), venue = venue,
            targetParticipants = 10, capacity = 20, status = EventStatus.APPROVED
        )
    }

    private fun at(year: Int, month1to12: Int, day: Int): Long {
        val c = Calendar.getInstance()
        c.clear(); c.set(year, month1to12 - 1, day, 10, 0, 0)
        return c.timeInMillis
    }

    private fun exists(text: String): Boolean =
        composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()

    // ---------- C12: club members and committee ----------

    // UAT-C12-01: a committee member can view the committee list and switch to the members list
    @Test
    fun uat_C12_01_committeeMember_viewsCommitteeAndMembersLists() {
        composeRule.setContent { MyApplicationTheme { ClubMembersPage(people = people(), currentUid = "u2") } }
        composeRule.onNodeWithText("Alex Tan").assertExists()
        composeRule.onNodeWithText("Bernice Song").assertExists()
        composeRule.onNodeWithText("Member (2)").performClick()
        composeRule.onNodeWithText("Lily Johnson").assertExists()
        composeRule.onNodeWithText("Mary Lin").assertExists()
        assertTrue("Committee rows must not be listed under Members", !exists("Alex Tan"))
    }

    // UAT-C12-02: search finds people by name or student ID, and shows an empty state when nothing matches
    @Test
    fun uat_C12_02_search_byNameOrId_filtersList() {
        composeRule.setContent { MyApplicationTheme { ClubMembersPage(people = people(), currentUid = "u2") } }
        composeRule.onNode(hasSetTextAction()).performTextInput("Bernice")
        composeRule.onNodeWithText("Bernice Song").assertExists()
        assertTrue("Search by name must hide non-matching committee members", !exists("Alex Tan"))
        composeRule.onNode(hasSetTextAction()).performTextClearance()
        composeRule.onNode(hasSetTextAction()).performTextInput("20619586")
        composeRule.onNodeWithText("Alex Tan").assertExists()
        assertTrue("Search by student ID must hide non-matching committee members", !exists("Bernice Song"))
        composeRule.onNode(hasSetTextAction()).performTextClearance()
        composeRule.onNode(hasSetTextAction()).performTextInput("zzzz")
        composeRule.onNodeWithText("No one matches your search").assertExists()
    }

    // UAT-C12-03: the president sees the controls to add people and edit committee members
    @Test
    fun uat_C12_03_president_seesAddAndEditControls() {
        composeRule.setContent { MyApplicationTheme { ClubMembersPage(people = people(), currentUid = "u1") } }
        assertTrue("President must see Add", exists("Add"))
        assertTrue("President must see Edit on committee rows", exists("Edit"))
        composeRule.onNodeWithText("Member (2)").performClick()
        assertTrue("President must see Remove on member rows", exists("Remove"))
    }

    // UAT-C12-04: a committee member who is not the president can only look at the lists
    @Test
    fun uat_C12_04_nonPresident_seesNoAddEditOrRemove() {
        composeRule.setContent { MyApplicationTheme { ClubMembersPage(people = people(), currentUid = "u2") } }
        assertTrue("Non-president must not see Add", !exists("Add"))
        assertTrue("Non-president must not see Edit", !exists("Edit"))
        composeRule.onNodeWithText("Member (2)").performClick()
        assertTrue("Non-president must not see Remove", !exists("Remove"))
    }

    // UAT-C12-05: the server refuses member or club changes from anyone except the president
    @Test
    fun uat_C12_05_serverRefusesNonPresidentChanges() {
        PersonAUatTestHelpers.blocked(
            "no firestore.rules in the repository and no test Firebase project; president-only server enforcement " +
                "cannot be checked without writing to the shared production project"
        )
    }

    // ---------- O1 / O2: calendar ----------

    // UAT-O1-01: a student's signed-up event appears on the calendar under its date and opens its details
    @Test
    fun uat_O1_01_signedUpEvent_shownOnCalendar_andOpensDetails() {
        val event = eventOn("o1", "club_css", "Robotics Workshop", "Block F Hall", todayAt(12))
        composeRule.setContent { MyApplicationTheme { CalendarPage(events = listOf(event)) } }
        composeRule.onNodeWithText("Robotics Workshop").assertExists().performClick()
        composeRule.onNodeWithText("Venue: Block F Hall").assertExists()
    }

    // UAT-O1-02: a calendar event that is about to start produces a notification
    @Test
    fun uat_O1_02_eventAboutToStart_hasNotification() {
        val now = System.currentTimeMillis()
        val event = PersonAUatTestHelpers.futureEvent(id = "o1_notify", startOffsetHours = 24L, now = now)
        val reminders = ReminderRules.reminders(event, now)
        assertTrue(
            "O1 requires a notification when the event is about to start; reminders scheduled: " + reminders.size,
            reminders.any { r -> r.atMillis in (event.startTime - 2 * PersonAUatTestHelpers.HOUR_MS)..event.startTime }
        )
    }

    // UAT-O2-01: a committee member sees each of the club's events as a line under its date
    @Test
    fun uat_O2_01_clubEvents_shownOnCalendar() {
        val a = eventOn("o2a", "club_css", "Code Jam", "Lab 2", todayAt(9), 1)
        val b = eventOn("o2b", "club_css", "AI Talk", "Lecture Hall", todayAt(15), 1)
        composeRule.setContent { MyApplicationTheme { CalendarPage(events = listOf(a, b)) } }
        composeRule.onNodeWithText("Code Jam").assertExists()
        composeRule.onNodeWithText("AI Talk").assertExists().performClick()
        composeRule.onNodeWithText("Venue: Lecture Hall").assertExists()
    }

    // ---------- O3: statistics ----------

    // UAT-O3-01: club statistics show the club's overall total and the number of events in the chosen month
    @Test
    fun uat_O3_01_clubStatistics_showTotalAndMonthCount() {
        val stats = listOf(
            EventStat(eventOn("s1", "club_css", "Nov Event 1", "Hall", at(2026, 11, 3)), 12, 8),
            EventStat(eventOn("s2", "club_css", "Nov Event 2", "Hall", at(2026, 11, 20)), 6, 2),
            EventStat(eventOn("s3", "club_css", "Mar Event", "Hall", at(2026, 3, 10)), 9, 5)
        )
        composeRule.setContent { MyApplicationTheme { ClubStatisticsPage(stats = stats, startYear = 2026, startMonth = 11) } }
        composeRule.onNodeWithText("Total events").assertExists()     // overall
        composeRule.onNodeWithText("Total Events").assertExists()     // chosen month
        assertTrue("Overall total 3 must be shown", exists("3"))
        assertTrue("November count 2 must be shown", exists("2"))
    }

    // UAT-O3-02: club statistics show the number of events per year
    @Test
    fun uat_O3_02_clubStatistics_showEventsPerYear() {
        val stats = listOf(
            EventStat(eventOn("y1", "club_css", "Event A", "Hall", at(2026, 11, 3)), 12, 8),
            EventStat(eventOn("y2", "club_css", "Event B", "Hall", at(2026, 3, 10)), 9, 5),
            EventStat(eventOn("y3", "club_css", "Event C", "Hall", at(2025, 5, 10)), 4, 1)
        )
        composeRule.setContent { MyApplicationTheme { ClubStatisticsPage(stats = stats, startYear = 2026, startMonth = 11) } }
        // Month section and year section should each show a count of events (2026 has 2 events here)
        val countRows = composeRule.onAllNodesWithText("Total Events").fetchSemanticsNodes().size
        assertTrue(
            "O3 requires the number of events per year; the year section shows no event count " +
                "(found $countRows 'Total Events' row(s), expected one for the month and one for the year)",
            countRows >= 2
        )
    }

    // UAT-O3-03: an event's statistics show its views, sign-ups and participants
    @Test
    fun uat_O3_03_eventStatistics_showViewsSignUpsParticipants() {
        val stats = EventStats(
            signUps = 15, memberSignUpPercent = 60, nonMemberSignUpPercent = 40, signUpsByCourse = mapOf("CS" to 15),
            participants = 12, targetParticipants = 20, memberParticipantPercent = 50, nonMemberParticipantPercent = 50,
            participantsByCourse = mapOf("CS" to 12), signUpsParticipatedPercent = 80, targetReachedPercent = 60,
            averageCheckIn = "10:05", averageCheckOut = "11:55"
        )
        composeRule.setContent { MyApplicationTheme { EventStatisticsPage(eventTitle = "Robotics Workshop", views = 42, stats = stats) } }
        composeRule.onNodeWithText("Views").assertExists()
        composeRule.onNodeWithText("42").assertExists()
        composeRule.onNodeWithText("Number of Sign Ups").assertExists()
        composeRule.onNodeWithText("15").assertExists()
        composeRule.onNodeWithText("Number of Participants").assertExists()
        composeRule.onNodeWithText("12").assertExists()
    }
}
