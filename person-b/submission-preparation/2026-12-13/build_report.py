"""Build Person B's evidence-based contribution; does not execute app tests.

Run using a Python environment with reportlab. Inputs stay pinned to the
11 December evidence; preparing a document never creates a new test run.
"""
from pathlib import Path
import csv
import hashlib
import io
import json
import re
import xml.etree.ElementTree as ET
from collections import Counter
from html import escape

HERE = Path(__file__).resolve().parent
PERSON_B = HERE.parents[1]
QA = PERSON_B / 'latest-main/overlay/docs/qa'
OVERLAY = PERSON_B / 'latest-main/overlay'
SNAPSHOT = 'c83f0b05083daff85028fdef72b7d8e391bea9aa'
DATE = '2026-12-13'
BASE_URL = 'https://github.com/sanju470/s-CPD-Android-application/blob/person-b/person-b/latest-main/overlay/'


def read_json(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def save_json(path, value):
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


def save_csv(path, rows):
    out = io.StringIO(newline='')
    writer = csv.DictWriter(out, fieldnames=list(rows[0]))
    writer.writeheader()
    for row in rows:
        writer.writerow({k: '; '.join(v) if isinstance(v, list) else v for k, v in row.items()})
    path.write_bytes(out.getvalue().encode('utf-8'))


def md_table(headers, rows):
    def cell(x):
        return str(x).replace('|', '/').replace('\n', ' ')
    return '\n'.join(['| ' + ' | '.join(headers) + ' |', '| ' + ' | '.join(['---'] * len(headers)) + ' |'] +
                     ['| ' + ' | '.join(cell(x) for x in row) + ' |' for row in rows])


evidence = read_json(QA / 'evidence/latest-main-2026-12-11.json')
plan = read_json(QA / 'person-b-test-cases.json')
assert evidence['source_commit'] == plan['source_commit'] == SNAPSHOT
assert len(plan['cases']) == 36

# Verify original raw evidence and source inventories before using their results.
raw_files = [(x['file'], x['sha256']) for x in [evidence['local_run'], evidence['student_run']]]
raw_files += [(x['file'], x['sha256']) for x in evidence['existing_unit_regression']]
for name, expected in raw_files:
    assert hashlib.sha256((QA / 'evidence' / name).read_bytes()).hexdigest() == expected, name
for item in evidence['source_inventory']:
    assert hashlib.sha256((OVERLAY / item['path']).read_bytes()).hexdigest() == item['sha256'], item['path']
for key in ['local_run', 'student_run']:
    assert dict(Counter(t['outcome'] for t in evidence[key]['tests'])) == evidence[key]['counts']
for item in evidence['existing_unit_regression']:
    tree = ET.parse(QA / 'evidence' / item['file']).getroot()
    assert int(tree.attrib['tests']) == item['tests']
    assert int(tree.attrib['failures']) == int(tree.attrib['errors']) == int(tree.attrib['skipped']) == 0

method_ids = {}
for src in (OVERLAY / 'app/src/androidTest/java/com/example/myapplication').glob('*.kt'):
    s = src.read_text(encoding='utf-8-sig')
    for match in re.finditer(r'//\s*([A-Z][A-Z0-9-]+):[^\n]*\n\s*@Test\s+fun\s+(\w+)', s):
        method_ids[(src.stem, match[2])] = match[1]
methods = []
for key, layer, ev_id in [('local_run', 'Local instrumentation', 'E01'), ('student_run', 'Live student', 'E02')]:
    for test in evidence[key]['tests']:
        cls = test['class_name'].split('.')[-1]
        own = cls != 'ProfileContentTest'
        test_id = method_ids.get((cls, test['method']))
        if not own:
            test_id = 'MDP-PROFILE-' + str(sum(x['author'] == 'MDP' for x in methods) + 1).zfill(2)
        assert test_id, (cls, test['method'])
        finding = ('PB-F01' if test_id in ['RDY-PB-01', 'LIVE-PB-SCAN-01'] else
                   'PB-F02' if test_id == 'RDY-PB-03' else
                   'PB-O01' if test_id == 'UI-PB-O3-04' else '')
        methods.append({'test_id': test_id, 'class': test['class_name'], 'method': test['method'],
                        'layer': layer, 'author': 'Person B' if own else 'MDP', 'outcome': test['outcome'],
                        'executed_date': '2026-12-11', 'source_commit': SNAPSHOT, 'evidence_id': ev_id,
                        'evidence_file': 'docs/qa/evidence/' + evidence[key]['file'], 'finding_id': finding})
assert len(methods) == 27 and len({m['test_id'] for m in methods}) == 27
by_id = {m['test_id']: m for m in methods}

blockers = {
    'B01': 'Student scanner entry displays Coming soon; authentic QR/biometric capture unavailable through that route.',
    'B02': 'Committee attendance entry is a placeholder in a directly hosted container; approved committee fixture/access not supplied.',
    'B03': 'Own live participant query returned zero rows; genuine attended, incomplete and ledger/reversal fixtures unavailable.',
    'B04': 'Authentic sealed offline records, controlled clock/network processing and verification/reset setup not supplied.',
    'B05': 'Metric inclusion rules and full authenticated club/event fixtures need agreement.',
    'B06': 'Controlled admin anomaly/reversal actions, review fixtures and processing thresholds not supplied.'
}
records = []
for c in plan['cases']:
    cid = c['id']; refs = []; gaps = []; findings = []; assessment = ''
    if cid.startswith(('UAT-S7-', 'UAT-S8-')):
        refs = ['RDY-PB-01', 'LIVE-PB-SCAN-01']; gaps = ['B01', 'B02']; findings = ['PB-F01']
        assessment = 'Entry prerequisite failed. No authentic QR capture, biometric decision or accepted/rejected attendance was tested for this case.'
    elif cid.startswith(('UAT-S9-', 'UAT-S10-', 'UAT-X')):
        gaps = ['B01', 'B04']
        assessment = 'No case execution recorded. No authentic offline capture, timing/tamper/replay processing or sync result was verified.'
    elif cid.startswith(('UAT-S11-', 'UAT-S12-')):
        refs = ['LIVE-PB-PROFILE-01', 'LIVE-PB-PROFILE-02', 'LIVE-PB-HISTORY-01']; gaps = ['B01', 'B03']
        assessment = 'Own profile read and stored-total rendering passed; own participant count was zero. This does not verify the case-specific award, eligibility, incomplete status or removal reason.'
    elif cid.startswith(('UAT-C4-', 'UAT-C5-', 'UAT-C11-')):
        refs = ['RDY-PB-03']; gaps = ['B02', 'B04']; findings = ['PB-F02']
        assessment = 'Committee entry prerequisite failed in a direct-hosted component. No authenticated projector/session/offline QR journey was executed.'
    elif cid == 'UAT-C6-01':
        refs = ['LOCAL-PB-C6-01', 'RDY-PB-03']; gaps = ['B01', 'B02']; findings = ['PB-F02']
        assessment = 'Production count query passed on local synthetic records. Automatic UI updates following genuine accepted attendance and update latency were not tested.'
    elif cid == 'UAT-C7-01':
        refs = ['UI-PB-C7-01', 'UI-PB-C7-02'] + [f'LOCAL-PB-C7-{n:02}' for n in range(1, 8)]
        gaps = ['B02', 'B03']
        assessment = 'Two callback component checks and seven local persistence/connected-editor checks passed. No deployed committee authorization or genuine forgotten-checkout journey was executed.'
    elif cid.startswith(('UAT-A2-', 'UAT-A4-')):
        gaps = ['B03', 'B06']
        assessment = 'No case execution recorded. No controlled reversal, anomaly classification, review-list or repeated-failure processing fixture was exercised.'
    elif cid == 'UAT-O3-01':
        refs = ['UI-PB-O3-03', 'UI-PB-O3-04']; gaps = ['B02', 'B05']; findings = ['PB-O01']
        assessment = 'Controlled month navigation passed. Club participant-count check failed (five bookings versus three attended); expected metric needs confirmation. Authenticated aggregate journey not executed.'
    elif cid == 'UAT-O3-02':
        refs = ['UI-PB-O3-01', 'UI-PB-O3-02']; gaps = ['B02', 'B05']
        assessment = 'Controlled event-statistics UI passed for 12 views, five sign-ups and three attended, and for empty data. Authenticated retrieval and the complete committee journey were not executed.'
    else:
        raise AssertionError(cid)
    assert all(x in by_id for x in refs)
    records.append({'test_id': cid, 'requirements': c['story'], 'description': c['description'],
                    'priority': c['priority'], 'owner': 'Person B / Atif', 'source_commit': SNAPSHOT,
                    'status': 'Not run', 'status_scope': 'Complete acceptance journey',
                    'complete_journey_executed': False, 'case_execution_date': '',
                    'partial_evidence_date': '2026-12-11' if refs else '',
                    'partial_evidence_methods': refs, 'actual_result': assessment,
                    'dependency_ids': gaps, 'finding_ids': findings,
                    'retest': 'Not rerun during report preparation; agree snapshot and supply prerequisites before full-case execution.'})

acceptance_summary = {'Passed': 0, 'Failed': 0, 'Blocked': 0, 'Not run': 36}
document = {'prepared_date': DATE, 'source_commit': SNAPSHOT, 'execution_evidence_date': '2026-12-11',
            'status_scope': 'Complete acceptance journeys, not supplementary methods',
            'classification_rule': 'Not run means no complete case attempt is evidenced. Failed entry checks are recorded separately. A listed dependency does not establish that every dependent case was attempted; no dependent case is retrospectively marked Blocked or Failed.',
            'summary': acceptance_summary, 'dependencies': blockers, 'cases': records}
save_json(HERE / 'acceptance-results.json', document)
save_csv(HERE / 'acceptance-results.csv', records)
save_csv(HERE / 'method-results.csv', methods)

# Preserve the pre-finalisation case descriptions and add explicit result fields.
archive = QA / 'archive'
archive.mkdir(exist_ok=True)
for name in ['person-b-test-cases.json', 'person-b-test-plan.md']:
    path = QA / name
    destination = archive / (path.stem + '-2026-12-11' + path.suffix)
    if not destination.exists():
        destination.write_bytes(path.read_bytes())
plan['updated'] = DATE
plan['last_runtime_execution_date'] = '2026-12-11'
plan['finalisation_scope'] = 'Status/evidence reconciliation only; no new execution or assessment-build agreement.'
plan['complete_journey_outcomes'] = acceptance_summary
for c, record in zip(plan['cases'], records):
    assert c['id'] == record['test_id']
    c.update({'status': record['status'], 'status_scope': record['status_scope'],
              'actual_result': record['actual_result'], 'complete_journey_executed': False,
              'partial_evidence_methods': record['partial_evidence_methods'],
              'dependency_ids': record['dependency_ids'], 'finding_ids': record['finding_ids'],
              'results_register': '../../../../submission-preparation/2026-12-13/acceptance-results.json'})
save_json(QA / 'person-b-test-cases.json', plan)

plan_path = QA / 'person-b-test-plan.md'
plan_text = plan_path.read_text(encoding='utf-8-sig')
plan_text = plan_text.replace('Updated **11 December 2026**', 'Results reconciled **13 December 2026**; last app execution **11 December 2026**')
note = ('\n## Finalised result register for the recorded snapshot\n\n'
        'The [36-case result register](../../../../submission-preparation/2026-12-13/acceptance-results.md) gives an explicit full-journey status, partial evidence, dependencies and retest requirement for every design. '
        '**0 Passed / 0 Failed / 0 Blocked / 36 Not run** at the complete-journey level. '
        'Failed readiness methods and successful component checks remain separate. '
        'No complete case attempt is evidenced, so missing prerequisites are not retrospectively counted as 36 attempted Blocked tests. '
        'This is a finalised record of the available c83f0b0 evidence, not a claim that acceptance execution is finished.\n')
if '## Finalised result register for the recorded snapshot' not in plan_text:
    plan_text = plan_text.replace('\n## Ownership and fixed requirement rules', note + '\n## Ownership and fixed requirement rules')
for record in records:
    pattern = r'(### ' + re.escape(record['test_id']) + r':.*?\| \*\*Actual result\*\* \| )[^\n]*'
    replacement = ('Not run as a complete acceptance journey. ' + record['actual_result'] +
                   ' Evidence: ' + (', '.join(record['partial_evidence_methods']) or 'none for this case') +
                   '. Dependencies: ' + ', '.join(record['dependency_ids']) + '. |')
    plan_text, n = re.subn(pattern, lambda m: m[1] + replacement, plan_text, flags=re.S)
    assert n == 1, record['test_id']
plan_text = plan_text.replace('and confirmation that Person B owns it.', 'Person B owns O3 under the established split.')
plan_text = plan_text.replace('Final assessment should use the MDP release candidate expected on **1 December**; submission is **7 December 2026, 3:00pm UTC+8**.',
    'The brief originally expected a 1 December release candidate and a 7 December submission. Atif reports a possible extension to 14 December; confirm the amended deadline/time in Moodle. The final assessed snapshot is still to be agreed.')
plan_path.write_text(plan_text, encoding='utf-8')

inventory = [('E01', 'Local instrumentation transcript', QA / 'evidence' / evidence['local_run']['file']),
             ('E02', 'Credential-redacted live transcript', QA / 'evidence' / evidence['student_run']['file']),
             ('E03', 'Structured run results and source hashes', QA / 'evidence/latest-main-2026-12-11.json'),
             ('E04', 'Build transcript', QA / 'evidence/latest-main-build-2026-12-11.txt'),
             ('E05', 'Local run environment', QA / 'evidence/latest-main-Local-20261211-203242-environment.json'),
             ('E06', 'Live run environment', QA / 'evidence/latest-main-StudentReadOnly-20261211-203050-environment.json')]
inventory += [(f'E{n:02}', x['class_name'] + ' unit XML (MDP)', QA / 'evidence' / x['file'])
              for n, x in enumerate(evidence['existing_unit_regression'], 7)]
index = [{'evidence_id': key, 'description': desc, 'path': p.relative_to(OVERLAY).as_posix(),
          'bytes': p.stat().st_size, 'sha256': hashlib.sha256(p.read_bytes()).hexdigest()}
         for key, desc, p in inventory]
save_csv(HERE / 'evidence-index.csv', index)

register = '# Person B complete-journey result register\n\nPrepared 13 December 2026 from 11 December evidence on `' + SNAPSHOT + '`. No app tests were rerun.\n\n'
register += document['classification_rule'] + '\n\n**Full-journey outcomes: 0 Passed / 0 Failed / 0 Blocked / 36 Not run.**\n\n'
register += md_table(['Dependency', 'Meaning'], list(blockers.items())) + '\n\n'
for c in records:
    register += '## ' + c['test_id'] + ' - ' + c['description'] + '\n\n'
    register += md_table(['Field', 'Final record'], [
        ['Requirements', c['requirements']], ['Status', c['status'] + ' - complete journey'],
        ['Actual result', c['actual_result']], ['Partial methods (executed 11 December)', ', '.join(c['partial_evidence_methods']) or 'None'],
        ['Dependencies', ', '.join(c['dependency_ids'])], ['Finding', ', '.join(c['finding_ids']) or 'None established for this case'],
        ['Retest', c['retest']]]) + '\n\n'
(HERE / 'acceptance-results.md').write_text(register.rstrip() + '\n', encoding='utf-8')

findings = [
    ('PB-F01', 'Student attendance entry remains a placeholder', 'Confirmed entry failure on the recorded snapshot; suggested severity High.',
     'S7/S8 entry prerequisite; related downstream attendance cases remain unexecuted.',
     'Use the normal runner, approved student input and internet. The live suite authenticates against Firebase Auth/createSession. Direct-host MainApp with Student role, tap the Scan QR content description and assert no Coming soon node exists. The account-free readiness check hosts the same entry without authentication.',
     'Expected: the attendance route reaches an implemented scanner. Actual: Scan Attendance Coming soon remains and the no-placeholder assertion fails.',
     'RDY-PB-01 (E01), LIVE-PB-SCAN-01 (E02). These are two methods corroborating one entry defect, not two distinct defects.',
     'Student check-in/out cannot proceed through this route. No QR capture, biometric verification, sealed record or attendance write was exercised.',
     'Open on c83f0b0. Retest the entry on the agreed build, then separately execute each dependent journey using genuine fixtures.'),
    ('PB-F02', 'Committee event attendance entry remains a placeholder', 'Confirmed direct-hosted entry failure; suggested severity High. Authenticated committee access not assessed.',
     'Prerequisite relevant to C4/C5/C7/C11; does not prove an authenticated committee journey failed.',
     'With the local runner, directly host production ApprovedEventFooter for the synthetic approved event qa-readiness-event / qa-readiness-club. Tap Attendance and assert that no Coming soon node exists.',
     'Expected: an implemented attendance destination. Actual: Attendance Coming soon remains and the assertion fails.',
     'RDY-PB-03 (E01). The role/container setup is a test fixture; no real committee login or deployed authorization was verified.',
     'The tested event container cannot reach attendance controls. This is not evidence about server role enforcement or genuine projector/QR operation.',
     'Open on c83f0b0. Retest container navigation and then the real approved-committee route once access and event fixtures are available.'),
    ('PB-O01', 'Club participant count includes all bookings', 'Candidate metric discrepancy; not a confirmed requirement violation until the participant definition is agreed.',
     'O3 / UAT-O3-01 partial component evidence.',
     'Build five synthetic participant records for one December event; mark three attended. Feed production ClubStatistics.buildEventStats into ClubStatisticsPage, then inspect Average number of participants.',
     'Under the attended-only interpretation, expected 3; the current summary counts all five bookings. The check requiring 3 fails. Event-level statistics separately pass for 12 views / 5 sign-ups / 3 attended.',
     'UI-PB-O3-04 failed; UI-PB-O3-01, UI-PB-O3-02 and UI-PB-O3-03 passed (E01).',
     'Club/event terminology may be inconsistent. Component fixtures do not establish authenticated aggregate correctness. Do not relabel the failure as passed solely to match the current implementation.',
     'Pending definition confirmation and a focused retest. Retain raw failure even if a later agreed oracle changes the classification.')]

report = '# Person B - SQA final report contribution\n\n'
report += '**COMP3033 Coursework 2 | Atif | Prepared 13 December 2026**\n\n'
report += '**Contribution ready for assembly; not the combined group submission.** This document finalises the record of available evidence, not acceptance completion. Person A results are not included or independently verified here.\n\n'
report += '## 1. Assessment outcome\n\n'
report += 'The recorded build supports actual student authentication and own-profile reads, consistent display of stored totals, local participant persistence and connected attendance editing. The student scanner and directly hosted committee attendance entry still show placeholders. An empty live participant query supplies no genuine attendance/points history. The available evidence therefore does not support accepting the complete attendance, offline-sync, points/reversal or anomaly workflows.\n\n'
report += md_table(['Record', 'Value'], [['MDP commit tested', SNAPSHOT], ['Runtime evidence date', '11 December 2026'], ['Report preparation', '13 December 2026; no new runtime tests'], ['Release-candidate agreement', 'Not confirmed by MDP in the available handover'], ['Person B planned complete journeys', '36; all Not run as complete journeys'], ['Later reviewed MDP main', 'd23571a on 12 December; no results transferred to that build']]) + '\n\n'
report += md_table(['Executed layer', 'Passed', 'Failed', 'Scope'], [
    ['Person B local checks', 14, 3, '17 component/readiness/local-integration methods'],
    ['Existing MDP profile checks', 5, 0, '5 component regression methods'],
    ['Live supplied student checks', 4, 1, '5 UI/auth/read-only methods'],
    ['Existing MDP unit regression', 58, 0, 'Not SQA UAT coverage']]) + '\n\n'
report += 'The first two rows form the 22-method local run (19 passed / 3 failed). Local run: 78.659 seconds. Live run: 39.194 seconds. All eight local database/connected-editor checks passed. Four failed methods correspond to two entry failures and one metric question; the student entry is observed twice. There is no combined acceptance pass rate, and no full-journey pass is inferred from these layers.\n\n'
report += '<!-- pagebreak -->\n\n## 2. Scope, method and limitations\n\n'
report += 'Person B owns S7-S12, C4-C7/C11, A2/A4, X2-X7 and O3; X6 is traced through S11/C7. The 36 designs cover 20 distinct requirement/scenario IDs. Person A retains access, discovery, booking and event-management scope. C12/O1/O2 designs are a separate shared coverage item proposed for Person A; O3 is already Person B scope.\n\n'
report += 'Environment: Medium_Phone_API_37.0, emulator-5554. Local checks used LocalFirestoreTestRunner and isolated demo-sqa-local fixtures. Live checks used AndroidJUnitRunner against the supplied Firebase project and approved account. A test-only build patch restores the instrumentation Compose BOM and selects the local runner only when requested. No production Kotlin was edited.\n\n'
report += 'Compose tests host production screens/containers directly. LoginPage calls real authentication/session services, and the live scanner check uses that authenticated state, but the suite does not automate the entire launcher-to-final-business-outcome journey. Directly injecting committee context is not a committee login or a deployed permission test. Callback-only editor checks are identified separately from connected editor/transaction tests.\n\n'
report += 'The live participant server query returned zero rows. A successful scoped empty read is not evidence of correct attendance history, eligibility, awarding, duplication handling or reversal. Real committee access, second-student/device fixtures, genuine QR/biometric inputs, offline records, ledger histories and controlled reset/clock/network procedures remain unavailable. The 10-second requirement remains the test oracle; results from the historical unmerged 15-second QR prototype are not pooled here.\n\n'
report += 'Shared business data was read-only: no shared booking/event/attendance/profile/points records were changed. Authentication necessarily created a session; cleanup requested revocation, signed out and removed private credentials. Revocation was requested, not independently proven server-side. Writes occurred only in the disposable local demo database. No credentials or personal profile screenshots are included.\n\n'
report += 'Status rule: Passed/Failed require an executed assertion at the stated layer. Blocked would require evidence of an attempted full case stopped by a dependency. No complete attempt of the 36 designs is recorded, so they remain Not run; listed dependencies and failed entry prerequisites explain why, without inventing 36 attempted blocked runs. Preparation on 13 December did not rerun, extend or upgrade 11 December results.\n\n'
report += '## 3. Reproduction and evidence\n\n'
report += 'Use a separate MDP checkout pinned to the tested commit. Apply only the c83f0b0-compatible Person B androidTest sources, the test-build patch and documented run scripts. Keep local-demo and live-student runs separate. Use runtime credential prompts; do not store credentials in source or pass them in published command lines. See the run instructions and source-hash inventory in the accompanying repository. This report does not include invented screenshots of the app.\n\n'
report += f'[Pinned-run instructions]({BASE_URL}docs/qa/latest-main/README.md) | [Execution record]({BASE_URL}docs/qa/latest-main/execution-2026-12-11.md)\n\n'
for f in findings:
    report += '<!-- pagebreak -->\n\n## ' + f[0] + ' - ' + f[1] + '\n\n'
    for label, value in zip(['Classification', 'Requirements/scope', 'Reproduction', 'Expected and actual', 'Methods/evidence', 'Impact and limits', 'Retest status'], f[2:]):
        report += '**' + label + ':** ' + value + '\n\n'

report += '<!-- pagebreak -->\n\n## 4. Complete-journey result register\n\n'
report += '**0 Passed / 0 Failed / 0 Blocked / 36 Not run.** Partial-method references do not replace full-case execution. The original seven-field designs remain in the test plan; this section supplies the execution record and traceability for every case.\n\n'
report += md_table(['Dependency', 'Recorded limitation'], list(blockers.items())) + '\n\n'
report += '### Existing MDP unit regression (separate layer)\n\n' + md_table(['Class', 'Passed / failed', 'Evidence'], [[x['class_name'], str(x['tests']) + ' / 0', 'E' + str(i).zfill(2)] for i, x in enumerate(evidence['existing_unit_regression'], 7)]) + '\n\n'
for start in range(0, len(records), 6):
    report += '<!-- pagebreak -->\n\n### Acceptance cases ' + str(start + 1) + '-' + str(min(start + 6, len(records))) + '\n\n'
    report += md_table(['Case / requirement / status', 'Actual result and remaining gap', 'Partial methods / dependencies'], [
        [c['test_id'] + ' / ' + c['requirements'] + ' / NOT RUN: ' + c['description'], c['actual_result'],
         (', '.join(c['partial_evidence_methods']) or 'No direct case evidence') + '. Dependencies: ' + ', '.join(c['dependency_ids']) + ('. Finding: ' + ', '.join(c['finding_ids']) if c['finding_ids'] else '')]
        for c in records[start:start + 6]]) + '\n\n'

for start in [0, 14]:
    report += '<!-- pagebreak -->\n\n## 5. Supplementary method outcomes' + (' (continued)' if start else '') + '\n\n'
    report += 'All methods below executed on 11 December against c83f0b0. E01 = local transcript; E02 = live transcript. MDP-PROFILE IDs are reporting aliases, not new Person B tests. Full class/method names and metadata are preserved in method-results.csv.\n\n'
    report += md_table(['ID / layer / author', 'Class and exact method', 'Result / evidence / finding'], [
        [m['test_id'] + ' / ' + m['layer'] + ' / ' + m['author'], m['class'].split('.')[-1] + '#' + m['method'],
         m['outcome'] + ' / ' + m['evidence_id'] + (' / ' + m['finding_id'] if m['finding_id'] else '')]
        for m in methods[start:start + 14]]) + '\n\n'
report += '<!-- pagebreak -->\n\n## 6. Evidence index and provenance\n\n'
report += 'All paths below are relative to person-b/latest-main/overlay. The two instrumentation transcripts, three unit-result XML files and all seven source/build entries (six Kotlin files plus the test build file) matched their previously recorded SHA-256 values. The remaining supporting files were hashed for this index. No raw run was edited.\n\n'
for item in index:
    report += '**' + item['evidence_id'] + ' - ' + item['description'] + '**\n\n'
    report += '[' + Path(item['path']).name + '](' + BASE_URL + item['path'] + ')\n\n'
    report += 'SHA-256: `' + item['sha256'] + '`\n\n'
report += '<!-- pagebreak -->\n\n## 7. Quality conclusion and group-report assembly\n\n'
report += 'The available record supports selected rendering, authentication/read and local persistence behaviours only. It does not demonstrate acceptance of complete attendance, offline synchronisation, point awarding/reversal or suspicious-record processing. Retain both entry failures and the candidate statistics discrepancy, with their distinct scopes. Missing functionality/setup must be reported transparently rather than replaced by mocked success. No conclusion is made about untested behaviour on d23571a or a later build.\n\n'
report += 'Before a combined submission, agree the assessed snapshot and reconcile any newer-build evidence; obtain Person A\'s matching source, runner and raw evidence; correct and rerun the callback-timeout-sensitive role test with role-verified fixtures or document the unresolved limitation; resolve C12/O1/O2 ownership; then merge both partners\' case-level records and failure reports. Keep build/layer/run counts separate. Do not sum Person A\'s claimed passes with the 36 unexecuted Person B journeys or the 58 MDP unit checks.\n\n'
report += 'Person B\'s contribution and case records are ready for assembly for the recorded c83f0b0 snapshot. They remain an honest incomplete acceptance record. Person A results and group-wide conclusions are pending integration. The shared test-plan PDF, Kotlin sources and final combined report PDF must ultimately be assembled into the named coursework ZIP. Confirm the Moodle deadline and actual SQA/MDP group IDs before naming/uploading it.\n'
(HERE / 'person-b-report.md').write_text(report, encoding='utf-8')

# Small Markdown renderer: keep editable text and PDF content in sync.
from reportlab.lib import colors
from reportlab.lib.enums import TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, PageBreak, KeepTogether

styles = getSampleStyleSheet()
styles.add(ParagraphStyle(name='ReportBody', fontName='Helvetica', fontSize=9.3, leading=13.1, spaceAfter=8, textColor=colors.HexColor('#243247')))
styles.add(ParagraphStyle(name='ReportCell', parent=styles['ReportBody'], fontSize=8.1, leading=11, spaceAfter=0, splitLongWords=True))
styles.add(ParagraphStyle(name='ReportHead', parent=styles['ReportCell'], fontName='Helvetica-Bold', textColor=colors.white))
styles['Title'].fontSize = 24; styles['Title'].leading = 29; styles['Title'].textColor = colors.HexColor('#15385b')
for name in ['Heading1', 'Heading2', 'Heading3']:
    styles[name].textColor = colors.HexColor('#15385b')
    styles[name].spaceBefore = 10; styles[name].spaceAfter = 9


def inline(text):
    for a, b in [('–', '-'), ('—', '-'), ('’', "'"), ('‘', "'"), ('“', '"'), ('”', '"'), ('\u00a0', ' ')]:
        text = text.replace(a, b)
    text = escape(text).replace('`', '')
    text = re.sub(r'\[([^\]]+)\]\((https://[^)]+)\)', r'<link href="\2" color="#1b5e91">\1</link>', text)
    return re.sub(r'\*\*(.+?)\*\*', r'<b>\1</b>', text)


def paragraph(s, style='ReportBody'):
    return Paragraph(inline(s), styles[style])


def render_pdf(markdown, path):
    flow = []; lines = markdown.splitlines(); i = 0
    while i < len(lines):
        line = lines[i].strip()
        if not line:
            i += 1; continue
        if line == '<!-- pagebreak -->':
            flow.append(PageBreak()); i += 1; continue
        if line.startswith('|'):
            rows = []
            while i < len(lines) and lines[i].strip().startswith('|'):
                cells = [x.strip() for x in lines[i].strip().strip('|').split('|')]
                if not all(re.fullmatch(r':?-+:?', x) for x in cells): rows.append(cells)
                i += 1
            n = len(rows[0]); widths = ([160, 335] if n == 2 else [135, 220, 140] if n == 3 else [130, 42, 42, 281])
            data = [[paragraph(c, 'ReportHead' if r == 0 else 'ReportCell') for c in row] for r, row in enumerate(rows)]
            t = Table(data, colWidths=widths, repeatRows=1, hAlign='LEFT')
            t.setStyle(TableStyle([('BACKGROUND', (0, 0), (-1, 0), colors.HexColor('#15385b')), ('VALIGN', (0, 0), (-1, -1), 'TOP'), ('LEFTPADDING', (0, 0), (-1, -1), 7), ('RIGHTPADDING', (0, 0), (-1, -1), 7), ('TOPPADDING', (0, 0), (-1, -1), 7), ('BOTTOMPADDING', (0, 0), (-1, -1), 7), ('ROWBACKGROUNDS', (0, 1), (-1, -1), [colors.HexColor('#f1f5f9'), colors.white]), ('LINEBELOW', (0, 0), (-1, -1), .35, colors.HexColor('#d6e0e8'))]))
            flow.extend([t, Spacer(1, 10)]); continue
        heading = re.match(r'^(#{1,3}) (.*)', line)
        if heading:
            level = len(heading[1]); flow.append(paragraph(heading[2], {1: 'Title', 2: 'Heading1', 3: 'Heading2'}[level])); i += 1; continue
        flow.append(paragraph(line)); i += 1
    def footer(canvas, doc):
        canvas.saveState(); canvas.setStrokeColor(colors.HexColor('#d6e0e8')); canvas.line(50, 39, 545, 39)
        canvas.setFillColor(colors.HexColor('#53677c')); canvas.setFont('Helvetica', 8)
        canvas.drawString(50, 26, 'COMP3033 | Person B / Atif | c83f0b0 | Prepared 13 Dec 2026')
        canvas.drawRightString(545, 26, str(doc.page)); canvas.restoreState()
    doc = SimpleDocTemplate(str(path), pagesize=A4, rightMargin=50, leftMargin=50, topMargin=44, bottomMargin=53,
                            title='Person B - SQA Final Report Contribution', author='Atif', subject='Recorded c83f0b0 evidence; group assembly pending')
    doc.build(flow, onFirstPage=footer, onLaterPages=footer)

pdf_dir = HERE / 'output/pdf'; pdf_dir.mkdir(parents=True, exist_ok=True)
render_pdf(report, pdf_dir / 'PersonB_Final_Report_Contribution.pdf')
print(json.dumps({'complete_journeys': acceptance_summary, 'supplementary_methods': len(methods),
                  'evidence_files_hash_verified': len(raw_files), 'source_build_hashes_verified': len(evidence['source_inventory']),
                  'new_app_tests_executed': False, 'pdf': str(pdf_dir / 'PersonB_Final_Report_Contribution.pdf')}))
