"""Generate the Group 11 / MDP K delivery from pinned sources and raw records.

Requires ReportLab and pypdf. Does not execute tests or access Firebase.
Original attachment inputs are read locally; the delivery preserves extracted
case designs, source hashes and fresh execution records without private inputs.
"""
from pathlib import Path
import json,re,csv,io,hashlib,zipfile,shutil,sys,xml.etree.ElementTree as ET
sys.dont_write_bytecode=True
from collections import Counter
from html import escape
from pypdf import PdfReader
from reportlab.lib import colors
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import getSampleStyleSheet,ParagraphStyle
from reportlab.platypus import SimpleDocTemplate,Paragraph,Spacer,Table,TableStyle,PageBreak,KeepTogether
from submission_scope import supplementary_designs,deferral_records

HERE=Path(__file__).resolve().parent
WORKSPACE=HERE.parents[2]
INPUT=WORKSPACE/'tmp/final-delivery-2026-12-14'
WORK=Path(r'C:\Users\Atif\.codex\worktrees\person-b-final-572550d\Group-K-Scpd-Tracker')
SNAPSHOT='572550dfd3485a7ab6e6a6a7b6dbc0ad3595112b'
EVIDENCE=HERE/'Evidence'
SOURCES=HERE/'Source/app/src/androidTest/java/com/example/myapplication'
DATE='2026-12-14'

def load(path):return json.loads(path.read_text(encoding='utf-8-sig'))
def save(path,data):path.write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def digest(path):return hashlib.sha256(path.read_bytes()).hexdigest()
def csvout(name,rows):
 out=io.StringIO(newline='');w=csv.DictWriter(out,fieldnames=list(rows[0]));w.writeheader()
 for row in rows:w.writerow({k:'; '.join(v) if isinstance(v,list) else v for k,v in row.items()})
 (HERE/name).write_bytes(out.getvalue().encode('utf-8'))
def clean(s):return re.sub(r'\s+',' ',s).strip()
def human(s):
 s=re.sub(r'^uat_[A-Z]\d+_\d+[a-z]?_','',s)
 return re.sub(r'(?<=[a-z0-9])(?=[A-Z])',' ',s).replace('_',' ').capitalize()

# Preserve the supplied plan as data, rather than importing its stale ownership
# and cross-version claims into the final group narrative.
plan_text=(INPUT/'partner-plan.txt').read_text(encoding='utf-8')
heads=list(re.finditer(r'(?m)^Test ID (UAT-[A-Z]\d+-\d+[a-z]?)\s*\n',plan_text))
labels=['User story / requirement','Test title','Description','Priority','Test approach','Preconditions','Test data','Test steps','Expected result','Owner']
a_cases=[]
for i,m in enumerate(heads):
 block=plan_text[m.end():heads[i+1].start() if i+1<len(heads) else len(plan_text)]
 values={};matches=list(re.finditer(r'(?m)^('+'|'.join(re.escape(x) for x in labels)+r')(?:[ \t]|$)',block))
 for j,label in enumerate(matches):values[label[1]]=clean(block[label.end():matches[j+1].start() if j+1<len(matches) else len(block)])
 assert all(x in values for x in labels[:-1]),m[1]
 method=clean(values['Test title']);description=values['Description']
 if description.startswith('uat_'):description=human(description)
 expected=values['Expected result']
 if expected.startswith('uat_'):expected=human(expected)
 a_cases.append({'case_key':'PA-'+m[1],'original_id':m[1],'owner':'Person A / Sanjivan','requirements':[values['User story / requirement'].split()[0]],
  'description':description,'priority':values['Priority'],'approach':values['Test approach'],'pre_conditions':values['Preconditions'],
  'test_data':values['Test data'],'procedure':[values['Test steps']],'expected_result':expected,'method':method})
assert len(a_cases)==73 and len({c['case_key'] for c in a_cases})==73
source_map={}
for p in SOURCES.glob('*.kt'):
 for match in re.finditer(r'fun (uat_([A-Z]\d+)_(\d+[a-z]?)_\w+)\(',p.read_text(encoding='utf-8-sig')):
  source_map['UAT-'+match[2]+'-'+match[3]]=(p.stem,match[1])
for c in a_cases:
 assert c['original_id'] in source_map,c['original_id']
 c['class'],c['method']=source_map[c['original_id']]

old_b=load(HERE.parent/'latest-main/overlay/docs/qa/person-b-test-cases.json')
b_cases=[]
for c in old_b['cases']:
 b_cases.append({'case_key':'PB-'+c['id'],'original_id':c['id'],'owner':'Person B / Atif','requirements':[x.strip() for x in c['story'].split(';')],
  'description':c['description'],'priority':c['priority'],'approach':'Planned complete acceptance journey; partial methods recorded separately',
  'pre_conditions':c['pre_conditions'],'test_data':c['test_data'],'procedure':c['procedure'],'expected_result':c['expected_result']})
assert len(b_cases)==36
all_cases=a_cases+b_cases
priorities={}
for line in (EVIDENCE/'assessed-user-stories.md').read_text(encoding='utf-8').splitlines():
 fields=[x.strip() for x in line.split('|')]
 if len(fields)>3 and re.fullmatch(r'[SCAOX]\d+',fields[1]):
  priorities[fields[1]]=next((x for x in reversed(fields[2:]) if x in ['M','N']),'Unspecified')
for case in all_cases:
 values=[priorities.get(x,'Unspecified') for x in case['requirements']]
 case['priority']='M' if 'M' in values else 'N' if values and all(x=='N' for x in values) else 'Unspecified in requirements'

runs=[]
for mode in ['normal','local','live','full-local']:
 path=EVIDENCE/(mode+'-results.json')
 if path.exists():runs+=load(path)
assert runs and all(r['complete'] for r in runs),'Do not finalise an incomplete instrumentation launch as a completed run'
methods=[]
for run in runs:
 assert digest(EVIDENCE/run['file'])==run['sha256']
 for t in run['tests']:
  methods.append({**t,'mode':run['mode'],'evidence':run['file'],'execution_date':DATE,'source_commit':SNAPSHOT})
assert len({(x['class'],x['method']) for x in methods})==len(methods),'Separate repeated runs before counting unique methods'
by_method={(x['class'].split('.')[-1],x['method']):x for x in methods}

