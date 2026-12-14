"""Explicit designs for delivered checks and dependency reasons for deferred work.

Report preparation only. These functions neither run tests nor change outcomes.
"""


def supplementary_designs(methods):
    definitions = {
        'RDY-PB-01': ('S7/S8 prerequisite', 'Student scanner entry is implemented', 'Direct-host production MainApp with Student role; sign out Firebase first.', 'Tap Scan QR; assert that no Coming soon node is present.', 'Student role; no account, token, camera or attendance write.', 'The route reaches an implemented destination instead of a placeholder.'),
        'RDY-PB-02': ('S11/S12 prerequisite', 'Profile tab explains missing authentication', 'Direct-host production MainApp with Student role; signed out.', 'Tap Profile; assert no Coming soon placeholder and the signed-out explanation is displayed.', 'Signed-out state.', 'Profile opens and displays You are not logged in.'),
        'RDY-PB-03': ('C4/C5/C7/C11 prerequisite', 'Committee event attendance entry is implemented', 'Host production ApprovedEventFooter directly; no deployed committee identity is established.', 'Tap Attendance; assert that no Coming soon node is present.', 'Synthetic approved event qa-readiness-event in qa-readiness-club.', 'Attendance reaches an implemented destination instead of a placeholder.'),
        'UI-PB-O3-01': ('O3 partial', 'Event statistics render distinct views, sign-ups and attendance', 'Host EventStatisticsPage with output from the production summarizer and controlled sign-up rows.', 'Read Views, Number of Sign Ups, Number of Participants and participation percentage.', '12 views; five sign-ups; three attended; target six.', 'The screen shows 12 views, 5 sign-ups, 3 participants and 60%.'),
        'UI-PB-O3-02': ('O3 partial', 'Empty event statistics remain readable', 'Host EventStatisticsPage using an empty fixture.', 'Inspect zero-valued metric rows and assert no NaN text.', 'No sign-ups; zero target and views.', 'Counts are zero and no NaN is rendered.'),
        'UI-PB-O3-03': ('O3 partial', 'Month navigation changes the event count', 'Host production ClubStatisticsPage starting November 2026 with controlled event summaries.', 'Check the November count; tap the next-month control; inspect December.', 'Two November events; one December event.', 'November shows 2 Total Events and December shows 1.'),
        'UI-PB-O3-04': ('O3 candidate metric', 'Club participants exclude unattended bookings under the proposed oracle', 'Build production club summaries from synthetic participant records; host ClubStatisticsPage.', 'Inspect Average number of participants for the one-event month.', 'Five bookings; three attended flags; two club members; fixed December period.', 'Under the attended-only interpretation, average participants is 3. Confirm that interpretation with MDP before declaring a requirement violation.'),
        'UI-PB-C7-01': ('C7 partial', 'Editor forwards checkout input and closes on callback success', 'Host ParticipantsPage with one checked-in person and a controlled save callback.', 'Open Participants, Edit; enter checkout; tap Save; inspect forwarded UID/time and dialog removal.', 'QA person; checkout 2026-12-01 10:25; callback returns true.', 'The correct UID/time is forwarded and the dialog closes. This check does not verify persistence.'),
        'UI-PB-C7-02': ('C7 partial', 'Rejected editor save remains visible', 'Host the editor with a controlled failing save callback.', 'Enter checkout and Save; inspect error text and continued editor visibility.', 'Callback returns false with QA save rejected.', 'The rejection is shown and the edit dialog remains open.'),
        'QR-PB-C4-01': ('C4 partial', 'Projector code remains stable through the required ten-second interval', 'Call production ProjectorLogic at controlled times; no camera or authenticated committee route.', 'Compare code at issuance and +9,999 ms; then require a different code at +10,000 ms.', 'Synthetic secret/event; issuance 3,000,000 ms, aligned to the required ten-second boundary.', 'The code stays unchanged during the first interval and changes at the required boundary. The strengthened check supersedes the earlier boundary-only run.'),
        'QR-PB-X2-01': ('X2 partial', 'Token is rejected after ten-second validity', 'Generate an authentic production token using a synthetic test secret.', 'Verify validity at issuance, then require rejection at +10,001 ms.', 'Synthetic token/event; no real biometric operation.', 'The token is valid initially and rejected after the stated ten-second allowance.'),
        'QR-PB-X2-02': ('X2 partial', 'Older token is rejected despite slot tolerance', 'Generate the production token at the controlled issuance time.', 'Ask production validation to verify the original code at +29,999 ms.', 'Synthetic secret/event and original issuance slot.', 'The 29.999-second-old token is rejected. This does not establish that every fresh relay is impossible.'),
        'QR-PB-UI-01': ('C4 partial', 'Projector backup code toggles visibility', 'Host the real stateful ProjectorScreen with synthetic inputs.', 'Verify backup is hidden; tap Show backup code; verify it; tap Hide backup code and verify removal.', 'QA prototype event and synthetic secret.', 'The actual projector hides, reveals and hides its backup code.'),
        'QR-PB-UI-02': ('C4 partial', 'Switching projector direction hides backup code', 'Host ProjectorScreen and reveal the backup code.', 'Tap Check-out; inspect heading and backup-control state.', 'Synthetic event; direction changes IN to OUT.', 'Scan to CHECK OUT is shown and the previously revealed backup code is hidden.'),
        'LOCAL-PB-C7-01': ('C7 partial', 'Saved times preserve existing booking metadata', 'Opt-in local runner connected only to demo-sqa-local; seed an isolated participant document.', 'Call production saveAttendance; reload from the local server and compare timestamps and metadata.', 'Unique test UID/event; fixed check-in and 25-minute checkout; synthetic metadata.', 'Times persist exactly and existing booking metadata remains.'),
        'LOCAL-PB-C7-02': ('C7 partial', 'New attendance creates an identifiable local row', 'Disposable local database and a unique participant without an existing row.', 'Save attendance with production manager; reload server document.', 'Unique UID/event; real local server timestamp.', 'The correct participant/event row exists with a server timestamp.'),
        'LOCAL-PB-C7-03': ('C7 partial', 'Clearing checkout removes the previous timestamp', 'Seed a unique local participant with check-in/out.', 'Save again with absent checkout; reload from local server.', 'Existing checkout followed by null checkout.', 'The obsolete checkout field is absent rather than retained.'),
        'LOCAL-PB-C7-04': ('C7 partial', 'Repeated attendance edits update one row', 'Local runner and isolated participant/event document.', 'Save successive checkout values; query rows and read through production reader.', 'Same UID/event saved repeatedly with changed checkout.', 'Exactly one logical row remains and the production reader returns the latest checkout.'),
        'LOCAL-PB-C6-01': ('C6 partial', 'Count query excludes no-shows and unrelated events', 'Seed isolated attended/unattended rows for target and control events locally.', 'Call production countAttended for the target event.', 'Known target attended count; no-show and other-event controls.', 'Only attended target-event records contribute. This does not verify live UI update latency.'),
        'LOCAL-PB-C7-05': ('C7 partial', 'Connected editor persists valid checkout', 'Local runner; seed user and checked-in participant; open real EventPeoplePageFirebase.', 'Open Participants/Edit, enter valid checkout, Save; inspect local server and refreshed page.', 'Synthetic user; check-in 1 December 2026 10:00; checkout 10:25.', 'The real parser/transaction writes the timestamp and the connected page reloads it.'),
        'LOCAL-PB-C7-06': ('C7 partial', 'Connected editor rejects malformed checkout without a write', 'Seed a local checked-in participant and open the real editor.', 'Enter the invalid checkout string specified in the source; Save; inspect error/dialog and stored record.', 'Malformed checkout; unchanged initial timestamp state.', 'Validation prevents the write and leaves the editor/error visible.'),
        'LOCAL-PB-C7-07': ('C7 partial', 'Connected editor rejects checkout earlier than check-in', 'Local checked-in fixture and real connected editor.', 'Enter checkout before check-in; Save; inspect editor and local stored times.', 'Check-in 10:00; earlier checkout on the same date.', 'The invalid checkout is refused and the existing check-in is preserved.'),
        'LIVE-PB-LOGIN-01': ('S1 supporting prerequisite', 'Real supplied student login creates a Student session', 'Normal runner, authorised private runtime input and shared Firebase connectivity.', 'Host real LoginPage; type runtime input; tap Login; inspect role callback, Firebase user and saved server session.', 'Supplied account alias only; credentials never published.', 'Student role, authenticated user and saved Student session exist. A failure stops dependent live checks.'),
        'LIVE-PB-PROFILE-01': ('S11/S12 prerequisite', 'Own server profile can be read', 'Successful actual student login; no shared profile writes.', 'Read users/{own UID} with Source.SERVER; check document existence, matching UID and display-name availability.', 'Current authenticated UID internally; personal values not published.', 'The own profile is readable and associated with that UID.'),
        'LIVE-PB-PROFILE-02': ('S11/S12 partial display', 'Profile renders persisted totals consistently', 'Authenticated own profile and actual Profile wrapper.', 'Read stored totals; open production Profile; compare rendered points and joined-event totals.', 'Runtime scpd_points/total_events; existing zero fallbacks; no award calculation.', 'Displayed totals match stored values. This does not verify earning or reversal.'),
        'LIVE-PB-HISTORY-01': ('S11/S12 prerequisite', 'Participant reader matches a server-scoped own query', 'Authenticated student; no seed or shared write.', 'Query participants by own UID; call production reader; compare count and record scope.', 'Existing own records only; fixture count is observed only if this method executes.', 'The reader matches the scoped server count. An empty read is not a history/award acceptance pass.'),
        'LIVE-PB-SCAN-01': ('S7/S8 prerequisite', 'Authenticated scanner entry is implemented', 'Successful real supplied-account login; production MainApp hosted using that state.', 'Tap Scan QR and assert that no Coming soon node exists.', 'Actual authenticated Student state; no real QR capture or attendance write.', 'The route reaches an implemented scanner. It remains skipped when authentication fails.')
    }
    from deadline_scope import local_definitions
    definitions.update(local_definitions())
    result=[]
    for method in methods:
        if method['author']!='Person B':continue
        key=method['test_id'];assert key in definitions,key
        requirement,title,pre,steps,data,expected=definitions[key]
        result.append({'test_id':key,'requirement_scope':requirement,'description':title,'pre_conditions':pre,
                       'procedure':steps,'test_data':data,'expected_result':expected,
                       'actual_result':method['raw_outcome']+' - '+(method['detail'] or 'Assertions completed at the stated layer.'),
                       'outcome':method['raw_outcome'],'class':method['class'],'method':method['method'],
                       'evidence':method['evidence'],'execution_date':method['execution_date']})
    assert len(result)==39
    return result


