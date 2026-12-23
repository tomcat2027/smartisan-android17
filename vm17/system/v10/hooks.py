from pathlib import Path
import re
def baseline(rel,base=False):
 p=Path('ui17base' if base else 'ui17')/'com/android/systemui'/f'{rel}.smali'
 b=Path('v10')/(p.name+'.base')
 if not b.exists():b.write_bytes(p.read_bytes())
 return p,b.read_text()
def src(rel):return Path('v10/orig/com/android/'+rel+'.smali').read_text()
def method(s,name):
 return re.search(r'(?ms)^\.method [^\n]*? '+re.escape(name)+r'\(.*?^\.end method',s)[0]
p,s=baseline('recents/Recents')
for n in ['toggleRecentApps','showRecentApps']:
 m=method(s,n)
 a=m.index('    :cond_7\n')+len('    :cond_7\n')
 s=s.replace(m,m[:a]+'''    iget-object v0,p0,Lcom/android/systemui/recents/Recents;->mContext:Landroid/content/Context;
    invoke-static {v0}, Lr2/Overview;->toggle(Landroid/content/Context;)Z
    move-result v0
    if-eqz v0, :r2_fallback
    return-void
    :r2_fallback
'''+m[a:])
p.write_text(s)
p,s=baseline('volume/dialog/VolumeDialog')
i=s.index('    const/4 p0, 0x3',s.index('.method public final onCreate'))
p.write_text(s[:i]+'''    invoke-static {p0}, Lr2/Controls;->volume(Landroid/app/Dialog;)V
'''+s[i:])
p,s=baseline('volume/VolumeDialogControllerImpl')
i=s.index('\n',s.index('.registers',s.index(' onVolumeChangedW(')))
p.write_text(s[:i]+'''
    invoke-static {p1,p2}, Lr2/Controls;->stream(II)V
'''+s[i:])
p,s=baseline('globalactions/GlobalActionsDialogLite$ActionsDialogLiteDelegate',True)
i=s.index('\n',s.index('.registers',s.index(' onStart(Landroid/app/Dialog;)V')))
p.write_text(s[:i]+'''
    invoke-static {p1}, Lr2/Controls;->power(Landroid/app/Dialog;)V
'''+s[i:])
p,s=baseline('media/RingtonePlayer')
raw=method(src('systemui/media/RingtonePlayer'),'start')
frag=raw[raw.index('    const-string v0, "audio"'):raw.index('    :goto_3c\n')]
frag=re.sub(r'(?m)^    (?:\..*local|\.line|iput-object .*->mAudioService).*\n','',frag)
frag=frag.replace('->mCallback:Landroid/media/IRingtonePlayer;', '->mCallback:Lcom/android/systemui/media/RingtonePlayer$1;')
frag=frag.replace('    goto :goto_3c','''    const-string v0, "R2Audio"
    const-string v1, "RingtonePlayer registered"
    invoke-static {v0,v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    return-void''')
a=s.index('    const-string v0, "audio"',s.index(' start()V'))
b=s.index('    :catchall_48\n',a)
p.write_text(s[:a]+frag+'    return-void\n'+s[b:])
p,s=baseline('power/PowerUI')
raw=method(src('systemui/power/PowerUI'),'findBatteryLevelBucket')
raw=raw.replace('private findBattery','public final findBattery')
raw=raw[:raw.index('    if-le p1, v0,')]+'''    if-lt p1, v0, :r2_range
    const/4 v0, 0x1
    return v0
    :r2_range
    iget-object v0,p0,Lcom/android/systemui/power/PowerUI;->mLowBatteryReminderLevels:[I
    const/4 v1, 0x0
    aget v0,v0,v1
    if-le p1,v0,:cond_6
    return v1
'''+raw[raw.index('    :cond_6\n'):]
p.write_text(s.replace(method(s,'findBatteryLevelBucket'),raw))
task=src('quickstep/views/TaskView')
curve=method(task,'lambda$static$0').replace('static synthetic lambda$static$0','public static fraction')
scale=method(task,'getCurveScaleForCurveInterpolation').replace('private static getCurveScaleForCurveInterpolation','public static scale')
Path('v10/factory/TaskMotion.smali').write_text('.class public Lr2/TaskMotion;\n.super Ljava/lang/Object;\n'+curve+'\n'+scale+'\n')
