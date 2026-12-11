# Combined method-level execution: 7 December 2026

MDP snapshot: 17f35ee. Partner package: Person-A / 4c2cdef, with local test-harness repairs recorded in the integration review.

Runner outcomes: **34 passed, 7 failed, 2 skipped** across 43 reported methods. Skipped blocker markers are not successful security tests. The earlier startup interruption completed no methods and is excluded.

These are method-level results with controlled inputs and callbacks. They do not automatically complete all expected backend parts of the 87 case designs.

| Group | Class | Method | Case ID | Result |
|---|---|---|---|---|
| Person A | PersonAAuthenticationUatTest | uat_S1_02_emptyEmail_showsErrorAndStaysOnLogin | UAT-S1-02 | Passed |
| Person A | PersonAAuthenticationUatTest | uat_S1_03_emptyPassword_showsErrorAndStaysOnLogin | UAT-S1-03 | Passed |
| Person A | PersonAEventDiscoveryUatTest | uat_S2_01_onlyApprovedEventsAreVisibleOnDiscover | UAT-S2-01 | Passed |
| Person A | PersonAEventDiscoveryUatTest | uat_S2_02_filterByEventName_matchesCaseInsensitive | UAT-S2-02 | Failed |
| Person A | PersonAEventDiscoveryUatTest | uat_S2_06_noMatchingSearch_showsEmptyState | UAT-S2-06 | Passed |
| Person A | PersonAEventDiscoveryUatTest | uat_S2_03_filterByClub_showsOnlySelectedClubEvents | UAT-S2-03 | Failed |
| Person A | PersonABookingUatTest | uat_S3_03_lastSeatBoundary_transitionsEventToFull | UAT-S3-03 | Passed |
| Person A | PersonABookingUatTest | uat_S5_01_fullEvent_showsDisabledFullButtonInsteadOfSignUp | UAT-S5-01 | Passed |
| Person A | PersonABookingUatTest | uat_S3_01_signUp_updatesToSignedUpStateAndDecrementsAvailableSeats | UAT-S3-01 | Passed |
| Person A | PersonABookingUatTest | uat_S5_02_seatBecomesAvailable_restoresEnabledSignUpButton | UAT-S5-02 | Passed |
| Person A | PersonABookingUatTest | uat_S4_01_cancelBooking_restoresSignUpButtonAndSeatCount | UAT-S4-01 | Passed |
| Person A | PersonABookingUatTest | uat_S4_02_cancelAfterAttended_displaysErrorAndKeepsBooking | UAT-S4-02 | Passed |
| Person A | PersonABookingUatTest | uat_S3_02_alreadySignedUp_hidesSignUpAndShowsCancel | UAT-S3-02 | Passed |
| Person A | PersonAEventLifecycleUatTest | uat_C10_02_approvedEvent_hidesEditButtonAndAllowsCancelOnly | UAT-C10-02 | Passed |
| Person A | PersonAEventLifecycleUatTest | uat_C2_02_rejectedEvent_showsAdminReasonAndResubmitOption | UAT-C2-02 | Failed |
| Person A | PersonAEventLifecycleUatTest | uat_C1_01_validSubmission_showsPendingApprovalStatus | UAT-C1-01 | Passed |
| Person A | PersonAEventLifecycleUatTest | uat_C1_02_missingRequiredFields_highlightsErrorsAndBlocksSubmit | UAT-C1-02 | Passed |
| Person A | PersonAEventLifecycleUatTest | uat_C3_01_cancelApprovedEvent_requiresConfirmationBeforeCancelling | UAT-C3-01 | Passed |
| Person A | PersonAEventLifecycleUatTest | uat_C2_03_resubmitButton_invokesResubmitCallback | UAT-C2-03 | Passed |
| Person A | PersonAEventLifecycleUatTest | uat_C1_03_endTimeBeforeStartTime_showsErrorAndBlocksSubmit | UAT-C1-03 | Passed |
| Person A | PersonAEventLifecycleUatTest | uat_C2_01_clubEventsPage_displaysAllStatusGroups | UAT-C2-01 | Passed |
| Person A | PersonAEventLifecycleUatTest | uat_C10_01_pendingEvent_showsEditButtonAndAllowsEditing | UAT-C10-01 | Passed |
| Person A | PersonAEventLifecycleUatTest | uat_C1_04_missingEpf_showsErrorAndBlocksSubmit | UAT-C1-04 | Passed |
| Person A | PersonAAccessControlUatTest | uat_C9_02_sessionApi_treatsPermissionDeniedAsInvalidSession | UAT-C9-02 | Passed |
| Person A | PersonAAccessControlUatTest | uat_C8_01_committeeEventView_hasNoApproveOrRejectControls | UAT-C8-01 | Passed |
| Person A | PersonAReminderUatTest | uat_S13_03_cancelBooking_cancelsScheduledWorkManagerReminders | UAT-S13-03 | Passed |
| Person A | PersonAReminderUatTest | uat_S13_01_reminderRule_mustScheduleOneHourBeforeBookedEvent | UAT-S13-01 | Failed |
| Person A | PersonADeviceSecurityUatTest | uat_S1_05_deviceEnrolment_blockedByMissingFeature | UAT-S1-05 | Skipped |
| Person A | PersonADeviceSecurityUatTest | uat_X1_01_unregisteredPhoneCheckIn_blockedByMissingFeature | UAT-X1-01 | Skipped |
| Person B | PersonBStatisticsAndAttendanceUiTest | clubStatistics_countsAttendedStudentsRatherThanEverySignup | Supplementary/readiness | Failed |
| Person B | PersonBStatisticsAndAttendanceUiTest | eventStatistics_showsViewsSignupsAndActualParticipants | Supplementary/readiness | Passed |
| Person B | PersonBStatisticsAndAttendanceUiTest | attendanceEditor_forwardsCheckoutAndClosesAfterSuccessfulCallback | Supplementary/readiness | Passed |
| Person B | PersonBStatisticsAndAttendanceUiTest | clubStatistics_monthNavigationChangesEventCount | Supplementary/readiness | Passed |
| Person B | PersonBStatisticsAndAttendanceUiTest | eventStatistics_emptyDataShowsZeroCounts | Supplementary/readiness | Passed |
| Person B | PersonBStatisticsAndAttendanceUiTest | attendanceEditor_keepsDialogAndExplainsRejectedSave | Supplementary/readiness | Passed |
| Person B | PersonBReadinessTest | profileTab_opensProfileAndExplainsMissingLogin | Supplementary/readiness | Passed |
| Person B | PersonBReadinessTest | scanTab_doesNotStopAtComingSoon | Supplementary/readiness | Failed |
| Person B | PersonBReadinessTest | committeeAttendance_doesNotStopAtComingSoon | Supplementary/readiness | Failed |
| Existing MDP profile | ProfileContentTest | sectionTitles_openTheirOwnSeeAll | Supplementary/readiness | Passed |
| Existing MDP profile | ProfileContentTest | error | Supplementary/readiness | Passed |
| Existing MDP profile | ProfileContentTest | loadingScreen | Supplementary/readiness | Passed |
| Existing MDP profile | ProfileContentTest | showsStudentDetails | Supplementary/readiness | Passed |
| Existing MDP profile | ProfileContentTest | noEventsYet | Supplementary/readiness | Passed |

