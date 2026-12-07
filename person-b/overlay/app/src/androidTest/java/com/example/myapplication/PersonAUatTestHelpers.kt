package com.example.myapplication

import com.example.myapplication.events.FileKind
import com.example.myapplication.events.FileUpload
import com.example.myapplication.events.properties.Event
import com.example.myapplication.events.properties.EventFormInput
import com.example.myapplication.events.properties.EventSession
import com.example.myapplication.events.properties.EventStatus
import com.example.myapplication.ui.clubs.Club
import java.util.Date

/**
 * Shared test fixtures and helpers for Person A (and reusable by Person B / Atif)
 * COMP3033 SQA CW2 — Batch A: Common Infrastructure.
 *
 * All fixtures are deterministic and isolated from production Firebase.
 */
object PersonAUatTestHelpers {

    const val HOUR_MS = 60 * 60 * 1000L
    const val DAY_MS = 24 * HOUR_MS

    val sampleClubs: Map<String, Club> = mapOf(
        "club_css" to Club(
            id = "club_css",
            name = "Computer Science Society",
            description = "UNM Computer Science Society",
            category = "Academic"
        ),
        "club_music" to Club(
            id = "club_music",
            name = "Music Society",
            description = "Campus Music Club",
            category = "Arts"
        )
    )

    fun futureEvent(
        id: String = "ev_001",
        clubId: String = "club_css",
        title: String = "Robotics Workshop",
        venue: String = "Block F Hall",
        description: String = "Hands-on robotics workshop for UNM students.",
        status: EventStatus = EventStatus.APPROVED,
        capacity: Int = 20,
        bookedCount: Int = 5,
        pointsRequested: Int = 5,
        startOffsetHours: Long = 24L,
        durationHours: Long = 2L,
        rejectionReason: String? = null,
        now: Long = System.currentTimeMillis()
    ): Event {
        val start = now + startOffsetHours * HOUR_MS
        val end = start + durationHours * HOUR_MS
        return Event(
            id = id,
            clubId = clubId,
            title = title,
            startTime = start,
            endTime = end,
            sessions = listOf(EventSession(start, end)),
            venue = venue,
            memberPrice = 0.0,
            nonMemberPrice = 0.0,
            pointsRequested = pointsRequested,
            description = description,
            targetParticipants = 15,
            capacity = capacity,
            bookedCount = bookedCount,
            category = "Technology",
            activityType = "Workshop",
            status = status,
            rejectionReason = rejectionReason,
            createdAt = Date(now - HOUR_MS)
        )
    }

    fun validEventFormInput(now: Long = System.currentTimeMillis()): EventFormInput {
        val start = now + 48 * HOUR_MS
        val end = start + 2 * HOUR_MS
        return EventFormInput(
            title = "AI Safety Seminar",
            description = "Guest seminar on AI safety.",
            venue = "TCR 1",
            sessions = listOf(EventSession(start, end)),
            capacity = "50",
            points = "4",
            memberPrice = "0",
            nonMemberPrice = "5",
            targetParticipants = "30",
            category = "Technology",
            activityType = "Seminar"
        )
    }

    fun sampleEpf(): FileUpload = FileUpload(
        kind = FileKind.EPF,
        name = "epf_ai_safety.pdf",
        mimeType = "application/pdf",
        data = "JVBERi0xLjQK"
    )
}