for c in a_cases:
 key=(c['class'],c['method']);assert key in by_method,key
 raw=by_method[key];c.update({'source_commit':SNAPSHOT,'raw_outcome':raw['raw_outcome'],'evidence':raw['evidence'],'actual_result':raw['detail'] or 'The implemented assertions passed at the stated test layer.'})
 if raw['raw_outcome']=='Skipped':
  if 'NOT IMPLEMENTED:' in raw['detail']:
   c['outcome']='Failed (source inspection)';c['evidence_scope']='Declarative skip marker plus pinned-source inspection; not an executed UI failure'
  else:c['outcome']='Blocked';c['evidence_scope']='Assumption/dependency; business assertion not completed'
 else:c['outcome']=raw['raw_outcome'];c['evidence_scope']=c['approach']

# Supplementary methods have their own IDs, independently of full-journey IDs.
method_ids={}
for p in SOURCES.glob('PersonB*.kt'):
 for match in re.finditer(r'//\s*([A-Z][A-Z0-9-]+):[^\n]*\n\s*@Test\s+fun\s+(\w+)',p.read_text(encoding='utf-8-sig')):
  method_ids[(p.stem,match[2])]=match[1]
for m in methods:
 cls=m['class'].split('.')[-1]
 m['author']='Person A' if cls.startswith('PersonA') else 'Person B' if cls.startswith('PersonB') else 'MDP'
 m['test_id']=method_ids.get((cls,m['method']),next((c['case_key'] for c in a_cases if c['class']==cls and c['method']==m['method']),cls+'#'+m['method']))

lookup={m['test_id']:m for m in methods if m['author']=='Person B'}
for c in b_cases:
 original=next(x for x in old_b['cases'] if x['id']==c['original_id'])
 refs=list(original.get('partial_evidence_methods',[]))
 if c['original_id'].startswith(('UAT-S7-','UAT-S8-')):refs+=['FULL-PB-AUTH-01','FULL-PB-SCAN-01']
 if c['original_id'].startswith(('UAT-C4-','UAT-C5-','UAT-C11-')):refs+=['FULL-PB-AUTH-03','FULL-PB-COMMITTEE-01']
 if c['original_id'].startswith(('UAT-S11-','UAT-S12-')):refs+=['FULL-PB-PROFILE-01']
 if c['original_id']=='UAT-C7-01':refs+=['FULL-PB-C7-01']
 if c['original_id']=='UAT-O3-01':refs+=['FULL-PB-O3-02']
 if c['original_id']=='UAT-O3-02':refs+=['FULL-PB-O3-01']
 if c['original_id']=='UAT-C4-01':refs+=['QR-PB-C4-01','QR-PB-UI-01','QR-PB-UI-02']
 if c['original_id'].startswith('UAT-X2-'):refs+=['QR-PB-X2-01','QR-PB-X2-02']
 refs=[x for x in dict.fromkeys(refs) if x in lookup]
 c.update({'source_commit':SNAPSHOT,'outcome':'Not run','raw_outcome':'No complete case execution','partial_methods':refs,
  'actual_result':'Complete journey not executed. '+('Snapshot supplementary methods: '+', '.join(x+'='+lookup[x]['raw_outcome'] for x in refs)+'. ' if refs else 'No direct case execution record. ')+'These checks do not establish the planned authenticated business outcome.',
  'evidence':'; '.join(dict.fromkeys(lookup[x]['evidence'] for x in refs)),
  'evidence_scope':'Complete journey status; partial methods have separate outcomes'})
 if c['original_id']=='UAT-C4-01':c['actual_result']='Full authenticated projector/mirroring journey not run. Standalone projector UI and 10-second timing checks executed separately; the results below do not establish deployment or room/projector readability.'
 if c['original_id'].startswith('UAT-X2-'):c['actual_result']='Full camera/biometric/relay journey not run. Token expiry/grace logic was checked separately against the unchanged 10-second oracle; no biometric completion or live attack was exercised.'
 if c['original_id'].startswith(('UAT-S11-','UAT-S12-')):
  fixture=EVIDENCE/'live-fixture-observations.json'
  if not fixture.exists():c['actual_result']='Full award/history/reversal journey not run. No usable genuine attendance/ledger fixture was obtained in this snapshot run. Older c83f0b0 reads are historical, not new-build evidence.'
  else:c['actual_result']='Full award/history/reversal journey not run. The supplied live participant query returned zero own records; no completed attendance was present. Stored-total rendering and an empty reader-consistency result do not establish points awarding, eligibility or reversal.'

# Keep the full-journey disposition separate from new authenticated local evidence.
local_case_links={'UAT-C7-01':'FULL-PB-C7-01','UAT-O3-01':'FULL-PB-O3-02','UAT-O3-02':'FULL-PB-O3-01'}
for c in b_cases:
 if c['original_id'] in local_case_links:
  m=lookup[local_case_links[c['original_id']]]
  c['local_connected_execution']=m['raw_outcome']+' / '+m['test_id']
  c['outcome']=m['raw_outcome']+' (local Firebase)'
  c['raw_outcome']=m['raw_outcome']
  c['approach']='Automated local Firebase acceptance procedure; connected production screen hosted directly'
  c['actual_result']='Authenticated local connected-screen case procedure: '+c['local_connected_execution']+'. '+('The seeded checkout persisted and attendance remained true.' if c['original_id']=='UAT-C7-01' else 'The controlled event screen showed 12 views, 5 sign-ups and 3 attended.' if c['original_id']=='UAT-O3-02' else 'Overall 3 and December 1 loaded; final assertion failed because the separate yearly event-count row is absent.')+' Real local Auth/session functions and server-backed wrappers were used. Complete launcher navigation, deployed permissions, genuine QR capture and point processing are outside this result.'
  c['evidence_scope']='Local Auth + unchanged session functions + Firestore + directly hosted production connected screen; not a deployed end-to-end pass'
  c['evidence']=m['evidence']
  c['class']=m['class'].split('.')[-1];c['method']=m['method']
  c['scope_disposition']='Executed - local Firebase connected procedure'
  c['scope_reason']='The designed screen/data procedure was executed with controlled local fixtures. The app launcher attendance entry remains a separate failed prerequisite.'
  c['full_business_procedure_automated']=False
  c['local_case_procedure_automated']=True
  c['remaining_action']='Retest the complete launcher path and deployed permissions after the entry/build/backend prerequisites are resolved.'
supplementary=supplementary_designs(methods)
deferrals=deferral_records(b_cases)
for case in b_cases:
 if case['outcome']!='Not run':continue
 deferred=next(x for x in deferrals if x['case_key']==case['case_key'])
 case.update({'scope_disposition':deferred['scope_disposition'],'scope_reason':deferred['reason'],
              'full_business_procedure_automated':False,'local_case_procedure_automated':False,'remaining_action':deferred['remaining_action']})
