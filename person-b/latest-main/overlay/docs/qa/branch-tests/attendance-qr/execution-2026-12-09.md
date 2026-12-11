# QR candidate execution — 9 December 2026

MDP `attendance-qr` / `b285e6819cd53a91f35850de7370d4e584985624`. Unmerged candidate; main is unchanged at `17f35ee6ec92dfde5d072bbf3845fa5acb9f6fd6`. Tested in an isolated checkout with unmodified candidate application code, normal AndroidJUnitRunner and Medium_Phone_API_37.0 / emulator-5554. No supplied test account or local Firestore service was needed.

**26 methods executed: 21 passed, 5 failed, 0 skipped**, in 72.684 seconds. One completed run; no startup interruption occurred in this run. Initial app/test build succeeded in 4m 36s, and the reproduction script's cached build succeeded in 8s.

| Group | Passed | Failed | Skipped |
|---|---:|---:|---:|
| Existing MDP AttendanceTokenTest | 18 | 0 | 0 |
| New PersonBQrBranchTest | 2 | 3 | 0 |
| Existing PersonBReadinessTest | 1 | 2 | 0 |

The 18 developer checks assert the prototype's current 15-second/previous-slot contract. Their passing status does not establish compliance with the unchanged 10-second C4/X2 requirements. Independent Python HMAC vectors also agree with the three existing known-answer values, recorded separately without inflating Android test counts.

## Failures and interpretation

- QR-PB-C4-01: QR at +9,999 ms and +10,000 ms is identical. C4 requires refresh every 10 seconds; prototype refreshes every 15 seconds.
- QR-PB-X2-01: a code generated at a boundary is still accepted at +10,001 ms; X2 requires 10-second validity.
- QR-PB-X2-02: the same code is accepted at +29,999 ms due to previous-slot grace. This is a second boundary of the same validity mismatch, not a separate deployed vulnerability claim.
- RDY-PB-01: normal student Scan still displays Check In Coming soon.
- RDY-PB-03: approved committee event Attendance still displays Attendance Coming soon.

The two projector UI checks passed: backup hidden/reveal/hide and checkout direction hiding a previously revealed backup while changing the heading. Profile readiness also passed. UI checks do not prove QR camera readability/mirroring or authenticated session management.

## Method outcomes

| Group | Method | Outcome |
|---|---|---|
| Existing MDP token | isValidNow_acceptsCurrentAndPreviousSlotOnly | Passed |
| Existing MDP token | payload_roundTrips | Passed |
| Existing MDP token | projectorDisplay_secondsLeftStaysBetween1And15 | Passed |
| Existing MDP token | parse_rejectsAnythingThatIsNotOurQr | Passed |
| Existing MDP token | isValid_requiresTheExactSlot | Passed |
| Existing MDP token | typedCode_ignoresCaseSpacesAndHyphens | Passed |
| Existing MDP token | wrongOrEmptyCode_isRejected | Passed |
| Existing MDP token | formatForDisplay_groupsInFours | Passed |
| Existing MDP token | knownAnswers_matchAnIndependentImplementation | Passed |
| Existing MDP token | code_hasTheRightLengthAndOnlyAlphabetChars | Passed |
| Existing MDP token | blankSecret_isRefused | Passed |
| Existing MDP token | projectorDisplay_codeChangesWhenTheSlotChanges | Passed |
| Existing MDP token | alphabet_has32DistinctCharsWithoutLookAlikes | Passed |
| Existing MDP token | anyChangeOfInput_changesTheCode | Passed |
| Existing MDP token | slots_changeEvery15Seconds | Passed |
| Existing MDP token | sameInputs_giveTheSameCode | Passed |
| Existing MDP token | generatedSecrets_are64HexCharsAndDiffer | Passed |
| Existing MDP token | projectorDisplay_scannedPayloadVerifies | Passed |
| SQA QR candidate | previousSlotGrace_doesNotAcceptCodeAlmostThirtySecondsOld | Failed |
| SQA QR candidate | projector_rotatesAtRequiredTenSecondBoundary | Failed |
| SQA QR candidate | backupCode_isHiddenUntilRequestedAndCanBeHiddenAgain | Passed |
| SQA QR candidate | switchingToCheckout_hidesBackupAndShowsCheckoutHeading | Passed |
| SQA QR candidate | token_isRejectedAfterTenSecondValidityLimit | Failed |
| SQA readiness | profileTab_opensProfileAndExplainsMissingLogin | Passed |
| SQA readiness | scanTab_doesNotStopAtComingSoon | Failed |
| SQA readiness | committeeAttendance_doesNotStopAtComingSoon | Failed |