## Failures requiring classification

### PersonAEventDiscoveryUatTest.uat_S2_02_filterByEventName_matchesCaseInsensitive

```text
java.lang.AssertionError: Failed: assertDoesNotExist.
Reason: Did not expect any node but found '1' node that satisfies: (Text + InputText + EditableText contains 'Acoustic Night' (ignoreCase: false))
Node found:
Node #147 at (l=135.0, t=2031.0, r=945.0, b=3414.0)px
Focused = 'false'
Text = '[Acoustic Night, Acoustic Night, M, Music Society, 5 Scpd, 5/20]'
Actions = [ClearTextSubstitution, GetTextLayoutResult, OnClick, RequestFocus, SetTextSubstitution, ShowTextSubstitution]
MergeDescendants = 'true'
Has 2 siblings

	at androidx.compose.ui.test.SemanticsNodeInteraction.assertDoesNotExist(SemanticsNodeInteraction.kt:101)
	at com.example.myapplication.PersonAEventDiscoveryUatTest.uat_S2_02_filterByEventName_matchesCaseInsensitive(PersonAEventDiscoveryUatTest.kt:91)

```

### PersonAEventDiscoveryUatTest.uat_S2_03_filterByClub_showsOnlySelectedClubEvents

```text
java.lang.AssertionError: Failed to inject touch input.
Reason: Expected exactly '1' node but found '2' nodes that satisfy: (Text + InputText + EditableText contains 'Computer Science Society' (ignoreCase: false))
Nodes found:
1) Node #226 at (l=135.0, t=585.0, r=945.0, b=1968.0)px
Focused = 'false'
Text = '[Robotics Workshop, Robotics Workshop, C, Computer Science Society, 5 Scpd, 5/20]'
Actions = [ClearTextSubstitution, GetTextLayoutResult, OnClick, RequestFocus, SetTextSubstitution, ShowTextSubstitution]
MergeDescendants = 'true'
Has 2 siblings
2) Node #310 at (l=74.0, t=1117.0, r=540.0, b=1164.0)px
Focused = 'false'
Text = '[Computer Science Society]'
Actions = [ClearTextSubstitution, GetTextLayoutResult, OnClick, RequestFocus, SetTextSubstitution, ShowTextSubstitution]
MergeDescendants = 'true'
Has 1 child, 7 siblings

	at androidx.compose.ui.test.SemanticsNodeInteraction.fetchOneOrThrow(SemanticsNodeInteraction.kt:178)
	at androidx.compose.ui.test.SemanticsNodeInteraction.fetchOneOrThrow$default(SemanticsNodeInteraction.kt:150)
	at androidx.compose.ui.test.SemanticsNodeInteraction.fetchSemanticsNode(SemanticsNodeInteraction.kt:84)
	at androidx.compose.ui.test.ActionsKt.performTouchInput(Actions.kt:402)
	at androidx.compose.ui.test.AndroidActions.performClickImpl(Actions.android.kt:23)
	at androidx.compose.ui.test.ActionsKt.performClick(Actions.kt:60)
	at com.example.myapplication.PersonAEventDiscoveryUatTest.uat_S2_03_filterByClub_showsOnlySelectedClubEvents(PersonAEventDiscoveryUatTest.kt:117)

```