save(HERE/'supplementary-check-designs.json',supplementary)
csvout('supplementary-check-designs.csv',supplementary)
save(HERE/'deferred-scope.json',deferrals)
csvout('deferred-scope.csv',deferrals)
save(HERE/'case-records.json',{'prepared_date':DATE,'sqa_group':'11','mdp_group':'K','snapshot':SNAPSHOT,
 'coverage_status':'Partial automated assessment; 3 Person B case procedures executed with local Firebase fixtures (2 passed, 1 failed); 33 procedures remain unexecuted. No complete deployed launcher acceptance is claimed.',
 'cases':all_cases})
csvout('case-records.csv',[{k:c.get(k,'') for k in ['case_key','original_id','owner','requirements','description','approach','outcome','raw_outcome','actual_result','evidence','evidence_scope']} for c in all_cases])
csvout('method-results.csv',methods)

units=[]
unit_dir=EVIDENCE/'unit-results';unit_dir.mkdir(exist_ok=True)
for path in sorted((WORK/'app/build/test-results/testDebugUnitTest').glob('TEST-*.xml')):
 root=ET.parse(path).getroot();shutil.copy2(path,unit_dir/path.name)
 units.append({'class':root.attrib.get('name',path.stem),'tests':int(root.attrib['tests']),'failures':int(root.attrib['failures']),'errors':int(root.attrib['errors']),'skipped':int(root.attrib.get('skipped',0)),'evidence':'unit-results/'+path.name})
assert units,'Unit regression result files unavailable'
save(EVIDENCE/'unit-summary.json',units)
stories={m[1] for m in re.finditer(r'(?m)^\|\s*([SCAOX]\d+)\s*\|',(EVIDENCE/'assessed-user-stories.md').read_text(encoding='utf-8'))}
coverage={story:[c['case_key'] for c in all_cases if story in c['requirements']] for story in sorted(stories,key=lambda s:(s[0],int(s[1:])))}
assert len(stories)==39 and all(coverage.values()),'A current requirement is missing from the combined plan'
csvout('requirement-coverage.csv',[{'requirement':s,'case_keys':ids,'coverage_scope':'Design coverage only; see execution-layer limitations'} for s,ids in coverage.items()])

styles=getSampleStyleSheet()
styles.add(ParagraphStyle(name='BodyX',fontName='Helvetica',fontSize=9,leading=12.5,spaceAfter=7,textColor=colors.HexColor('#243247')))
styles.add(ParagraphStyle(name='CellX',parent=styles['BodyX'],fontSize=8,leading=10.7,spaceAfter=0,splitLongWords=True))
styles.add(ParagraphStyle(name='HeadX',parent=styles['CellX'],fontName='Helvetica-Bold',textColor=colors.white))
styles['Title'].fontSize=23;styles['Title'].leading=28;styles['Title'].textColor=colors.HexColor('#143854')
for n in ['Heading1','Heading2','Heading3']:styles[n].textColor=colors.HexColor('#143854')
def norm(s):
 for a,b in [('–','-'),('—','-'),('’',"'"),('‘',"'"),('“','"'),('”','"'),('\u00a0',' '),('\u2192',' to ')]:s=s.replace(a,b)
 return s
def p(s,style='BodyX'):
 s=escape(norm(str(s)));s=re.sub(r'\*\*(.*?)\*\*',r'<b>\1</b>',s)
 return Paragraph(s,styles[style])
def table(headers,rows,widths=None):
 if widths is None:widths={2:[125,370],3:[105,245,145],4:[90,160,90,155],5:[80,75,75,75,190]}[len(headers)]
 t=Table([[p(x,'HeadX') for x in headers]]+[[p(x,'CellX') for x in row] for row in rows],colWidths=widths,repeatRows=1,hAlign='LEFT')
 t.setStyle(TableStyle([('BACKGROUND',(0,0),(-1,0),colors.HexColor('#143854')),('VALIGN',(0,0),(-1,-1),'TOP'),('LEFTPADDING',(0,0),(-1,-1),6),('RIGHTPADDING',(0,0),(-1,-1),6),('TOPPADDING',(0,0),(-1,-1),6),('BOTTOMPADDING',(0,0),(-1,-1),6),('ROWBACKGROUNDS',(0,1),(-1,-1),[colors.HexColor('#eff4f8'),colors.white]),('LINEBELOW',(0,0),(-1,-1),.3,colors.HexColor('#d5e0e8'))]))
 return t
def heading(text,level=1):return p(text,'Heading'+str(level))
def pdf(path,flow,title):
 def footer(canvas,doc):
  canvas.saveState();canvas.setStrokeColor(colors.HexColor('#d5e0e8'));canvas.line(50,38,545,38);canvas.setFont('Helvetica',8);canvas.setFillColor(colors.HexColor('#50647a'));canvas.drawString(50,25,'COMP3033 | SQA 11 / MDP K | 572550d | 14 Dec 2026');canvas.drawRightString(545,25,str(doc.page));canvas.restoreState()
 doc=SimpleDocTemplate(str(path),pagesize=A4,leftMargin=50,rightMargin=50,topMargin=43,bottomMargin=52,title=title,author='SQA Group 11 - Atif and Sanjivan')
 doc.build(flow,onFirstPage=footer,onLaterPages=footer)

cover=[p('s-CPD - Combined Test Plan','Title'),p('COMP3033 Coursework 2 | SQA Group 11 / MDP Group K | Atif and Sanjivan'),
 p('**Scope status: partial automated assessment.** The delivered source contains 73 Person A methods and 39 Person B supplementary methods (including declared skip markers). Three Person B case procedures now have local Firebase outcomes (2 passed, 1 failed); 33 planned procedures remain deferred. Local outcomes do not establish complete deployed launcher journeys.'),
 table(['Document control','Value'],[['Assessment snapshot',SNAPSHOT],['Plan finalised',DATE],['Requirements',"docs/User Stories.md at the selected commit; all 39 IDs have at least one design"],['Design inventory','73 Person A cases + 36 Person B cases = 109 distinct designs, with overlap where several cases cover a story'],['Source basis','Attached fixed Person A package; Person B lecture-format designs and snapshot-compatible Kotlin sources']]),
 heading('1. Scope and ownership'),p('Person A covers login/access, discovery, booking, event lifecycle, membership and calendars. Person B covers attendance, QR, offline sync, points/reversals, exceptional attendance and the primary O3 statistics scope. Person A\'s additional O3 checks are retained as supplementary coverage, including the yearly-count assertion. C12/O1/O2 are now included in Person A\'s fixed package; the earlier allocation gap is closed.'),
 p('Canonical case keys use PA-UAT-... and PB-UAT-... throughout this delivery. Original IDs remain traceable to the Kotlin class/method and the author\'s design. In particular PA-UAT-O3-01 and PB-UAT-O3-01 are different designs; they are not duplicate executions or interchangeable outcomes.'),
 p('The user selected the partner\'s 572550d snapshot for delivery. This is an explicit coursework testing cut-off, not a claim that MDP confirmed it as the official release candidate. Newer main 5df82f5 includes scanner/device/offline changes after this cut-off; those changes are not assessed here.'),
 heading('2. Strategy and limitations'),p('Apply equivalence partitions, boundary values, state transitions and negative tests to the current stories. Use Kotlin Compose instrumented tests in androidTest. Controlled component/UI checks, source-inspection markers, local manager/database checks and actual live account checks keep separate outcomes. MDP unit tests are supplementary regression evidence, not SQA UAT coverage. The scope appendix gives a specific dependency and remaining action for each deferred journey. Justification records the limitation; it does not create execution evidence or complete the missing automation.'),
 p('Missing deployed roles, genuine attendance/ledger fixtures, controlled clocks, real QR/biometrics and approved shared reset/write procedures limit full journeys. Shared business records are read-only; disposable local Firestore fixtures are used for persistence checks. The original 10-second QR requirement is retained; the selected implementation uses 7-second slots and additional validation tolerance.')]