## Failure stacks

### previousSlotGrace_doesNotAcceptCodeAlmostThirtySecondsOld

```text
java.lang.AssertionError: X2: the original code is 29.999 seconds old
	at org.junit.Assert.fail(Assert.java:89)
	at org.junit.Assert.assertTrue(Assert.java:42)
	at org.junit.Assert.assertFalse(Assert.java:65)
	at com.example.myapplication.PersonBQrBranchTest.previousSlotGrace_doesNotAcceptCodeAlmostThirtySecondsOld(PersonBQrBranchTest.kt:44)

```

### projector_rotatesAtRequiredTenSecondBoundary

```text
java.lang.AssertionError: C4 requires a new QR every 10 seconds. Actual: SCPD1:qa-candidate-event:IN:200:S7GYEK3W
	at org.junit.Assert.fail(Assert.java:89)
	at org.junit.Assert.failEquals(Assert.java:187)
	at org.junit.Assert.assertNotEquals(Assert.java:163)
	at com.example.myapplication.PersonBQrBranchTest.projector_rotatesAtRequiredTenSecondBoundary(PersonBQrBranchTest.kt:29)

```

### token_isRejectedAfterTenSecondValidityLimit

```text
java.lang.AssertionError: X2: verification after 10 seconds must reject the original code
	at org.junit.Assert.fail(Assert.java:89)
	at org.junit.Assert.assertTrue(Assert.java:42)
	at org.junit.Assert.assertFalse(Assert.java:65)
	at com.example.myapplication.PersonBQrBranchTest.token_isRejectedAfterTenSecondValidityLimit(PersonBQrBranchTest.kt:37)

```

### scanTab_doesNotStopAtComingSoon

```text
java.lang.AssertionError: Failed to assert count of nodes.
Reason: Did not expect any node but found '1' node that satisfies: (Text + InputText + EditableText contains 'coming soon' (ignoreCase: true) as substring)
Node found:
Node #193 at (l=254.0, t=1356.0, r=827.0, b=1428.0)px
Text = '[Check In Coming soon]'
Actions = [ClearTextSubstitution, GetTextLayoutResult, SetTextSubstitution, ShowTextSubstitution]
Has 2 siblings

	at androidx.compose.ui.test.AssertionsKt.assertCountEquals(Assertions.kt:282)
	at com.example.myapplication.PersonBReadinessTest.scanTab_doesNotStopAtComingSoon(PersonBReadinessTest.kt:47)

```

### committeeAttendance_doesNotStopAtComingSoon

```text
java.lang.AssertionError: Failed to assert count of nodes.
Reason: Did not expect any node but found '1' node that satisfies: (Text + InputText + EditableText contains 'coming soon' (ignoreCase: true) as substring)
Node found:
Node #350 at (l=209.0, t=1356.0, r=872.0, b=1428.0)px
Text = '[Attendance Coming soon]'
Actions = [ClearTextSubstitution, GetTextLayoutResult, SetTextSubstitution, ShowTextSubstitution]
Has 2 siblings

	at androidx.compose.ui.test.AssertionsKt.assertCountEquals(Assertions.kt:282)
	at com.example.myapplication.PersonBReadinessTest.committeeAttendance_doesNotStopAtComingSoon(PersonBReadinessTest.kt:75)

```

## Evidence and repeat instructions

- [Raw runner transcript](../../evidence/qr-candidate-20261209-185242-instrumentation.txt)
- [Structured results and source/transcript hashes](../../evidence/qr-candidate-2026-12-09.json)
- [Independent reference vectors](../../evidence/qr-reference-vectors-2026-12-09.json)
- [Candidate-only source and repeat instructions](README.md)
- [Five seven-field supplementary designs](test-plan.md)

The 36 full Person B acceptance designs remain Not run as complete journeys; this run adds partial evidence and explicit failed prerequisites. Earlier main-based 8 local integration passes, 58 unit passes and the combined 43-method record were not rerun or transferred to this candidate.
