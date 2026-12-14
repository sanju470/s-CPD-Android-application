"""Lecture-format specifications for the additional isolated Firebase run."""

def local_definitions():
    pre='FullLocalFirebaseTestRunner; demo-sqa-full Auth, Firestore and Functions; unmodified 572550d session functions; isolated synthetic fixtures. No deployed permission claim.'
    return {
      'FULL-PB-AUTH-01':('S1 supporting prerequisite','Student LoginPage creates a real local server session',pre,'Enter the generated local student email/password in real LoginPage; tap Login; assert Student callback, UID and saved session.','Generated local student; app-private runtime input.','Student authentication and real createSession complete; role and session are saved.'),
      'FULL-PB-AUTH-02':('A3 supporting prerequisite','Student-only identity is denied a committee session',pre,'Log in as the seeded student while requesting Committee; require the specific server committee-refusal message and no saved session.','Student has no committee membership.','The actual server membership guard refuses Committee; arbitrary connection failure cannot pass.'),
      'FULL-PB-AUTH-03':('C4-C7 supporting prerequisite','Committee identity receives an active authorised club session',pre,'Call production AuthManager login with Committee; check authenticated UID, role, session and chosen active membership.','Committee belongs to qa-full-club and qa-period-club.','Session belongs to one of the two active authorised clubs.'),
      'FULL-PB-AUTH-04':('A3 supporting prerequisite','Inactive club is refused by real local session function',pre,'Request Committee with the seeded inactive-club identity; require inactive-club refusal.','Only membership is in qa-inactive-club with isActive=false.','Login is refused with the active-club message.'),
      'FULL-PB-PROFILE-01':('S11/S12 partial display','Authenticated Profile loads persisted local totals',pre,'Authenticate Student; host production Profile wrapper; compare its server-loaded totals.','scpd_points=10; total_events=1; synthetic profile.','Profile shows 10 points and 1 joined event. This is not an award or reversal test.'),
      'FULL-PB-SCAN-01':('S7/S8 entry prerequisite','Authenticated Student scanner destination is implemented',pre,'Authenticate Student through the real local session function; host MainApp; tap Scan QR; require no Coming soon node.','Valid local Student session; no camera/token/biometric fixture.','An implemented scanner destination opens. A placeholder is an observed entry failure.'),
      'FULL-PB-COMMITTEE-01':('C4/C5/C7/C11 entry prerequisite','Authenticated Committee attendance destination is implemented',pre,'Authenticate Committee; load the event from server; host ApprovedEventFooter and tap Attendance; require no Coming soon node.','qa-full-event in an authorised seeded club.','An implemented attendance destination opens. Hosting the footer directly does not prove launcher navigation.'),
      'FULL-PB-C7-01':('C7/X6 partial connected procedure','Authenticated connected editor completes seeded forgotten checkout',pre,'Authenticate Committee; load ended event and existing checked-in participant from server; open real connected people/editor screen; enter checkout 25 minutes later; Save; reread server document.','qa-forgotten-event; one attended student; checkIn set; checkOut absent; minute-resolution parser.','Correct checkout persists and attended=true remains. Does not prove genuine QR acceptance, deployed permissions, points or the placeholder entry route.'),
      'FULL-PB-O3-01':('O3 partial connected procedure','Authenticated event statistics loads controlled server counts',pre,'Authenticate Committee; load real local event; host EventStatisticsPageFirebase; wait for participant query; inspect metric rows.','12 views; 5 sign-ups; 3 attended; all isolated server documents.','Connected page shows 12, 5 and 3. Unique/repeat view generation is outside this check.'),
      'FULL-PB-O3-02':('O3 partial connected procedure','Authenticated club statistics shows month and year event counts',pre,'Authenticate Committee; use real server role switch to qa-period-club; host ClubStatisticsPageFirebase; wait for overall count; inspect December and distinct yearly count.','Two November 2026 events; one December event; overall/year=3 and December=1.','Overall count is 3, December is 1, and a distinct yearly Total Events value is available. Missing year row fails the final assertion.'),
      'FULL-PB-SESSION-01':('S1 supporting session prerequisite','Valid local session validates and issues an access token',pre,'Authenticate Student; call actual validateSession and getAccessToken functions; inspect returned role and nonempty token without exporting values.','Generated local Student session.','Role is STUDENT and a nonempty access token is issued.'),
      'FULL-PB-SESSION-02':('S1 supporting session prerequisite','Revoked local session is rejected',pre,'Authenticate Student; revoke real local session; validate the same ID; require PERMISSION_DENIED.','Generated local session; no token/session IDs exported.','Revoked session cannot validate; unrelated exceptions cannot pass.')
    }

def append_local_scope(records):
    for row in records:
        key=row['case_key']
        if key.startswith(('PB-UAT-S7-','PB-UAT-S8-')):
            row['reason']='Local Student authentication now succeeds, but the authenticated scanner destination in 572550d is still Coming soon. Genuine QR/device/biometric capture cannot be exercised through that route.'
            row['supporting_evidence']='FULL-PB-AUTH-01 / FULL-PB-SCAN-01; local demo only. Supplied Student login now passes, but scanner entry fails and no completed attendance fixture exists.'
        elif key.startswith(('PB-UAT-C4-','PB-UAT-C5-','PB-UAT-C11-')):
            row['reason']='Local Committee authentication now succeeds, but the event attendance destination in 572550d is still Coming soon. Standalone projector checks do not exercise the complete authorised route.'
            row['supporting_evidence']='FULL-PB-AUTH-03 / FULL-PB-COMMITTEE-01; standalone projector checks remain separate.'
        elif key.startswith(('PB-UAT-C6-','PB-UAT-C7-')):
            row['reason']='Authenticated local connected-screen editing and persistence are now exercised. The complete launcher route remains a placeholder; genuine accepted QR attendance, deployed permissions and live-count latency are not established.'
            row['supporting_evidence']='FULL-PB-C7-01 plus local C6/C7 checks; FULL-PB-COMMITTEE-01 entry failure.'
        elif key.startswith('PB-UAT-O3-'):
            row['reason']='Authenticated local server-backed event/club statistics are now exercised through direct-hosted connected wrappers. Full launcher navigation, deployed permissions and view/participant inclusion policy remain outside this evidence.'
            row['supporting_evidence']='FULL-PB-O3-01 passes controlled 12/5/3 fixture; FULL-PB-O3-02 fails missing yearly event-count row.'
        elif key.startswith(('PB-UAT-S11-','PB-UAT-S12-')):
            row['reason']='Local authenticated Profile displays seeded persisted totals, but no genuine award/reversal ledger or corresponding processing exists in these synthetic fixtures. The supplied Student login now passes; its own participant query returned zero rows and no completed-attendance fixture.'
            row['supporting_evidence']='FULL-PB-PROFILE-01 is stored-total display only; no award/history acceptance claimed.'
        row['remaining_action']=row['remaining_action'].replace('provide working test login, enrolled-device','provide enrolled-device')
    return records
