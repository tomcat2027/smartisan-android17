import re,pathlib
def stub(f,m,body='return-void'):
 p=pathlib.Path(f+'.smali')
 s=p.read_text()
 s,n=re.subn(r'(?ms)^(\.method [^\n]*? (?:'+m+r')\([^\n]+)\n.*?^\.end method',lambda x:x[1]+'\n    .locals 1\n    '+body+'\n.end method',s)
 assert n,(f,m)
 p.write_text(s)
zero='const/4 v0, 0x0\n    return v0'
stub('ext/android/app/SmtPCUtils','isPcMode',zero)
stub('ext/smartisanos/api/ActivityManagerSmt','registerActivityObserver|unregisterActivityObserver')
def replace(f,a,b):
 p=pathlib.Path(f+'.smali');p.write_text(p.read_text().replace(a,b))
for p in pathlib.Path('sm').rglob('*.smali'):
 s=p.read_text()
 if 'reloadSharedPreferences' in s:p.write_text(re.sub(r'(?m)^    invoke-virtual .*->reloadSharedPreferences\(\)V','    nop',s))
base='sm/com/smartisanos/launcher/'
def sub(f,a,b):
 p=pathlib.Path(base+f+'.smali');p.write_text(re.sub(a,b,p.read_text(),flags=re.S))
sub('h',r'    check-cast v1, Lcom/android/internal/policy/PhoneWindow;.*?PhoneWindowSmtEx;Z\)V','    nop')
sub('data/Constants',r'    invoke-virtual \{v0\}, Landroid/view/Display;->getSmtEx.*?getSmRealMetrics\(Landroid/util/DisplayMetrics;\)V','    invoke-virtual {v0, v1}, Landroid/view/Display;->getRealMetrics(Landroid/util/DisplayMetrics;)V')
for name,method in [('LauncherApplication','onCreate()V'),('Launcher','onCreate(Landroid/os/Bundle;)V')]:
 p=pathlib.Path(base+name+'.smali')
 s=p.read_text()
 if 'Lport/R2;' not in s:
  i=s.index('\n',s.index('.registers',s.index(' '+method)))
  p.write_text(s[:i]+'\n    invoke-static {p0}, Lport/R2;->inject(Landroid/content/Context;)V\n'+s[i:])
stub('ext/smartisanos/api/ApplicationInfoSmt','getSmartisanFlag',zero)
stub('ext/smartisanos/api/WindowManagerSmt','setSystemUiDecoration','return-object p0')
api='ext/smartisanos/api/'
stub(api+'LayoutParamsSmt','add_smartisanPrivateFlag|removeSmartisanPrivateFlag')
stub(api+'ActivityManagerSmt','enableScreenAfterBoot')
stub(api+'WindowManagerSmt','isWindowInthumbMode',zero)
stub(api+'WindowManagerSmt','resetWindowOneHandedState')
stub(api+'ViewSmt','isInSidebarZoom',zero)
stub(api+'ViewSmt','setShowMenuBaseOnRightBottom')
stub(api+'BlurMaskFilterSmt','newBlurMaskFilter','new-instance v0, Landroid/graphics/BlurMaskFilter;\n    invoke-direct {v0,p1,p2}, Landroid/graphics/BlurMaskFilter;-><init>(FLandroid/graphics/BlurMaskFilter$Blur;)V\n    return-object v0')
stub(api+'PackageManagerSmt','unlockPackage|lockPackage|sessionUnlockAllPackages|sessionUnlockPackageLPw')
stub(api+'PackageManagerSmt','isRemovedSystemPackage',zero)
stub(api+'MotionEventSmt','isGeneratedGesture',zero)
stub(api+'LayoutParamsSmt','set_drawDuringAnimation')
stub(api+'TextViewSmt','setMaxTextSize')
stub(api+'WindowManagerSmt','getThumbModeCropGlobal')
stub(api+'VibratorSmt','vibrateEffect')
stub(api+'ApplicationInfoSmt','isGameApp',zero)
sub('b0/b',r'(?m)(^\.method public static g\(Landroid/content/Context;\)Z\n).*?^\.end method',r'''\1    .locals 1
    const-class v0, Landroid/app/KeyguardManager;
    invoke-virtual {p0,v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Landroid/app/KeyguardManager;
    invoke-virtual {v0}, Landroid/app/KeyguardManager;->isKeyguardLocked()Z
    move-result v0
    return v0
.end method''')