def deferral_records(cases):
    result=[]
    for case in cases:
        if case['outcome']!='Not run':continue
        key=case['original_id']
        if key.startswith(('UAT-S7-','UAT-S8-')):
            reason='The selected scanner entry is Coming soon; valid enrolled-device/QR fixtures and a working supplied-account login are unavailable.'
            evidence='RDY-PB-01 failed; LIVE-PB-LOGIN-01 failed; pinned-source student AttendancePage.'
            action='MDP: provide working test login, enrolled-device/event/token fixtures and an implemented agreed scanner build. SQA: then implement and execute the full QR/biometric procedure.'
        elif key.startswith(('UAT-S9-','UAT-S10-','UAT-X')):
            reason='A genuine sealed offline/verification record cannot be captured through the selected placeholder route; controlled clocks/network processing and reset fixtures were not supplied.'
            evidence='RDY-PB-01 failed; source/readiness limitation. X2 also has separately executed token logic checks.'
            action='MDP: supply a supported capture/sync build and authentic sealed fixtures, reset policy and clock/network controls. SQA: then automate and run the case-specific processing outcome.'
        elif key.startswith(('UAT-S11-','UAT-S12-')):
            reason='The supplied login failed; no current genuine eligible/incomplete/removed-points attendance/ledger fixture was obtained. Old-build empty reads cannot establish current awarding/history.'
            evidence='LIVE-PB-LOGIN-01 failed; dependent profile/history methods skipped; no current fixture count claimed.'
            action='MDP: restore test access and supply isolated attendance/ledger histories with known totals/reasons. SQA: implement and execute eligibility, award or removal checks.'
        elif key.startswith(('UAT-C4-','UAT-C5-','UAT-C11-')):
            reason='The committee attendance destination is Coming soon and no approved committee/event access fixture exists. Standalone projector checks do not exercise that authorised route or preparation workflow.'
            evidence='RDY-PB-03 failed; five standalone projector/timing checks recorded separately.'
            action='MDP: provide a committee test account/event and reachable preparation/session route. SQA: automate full authorised controls, real network transitions and projection/readability checks.'
        elif key.startswith(('UAT-C6-','UAT-C7-')):
            reason='Local production count/editor persistence is tested, but genuine accepted attendance and approved deployed committee access are unavailable.'
            evidence='LOCAL-PB-C6-01 and local C7/editor checks; RDY-PB-03 failed. No deployed permission or live-latency pass is inferred.'
            action='MDP: provide committee and genuine attendance/reset fixtures. SQA: complete the authorised end-to-end count/update or forgotten-checkout procedure.'
        elif key.startswith(('UAT-A2-','UAT-A4-')):
            reason='No approved administrator action mechanism, isolated ledger/anomaly fixtures or server processing thresholds/reset procedure was provided.'
            evidence='Documented unavailable backend/admin prerequisites; no live shared business write was attempted.'
            action='MDP: supply approved controlled admin actions and expected ledger/review fixtures. SQA: automate app-facing outcomes and record any manual backend step.'
        elif key.startswith('UAT-O3-'):
            reason='Controlled statistics components are covered, but authenticated club/event aggregate fixtures and agreed participant/view inclusion definitions are unavailable.'
            evidence='UI-PB-O3-01..04; candidate club-participant discrepancy; no full deployed committee aggregate journey.'
            action='MDP: confirm metric rules and supply committee/event fixtures. SQA: implement the full authenticated retrieval/navigation comparison.'
        else:raise AssertionError(key)
        result.append({'case_key':case['case_key'],'description':case['description'],'full_journey_status':'Not run',
                       'scope_disposition':'Deferred - unavailable prerequisites','full_business_procedure_automated':False,
                       'reason':reason,'supporting_evidence':evidence,'remaining_action':action,
                       'new_execution_claimed_by_this_audit':False})
    assert len(result)==33
    from deadline_scope import append_local_scope
    return append_local_scope(result)