cover += [PageBreak(),heading('3. Environment and execution rules'),table(['Item','Configuration'],[['Application','s-CPD, application ID com.scpd_tracker.myapplication, namespace com.example.myapplication'],['Build','MDP wrapper/AGP/Kotlin configuration at 572550d; instrumentation Compose BOM restored by the test-only patch'],['Device','Medium_Phone_API_37.0 / emulator-5554'],['Local backends','demo-sqa-local: Firestore-only checks. demo-sqa-full: Auth 9099, Firestore 8085, Functions 5001 with unchanged pinned session backend. Disposable allow-all fixture rules, never deployed.'],['Live backend','Approved supplied student only; private runtime input; no shared business writes'],['Reproduction','Source/ and Harness/ contain setup and commands; Evidence/ preserves raw outputs and source hashes']]),
 p('Passed means the assertions at the stated layer completed as expected. Failed means an observed assertion contradicted its oracle. Blocked means an assumption or prerequisite prevented that check. Not run is used where no complete acceptance-case attempt is evidenced. Declarative NOT IMPLEMENTED skips are separately labelled source-inspection findings, not automated UI failures. Every case result is in case-records.csv and the report. A partial-method pass does not complete a full journey.'),
 heading('4. Requirements and cases'),p('requirement-coverage.csv maps all 39 current story/scenario IDs to the 109 canonical case keys. S2 has no source priority; retain that ambiguity. Supplemental S8 IN/OUT-type integrity and detailed timing/metric questions remain explicit. Original proposed dates/tokens remain design specifications. Executed local fixture data is explicitly documented in the FULL-PB checks and fixture metadata; no shared business data was seeded and no clock time was advanced.'),
 heading('5. Case specifications'),p('The following tables preserve each design\'s preconditions, steps, data and expected result. Person A\'s supplied fields are attributed to the fixed plan; method references are bound to the exact delivered source. Unexecuted Person B fixture proposals remain design specifications. The three local case procedures are linked to generated isolated fixtures. Actual outcomes are shown separately from expected behaviour.')]
for c in all_cases:
 rows=[['ID / owner',c['case_key']+' (original '+c['original_id']+') / '+c['owner']],['Requirement / priority',', '.join(c['requirements'])+' / '+c['priority']],['Description',c['description']],['Approach',c['approach']],['Pre-conditions',c['pre_conditions']],['Procedure',' '.join(f'{i+1}. {step}' for i,step in enumerate(c['procedure']))],['Test data',c['test_data']],['Expected result',c['expected_result']],['Actual result / status',c['outcome']+' - '+c['actual_result']]]
 if 'method' in c:rows.append(['Automated source',c['class']+'#'+c['method']])
 # Avoid a dangling heading. Whole cases can flow to the next page if required.
 cover += [Spacer(1,8),KeepTogether([heading(c['case_key'],2),table(['Lecture field','Specification'],rows)])]
cover += [PageBreak(),heading('6. Implemented Person B supplementary check designs'),
 p('These 39 lecture-format specifications describe the Person B methods actually present in Source/ and represented in the fresh execution records. They supplement the original 36 business-journey designs and are not counted as additional full end-to-end acceptances. Outcomes: 30 passed, 9 failed, 0 skipped, including 12 additional full-local Firebase checks (9 passed, 3 failed). S1 remains Person A ownership; supporting login/session checks are listed here as Person B prerequisites.')]
for c in supplementary:
 rows=[['ID / requirement scope',c['test_id']+' / '+c['requirement_scope']],['Description',c['description']],
       ['Pre-conditions',c['pre_conditions']],['Procedure',c['procedure']],['Test data',c['test_data']],
       ['Expected result',c['expected_result']],['Actual result',c['actual_result']],
       ['Source / evidence',c['class']+'#'+c['method']+' / '+c['evidence']]]
 cover += [Spacer(1,8),KeepTogether([heading(c['test_id'],2),table(['Lecture field','Implemented check'],rows)])]
cover += [PageBreak(),heading('7. Deferred full-journey scope and justification'),
 p('The 33 rows below remain Not run as case procedures. The three executed local Firebase procedures are listed separately in the case records. The 12 new local Firebase checks provide additional partial execution evidence; their full launcher/business procedures are not automated on the selected build. The observed entry failures and unavailable genuine QR/attendance/ledger/admin fixtures explain deferral. Student login is now confirmed working. The module brief permits justified limitations in the scope section; it also requires implementation and execution of the automated suite. This appendix does not assert that the missing full-scenario automation requirement has been fulfilled.'),
 table(['Deferred design','Reason / supporting evidence','Remaining external and SQA work'],[[c['case_key']+' / Not run',c['reason']+' Evidence: '+c['supporting_evidence'],c['remaining_action']] for c in deferrals],widths=[88,225,182])]
pdf(HERE/'Test_Plan.pdf',cover,'Combined Test Plan - SQA Group 11 / MDP K')

a_counts=Counter('Failed' if c['outcome'].startswith('Failed') else c['outcome'] for c in a_cases)
b_methods=[m for m in methods if m['author']=='Person B'];mdp_methods=[m for m in methods if m['author']=='MDP']
run_rows=[]
for author,mode,label in [('Person A','normal','Person A runtime method outcomes'),('Person B','normal','Person B component/readiness/projector'),('Person B','local','Person B local persistence/editor'),('Person B','live','Person B live supplied student'),('Person B','full-local','Person B local Auth/functions/connected UI'),('MDP','normal','Existing MDP profile regression')]:
 selected=[m for m in methods if m['author']==author and m['mode']==mode];counts=Counter(m['raw_outcome'] for m in selected)
 if selected:run_rows.append([label,str(counts['Passed']),str(counts['Failed']),str(counts['Skipped']),str(len(selected))])
