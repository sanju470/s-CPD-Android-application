package com.example.myapplication

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isEditable
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.myapplication.events.EventRules
import com.example.myapplication.events.properties.EventStatus
import com.example.myapplication.ui.events.DiscoverPage
import com.example.myapplication.ui.events.SeeAllEventsPage
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * COMP3033 SQA CW2 — Person A (Batch C: Event Discovery)
 * Requirements covered: S2 (approved-only visibility, name search, club filter, empty state).
 *
 * Note (DEF-03): Date filter (UAT-S2-04) and points filter (UAT-S2-05) are absent from
 * SeeAllEventsPage.kt and are reported in 06-person-a-failure-reports.md.
 */
@RunWith(AndroidJUnit4::class)
class PersonAEventDiscoveryUatTest {

    @get:Rule
    val composeTestRule = createComposeRule()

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

        composeTestRule.setContent {
            MyApplicationTheme {
                DiscoverPage(
                    events = mixedEvents,
                    clubs = PersonAUatTestHelpers.sampleClubs,
                    posters = emptyMap(),
                    now = now
                )
            }
        }

        // Approved event appears in at least one Discover section; non-approved events must not exist
        assertTrue(
            composeTestRule.onAllNodesWithText("Approved Robotics").fetchSemanticsNodes().isNotEmpty()
        )
        composeTestRule.onNodeWithText("Pending Hackathon").assertDoesNotExist()
        composeTestRule.onNodeWithText("Rejected Gala").assertDoesNotExist()
        composeTestRule.onNodeWithText("Draft Meetup").assertDoesNotExist()
        composeTestRule.onNodeWithText("Cancelled Talk").assertDoesNotExist()
    }

    @Test
    fun uat_S2_02_filterByEventName_matchesCaseInsensitive() {
        val now = System.currentTimeMillis()
        val events = listOf(
            PersonAUatTestHelpers.futureEvent(id = "e1", clubId = "club_css", title = "Robotics Workshop", now = now),
            PersonAUatTestHelpers.futureEvent(id = "e2", clubId = "club_music", title = "Acoustic Night", description = "An evening of acoustic music", now = now)
        )

        composeTestRule.setContent {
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

        composeTestRule.onAllNodes(isEditable())[0].performTextInput("robotics")

        composeTestRule.onNodeWithText("Robotics Workshop").assertIsDisplayed()
        composeTestRule.onNodeWithText("Acoustic Night").assertDoesNotExist()
    }

    @Test
    fun uat_S2_03_filterByClub_showsOnlySelectedClubEvents() {
        val now = System.currentTimeMillis()
        val events = listOf(
            PersonAUatTestHelpers.futureEvent(id = "e1", clubId = "club_css", title = "Robotics Workshop", now = now),
            PersonAUatTestHelpers.futureEvent(id = "e2", clubId = "club_music", title = "Acoustic Night", description = "An evening of acoustic music", now = now)
        )

        composeTestRule.setContent {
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

        // Open filter panel, select Computer Science Society, then close panel
        composeTestRule.onNodeWithContentDescription("Filter").performClick()
        // The club name also occurs on the underlying event card. Select the
        // checkbox option rather than an ambiguous text match across both.
        composeTestRule.onNode(
            hasText("Computer Science Society") and hasAnyDescendant(isToggleable())
        ).performClick()
        composeTestRule.onNodeWithContentDescription("Filter").performClick()

        composeTestRule.onNodeWithText("Robotics Workshop").assertIsDisplayed()
        composeTestRule.onNodeWithText("Acoustic Night").assertDoesNotExist()
    }

    @Test
    fun uat_S2_06_noMatchingSearch_showsEmptyState() {
        val now = System.currentTimeMillis()
        val events = listOf(
            PersonAUatTestHelpers.futureEvent(id = "e1", title = "Robotics Workshop", now = now)
        )

        composeTestRule.setContent {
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

        composeTestRule.onAllNodes(isEditable())[0].performTextInput("NonExistentEventXYZ999")

        composeTestRule.onNodeWithText("No events found").assertIsDisplayed()
        composeTestRule.onNodeWithText("Robotics Workshop").assertDoesNotExist()
    }
}
