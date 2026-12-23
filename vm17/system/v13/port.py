from pathlib import Path
import re
d=Path('v13')
def legacy(n):return (d/'legacy/smartisanos/util'/f'{n}.smali').read_text()
def orig(n):return (d/'orig/com/android/systemui'/f'{n}.smali').read_text()
def out(name,s):
 s=re.sub(r'(?m)^(\.(?:class|method|field) .*)',lambda m:re.sub(r'\b(blacklist|whitelist|core-platform-api|test-api|greylist(?:-max-\w+)?) ','',m[0]),s)
 (d/'factory'/f'{name}.smali').write_text(s)
def method(s,name):
 return re.search(r'(?ms)^\.method [^\n]*? '+re.escape(name)+r'\(.*?^\.end method',s)[0]+'\n'
def simple(n):return f'.class public L{n};\n.super Ljava/lang/Object;\n'
s=legacy('config/Features')
res=(d/'res').read_text()
body=simple('smartisanos/util/config/Features')
rows=[]
for key in ['CMCCEnabled','CTEnabled','CUEnabled','CdmaBkuEnabled','Domestic','USEnabled']:
 m=method(s,'isFeature'+key)
 rid=int(re.search(r'const(?:/high16)? v\d, (0x2\w+)',m)[1],16)
 r=re.search(fr'resource 0x{rid:08x} (\S+)\n\s+\(\) (\S+)',res)
 name,value=r.groups()
 rows.append(f'{rid:08x}\t{name}\t{value}')
 # Retain the manufacturer comparisons and Boolean return conventions, resolve the package 0x02 values at build time.
 a=m.index('    invoke-virtual {p0}, Landroid/content/Context;->getResources')
 b=m.index('    move-result v0\n',a) if value in ('true','false') else m.rindex('    move-result-object v2\n',a)
 if value in ('true','false'):
  m=m[:a]+f'    const/4 v0, {int(value=="true")}\n'+m[b+len('    move-result v0\n'):]
 else:
  assert name=='string/feature_region' and value=='"CN"'
  m=m[:a]+f'    const-string v2, {value}\n'+m[b+len('    move-result-object v2\n'):]
 m=re.sub(r'(?ms)^    :try_start_\w+\n','',m)
 m=re.sub(r'(?ms)^    :try_end_.*?^    (return(?:-object)? v0).*?^\.end method','    '+r'\1'+'\n.end method',m)
 body+=m
out('Features',body)
(d/'features.tsv').write_text('\n'.join(rows)+'\n')
out('FeatureOnOffUtil',orig('util/FeatureOnOffUtil'))
out('DeviceType',legacy('DeviceType'))
s=legacy('MultiSimAdapter')
out('MultiSimAdapter',simple('smartisanos/util/MultiSimAdapter')+'.field public static final mPhoneCount:I\n'+
 '''.method static constructor <clinit>()V
    .registers 1
'''+s[s.index('    .line 32\n'):s.index('.end method',s.index('    .line 32\n'))]+'.end method\n'+method(s,'getPhoneCount')+method(s,'isMultiSimEnabled'))
out('TelephoneUtil',simple('com/android/systemui/util/TelephoneUtil')+''.join(method(orig('util/TelephoneUtil'),n) for n in ['getPhoneCount','isMultiSimEnabled']))
s=orig('util/BrightnessUtil')
s=s[:s.index('.method public static setBrightness')].replace('invoke-static {p0, v0}, Lcom/android/internal/BrightnessSynchronizer;->brightnessFloatToInt(Landroid/content/Context;F)I','invoke-static {v0}, Lcom/android/internal/display/BrightnessSynchronizer;->brightnessFloatToInt(F)I')
a=s.index('    return v0',s.index('const-string v1, "screen_brightness_float"'))
s=s[:a]+"""    invoke-static {v0}, Ljava/lang/Float;->isNaN(F)Z
    move-result v1
    if-eqz v1, :done
    const/4 v1, -0x2
    if-ne p1,v1,:done
    const-string v1,"display"
    invoke-virtual {p0,v1},Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;
    move-result-object v1
    check-cast v1,Landroid/hardware/display/DisplayManager;
    if-eqz v1,:done
    const/4 v2,0x0
    invoke-virtual {v1,v2},Landroid/hardware/display/DisplayManager;->getDisplay(I)Landroid/view/Display;
    move-result-object v1
    if-eqz v1,:done
    invoke-virtual {v1},Landroid/view/Display;->getBrightnessInfo()Landroid/hardware/display/BrightnessInfo;
    move-result-object v1
    if-eqz v1,:done
    iget v0,v1,Landroid/hardware/display/BrightnessInfo;->brightness:F
    :done
"""+s[a:]
out('BrightnessUtil',s)
for f in (d/'legacy/smartisanos/app/smsparser').glob('*.smali'):out(f.stem,f.read_text())
# Reuse the initial dispatch in BaseStatusBar.start; registration itself belongs to CommandQueueInitializer.
s=method(orig('statusbar/BaseStatusBar'),'start')
f=s[s.index('    .line 939\n'):s.index('    .line 947\n')]
f=f.replace('Lcom/android/systemui/statusbar/BaseStatusBar;','Lr2/BarState;')
for field,fn in [('mAppFullscreen','fullscreen'),('mAppImmersive','immersive')]:
 f=re.sub(r'    iget-boolean (v\d), v14, .*?->'+field+':Z',r'    invoke-static {v14}, Lr2/BarState;->'+fn+r'(Ljava/lang/Object;)Z\n    move-result \1',f)