unit_tests=sum(x['tests'] for x in units);unit_failed=sum(x['failures']+x['errors'] for x in units)
report=[p('s-CPD - Final SQA Report','Title'),p('COMP3033 Coursework 2 | SQA Group 11 / MDP Group K | Atif and Sanjivan | 14 December 2026'),
 p('**Coverage statement: partial automated UAT evidence; full planned UAT is not complete.** This is a deliverable report of the work actually performed, not certification that every coursework implementation/execution task is fulfilled. Three Person B case procedures were executed with local Firebase fixtures (2 passed, 1 failed); the other 33 procedures remain unexecuted. Full deployed launcher journeys are not established.'),
 heading('1. Executive assessment'),p('This report assesses the explicitly selected 572550d snapshot. The suite provides useful evidence for actual supplied-Student authentication, controlled login validation, discovery/booking/event-management screens, membership/calendar/statistics components and local attendance persistence. It does not demonstrate complete acceptance of the attendance, sealed offline-sync, points/reversal or suspicious-record workflows. Missing features, fixtures and account prerequisites remain visible rather than being counted as passes.'),
 table(['Assessment record','Value'],[['Application commit',SNAPSHOT],['Group scope','109 designs across all 39 requirement/scenario IDs'],['Latest repository review','MDP main 5df82f5 on 14 December; partner branch unchanged at 7abfa9b; Person B started from e38fa05'],['Selected cut-off','Match partner fixed package, as requested by Atif. Newer scanner/device-key changes are outside the assessed build.'],['Runtime record','Fresh local records generated for this delivery where executable; see per-class transcripts and run JSON. Historical results are not transferred between builds.']]),
 heading('2. Execution summary'),table(['Executed layer','Pass','Fail','Skip','Methods'],run_rows,widths=[275,55,55,55,55]),
 p('Raw instrumentation skips include both declared missing-feature markers and unavailable prerequisites. Person A\'s classified case record distinguishes those categories: '+str(a_counts['Passed'])+' passed / '+str(a_counts['Failed'])+' failed (including source-inspection findings) / '+str(a_counts['Blocked'])+' blocked. This is assessed case/check coverage at the stated layer, not a claim of that many complete end-to-end journeys.'),
 p('Person B has 2 passed local case procedures, 1 failed local case procedure and 33 unexecuted procedures. These three case outcomes link to methods already in the execution table; do not count them again as extra methods. Full launcher/deployed journeys are not established. Existing MDP unit regression: '+str(unit_tests)+' tests, '+str(unit_failed)+' failures/errors, '+str(sum(x['skipped'] for x in units))+' skipped. It does not replace UI UAT coverage.'),
 PageBreak(),heading('3. Environment, provenance and interpretation'),
 p('The corrected supplied-account run executed all five read-only methods: 4 passed and 1 failed. Actual LoginPage authentication created a Student session; the own server profile, stored-total rendering and participant reader checks passed. The server query found zero own participant records and no completed-attendance fixture. Scanner entry failed because the route is Coming soon. The earlier Espresso keyboard-dismiss failure occurred before Login was tapped; it was a harness focus error, not evidence that the account or backend rejected authentication. That earlier attempt is retained separately and is not counted in the final outcomes.'),
 p('Tests used Medium_Phone_API_37.0, the pinned MDP wrapper and Kotlin Compose/JUnit instrumented sources. Only test sources and the small build configuration patch were added to the application checkout. Source/ contains Kotlin test code plus a debug-only manifest enabling localhost HTTP only with the opt-in property; no APK or production implementation is submitted. Firestore-only writes target demo-sqa-local; the additional Auth/functions/connected-UI suite targets demo-sqa-full. Each runner asserts its demo project/local host before writes. Shared business records are not modified.'),
 heading('3a. Additional deadline-day local Firebase execution'),
 p('An isolated demo-sqa-full backend ran Auth, Firestore and the unmodified createSession, validateSession, getAccessToken and revokeSession functions from 572550d. Four generated synthetic Auth identities, active/inactive memberships, ended attendance records and controlled statistics fixtures were seeded. The final complete run executed 12 additional instrumented methods: 9 passed, 3 failed, none skipped. These results do not require a new MDP account.'),
 p('Passes establish real local Student LoginPage authentication, Committee session creation, student-only/inactive-club refusal, validation/access-token issuance and revoked-session rejection. Connected Profile rendered stored totals; the authenticated forgotten-checkout editor persisted a new timestamp; server-backed event statistics showed 12 views, 5 sign-ups and 3 attended. Club statistics loaded overall 3 and December 1, then failed because the yearly event-count row is absent. Authenticated student and committee entry assertions still found Coming soon placeholders.'),
 p('PB-UAT-C7-01, PB-UAT-O3-01 and PB-UAT-O3-02 now have linked authenticated local connected-procedure evidence. Their case records now contain scoped local outcomes: C7-01 passed, O3-01 failed and O3-02 passed. Complete launcher/deployed acceptance remains outside those outcomes. Local allow-all Firestore rules do not establish deployed authorization; seeded totals are not points awards; seeded attendance is not genuine QR/biometric capture. Early local setup/window-focus failures are retained under validation-history and excluded from the final unique-method totals. The SDK placeholder format and an unnecessary Espresso keyboard helper were corrected; no production Kotlin was changed.'),
 p('Screens are hosted directly in Compose tests unless a method explicitly states otherwise. A login-screen/session assertion is not proof of full launcher navigation. Injecting a committee container is not committee authentication. Local allow-all fixture rules do not prove deployed server authorization. Callback-only checks do not prove persistence; connected editor tests are identified separately. The live supplied account is not assumed to be student-only for authorization claims.'),
 p('The final PersonA_Submission_572550d.zip supersedes the earlier attachment. All 108 supplied checksum entries verify; its ten Kotlin files and plan match those already used. The previously missing primary XML/CSV evidence is now imported byte-for-byte under Evidence/partner-2026-12-13 with an archive-path/hash receipt. All 73 class/method keys and classified outcomes agree with the independently retained 14 December rerun. One supplied logcat exposes the account email; that log, unreviewed video/protobuf material and unnecessary scripts are not exported.'),
 p('The partner XML represents 48 passing cases and 25 failure elements: seven assertion failures, nine prerequisite assumptions and nine missing-feature assumptions. Its CSV tool interprets these as 48/16/9, then reclassifies three failed login prerequisites to obtain 48 passed / 13 failed / 12 blocked. Our 14 December status-code record is 48 passed / 4 failed / 21 skipped because the three Person A login/role methods received no credential arguments. Keep these representations and run dates separate. The source is pinned, but shared Firebase/backend/account state is not frozen.'),
 p('The fixed helper now requires callback completion and A3-02 requires the expected committee refusal message. Source inspection confirms those repairs; no old timeout-based pass is carried forward. Tests needing unavailable committee/second-student/shared-write fixtures remain blocked. Authentication results do not establish role exclusivity or permission enforcement. The QR rotation assertion was strengthened after its first run: checking only one boundary did not establish stability throughout the first 10 seconds. The earlier source/transcript is retained under validation-history; only the latest QR rerun is counted in the main method summary.'),
 heading('4. Findings and limitations')]