### PersonAEventLifecycleUatTest.uat_C2_02_rejectedEvent_showsAdminReasonAndResubmitOption

```text
java.lang.AssertionError: Assert failed: The component with Text + InputText + EditableText contains 'Comment from admin: Insufficient venue safety details' (ignoreCase: false) is not displayed!
	at androidx.compose.ui.test.AssertionsKt.assertIsDisplayed(Assertions.kt:34)
	at com.example.myapplication.PersonAEventLifecycleUatTest.uat_C2_02_rejectedEvent_showsAdminReasonAndResubmitOption(PersonAEventLifecycleUatTest.kt:220)

```

### PersonAReminderUatTest.uat_S13_01_reminderRule_mustScheduleOneHourBeforeBookedEvent

```text
java.lang.AssertionError: S13 requires a reminder 1 hour before start (8200000), but got: [10000000, 11800000]
	at org.junit.Assert.fail(Assert.java:89)
	at org.junit.Assert.assertTrue(Assert.java:42)
	at com.example.myapplication.PersonAReminderUatTest.uat_S13_01_reminderRule_mustScheduleOneHourBeforeBookedEvent(PersonAReminderUatTest.kt:42)

```

### PersonBStatisticsAndAttendanceUiTest.clubStatistics_countsAttendedStudentsRatherThanEverySignup

