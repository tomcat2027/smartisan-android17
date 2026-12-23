from pathlib import Path
import re
for k in ['calendar','recorder']:
 for f in Path('apps',k,'com').rglob('*.smali'):
  s=f.read_text()
  if k=='calendar':
   t=s.replace('com.android.calendar.CalendarRecentSuggestionsProvider','com.r2smart.calendar.CalendarRecentSuggestionsProvider').replace('Lcom/android/calendar/CalendarRecentSuggestionsProvider','Lcom/r2smart/calendar/CalendarRecentSuggestionsProvider')
  else:
   t=re.sub(r'(?m)^    invoke-static .*Settings\$Global;->putInt\(Landroid/content/ContentResolver;Ljava/lang/String;I\)Z','    nop',s)
  if s!=t:f.write_text(t)
exec(open('patch.py').read().split("stub('ext")[0])
stub('apps/calendar/com/android/calendar/k/ac','f',zero)
for f in Path('apps/calendar/com/android/calendar').rglob('*.smali'):
 s=f.read_text()
 t=re.sub(r'(?m)^(\s*const-string[^\n]*)$',lambda m:m[1].replace('relation_app','customAppPackage').replace('relation_id','customAppUri'),s)
 if t!=s:f.write_text(t)
for f in Path('apps/calendar/com/android/calendar').rglob('*.smali'):
 s=f.read_text()
 if '"last_modified"' not in s:continue
 t=re.sub(r'    const-string [^\n]+, "last_modified"\n\n    invoke-virtual [^\n]+Landroid/content/ContentValues;->put[^\n]+','    nop',s)
 f.write_text(t.replace('"last_modified"','"dtstart"'))
p=Path("apps/sms-secondary/com/android/mms/util/A.smali")
if p.exists():
 s=p.read_text()
 s=s.replace('    invoke-static {v1, v0, p0}, Landroid/provider/Settings$System;->putInt(Landroid/content/ContentResolver;Ljava/lang/String;I)Z\n\n    return p0','    return p0')
 p.write_text(s)
for f in Path('apps').glob('gallery*/com/android/gallery3d/app/GalleryAppImpl.smali'):
 s=f.read_text()
 f.write_text(re.sub(r'(?m)^    invoke-static .*Ljava/lang/Thread;->setUncaughtExceptionPreHandler.*','    nop',s))
p=Path('apps/sms-secondary/com/android/mms/transaction/MessagingNotification.smali')
if p.exists():p.write_text(p.read_text().replace('"phone_id"','"sub_id"'))
p=Path('apps/gallery/c/c/b/e/a.smali')
if p.exists():p.write_text(re.sub(r'(?m)^    invoke-static .*Ljava/lang/Thread;->setUncaughtExceptionPreHandler.*','    nop',p.read_text()))
for f in Path('apps').glob('gallery*/com/smartisan/gallery/app/GalleryAppImpl.smali'):
 s=f.read_text()
 if 'Lport/R2;' not in s:
  f.write_text(s.replace('    invoke-super {p0}, Landroid/app/Application;->onCreate()V','    invoke-super {p0}, Landroid/app/Application;->onCreate()V\n    invoke-static/range {p0 .. p0}, Lport/R2;->inject(Landroid/content/Context;)V'))
p=Path('apps/sms-secondary/com/android/mms/data/a$b.smali')
if p.exists():p.write_text(re.sub(r'(?m)^    invoke-virtual .*->registerContentObserver.*','    nop',p.read_text()))
for f in Path('touch/out').rglob('*.smali'):
 p=Path('apps/gallery-secondary/port',f.name)
 p.parent.mkdir(exist_ok=True)
 p.write_text(f.read_text().replace('Lcom/android/internal/widget/ExploreByTouchHelper','Lport/ExploreByTouchHelper'))
for f in Path('apps/gallery-secondary/com/smartisan/gallery/app').glob('AccessibilityView*.smali'):
 f.write_text(f.read_text().replace('Lcom/android/internal/widget/ExploreByTouchHelper','Lport/ExploreByTouchHelper'))
sms=Path('apps/sms-secondary/com/android/mms')
if sms.exists():
 stub(str(sms/'MmsApp'),'o')
 for name in ('data/b','data/b$a','util/z.1'):
  f=sms/(name+'.smali')
  s=f.read_text()
  for a,b in [('favorite','0 AS favorite'),('read_by_user','read'),('type_cs','type'),('bsl_type','0 AS bsl_type')]:
   s=s.replace('"'+a+'"','"'+b+'"')
  f.write_text(s)
p=Path('apps/gallery-secondary/port/ExploreByTouchHelper.smali')
if p.exists():
 s=re.sub(r'    invoke-static .*TntBaseFeatureFactory;->getInstance.*\n\n    move-result-object v0','    move-object v0, v1',p.read_text())
 p.write_text(s.replace('Landroid/app/SmtPCUtilsInner;->isPcMode','Landroid/app/SmtPCUtils;->isPcMode'))
for f in (sms/'spam').glob('*.smali'):
 s=f.read_text()
 if 'registerContentObserver' in s:f.write_text(re.sub(r'(?m)^    invoke-virtual .*->registerContentObserver.*','    nop',s))
if sms.exists():
 stub(str(sms/'MmsApp'),'r')
 stub(str(sms/'t/a$e'),'c')
sd=Path('apps/gallery-secondary/com/smartisan/gallery/util/ExternalMediaSetUtils')
if sd.with_suffix('.smali').exists():
 stub(str(sd),'getExternalSDCardPath','const/4 v0, 0x0\n    return-object v0')
if sms.exists():
 f=sms/'data/d$b.smali'
 f.write_text(re.sub(r'(?m)^    invoke-virtual .*->registerContentObserver.*','    nop',f.read_text()))
if sd.with_suffix('.smali').exists():
 stub('apps/gallery-secondary/com/smartisanos/gallery/data/BucketCache','isExternal',zero)
 stub(str(sd.parent/'StorageUtils'),'getExternalSdcardPath','const/4 v0, 0x0\n    return-object v0')
if sms.exists():
 f=sms/'util/K.smali'
 f.write_text(f.read_text().replace('iget p0, p0, Landroid/app/ActivityManager$RunningTaskInfo;->displayId:I','const/4 p0, 0x0'))
 stub(str(sms/'transaction/SmsReceiverService'),'H',zero)
 f=sms/'data/c.smali'
 s=f.read_text()
 for a,b in [(1,7),(8,8)]:
  s=s.replace('invoke-interface {v0, v%d}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;\n\n    move-result-object v%d'%(a,b),'const-string v%d, ""'%b)
 f.write_text(s)
 stub(str(sms/'util/S'),'o',zero)
 f=sms/'m/a/b.smali'
 f.write_text(f.read_text().replace('SubscriptionManager;->getSlotId(I)I','SubscriptionManager;->getSlotIndex(I)I'))
 stub(str(sms/'util/D'),'a',zero)
 f=sms/'m/a/e.smali'
 f.write_text(f.read_text().replace('Lsmartisanos/util/MultiSimAdapter;->slot2Sub(I)I','Landroid/telephony/SubscriptionManager;->getSubscriptionId(I)I'))
cam=Path('apps/camera/com/android/camera2/app/utils/ReflectUtil')
if cam.with_suffix('.smali').exists():
 stub(str(cam),'addPrivateFlags')
if sms.exists():
 stub(str(sms/'m/a/b'),'r','const/4 v0, 0x0\n    return-object v0')
 stub(str(sms/'m/a/e'),'e','const/4 v0, 0x0\n    return-object v0')