findings=[
 ('PA-DEF01','Booking overlap check absent','High','PA-UAT-S6-01 / S6','Required overlap warning/blocking is not implemented in the selected booking path; the adjacent-event boundary remains blocked.','Source inspection marker; not a completed concurrent/live booking journey.'),
 ('PA-DEF02','Cancellation does not notify booked students','High','PA-UAT-C3-02 / C3','Cancellation changes status without the required booked-student notification.','Source inspection; notification delivery is not proven by a status/callback test.'),
 ('PA-DEF03','Date and points filters unavailable','High','PA-UAT-S2-04, PA-UAT-S2-05 / S2','The filter panel lacks the required date/points controls.','Executed controlled UI assertions; see actual traces.'),
 ('PA-DEF04','Reminder timing and checkout reminder gap','Low','PA-UAT-S13-01, PA-UAT-S13-02 / S13','The scheduled lead time is 30 minutes rather than 60; the selected snapshot has no checkout-window reminder workflow.','Scheduler/component assertion plus declared missing-feature inspection.'),
 ('PA-DEF05','Device enrolment and student capture flow missing at cut-off','High','PA-UAT-S1-05..07, PA-UAT-X1-01..02','The selected build lacks enrolment/replacement lock/device-signed student capture. Standalone projector code does not supply that flow.','Pinned-source inspection and student entry check. Newer main adds relevant code; this is not a verdict on that untested build.'),
 ('PA-DEF07','Yearly event count missing','Low','PA-UAT-O3-02 / O3','Yearly statistics do not expose the required event count.','Controlled component assertion corroborated by authenticated local ClubStatisticsPageFirebase (FULL-PB-O3-02); retain separately from Person B\'s participant-definition question.'),
 ('PA-DEF08','Self-signup requirement has no app entry','Low','PA-UAT-A3-03 / A3','A self-signup method exists but no screen calls it; account creation is admin-driven.','Specification/feature mismatch, not evidence of privilege escalation.'),
 ('PB-F01','Student attendance entry remains Coming soon','High','RDY-PB-01, FULL-PB-SCAN-01, LIVE-PB-SCAN-01 / S7-S8 prerequisite','Opening Scan QR on the selected snapshot stops at a placeholder.','The signed-out container, locally authenticated Student route (FULL-PB-SCAN-01) and actual supplied-account route (LIVE-PB-SCAN-01) all show the placeholder. This is one entry issue.'),
 ('PB-F02','Committee attendance entry remains Coming soon','High','RDY-PB-03 / C4-C5-C7-C11 prerequisite','The approved-event Attendance destination is a placeholder.','Corroborated by FULL-PB-COMMITTEE-01 after real local Committee login and server event retrieval. Full launcher/deployed permission coverage is not established.'),
 ('PB-O01','Club participants versus bookings definition','Pending confirmation','UI-PB-O3-04 / O3','The club summary counts five sign-ups when three are marked attended; the attended-only assertion fails.','Candidate metric discrepancy. Agree the inclusion definition before declaring a requirement violation; keep the raw failure.'),
 ('PB-F03','QR timing differs from the 10-second requirement','High','QR-PB-C4-01, QR-PB-X2-01 / C4, X2','The selected code uses 7-second slots. The strengthened interval check fails, and a token remains accepted at the tested age of 10.001 seconds. The separate 29.999-second rejection check passes.','Deterministic timing/component checks, not a camera/biometric exploit or a full authenticated projector journey. Do not carry forward the older prototype\'s 15-second finding.'),
 ('PB-B01','No genuine attendance fixture for the supplied student','Coverage / fixture limitation','LIVE-PB-LOGIN-01, LIVE-PB-HISTORY-01; live-fixture-observations.json','Corrected actual student login and scoped reads pass, but the own server participant query returns zero rows and no completed-attendance fixture.','Login access is resolved. An empty reader-consistency pass does not establish attendance completion, point eligibility, awards or reversals. No shared business data was seeded or modified.')]
reproduction={
 'PA-DEF01':'Inspect ParticipantsManager.signUp/EventRules and the S6 marker at the pinned commit. No overlap guard or clash message is present; the source-inspection record is not a live write attempt.',
 'PA-DEF02':'Inspect EventManager.cancelEvent and the cancellation marker. Compare the status-only change with C3\'s required notification to every booked student.',
 'PA-DEF03':'Host the supplied event-list/filter component with controlled events, open the filter panel and run the date-control and points-control assertions.',
 'PA-DEF04':'Run the reminder scheduling check with its controlled event and inspect scheduled lead times. Separately inspect the missing checkout-window notification path.',
 'PA-DEF05':'Inspect device-enrolment/replacement declarations and open the selected build\'s student Scan route. The route remains a placeholder, so genuine device-signed attendance cannot be exercised.',
 'PA-DEF07':'Host the club statistics component with its supplied yearly/monthly fixture. Inspect Total Events rows: the monthly row exists but the separate yearly count asserted by the case does not.',
 'PA-DEF08':'Search production Kotlin for callers of AuthManager.signUp and inspect available login/signup screens. The method has no self-signup entry point.',
 'PB-F01':'Direct-host production MainApp with Student role, tap the Scan QR content description and assert that no Coming soon node exists. Treat a live-account corroboration separately.',
 'PB-F02':'Host ApprovedEventFooter for qa-readiness-event / qa-readiness-club, tap Attendance and assert that no Coming soon node exists. No actual committee identity is injected into backend permissions.',
 'PB-O01':'Create one December event with five synthetic sign-ups, three marked attended; build production club statistics and inspect Average number of participants. The attended-only oracle expects 3 and the component shows 5.',
 'PB-F03':'At synthetic issuance time 3,000,000 ms, compare the projector code with the code at +9,999 ms and +10,000 ms. Require stability through the first interval. Separately require rejection of the initial token at +10,001 ms; retain the passing +29,999 ms rejection check.',
 'PB-B01':'Use the corrected Compose-only login interaction and privately transferred approved input with the normal runner. Authenticate Student, then query participants by the authenticated UID with Source.SERVER and compare the production reader. The recorded query has zero rows; do not infer award/history acceptance from that empty fixture.'
}
report += [p('Finding IDs group related observations rather than asserting a count of independent defects. PA-DEF05\'s missing student entry overlaps PB-F01; the yearly O3 failure is distinct from the participant-definition question. The account prerequisite is a blocker, not a confirmed app defect.')]
for key,title,severity,refs,actual,limits in findings:
 report += [Spacer(1,7),KeepTogether([heading(key+' - '+title,2),table(['Field','Failure / observation'],[['Suggested severity',severity],['Traceability',refs],['Reproduction',reproduction[key]],['Expected / actual','Compare against the stated story oracle. '+actual],['Scope / evidence limits',limits],['Retest','Open for this snapshot. Retest affected methods and then the full journey after an agreed fix/build and fixtures.']])])]
