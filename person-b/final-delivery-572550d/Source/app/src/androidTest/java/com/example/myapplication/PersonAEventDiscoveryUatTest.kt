package com.example.myapplication

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEditable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.events.properties.EventRules
import com.example.myapplication.events.properties.Event
import com.example.myapplication.events.properties.EventStatus
import com.example.myapplication.ui.events.student.DiscoverPage
import com.example.myapplication.ui.events.component.SeeAllEventsPage
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * COMP3033 SQA CW2 - Person A: S2 Event discovery and filtering (Rev 3, 10 Dec 2026).
 * Evidence level: UI component with fake events (no login, no Firestore).
 *
 * S2-04 and S2-05 are written as the user story expects (TDD style). They FAIL on the current build
 * because the filter panel in SeeAllEventsPage.kt has no date or points filter (DEF-03).
 * Do not weaken them to pass.
 */
@RunWith(AndroidJUnit4::class)
class PersonAEventDiscoveryUatTest {

    @get:Rule
    val rule = createComposeRule()

    private fun twoEvents(now: Long) = listOf(
        PersonAUatTestHelpers.futureEvent(id = "e1", clubId = "club_css", title = "Robotics Workshop", now = now),
        PersonAUatTestHelpers.futureEvent(
            id = "e2", clubId = "club_music", title = "Acoustic Night",
            venue = "Music Room", description = "Live acoustic music evening.", now = now
        )
    )

    private fun showSeeAll(events: List<Event>) {
        rule.setContent {
            MyApplicationTheme {
                SeeAllEventsPage(
                    title = "All Events",
                    events = events,
                    filter = { EventRules.isApproved(it) },
                    clubs = PersonAUatTestHelpers.sampleClubs,
                    posters = emptyMap(),
                    joinedClubIds = emptySet()
                )
            }
        }
    }

    private fun exists(text: String) =
        rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()

    private fun existsIgnoreCase(text: String) =
        rule.onAllNodes(hasText(text, substring = true, ignoreCase = true)).fetchSemanticsNodes().isNotEmpty()

    // UAT-S2-01: only approved events are shown on Discover
    @Test
    fun uat_S2_01_onlyApprovedEventsAreVisibleOnDiscover() {
        val now = System.currentTimeMillis()
        val mixedEvents = listOf(
            PersonAUatTestHelpers.futureEvent(id = "e1", title = "Approved Robotics", status = EventStatus.APPROVED, now = now),
            PersonAUatTestHelpers.futureEvent(id = "e2", title = "Pending Hackathon", status = EventStatus.PENDING, now = now),
            PersonAUatTestHelpers.futureEvent(id = "e3", title = "Rejected Gala", status = EventStatus.REJECTED, now = now),
            PersonAUatTestHelpers.futureEvent(id = "e4", title = "Draft Meetup", status = EventStatus.DRAFT, now = now),
            PersonAUatTestHelpers.futureEvent(id = "e5", title = "Cancelled Talk", status = EventStatus.CANCELLED, now = now)
        )
        rule.setContent {
            MyApplicationTheme {
                DiscoverPage(events = mixedEvents, clubs = PersonAUatTestHelpers.sampleClubs, posters = emptyMap(), now = now)
            }
        }
        assertTrue("Approved event must be listed", exists("Approved Robotics"))
        rule.onNodeWithText("Pending Hackathon").assertDoesNotExist()
        rule.onNodeWithText("Rejected Gala").assertDoesNotExist()
        rule.onNodeWithText("Draft Meetup").assertDoesNotExist()
        rule.onNodeWithText("Cancelled Talk").assertDoesNotExist()
    }

    // UAT-S2-02: search by event name, case-insensitive
    @Test
    fun uat_S2_02_filterByEventName_matchesCaseInsensitive() {
        showSeeAll(twoEvents(System.currentTimeMillis()))
        assertTrue("Pre-condition: both events listed", exists("Robotics Workshop") && exists("Acoustic Night"))

        rule.onAllNodes(isEditable())[0].performTextInput("robotics")

        rule.onNodeWithText("Robotics Workshop").assertIsDisplayed()
        rule.onNodeWithText("Acoustic Night").assertDoesNotExist()
    }

    // UAT-S2-03: filter by club
    @Test
    fun uat_S2_03_filterByClub_showsOnlySelectedClubEvents() {
        showSeeAll(twoEvents(System.currentTimeMillis()))
        assertTrue("Pre-condition: both events listed", exists("Robotics Workshop") && exists("Acoustic Night"))

        rule.onNodeWithContentDescription("Filter").performClick()
        // The club name is on the event card AND in the filter panel; the panel checkbox is the last one
        rule.onAllNodesWithText("Computer Science Society").onLast().performClick()
        rule.onNodeWithContentDescription("Filter").performClick()

        rule.onNodeWithText("Robotics Workshop").assertIsDisplayed()
        rule.onNodeWithText("Acoustic Night").assertDoesNotExist()
    }

    // UAT-S2-04: filter by date (expected to FAIL: no date filter exists - DEF-03)
    @Test
    fun uat_S2_04_filterByDate_controlIsAvailable() {
        showSeeAll(twoEvents(System.currentTimeMillis()))
        rule.onNodeWithContentDescription("Filter").performClick()
        assertTrue(
            "DEF-03: S2 requires a date filter, but the filter panel offers no date option",
            existsIgnoreCase("date")
        )
    }

    // UAT-S2-05: filter by points (expected to FAIL: no points filter exists - DEF-03)
    @Test
    fun uat_S2_05_filterByPoints_controlIsAvailable() {
        showSeeAll(twoEvents(System.currentTimeMillis()))
        rule.onNodeWithContentDescription("Filter").performClick()
        assertTrue(
            "DEF-03: S2 requires a points filter, but the filter panel offers no points option",
            existsIgnoreCase("points")
        )
    }

    // UAT-S2-06: a search with no match shows the empty state
    @Test
    fun uat_S2_06_noMatchingSearch_showsEmptyState() {
        showSeeAll(listOf(PersonAUatTestHelpers.futureEvent(id = "e1", title = "Robotics Workshop", now = System.currentTimeMillis())))
        assertTrue("Pre-condition: event listed", exists("Robotics Workshop"))

        rule.onAllNodes(isEditable())[0].performTextInput("NonExistentEventXYZ999")

        rule.onNodeWithText("No events found").assertIsDisplayed()
        rule.onNodeWithText("Robotics Workshop").assertDoesNotExist()
    }
}