```text
java.lang.AssertionError: Expected statistics row 'Average number of participants' to show '3'
	at org.junit.Assert.fail(Assert.java:89)
	at org.junit.Assert.assertTrue(Assert.java:42)
	at com.example.myapplication.PersonBStatisticsAndAttendanceUiTest.assertStat(PersonBStatisticsAndAttendanceUiTest.kt:52)
	at com.example.myapplication.PersonBStatisticsAndAttendanceUiTest.clubStatistics_countsAttendedStudentsRatherThanEverySignup(PersonBStatisticsAndAttendanceUiTest.kt:113)

```

### PersonBReadinessTest.scanTab_doesNotStopAtComingSoon

```text
java.lang.AssertionError: Failed to assert count of nodes.
Reason: Did not expect any node but found '1' node that satisfies: (Text + InputText + EditableText contains 'coming soon' (ignoreCase: true) as substring)
Node found:
Node #3364 at (l=254.0, t=1356.0, r=827.0, b=1428.0)px
Text = '[Check In Coming soon]'
Actions = [ClearTextSubstitution, GetTextLayoutResult, SetTextSubstitution, ShowTextSubstitution]
Has 2 siblings

	at androidx.compose.ui.test.AssertionsKt.assertCountEquals(Assertions.kt:282)
	at com.example.myapplication.PersonBReadinessTest.scanTab_doesNotStopAtComingSoon(PersonBReadinessTest.kt:47)

```

### PersonBReadinessTest.committeeAttendance_doesNotStopAtComingSoon

