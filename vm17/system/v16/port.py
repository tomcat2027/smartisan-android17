from pathlib import Path
import re
d=Path('v16')
src=d/'orig/com/android/systemui'
f=d/'factory'
def put(name,s):
 for a,b in [('Lcom/android/systemui/statusbar/phone/StatusBarWindowView;', 'Landroid/view/View;'),('Lcom/android/systemui/','Lr2/oem/'),('Ldagger/','Lr2/di/'),('Ljavax/inject/','Lr2/inject/'),('DaggerSystemUIRootComponent$1;', 'DaggerSystemUIRootComponent;')]:
  s=s.replace(a,b)
 (f/(name+'.smali')).write_text(s)
for file in [*(src/'statusbar/phone/dagger').glob('StatusBarComponent*.smali'),*(src/'dagger').glob('*StatusBarComponent*.smali')]:
 s=file.read_text()
 s=re.sub(r'(?ms)^    \.annotation runtime Ldagger/.*?^    \.end annotation','',s)
 s=re.sub(r'(?ms)^\.annotation runtime Ldagger/.*?^\.end annotation','',s)
 put(file.stem,s)
root=(f/'OEM_Root.smali').read_text().replace('.super Ljava/lang/Object;', '.super Ljava/lang/Object;\n.implements Lr2/inject/Provider;')
put('OEM_Root',root+'''
.method public get()Ljava/lang/Object;
    .registers 3
    new-instance v0,Lr2/oem/dagger/DaggerSystemUIRootComponent$StatusBarComponentBuilder;
    const/4 v1,0
    invoke-direct {v0,p0,v1},Lr2/oem/dagger/DaggerSystemUIRootComponent$StatusBarComponentBuilder;-><init>(Lr2/oem/dagger/DaggerSystemUIRootComponent;Lr2/oem/dagger/DaggerSystemUIRootComponent;)V
    return-object v0
.end method
''')
phone=(f/'OEM_PhoneStatusBar.smali').read_text()
phone=phone.replace('.field private mDisplayId:I','''.field private mDisplayId:I
.field private mStatusBarComponentBuilder:Lr2/inject/Provider;
.field private component:Lr2/oem/statusbar/phone/dagger/StatusBarComponent;''')
phone=phone.replace('    :ok','''    :ok
    iput-object v0,p0,Lr2/oem/statusbar/phone/PhoneStatusBar;->mStatusBarComponentBuilder:Lr2/inject/Provider;''')
put('OEM_PhoneStatusBar',phone+'''
.method public attach(Landroid/view/View;)Ljava/lang/Object;
    .registers 3
    iget-object v0,p0,Lr2/oem/statusbar/phone/PhoneStatusBar;->mStatusBarComponentBuilder:Lr2/inject/Provider;
    invoke-interface {v0},Lr2/inject/Provider;->get()Ljava/lang/Object;
    move-result-object v0
    check-cast v0,Lr2/oem/statusbar/phone/dagger/StatusBarComponent$Builder;
    invoke-interface {v0,p1},Lr2/oem/statusbar/phone/dagger/StatusBarComponent$Builder;->statusBarWindowView(Landroid/view/View;)Lr2/oem/statusbar/phone/dagger/StatusBarComponent$Builder;
    move-result-object v0
    invoke-interface {v0},Lr2/oem/statusbar/phone/dagger/StatusBarComponent$Builder;->build()Lr2/oem/statusbar/phone/dagger/StatusBarComponent;
    move-result-object v0
    iput-object v0,p0,Lr2/oem/statusbar/phone/PhoneStatusBar;->component:Lr2/oem/statusbar/phone/dagger/StatusBarComponent;
    return-object v0
.end method
''')
# Use the child-enabled branch. Remote input and inflation remain on the platform.
s=(src/'statusbar/BaseStatusBar$SmartisanNotificationListenerService.smali').read_text()
def body(name):
 a=s.index('.method public synthetic lambda$onNotification'+name+'$')
 return s[a:s.index('.end method',a)]
b=body('Posted')
key=next(x for x in b.splitlines() if '->getKey()' in x)
first=b[b.index('    invoke-virtual {v1, v0}, Lcom/android/systemui/statusbar/NotificationData;'):b.index('    sget-boolean')]
second=b[b.index('    :cond_3f\n'):b.index('    :try_end_4c')]
code=key+'\n    move-result-object v0\n    move-object v1,p0\n'+first+second+'\n    :goto_4c\n    return-void\n'
code=code.replace('    :try_start_41','').replace('Lcom/android/systemui/statusbar/NotificationData;','Lr2/Flow;').replace('Lcom/android/systemui/statusbar/NotificationData$Entry;','Lr2/Tray$Entry;')
sbn='Landroid/service/notification/StatusBarNotification;'
rank='Landroid/service/notification/NotificationListenerService$RankingMap;'
out='.class public final Lr2/oem/Events;\n.super Ljava/lang/Object;\n'
for name,args,block in [('posted',sbn+rank,code),('removed','Ljava/lang/String;'+rank,body('Removed')),('ranked',rank,body('RankingUpdate'))]:
 if name!='posted':block=block[block.index('    iget-object'):]
 block=re.sub(r'    iget-object (v\d), p0, .*->this\$0:.*',r'    move-object \1,p0',block)
 block=block.replace('Lcom/android/systemui/statusbar/BaseStatusBar;', 'Lr2/Flow;')
 out+=f'.method public static {name}(Lr2/Flow;{args})V\n    .locals 5\n'+block+'\n.end method\n'
put('OEM_Events',out)
# Bind the OEM controller itself to the shared host queue. Do not register another Binder.
p=f/'OEM_PhoneStatusBar.smali'
s=p.read_text().replace('.field private mDisplayId:I','''.implements Lcom/android/systemui/statusbar/CommandQueue$Callbacks;
.field private mStatusBarWindowState:I
.field private mDisabledUnmodified1:I
.field private mDisabledUnmodified2:I
.field private mDisplayId:I''')
o=Path('v13/orig/com/android/systemui/statusbar/phone/PhoneStatusBar.smali').read_text()
def part(name,line):
 i=o.index('.method public '+name+'(')
 return o[i:o.index('    .line '+line+'\n',i)].replace('Lcom/android/systemui/statusbar/phone/PhoneStatusBar;', 'Lr2/oem/statusbar/phone/PhoneStatusBar;')
s+='''
.method public queue(Ljava/lang/Object;Z)V
    .registers 3
    check-cast p1,Lcom/android/systemui/statusbar/CommandQueue;
    if-eqz p2,:remove
    invoke-virtual {p1,p0},Lcom/android/systemui/statusbar/CommandQueue;->addCallbacks(Lcom/android/systemui/statusbar/CommandQueue$Callbacks;)V
    return-void
    :remove
    invoke-virtual {p1,p0},Lcom/android/systemui/statusbar/CommandQueue;->removeCallback(Lcom/android/systemui/statusbar/CommandQueue$Callbacks;)V
    return-void
.end method
'''
s+=part('disable','2645')+'''    invoke-static {v4,v1,v2},Lr2/Flow;->disabled(III)V
    return-void
.end method
'''
s+=part('setWindowState','3339').replace('->mStatusBarWindow:Lcom/android/systemui/statusbar/phone/StatusBarWindowView;', '->component:Lr2/oem/statusbar/phone/dagger/StatusBarComponent;')+'''    iput p3,p0,Lr2/oem/statusbar/phone/PhoneStatusBar;->mStatusBarWindowState:I
    invoke-static {p1,p3},Lr2/Flow;->window(II)V
    :cond_50
    return-void
.end method
'''
p.write_text(s)
