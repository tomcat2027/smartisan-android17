"""Restore the typed OEM window branch, keeping the platform status bar intact."""
from pathlib import Path
import re
v=Path('v18')
f=v/'factory'
base='com/android/systemui/statusbar/phone/'
w=Path('v17/orig',base,'StatusBarWindowView.smali').read_text()
phone=Path('v13/orig',base,'PhoneStatusBar.smali').read_text()
lp=(v/'orig'/base/'StatusBarWindowView$LayoutParams.smali').read_text()
def method(src,name):
    match=re.search(r'(?ms)^\.method[^\n]* '+re.escape(name)+r'\(.*?^\.end method',src)
    assert match,name
    return match[0]+'\n'
def save(name,body):
    (f/(name+'.smali')).write_text(body.replace('Lcom/android/systemui/statusbar/phone/','Lr2/oem/statusbar/phone/'))
def omit(src,a,b):
    assert src.count(a)==1 and src.count(b)==1
    return src[:src.index(a)]+src[src.index(b,src.index(a)):]
W='Lr2/oem/statusbar/phone/StatusBarWindowView;'
P='Lr2/oem/statusbar/phone/PhoneStatusBar;'
# Only keep dependencies used by window measurement and insets. Android handles
# touch classification and floating action modes on the host.
ctor=method(w,'<init>')
ctor=omit(ctor,'    new-instance v1, L'+base+'StatusBarWindowView$1;', '    invoke-virtual {p0, v0}, L'+base+'StatusBarWindowView;->setMotionEventSplittingEnabled')
ctor=omit(ctor,'    invoke-static {p1}, Lcom/android/systemui/classifier/FalsingManager;', '    return-void')
margins=omit(method(w,'applyMargins'),'    .line 146','    .line 147')
layout=''.join(re.findall(r'(?ms)^\.method[^\n]* generateDefaultLayoutParams\(.*?^\.end method\n',w))
assert layout.count('.end method')==2
save('OEM_Window','.class public '+W+'''
.super Landroid/widget/FrameLayout;
.field private mRightInset:I
.field private mLeftInset:I
.field private final mTransparentSrcPaint:Landroid/graphics/Paint;
'''+ctor+layout+margins+method(w,'fitSystemWindows').replace('protected fitSystemWindows','public fitSystemWindows'))
save('OEM_Params',lp[lp.index('.class'):lp.index('# annotations')]+lp[lp.index('# instance fields'):lp.index('# direct methods')]+method(lp,'<init>'))
for path in f.glob('*StatusBarComponent*Builder.smali'):
    body=path.read_text()
    assert 'Landroid/view/View;' in body
    path.write_text(body.replace('Landroid/view/View;',W))
s=(f/'OEM_PhoneStatusBar.smali').read_text()
s=s.replace('Landroid/view/View;',W)
s=s.replace('.field private mDisplayId:I','''.field private mDisplayId:I
.field private mContext:Landroid/content/Context;
.field private mDisplay:Landroid/view/Display;
.field private mDisplayMetrics:Landroid/util/DisplayMetrics;
.field private mCurrentDisplaySize:Landroid/graphics/Point;
.field private mPowerManager:Landroid/os/PowerManager;
.field private mDeviceInteractive:Z
.field private mStatusBarWindow:@W'''.replace('@W',W))
for n in ('getStatusBarWindow','updateDisplaySize','getDisplayDensity','isDeviceInteractive'):
    s+=method(phone,n).replace('.method '+n,'.method public '+n)
s+='''
.method public open(Landroid/content/Context;Landroid/view/Display;Landroid/util/DisplayMetrics;Landroid/os/PowerManager;)@W
    .locals 3
    iput-object p1,p0,@P->mContext:Landroid/content/Context;
    iput-object p2,p0,@P->mDisplay:Landroid/view/Display;
    iput-object p3,p0,@P->mDisplayMetrics:Landroid/util/DisplayMetrics;
    iput-object p4,p0,@P->mPowerManager:Landroid/os/PowerManager;
    new-instance v0,Landroid/graphics/Point;
    invoke-direct {v0},Landroid/graphics/Point;-><init>()V
    iput-object v0,p0,@P->mCurrentDisplaySize:Landroid/graphics/Point;
    invoke-virtual {p0},@P->updateDisplaySize()V
    iget-object v0,p0,@P->mPowerManager:Landroid/os/PowerManager;
    invoke-virtual {v0},Landroid/os/PowerManager;->isInteractive()Z
    move-result v0
    iput-boolean v0,p0,@P->mDeviceInteractive:Z
    invoke-virtual {p0},@P->isDeviceInteractive()Z
    move-result v0
    const/4 v1,0
    if-nez v0,:create
    return-object v1
    :create
    new-instance v0,@W
    iget-object v2,p0,@P->mContext:Landroid/content/Context;
    invoke-direct {v0,v2,v1},@W-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    invoke-virtual {p0,v0},@P->attach(@W)Ljava/lang/Object;
    iput-object v0,p0,@P->mStatusBarWindow:@W
    invoke-virtual {p0},@P->getStatusBarWindow()@W
    move-result-object v0
    return-object v0
.end method
.method public release()V
    .locals 1
    const/4 v0,0
    iput-object v0,p0,@P->mStatusBarWindow:@W
    iput-object v0,p0,@P->mContext:Landroid/content/Context;
    iput-object v0,p0,@P->component:Lr2/oem/statusbar/phone/dagger/StatusBarComponent;
    return-void
.end method
'''.replace('@P',P).replace('@W',W)
save('OEM_PhoneStatusBar',s)