```text
java.lang.IllegalArgumentException: Invalid document reference. Document references must have an even number of segments, but clubs has 1
	at com.google.firebase.firestore.DocumentReference.forPath(DocumentReference.java:82)
	at com.google.firebase.firestore.CollectionReference.document(CollectionReference.java:104)
	at com.example.myapplication.ui.events.ClubEventDetailsPageKt$ClubEventReadOnlyPageFirebase$1$1.invokeSuspend(ClubEventDetailsPage.kt:451)
	at kotlin.coroutines.jvm.internal.BaseContinuationImpl.resumeWith(ContinuationImpl.kt:34)
	at androidx.compose.ui.test.ApplyingContinuationInterceptor$SendApplyContinuation.resumeWith(ApplyingContinuationInterceptor.kt:52)
	at androidx.compose.ui.test.FrameDeferringContinuationInterceptor$FrameDeferredContinuation.resumeWith(FrameDeferringContinuationInterceptor.jvm.kt:187)
	at kotlinx.coroutines.internal.DispatchedContinuationKt.resumeCancellableWith(DispatchedContinuation.kt:279)
	at kotlinx.coroutines.intrinsics.CancellableKt.startCoroutineCancellable(Cancellable.kt:26)
	at kotlinx.coroutines.CoroutineStart.invoke(CoroutineStart.kt:358)
	at kotlinx.coroutines.AbstractCoroutine.start(AbstractCoroutine.kt:134)
	at kotlinx.coroutines.BuildersKt__Builders_commonKt.launch(Builders.common.kt:53)
	at kotlinx.coroutines.BuildersKt.launch(dex-id-24b7de4a301104358d0e406bd61a622e91e6714a:1)
	at kotlinx.coroutines.BuildersKt__Builders_commonKt.launch$default(Builders.common.kt:44)
	at kotlinx.coroutines.BuildersKt.launch$default(dex-id-24b7de4a301104358d0e406bd61a622e91e6714a:1)
	at androidx.compose.runtime.LaunchedEffectImpl.onRemembered(Effects.kt:279)
	at androidx.compose.runtime.internal.RememberEventDispatcher.dispatchRememberList(RememberEventDispatcher.kt:256)
	at androidx.compose.runtime.internal.RememberEventDispatcher.dispatchRememberObservers(RememberEventDispatcher.kt:228)
	at androidx.compose.runtime.CompositionImpl.applyChangesInLocked(Composition.kt:1133)
	at androidx.compose.runtime.CompositionImpl.applyChanges(Composition.kt:1160)
	at androidx.compose.runtime.Recomposer.composeInitial$runtime(Recomposer.kt:1299)
	at androidx.compose.runtime.CompositionImpl.composeInitial(Composition.kt:672)
	at androidx.compose.runtime.CompositionImpl.setContent(Composition.kt:639)
	at androidx.compose.ui.platform.WrappedComposition$setContent$1.invoke(Wrapper.android.kt:125)
	at androidx.compose.ui.platform.WrappedComposition$setContent$1.invoke(Wrapper.android.kt:116)
	at androidx.compose.ui.platform.AndroidComposeView.setOnViewTreeOwnersAvailable(AndroidComposeView.android.kt:2153)
	at androidx.compose.ui.platform.WrappedComposition.setContent(Wrapper.android.kt:116)
	at androidx.compose.ui.platform.WrappedComposition.onStateChanged(Wrapper.android.kt:170)
	at androidx.lifecycle.LifecycleRegistry$ObserverWithState.dispatchEvent(LifecycleRegistry.jvm.kt:316)
	at androidx.lifecycle.LifecycleRegistry.addObserver(LifecycleRegistry.jvm.kt:193)
	at androidx.compose.ui.platform.WrappedComposition$setContent$1.invoke(Wrapper.android.kt:123)
	at androidx.compose.ui.platform.WrappedComposition$setContent$1.invoke(Wrapper.android.kt:116)
	at androidx.compose.ui.platform.AndroidComposeView.onAttachedToWindow(AndroidComposeView.android.kt:2248)
	at android.view.View.dispatchAttachedToWindow(View.java:23535)
	at android.view.ViewGroup.dispatchAttachedToWindow(ViewGroup.java:3627)
	at android.view.ViewGroup.dispatchAttachedToWindow(ViewGroup.java:3634)
	at android.view.ViewGroup.addViewInner(ViewGroup.java:5467)
	at android.view.ViewGroup.addView(ViewGroup.java:5253)
	at android.view.ViewGroup.addView(ViewGroup.java:5225)
	at com.android.internal.policy.PhoneWindow.setContentView(PhoneWindow.java:609)
	at android.app.Activity.setContentView(Activity.java:3998)
	at androidx.activity.ComponentActivity.setContentView(ComponentActivity.kt:419)
	at androidx.activity.compose.ComponentActivityKt.setContent(ComponentActivity.kt:72)
	at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl.setContent$lambda$2(ComposeUiTest.android.kt:851)
	at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl$$ExternalSyntheticLambda0.invoke(D8$$SyntheticClass:0)
	at androidx.compose.ui.test.AndroidSynchronization_androidKt.runOnUiThread$lambda$0(AndroidSynchronization.android.kt:39)
	at androidx.compose.ui.test.AndroidSynchronization_androidKt$$ExternalSyntheticLambda0.call(D8$$SyntheticClass:0)
	at java.util.concurrent.FutureTask.run(FutureTask.java:328)
	at java.util.concurrent.Executors$RunnableAdapter.call(Executors.java:520)
	at java.util.concurrent.FutureTask.run(FutureTask.java:328)
	at android.app.Instrumentation$SyncRunnable.run(Instrumentation.java:2657)
	at android.os.Handler.handleCallback(Handler.java:1095)
	at android.os.Handler.dispatchMessageImpl(Handler.java:135)
	at android.os.Handler.dispatchMessage(Handler.java:125)
	at android.os.Looper.loopOnce(Looper.java:296)
	at android.os.Looper.loop(Looper.java:397)
	at android.app.ActivityThread.main(ActivityThread.java:9523)
	at java.lang.reflect.Method.invoke(Native Method)
	at com.android.internal.os.RuntimeInit$MethodAndArgsCaller.run(RuntimeInit.java:575)
	at com.android.internal.os.ZygoteInit.main(ZygoteInit.java:939)

```


Evidence: [raw runner transcript](../evidence/combined-2026-12-07-retry-instrumentation.txt) and [hashed structured outcomes](../evidence/combined-2026-12-07.json). Later targeted retests must be appended separately; do not overwrite this baseline.