case_table=table(['Canonical case / scope','Outcome','Actual result / reason','Evidence'],[[c['case_key']+' / '+', '.join(c['requirements'])+' / '+c['approach'],c['outcome'],c['actual_result'],c['evidence']] for c in all_cases],widths=[122,65,210,98])
case_table.setStyle(TableStyle([('TOPPADDING',(0,0),(-1,-1),5),('BOTTOMPADDING',(0,0),(-1,-1),5)]))
report += [PageBreak(),heading('5. Case-by-case execution record'),p('PA/PB prefixes disambiguate the authors\' original IDs. Source-inspection failures are explicitly labelled and do not imply that an assumed/skipped method exercised missing functionality. Passed controlled-data tests prove only their listed assertions. Person B has three explicitly labelled local Firebase case outcomes and 33 unexecuted procedures; supplementary methods remain separately counted.'),case_table]
report += [PageBreak(),heading('6. Supplementary method-level record'),p('Exact class/method names, raw outcomes and transcript paths are preserved in method-results.csv. The following are Person B and existing MDP profile methods only; Person A methods are individually mapped in section 5.'),
 table(['Method ID / author','Exact method','Raw result / evidence'],[[m['test_id']+' / '+m['author'],m['class'].split('.')[-1]+'#'+m['method'],m['raw_outcome']+' / '+m['evidence']] for m in methods if m['author']!='Person A'],widths=[112,220,163]),
 PageBreak(),heading('7. Blockers, exclusions and retest needs'),p('No approved committee/inactive-club account, second student, dedicated shared-write/reset policy or genuine attended/ledger fixture was supplied. No new account/reset was supplied. A corrected UI helper removed the focus failure, and the existing supplied Student account then logged in successfully. Local Committee/inactive-club identities were additionally tested against unchanged local session functions. Missing genuine business fixtures and deployed committee/admin prerequisites remain explicit. Authentic QR capture, biometric decisions, sealed offline records, deadline processing, point awards/reversals and anomaly review are not established by local tests. These are limitations of coverage, not exclusions silently removed from the plan.'),
 p('The plan now specifies all 39 delivered Person B supplementary methods in the lecture format and includes a 33-row deferral matrix with concrete reasons, evidence and remaining external/SQA actions. The final 12 additional methods add verified local Auth/functions/connected-screen evidence (9 passed, 3 failed). The other 33 case procedures remain not automated/executed on this snapshot; the three local outcomes do not prove full deployed launcher navigation. Acknowledging justified scope limitations does not establish that full-suite implementation and execution are complete.'),
 p('Confirm timing/metric oracles where ambiguous: exact three-month deadline calculation, processing/live-update latency, biometric recheck boundaries, view/participant inclusion, admin anomaly thresholds and the old IN-at-checkout case. The forwarded-photo expiry test cannot establish that every fresh relay is impossible.'),
 heading('8. Recommendations and quality decision'),p('Prioritise the missing attendance entry/device/verification paths and required booking/filter/cancellation behaviours. Reconcile the 10-second QR requirement with the implemented timing. Provide committee/admin test access, genuine attendance/ledger data, a test backend and an agreed reset process. Supplied Student login is verified. Resolve the yearly-count and participant-metric questions, and retest on the agreed assessment build.'),
 p('The selected snapshot is not demonstrated to satisfy all acceptance requirements. This is a valid QA outcome: the delivery documents working assertions, failures and blocked/unexecuted coverage transparently. No conclusion about the newer scanner/device-key implementation on 5df82f5 is inferred. The final source and evidence are reproducible for 572550d, and no overall end-to-end pass rate is invented.'),
 heading('9. Evidence and integrity'),p('Evidence/ contains each fresh instrumentation transcript, structured per-class results, repository review, assessed user stories, unit-result XML and source/hash inventories. The package manifest hashes every delivered file except itself. The supplied ZIP and corrected report hashes are recorded separately. The entire original source repository, google-services.json, credentials, app-private input, APKs and Gradle caches are excluded from this source-only delivery.')]
pdf(HERE/'Final_SQA_Report.pdf',report,'Final SQA Report - SQA Group 11 / MDP K')