f=re.sub(r'    iget-object v3, v14, .*?->mImeToken:.*?\n','',f)
f=f.replace('->mShowImeSwitcher:Z','->mShowImeSwitcherButton:Z').replace('invoke-virtual/range {v1 .. v6}, Lr2/BarState;->setImeWindowStatus(ILandroid/os/IBinder;IIZ)V','invoke-virtual {v1,v2,v4,v5,v6}, Lr2/BarState;->setImeWindowStatus(IIIZ)V')
f=f.replace('[Lcom/android/internal/view/AppearanceRegion;ZLcom/android/internal/statusbar/SystemUiDecoration;', '[Ljava/lang/Object;ZLjava/lang/Object;')
f=f.replace('invoke-virtual {v7, v0, v1, v2}, Lr2/BarState;->topAppWindowChanged','invoke-static {v7, v0, v1, v2}, Lr2/nativeui/Registration;->topAppWindowChanged').replace('topAppWindowChanged(IZZ)','topAppWindowChanged(Lr2/BarState;IZZ)')
body=simple('r2/nativeui/Registration')+'''
.method public static dispatch(Lr2/BarState;Ljava/lang/Object;)V
    .registers 17
    move-object/from16 v7,p0
    move-object/from16 v14,p1
    check-cast v14,Lcom/android/internal/statusbar/RegisterStatusBarResult;
'''+f+'''
    return-void
.end method
'''
s=method(orig('statusbar/phone/PhoneStatusBar'),'topAppWindowChanged').replace('Lcom/android/systemui/statusbar/phone/PhoneStatusBar;', 'Lr2/BarState;')
s=s.replace('public topAppWindowChanged(IZZ)','public static topAppWindowChanged(Lr2/BarState;IZZ)')
s=s[:s.index('    iget-object v0, p0, Lr2/BarState;->mStatusBarStateController')]+'''    invoke-virtual {p0,p2,p3},Lr2/BarState;->setFullscreenState(ZZ)V
    return-void
.end method
'''
out('Registration',body+s)
# Transform the six-argument legacy icon constructor into the typed Android 17 equivalent.
src=orig('statusbar/phone/StatusBarIconController')
assert 'StatusBarIcon;-><init>(Landroid/os/UserHandle;Ljava/lang/String;Landroid/graphics/drawable/Icon;IILjava/lang/CharSequence;)V' in src
out('Icons',simple('r2/nativeui/Icons')+'''
.method public static system(Landroid/content/Context;ILjava/lang/CharSequence;)Ljava/lang/Object;
    .registers 11
    new-instance v0,Lcom/android/internal/statusbar/StatusBarIcon;
    sget-object v1,Landroid/os/UserHandle;->SYSTEM:Landroid/os/UserHandle;
    invoke-virtual {p0},Landroid/content/Context;->getPackageName()Ljava/lang/String;
    move-result-object v2
    invoke-static {p0,p1},Landroid/graphics/drawable/Icon;->createWithResource(Landroid/content/Context;I)Landroid/graphics/drawable/Icon;
    move-result-object v3
    const/4 v4,0x0
    const/4 v5,0x0
    move-object v6,p2
    sget-object v7,Lcom/android/internal/statusbar/StatusBarIcon$Type;->SystemIcon:Lcom/android/internal/statusbar/StatusBarIcon$Type;
    invoke-direct/range {v0 .. v7},Lcom/android/internal/statusbar/StatusBarIcon;-><init>(Landroid/os/UserHandle;Ljava/lang/String;Landroid/graphics/drawable/Icon;IILjava/lang/CharSequence;Lcom/android/internal/statusbar/StatusBarIcon$Type;)V
    return-object v0
.end method
''')
client=d/'factory/SmsParserProxy.smali'
client.write_text(client.read_text().replace('"com.smartisanos.smsparser"','"local.r2os.parser13"').replace('"SMARTISANOS_SMS_PARSER_SERVICE"','"local.r2os.parser13.BIND"'))
