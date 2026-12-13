# Pinned-source inspection - 572550d

These excerpts support the inspection findings. They are not automated execution of missing UI or proof of deployed backend state.

## app/src/main/java/com/example/myapplication/events/ParticipantsManager.kt (line 202)

```kotlin
    suspend fun signUp(eventId: String, uid: String) {
        val eventRef = db.collection("events").document(eventId)
        val participationRef = db.collection(PARTICIPANTS).document(participationId(eventId, uid))

        // transaction is a Firestore function that groups several reads and writes so they either succeed or all fail together.
        // In signUp, it makes sure the sign-up row and the event's bookedCount change together, so two people can't take the last spot at once.
        db.runTransaction { transaction ->
            // Read the event and any sign-up already saved
            val event = transaction.get(eventRef)
            val existing = transaction.get(participationRef)
            if (!event.exists()) {
                throw IllegalStateException("Event not found")
            }
            if (existing.exists()) {
                throw IllegalStateException("You have already signed up")
            }

            // Stop if the event is full or has ended
            var booked = 0L
            val bookedValue = event.getLong("bookedCount")
            if (bookedValue != null) {
                booked = bookedValue
            }
            var capacity = 0L
            val capacityValue = event.getLong("capacity")
            if (capacityValue != null) {
                capacity = capacityValue
            }
            if (capacity in 1..booked) {
                throw IllegalStateException("This event is full")
            }
            val endTime = event.getLong("endTime")
            if (endTime != null && endTime <= System.currentTimeMillis()) {
                throw IllegalStateException("This event has ended")
            }

            // Save the sign-up and count it
            val data = hashMapOf(
                "uid" to uid,
                "eventId" to eventId,
                "registeredAt" to FieldValue.serverTimestamp(),
                "attended" to false
            )
            transaction.set(participationRef, data)
            transaction.update(eventRef, "bookedCount", booked + 1)
            null
        }.await()
    }
```

## app/src/main/java/com/example/myapplication/events/Eventmanager.kt (line 594)

```kotlin
    suspend fun cancelEvent(eventId: String) {
        // Cancel only if the status allows it
        val ref = db.collection(EVENTS).document(eventId)
        db.runTransaction { tx ->
            val document = tx.get(ref)
            val status = readStatus(document)
            if (!EventRules.canCancel(status)) {
                throw IllegalStateException("This event is ${status.name.lowercase()} and cannot be cancelled")
            }
            // An event that is over can not be cancelled
            val endTime = document.getLong("endTime")
            if (endTime != null && !EventRules.canCancelAt(status, endTime, System.currentTimeMillis())) {
                throw IllegalStateException("This event is over and cannot be cancelled")
            }
            tx.update(ref, "status", EventStatus.CANCELLED.name)
            null
        }.await()
    }
```

## app/src/main/java/com/example/myapplication/ui/mainApp.kt (line 477)

```kotlin
private fun AttendancePage() {
    ComingSoon("Scan Attendance")
}
```

## app/src/main/java/com/example/myapplication/attendance/AttendanceToken.kt (line 26)

```kotlin
    const val SLOT_MILLIS = 7_000L

    // Time left to finish the biometric prompt and send the record after the QR's slot ended.
    const val BIOMETRIC_GRACE_MILLIS = 8_000L

    // Typing 8 characters takes longer than a scan, so the typed backup code gets more time.
    const val TYPED_GRACE_MILLIS = 20_000L

    // Allowed difference between the club phone's clock and the server's clock.
    const val CLOCK_SKEW_MILLIS = 2_000L

    const val CODE_LENGTH = 8

    // 32 characters, with the look-alikes 0, O, 1 and I removed so a code is easy to type.
    const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
```

## app/src/main/java/com/example/myapplication/notifications/properties/ReminderRules.kt (line 25)

```kotlin
 * @property BEFORE_START_MILLIS How long before an event starts the first reminder is sent, 30 minutes.
 * @property ERROR_START What a notification about something that went wrong starts with.
 */
object ReminderRules {

    const val BEFORE_START_MILLIS = 30 * 60 * 1000L
    const val ERROR_START = "Error: "

    /**
     * Makes the text of the reminder sent 30 minutes before an event.
     *
     * @param title The event's title.
     * @return The text, for example "Music Festival starts in 30 min".
     */
    fun startsSoonMessage(title: String): String {
```

## Entry-point searches

Qualified AuthManager.signUp calls in production Kotlin: 0. DeviceKey/enrolledAt/enrolDevice declarations/usages found by this narrow search: 0. Narrow searches are supporting observations; they do not by themselves establish full security correctness. Later main adds relevant device/scanner files and is outside this cut-off.

## Current QR slot and tolerance implementation

This is the selected main snapshot, not the earlier prototype. The source constant is 7,000 ms. The boundary-only rotation check was strengthened to assert stability throughout the required first 10 seconds; its focused rerun supersedes the earlier result.

```kotlin
//   accepted until the slot has ended plus BIOMETRIC_GRACE_MILLIS (the grace period).
//   up to CLOCK_SKEW_MILLIS "early" is accepted too.
    const val SLOT_MILLIS = 7_000L
    const val BIOMETRIC_GRACE_MILLIS = 8_000L
    const val TYPED_GRACE_MILLIS = 20_000L
    const val CLOCK_SKEW_MILLIS = 2_000L
    fun slotAt(timeMillis: Long): Long = timeMillis / SLOT_MILLIS
    fun slotStart(slot: Long): Long = slot * SLOT_MILLIS
    fun slotEnd(slot: Long): Long = (slot + 1) * SLOT_MILLIS
    fun millisUntilNextSlot(timeMillis: Long): Long = SLOT_MILLIS - (timeMillis % SLOT_MILLIS)
    fun submitDeadline(slot: Long, graceMillis: Long = BIOMETRIC_GRACE_MILLIS): Long =
        slotEnd(slot) + graceMillis
    fun isFresh(slot: Long, nowMillis: Long, graceMillis: Long = BIOMETRIC_GRACE_MILLIS): Boolean =
        nowMillis >= slotStart(slot) - CLOCK_SKEW_MILLIS &&
                nowMillis <= submitDeadline(slot, graceMillis)
        graceMillis: Long = TYPED_GRACE_MILLIS
        val oldest = slotAt(nowMillis - graceMillis - SLOT_MILLIS)
        val newest = slotAt(nowMillis + CLOCK_SKEW_MILLIS)
        for (slot in oldest..newest) {
            if (isFresh(slot, nowMillis, graceMillis) && isValid(secret, eventId, purpose, slot, code)) {
        graceMillis: Long = TYPED_GRACE_MILLIS
    ): Boolean = findSlotForTypedCode(secret, eventId, purpose, code, nowMillis, graceMillis) != null
```
