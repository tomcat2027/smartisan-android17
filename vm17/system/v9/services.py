from pathlib import Path
import re
orig=Path('v9/orig/com/android/systemui')
out=Path('v9/factory')
p=Path('ui17base/com/android/systemui/application/impl/SystemUIApplicationImpl.smali')
s=p.read_text()
key='    filled-new-array {v0, v1}, [Ljava/lang/String;'
assert s.count(key)==1
p.write_text(s.replace(key,'''    const-string v2, "r2.FactorySignals"
    filled-new-array {v0, v1, v2}, [Ljava/lang/String;'''))
for a in (orig/'statusbar/policy').glob('NextAlarm*.smali'):
 s=a.read_text().replace('Lcom/android/systemui/statusbar/policy/NextAlarm','Lr2/nativeui/NextAlarm')
 if a.name=='NextAlarmController.smali':
  s=s.split('# interfaces')[0]
 (out/a.name).write_text(s)
s=(orig/'util/NotificationChannels.smali').read_text().replace('Lcom/android/systemui/util/NotificationChannels;', 'Lr2/nativeui/NotificationChannels;')
s=s.replace('.super Lcom/android/systemui/SystemUI;', '.super Ljava/lang/Object;\n.field private mContext:Landroid/content/Context;').replace('.source "NotificationChannels.java"','')
s=s.replace('invoke-direct {p0, p1}, Lcom/android/systemui/SystemUI;-><init>(Landroid/content/Context;)V','invoke-direct {p0}, Ljava/lang/Object;-><init>()V\n    iput-object p1,p0,Lr2/nativeui/NotificationChannels;->mContext:Landroid/content/Context;')
s=s.replace('invoke-virtual {v0, v1}, Landroid/app/NotificationManager;->createNotificationChannels(Ljava/util/List;)V','invoke-static {v0, v1}, Lr2/FactorySignals;->missing(Landroid/app/NotificationManager;Ljava/util/List;)V')
res=Path('Sys17.res').read_text()
def remap(m):
 reg,key=m.groups()
 if key=='general':
  return 'const/4 '+reg+', 0x0'
 return 'const '+reg+', '+re.search('resource (0x[0-9a-f]+) string/notification_channel_'+key+r'\b',res)[1]
s=re.sub(r'sget (v\d+), Lcom/android/systemui/R\$string;->notification_channel_(\w+):I',remap,s)
s=s.replace('invoke-virtual {p0, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;','invoke-static {}, Lr2/FactorySignals;->general()Ljava/lang/String;')
assert 'R$string' not in s and 'FactorySignals;->general' in s
(out/'NotificationChannels.smali').write_text(s)
p=Path('ui17base/com/android/settingslib/graph/SignalDrawable.smali')
b=Path('v9/signal.base')
if not b.exists(): b.write_bytes(p.read_bytes())
s=b.read_text()
pos=s.index('\n',s.index('.registers 13',s.index('.method public final draw(')))
p.write_text(s[:pos]+'''
    iget-object v0,p0,Lcom/android/settingslib/graph/SignalDrawable;->mForegroundPaint:Landroid/graphics/Paint;
    invoke-static {p0,p1,v0}, Lr2/FactorySignals;->signal(Landroid/graphics/drawable/Drawable;Landroid/graphics/Canvas;Landroid/graphics/Paint;)Z
    move-result v0
    if-eqz v0, :r2_default
    return-void
    :r2_default
'''+s[pos:])
