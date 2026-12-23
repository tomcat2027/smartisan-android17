from pathlib import Path
import re
v=Path('v14')
src=v/'orig/com/android/systemui'
r=Path('v13/orig/com/android/systemui/statusbar')
factory=v/'factory'
def method(s,name):
 return re.search(r'(?ms)^\.method [^\n]*? '+re.escape(name)+r'\(.*?^\.end method',s)[0]+'\n'
def out(n,s):
 for a,b in [('Lcom/android/systemui/','Lr2/oem/'),('Ldagger/','Lr2/di/'),('Ljavax/inject/','Lr2/inject/')]:
  s=s.replace(a,b)
 s=s.replace('Lr2/oem/DejankUtils;', 'Lcom/android/systemui/DejankUtils;')
 (factory/('OEM_'+n+'.smali')).write_text(s)
for file in (v/'orig').rglob('*.smali'):
 if file.stem.startswith(('Dependency','Dagger','StatusBarController')):continue
 out(file.stem,file.read_text())
provider=(src/'dagger/DependencyProvider.smali').read_text()
out('DependencyProvider',provider.split('.source')[0]+method(provider,'provideUiEventLogger'))
f=src/'dagger/DependencyProvider_ProvideUiEventLoggerFactory.smali'
out(f.stem,f.read_text())
root=(src/'dagger/DaggerSystemUIRootComponent.smali').read_text()
start=root.index('    invoke-static {}, Lcom/android/systemui/dagger/DependencyProvider_ProvideUiEventLoggerFactory;->create()')
end=root.index('\n',root.index('->statusBarStateControllerImplProvider:Ljavax/inject/Provider;',start))
chain=root[start:end]
assert chain.count('DoubleCheck;->provider')==2
out('Root','''.class public final Lcom/android/systemui/dagger/DaggerSystemUIRootComponent;
.super Ljava/lang/Object;
.field private provideUiEventLoggerProvider:Ljavax/inject/Provider;
.field private statusBarStateControllerImplProvider:Ljavax/inject/Provider;

.method public constructor <init>()V
    .registers 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    move-object v0,p0
'''+chain+'''
    return-void
.end method

.method public controller()Lcom/android/systemui/statusbar/StatusBarStateControllerImpl;
    .registers 2
    iget-object v0,p0,Lcom/android/systemui/dagger/DaggerSystemUIRootComponent;->statusBarStateControllerImplProvider:Ljavax/inject/Provider;
    invoke-interface {v0},Ljavax/inject/Provider;->get()Ljava/lang/Object;
    move-result-object v0
    check-cast v0,Lcom/android/systemui/statusbar/StatusBarStateControllerImpl;
    return-object v0
.end method
''')
p=(r/'phone/PhoneStatusBar.smali').read_text()
base=method((r/'BaseStatusBar.smali').read_text(),'start')
assert base.count('FingerPrintAction;->getInstance')==1
ctor=method(p,'<init>')
args=re.findall('L[^;]+;',ctor.split('(')[1].split(')')[0])
assert len(args)==23 and args[7].endswith('/SysuiStatusBarStateController;')
(v/'inputs.tsv').write_text('slot\ttype\tstatus\n'+''.join(f'{i}\t{x}\t'+('injected' if i==8 else 'outside-slice')+'\n' for i,x in enumerate(args,1)))
assignment=next(x for x in ctor.splitlines() if 'iput-object v6, v0,' in x and '->mStatusBarStateController:' in x)
out('PhoneStatusBar','''.class public final Lcom/android/systemui/statusbar/phone/PhoneStatusBar;
.super Ljava/lang/Object;
.implements Lcom/android/systemui/plugins/statusbar/StatusBarStateController$StateListener;
.field private mDisplayId:I
.field private mAppFullscreen:Z
.field private mAppImmersive:Z
.field private mStatusBarStateController:Lcom/android/systemui/statusbar/SysuiStatusBarStateController;
.field private target:Lr2/BarState;
.method public constructor <init>(Lr2/BarState;I)V
    .registers 6
    invoke-direct {p0},Ljava/lang/Object;-><init>()V
    iput-object p1,p0,Lcom/android/systemui/statusbar/phone/PhoneStatusBar;->target:Lr2/BarState;
    iput p2,p0,Lcom/android/systemui/statusbar/phone/PhoneStatusBar;->mDisplayId:I
    new-instance v0,Lcom/android/systemui/dagger/DaggerSystemUIRootComponent;
    invoke-direct {v0},Lcom/android/systemui/dagger/DaggerSystemUIRootComponent;-><init>()V
    invoke-virtual {v0},Lcom/android/systemui/dagger/DaggerSystemUIRootComponent;->controller()Lcom/android/systemui/statusbar/StatusBarStateControllerImpl;
    move-result-object v1
    invoke-virtual {v0},Lcom/android/systemui/dagger/DaggerSystemUIRootComponent;->controller()Lcom/android/systemui/statusbar/StatusBarStateControllerImpl;
    move-result-object v2
    if-eq v1,v2,:ok
    new-instance v2,Ljava/lang/IllegalStateException;
    invoke-direct {v2},Ljava/lang/IllegalStateException;-><init>()V
    throw v2
    :ok
'''+assignment.replace('v6, v0','v1, p0')+'''
    invoke-virtual {v1,p0},Lcom/android/systemui/statusbar/StatusBarStateControllerImpl;->addCallback(Lcom/android/systemui/plugins/statusbar/StatusBarStateController$StateListener;)V
    return-void
.end method

.method public onFullscreenStateChanged(ZZ)V
    .registers 4
    iget-object v0,p0,Lcom/android/systemui/statusbar/phone/PhoneStatusBar;->target:Lr2/BarState;
    invoke-virtual {v0,p1,p2},Lr2/BarState;->setFullscreenState(ZZ)V
    return-void
.end method

.method public onStateChanged(I)V
    .registers 3
    iget-object v0,p0,Lcom/android/systemui/statusbar/phone/PhoneStatusBar;->target:Lr2/BarState;
    invoke-virtual {v0,p1},Lr2/BarState;->onState(I)V
    return-void
.end method

.method public state(I)Z
    .registers 3
    iget-object v0,p0,Lcom/android/systemui/statusbar/phone/PhoneStatusBar;->mStatusBarStateController:Lcom/android/systemui/statusbar/SysuiStatusBarStateController;
    invoke-interface {v0,p1},Lcom/android/systemui/statusbar/SysuiStatusBarStateController;->setState(I)Z
    move-result v0
    return v0
.end method
'''+method(p,'topAppWindowChanged'))
reg=(Path('v13/factory/Registration.smali').read_text()).split('.method public static topAppWindowChanged')[0]
reg=reg.replace('invoke-static {v7, v0, v1, v2}, Lr2/nativeui/Registration;->topAppWindowChanged(Lr2/BarState;IZZ)V','invoke-virtual {v7,v0,v1,v2},Lr2/BarState;->top(IZZ)V')
assert '->top(IZZ)' in reg
(factory/'Registration.smali').write_text(reg)
for file in factory.glob('OEM_Tween*.smali'):
 file.write_text(re.sub(r'(?m)^(\.(?:class|method|field) .*)',lambda m:re.sub(r'\b(blacklist|whitelist|core-platform-api|test-api|greylist(?:-max-\w+)?) ','',m[0]),file.read_text()))
