"""Repeat all 12 isolated Firebase instrumented checks; no MDP credentials."""
from pathlib import Path
import argparse,subprocess,json,re,hashlib,time,os

p=argparse.ArgumentParser()
p.add_argument('--project',required=True);p.add_argument('--runtime',required=True);p.add_argument('--output',required=True)
p.add_argument('--device',default='emulator-5554');p.add_argument('--sdk',default=str(Path(os.environ.get('LOCALAPPDATA',''))/'Android/Sdk'))
a=p.parse_args();project=Path(a.project).resolve();runtime=Path(a.runtime).resolve();out=Path(a.output).resolve();out.mkdir(parents=True,exist_ok=True)
assert re.fullmatch(r'emulator-\d+',a.device),'Use an Android emulator.'
assert subprocess.check_output(['git','rev-parse','HEAD'],cwd=project,text=True).strip()=='572550dfd3485a7ab6e6a6a7b6dbc0ad3595112b'
private_file=runtime.parent/'private-fixtures.json'
private=private_file.read_bytes();fixture=json.loads(private)
secrets=[v['password'] for v in fixture.values() if isinstance(v,dict) and 'password' in v]
app='com.scpd_tracker.myapplication';adb_path=str(Path(a.sdk)/'platform-tools/adb.exe')
def adb(*args,input=None,timeout=180):
 return subprocess.run([adb_path,'-s',a.device,*args],input=input,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,timeout=timeout)
env=os.environ.copy();env.setdefault('JAVA_HOME',r'C:\Program Files\Android\Android Studio\jbr')
build=subprocess.run([str(project/'gradlew.bat'),':app:assembleDebug',':app:assembleDebugAndroidTest','-PqaFullFirebase=true','--max-workers=2','--console=plain'],cwd=project,env=env,stdout=subprocess.PIPE,stderr=subprocess.STDOUT)
(out/'build-full-local.txt').write_bytes(build.stdout)
assert build.returncode==0,'Build failed; see saved log.'
for path in ['app/build/outputs/apk/debug/app-debug.apk','app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk']:
 assert adb('install','-r','-t',str(project/path)).returncode==0,'Install failed.'
adb('shell','pm','grant',app,'android.permission.POST_NOTIFICATIONS')
adb('shell','input','keyevent','KEYCODE_WAKEUP');adb('shell','wm','dismiss-keyguard')
try:
 for port in [8085,9099,5001]:assert adb('reverse',f'tcp:{port}',f'tcp:{port}').returncode==0
 assert adb('shell',f"run-as {app} sh -c 'mkdir -p files; cat > files/qa-full-local.json'",input=private).returncode==0
 start=time.time();r=adb('shell','am','instrument','-w','-r','-e','class','com.example.myapplication.PersonBFullLocalFirebaseTest',app+'.test/com.example.myapplication.FullLocalFirebaseTestRunner',timeout=900)
 text=r.stdout.decode('utf-8',errors='replace')
 for value in secrets:text=text.replace(value,'[LOCAL PRIVATE INPUT REDACTED]')
 text=re.sub(r'eyJ[\w-]+\.[\w-]+\.[\w-]+','[TOKEN REDACTED]',text)
 stamp=time.strftime('%Y%m%d-%H%M%S');name=f'full-local-{stamp}.txt';(out/name).write_text(text,encoding='utf-8')
 rows=[];current={}
 for line in text.splitlines():
  m=re.match(r'INSTRUMENTATION_STATUS: (class|test|stack)=(.*)',line)
  if m:current[m[1]]=m[2]
  n=re.match(r'INSTRUMENTATION_STATUS_CODE: (-?\d+)',line)
  if n:
   status=int(n[1])
   if status in [0,-1,-2,-3,-4] and 'class' in current and 'test' in current:
    rows.append({'class':current['class'],'method':current['test'],'raw_outcome':'Passed' if status==0 else 'Failed' if status in [-1,-2] else 'Skipped','detail':current.get('stack',''),'status_code':status})
   if status!=1:current={}
 entry={'mode':'full-local','class':'com.example.myapplication.PersonBFullLocalFirebaseTest','file':name,'sha256':hashlib.sha256((out/name).read_bytes()).hexdigest(),'complete':'INSTRUMENTATION_CODE: -1' in text and len(rows)==12,'seconds':round(time.time()-start,3),'tests':rows}
 (out/'full-local-results.json').write_text(json.dumps([entry],indent=2)+'\n')
 print(json.dumps({'complete':entry['complete'],'methods':len(rows),'outcomes':{s:sum(x['raw_outcome']==s for x in rows) for s in ['Passed','Failed','Skipped']}},indent=2))
 assert entry['complete'],'Incomplete run preserved; inspect raw transcript.'
finally:
 adb('shell','run-as',app,'rm','-f','files/qa-full-local.json')
 for port in [8085,9099,5001]:adb('reverse','--remove',f'tcp:{port}')
 private_file.unlink(missing_ok=True);private=b'';secrets.clear()