summary={'snapshot':SNAPSHOT,'designed_cases':109,'requirement_ids':39,'person_a_classified':dict(a_counts),'person_b_case_procedures':{'Passed (local Firebase)':2,'Failed (local Firebase)':1,'Not run':33},'person_b_full_deployed_launcher_journeys_demonstrated':0,'person_b_implemented_supplementary_designs':39,'coverage_status':'Partial; 3 Person B case procedures executed locally (2 passed, 1 failed); 33 procedures unexecuted; no full deployed launcher acceptance claimed.','partner_final_evidence_verified':True,'new_app_execution_for_receipt_or_scope_documentation':False,'corrected_shared_student_execution':{'methods':5,'Passed':4,'Failed':1,'Skipped':0,'own_participant_rows':0,'completed_attendance_fixture':False},'additional_full_local_execution':{'methods':12,'Passed':9,'Failed':3,'Skipped':0,'shared_business_records_modified':False},'raw_layers':run_rows,'unit_tests':unit_tests,'unit_failures_errors':unit_failed,'runtime_methods':len(methods)}
save(EVIDENCE/'delivery-summary.json',summary)
source_hashes=[{'path':p.relative_to(HERE).as_posix(),'sha256':digest(p),'bytes':p.stat().st_size} for p in sorted(SOURCES.glob('*.kt'))]
save(EVIDENCE/'source-hashes.json',source_hashes)
inputs=[Path(r'C:\Users\Atif\Downloads\PersonA_Deliverables_572550d_FIXED.zip'),Path(r'C:\Users\Atif\Downloads\PersonA_Final_Report_Section_FIXED.pdf'),Path(r'C:\Users\Atif\Downloads\PersonA_Submission_572550d.zip')]
save(EVIDENCE/'provided-input-hashes.json',[{'name':x.name,'sha256':digest(x),'bytes':x.stat().st_size} for x in inputs])
(HERE/'README.md').write_text('''# COMP3033 Assignment 2 - SQA Group 11 / MDP Group K

Final delivery prepared 14 December 2026 by Atif and Sanjivan.

Assessed application: eunicetws/Group-K-Scpd-Tracker at 572550dfd3485a7ab6e6a6a7b6dbc0ad3595112b, selected to match the supplied partner contribution. Newer main was reviewed but is outside this assessed snapshot.

- Test_Plan.pdf: one combined plan, 109 distinct designs, all 39 requirement/scenario IDs traced.
- Final_SQA_Report.pdf: one combined report with layer-specific outcomes, failure reports, blockers, complete case records and the assessment limitations.
- Source/: Kotlin instrumented test source, helpers and debug-only local HTTP manifest, to copy into the pinned MDP Android project. This is an overlay, not a standalone app.
- Harness/: small test-build patch, local demo configuration and reproduction instructions. Local rules must never be deployed to the shared project.
- Evidence/: raw fresh records, structured outcomes, unit regressions, assessed requirements and hashes. No credential/account profile values are intentionally published.
- case-records.csv/json, method-results.csv and requirement-coverage.csv: machine-readable report/plan crosswalks. PA-/PB- qualified IDs keep overlapping O3 designs distinct.

The delivery reports incomplete/failed acceptance honestly; it does not claim that every planned journey was executed or passed. Existing unit passes and component checks do not substitute for full UAT. Read the report's test-layer and source-inspection classifications before interpreting totals.

Coverage status is PARTIAL. Three Person B case procedures have local Firebase outcomes (2 passed, 1 failed); 33 remain unexecuted. Complete deployed launcher journeys are not established. supplementary-check-designs.csv/json specifies all 39 actual Person B methods; deferred-scope.csv/json records case-specific reasons and remaining work. This package being assembled does not certify complete coursework execution. Twelve additional instrumented methods were executed using isolated local Auth, Firestore and real pinned session functions: 9 passed, 3 failed. See the added report section and Harness/FullLocalFirebase. Shared Student access is now verified: the corrected live suite has 4 passes and 1 scanner-placeholder failure, with zero own participant records.

The final partner ZIP's 108 checksum entries verified. Its primary XML/CSV records are now under Evidence/partner-2026-12-13. The ten source files and plan were unchanged, so they were not rerun. Receipt metadata explains the XML/CSV classification differences. A supplied login log containing the account email and unreviewed videos/protobuf files are omitted from this sanitised delivery.

Before Moodle upload, inspect the two PDFs and verify the final ZIP contents/name. Only one group member uploads. No upload or external message was performed by the preparation workflow.
''',encoding='utf-8')
(HERE/'SUBMISSION_STATUS.txt').write_text('''SUBMISSION FILES AND COVERAGE STATUS
SQA Group 11 / MDP Group K - 14 December 2026

Files: combined test-plan PDF, combined SQA-report PDF, Kotlin source, repeat instructions and evidence.
Assessment snapshot: 572550d, matching the final partner package.

Person A: 73 declared methods. Classified record 48 passed / 13 failed / 12 blocked; nine classified failures are source-inspection markers. The final partner XML/CSV has been verified and included. Its native representation is explained separately from the classification.

Person B: 39 implemented supplementary methods, with 30 passed / 9 failed / 0 skipped. This includes the new isolated full-local backend run: 12 methods, 9 passed / 3 failed / 0 skipped. These now have individual lecture-format specifications in the combined plan. Local count/editor checks and controlled UI checks provide limited evidence; the corrected supplied-account run passed login/profile/reader checks and failed only the scanner placeholder. Its own participant query returned zero rows.

Three planned Person B procedures now have local Firebase outcomes: PB-UAT-C7-01 Passed, PB-UAT-O3-01 Failed (missing yearly count), PB-UAT-O3-02 Passed. The other 33 remain Not run. Full deployed launcher journeys are not demonstrated. deferred-scope.csv/json and the plan's scope appendix identify each concrete blocker and the remaining external/SQA work. The additional local run adds genuine Auth/functions and connected-screen evidence, including persisted forgotten checkout and server-backed statistics. It does not certify that full coursework implementation/execution is complete.

Completion of the original full scope needs implemented capture/processing routes, genuine isolated QR/attendance/ledger fixtures and approved shared-backend/admin access where required. Local student/committee authentication now works with synthetic identities. No new shared account/reset was supplied; the existing account succeeded after the test keyboard helper was repaired. The pinned build's placeholders cannot be resolved by obtaining accounts alone.

The provided partner ZIP contains the account email in one logcat. That log and unreviewed recordings/protobuf data are omitted from this sanitised delivery. Primary XML/CSV records are retained byte-for-byte with receipt hashes.

No Moodle upload or external message has been performed. Review the coverage statement before submitting the package as a limited assessment.
''',encoding='utf-8')
manifest=[]
for path in sorted(HERE.rglob('*')):
 if path.is_file() and path.name not in ['manifest.json','build_delivery.py','submission_scope.py','deadline_scope.py'] and '__pycache__' not in path.parts:manifest.append({'path':path.relative_to(HERE).as_posix(),'bytes':path.stat().st_size,'sha256':digest(path)})
save(HERE/'manifest.json',{'prepared':DATE,'snapshot':SNAPSHOT,'files':manifest})
output=WORKSPACE/'output/qa';output.mkdir(parents=True,exist_ok=True)
zip_path=output/'COMP3033-Assignment2-SQAGroup11-MDPGroupK.zip'
with zipfile.ZipFile(zip_path,'w',zipfile.ZIP_DEFLATED) as z:
 for row in manifest:z.write(HERE/row['path'],row['path'])
 z.write(HERE/'manifest.json','manifest.json')
print(json.dumps({'summary':summary,'zip':str(zip_path),'zip_bytes':zip_path.stat().st_size,'pdf_pages':{x.name:len(PdfReader(x).pages) for x in [HERE/'Test_Plan.pdf',HERE/'Final_SQA_Report.pdf']}}))
