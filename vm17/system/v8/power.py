from pathlib import Path
import re
f=Path('ui17base/com/android/systemui/application/impl/SystemUIApplicationImpl.smali')
s=f.read_text()
if '"r2.FactoryPower"' not in s:
 s=s.replace('''    const-string v0, "r2.FactoryTime"
    filled-new-array {v0},''','''    const-string v0, "r2.FactoryTime"
    const-string v1, "r2.FactoryPower"
    filled-new-array {v0, v1},''')
assert 'r2.FactoryPower' in s
f.write_text(s)
# Retain the R2 broadcast state machine, use Android 17's view hierarchy for presentation.
name='com/android/systemui/statusbar/policy/SmartisanBatteryController'
src=Path('v8/orig/'+name+'.smali').read_text()
block=src[src.index('.method public onReceive('):]
block=block[:block.index('    .line 188')].replace('Lcom/android/systemui/util/LogUtil;->d(Ljava/lang/String;Ljava/lang/String;)V','Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I')
assert 'mBatteryStateFull:Z' in block
out=f'''.class public L{name};
.super Landroid/content/BroadcastReceiver;
.field private mBatteryLevel:I
.field private mBatteryPlugged:Z
.field private mBatteryCharging:Z
.field private mBatteryStateFull:Z
.method public constructor <init>()V
 .locals 0
 invoke-direct {{p0}}, Landroid/content/BroadcastReceiver;-><init>()V
 return-void
.end method
'''+block+'''
    invoke-static {v1, v5, v7, v3}, Lr2/FactoryPower;->change(IZZZ)V
    :cond_89
    :cond_8a
    return-void
.end method
'''
Path('v8/factory/SmartisanBatteryController.smali').write_text(out)
