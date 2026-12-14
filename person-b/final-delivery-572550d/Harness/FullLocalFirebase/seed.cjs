const fs = require('fs');
const crypto = require('crypto');
process.env.FIREBASE_AUTH_EMULATOR_HOST = '127.0.0.1:9099';
process.env.FIRESTORE_EMULATOR_HOST = '127.0.0.1:8085';
process.env.GCLOUD_PROJECT = 'demo-sqa-full';
const admin = require('./functions/node_modules/firebase-admin');
admin.initializeApp({projectId:'demo-sqa-full'});
const db = admin.firestore();
const password = crypto.randomBytes(24).toString('base64url')+'a1!';
const users = [
 ['student','qa-full-student','qa.student@notts.edu.my'],
 ['committee','qa-full-committee','qa.committee@notts.edu.my'],
 ['inactive','qa-full-inactive','qa.inactive@notts.edu.my'],
 ['other','qa-full-other','qa.other@notts.edu.my'],
];
async function main(){
 const credentials={};
 for(const [alias,uid,email] of users){
  try{await admin.auth().deleteUser(uid);}catch(e){if(e.code!=='auth/user-not-found')throw e;}
  await admin.auth().createUser({uid,email,password,emailVerified:true});
  await db.collection('users').doc(uid).set({name:'QA Local '+alias,student_id:'QA-'+alias,course:'qa-course',year:1,scpd_points:10,total_events:1});
  credentials[alias]={uid,email,password};
 }
 await db.collection('courses').doc('qa-course').set({name:'Computer Science',schoolId:'qa-school'});
 await db.collection('schools').doc('qa-school').set({name:'QA School'});
 for(const [id,active] of [['qa-full-club',true],['qa-inactive-club',false]]){
  await db.collection('clubs').doc(id).set({name:id==='qa-full-club'?'QA Full Club':'QA Inactive Club',category:'Academic',isActive:active});
 }
 for(const [uid,clubId] of [['qa-full-committee','qa-full-club'],['qa-full-inactive','qa-inactive-club']]){
  await db.collection('memberships').doc(clubId+'_'+uid+'_COMMITTEE').set({uid,clubId,role:'COMMITTEE',position:'President',isPresident:true});
 }
 const now=Date.now(),start=now-3600000,end=now-1800000;
 const event={clubId:'qa-full-club',title:'QA Full Event',startTime:start,endTime:end,sessions:[{startTime:start,endTime:end}],venue:'QA Room',pointsRequested:5,targetParticipants:6,capacity:20,bookedCount:5,views:12,category:'Academic',activityType:'Workshop',status:'APPROVED'};
 await db.collection('events').doc('qa-full-event').set(event);
 for(let i=1;i<=5;i++){
  const uid='qa-stats-'+i;
  await db.collection('users').doc(uid).set({name:'QA Stats '+i,student_id:'QS'+i,course:'qa-course'});
  await db.collection('participants').doc('qa-full-event_'+uid).set({uid,eventId:'qa-full-event',attended:i<=3,registeredAt:admin.firestore.Timestamp.fromMillis(start-60000),...(i<=3?{checkIn:admin.firestore.Timestamp.fromMillis(start),checkOut:admin.firestore.Timestamp.fromMillis(start+1500000)}:{})});
 }
 const forgotten={...event,title:'QA Forgotten Checkout',bookedCount:1,views:0};
 await db.collection('events').doc('qa-forgotten-event').set(forgotten);
 await db.collection('participants').doc('qa-forgotten-event_qa-full-student').set({uid:'qa-full-student',eventId:'qa-forgotten-event',attended:true,checkIn:admin.firestore.Timestamp.fromMillis(start),registeredAt:admin.firestore.Timestamp.fromMillis(start-60000)});
 await db.collection('clubs').doc('qa-period-club').set({name:'QA Period Club',category:'Academic',isActive:true});
 await db.collection('memberships').doc('qa-period-club_qa-full-committee_COMMITTEE').set({uid:'qa-full-committee',clubId:'qa-period-club',role:'COMMITTEE'});
 for(const [id,month,day] of [['qa-period-nov1',10,10],['qa-period-nov2',10,20],['qa-period-dec1',11,1]]){
  const at=new Date(2026,month,day,10,0,0).getTime();
  await db.collection('events').doc(id).set({...event,clubId:'qa-period-club',title:id,startTime:at,endTime:at+3600000,sessions:[{startTime:at,endTime:at+3600000}],bookedCount:1,views:0});
  await db.collection('participants').doc(id+'_qa-stats-1').set({uid:'qa-stats-1',eventId:id,attended:true,checkIn:admin.firestore.Timestamp.fromMillis(at),checkOut:admin.firestore.Timestamp.fromMillis(at+1500000)});
 }
 fs.writeFileSync('../private-fixtures.json',JSON.stringify({...credentials,start,end,event,forgotten}));
 fs.writeFileSync('../fixture-metadata.json',JSON.stringify({project:'demo-sqa-full',users:users.map(([alias,uid])=>({alias,uid})),activeClub:'qa-full-club',inactiveClub:'qa-inactive-club',eventIds:['qa-full-event','qa-forgotten-event'],eventStatistics:{views:12,signUps:5,attended:3},sharedProjectTouched:false},null,2)+'\n');
 console.log('Seeded four local Auth users, role memberships, events and participant fixtures. Private values are not printed.');
 await admin.app().delete();
}
main().catch(e=>{console.error(e.code||e.message);process.exit(1);});
