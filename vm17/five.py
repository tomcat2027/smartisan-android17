from pathlib import Path
exec(open('patch.py').read().split("stub('ext")[0])
step='apps/step/com/smartisanos/sidebar/'
phone='apps/phone/com/android/contacts/'
manager='apps/manager/com/smartisanos/securitycenter/'
settings='apps/settings/com/android/settings/'
for n in ('1','2'):stub(step+'SidebarApplication$'+n,'run')
stub(step+'util/PcUtils','isFocusedOnPc',zero)
stub(phone+'ContactsApplication','initTrackerAgent')
stub(phone+'ContactsUtils','contactsWithPhoneOnly',zero)
# No licensed clean engine on this VM. Do not initialize it.
stub(manager+'SecurityCenterApplication','i')
stub(phone+'ContactsTelephonyUtilImpl','startMonitorVtCapabilityChange')
stub(step+'util/AppItem','isHide',zero)
for p in Path('apps/manager/com/smartisanos/datausage').glob('DataUsage*Activity.smali'):
 p.write_text(p.read_text().replace('invoke-static {p0}, Lport/R2;', 'invoke-static/range {p0 .. p0}, Lport/R2;'))
for p in Path(settings).rglob('*.smali'):
 s=p.read_text()
 t=re.sub(r'invoke-static .*Lsmartisanos/util/MultiSimAdapter;->(isMultiSimEnabled|getPhoneCount|getSimState)\(I?\)[IZ]\s+move-result (\w+)',lambda m:'const/16 '+m[2]+', '+('1' if m[1]=='getPhoneCount' else '0'),s)
 if t!=s:p.write_text(t)
def edit(f,pat,val='    nop'):
 p=Path(f+'.smali')
 p.write_text(re.sub(pat,val,p.read_text(),flags=re.M))
edit(phone+'BlacklistManager',r'^    invoke-virtual .*->registerContentObserver.*')
edit(manager+'SecurityCenterApplication',r'^    invoke-static .*Lcom/smartisanos/preventdisturb/.*\)V$')
edit(settings+'settingitemsprovider/DatabaseHelper',r'invoke-static .*MultiSimAdapter;->getServiceState\(I\)I\s+move-result (\w+)',r'const/16 \1, 3')
edit('apps/camera/com/android/camera2/device/VirtualCameraDevice','const-string p2, "8"','const-string p2, "1"')
for base in [phone,settings,manager]:
 for f in Path(base).rglob('*.smali'):
  s=f.read_text()
  t=re.sub(r'(?m)^    invoke-.*Lsmartisanos/app/tracker/Agent;->.*\)V$','    nop',s)
  t=re.sub(r'invoke-static .*MultiSimAdapter;->(getDefaultDataSlot|getDefaultVoiceSlot|getDefaultSmsSlot|getDefaultSlot|isMultiSimEnabled|getSimState|getPhoneCount)\(I?\)[IZ]\s+move-result (\w+)',lambda m:'const/16 '+m[2]+', '+('1' if m[1]=='getPhoneCount' else '0'),t)
  if t!=s:f.write_text(t)
stub(manager+'SecurityCenterApplication$5','run')
stub(settings+'ToastUtils','init','sput-object p0, Lcom/android/settings/ToastUtils;->sContext:Landroid/content/Context;\n    return-void')
# Only the physical camera session is present on the AVD.
edit('apps/camera/com/android/camera2/device/SMTCameraContext',r'    new-instance v1, [^\n]*ftW6yTkOKgy6jLmmCqgz8RZQ6GI;[\s\S]*?    return-object p1','    return-object v0')
edit(phone+'dialpad/T9Search$LoadTask','date DESC LIMIT 500','date DESC')
stub(phone+'calllog/CallLogNotificationsService','onHandleIntent')
stub(settings+'BootReceiver','onReceive')
stub(settings+'DefaultBrowserSetter','run')
stub(manager+'networkControl/NetworkRejectDataService','onHandleIntent')
edit(phone+'dialpad/DigitsEditText',r'^    invoke-virtual .*TextViewSmt;->setHiddenContextMenuItem.*')
edit(settings+'BaseActivity',r'invoke-static .*ActivityStackViewUtils;->launchFromActivityStackView.*\s+move-result v0','const/4 v0, 0x0')
edit(manager+'MainActivity',r'^    invoke-virtual .*PowerRankView;->.*\)V$')
stub(phone+'dialpad/T9Search$LoadTask','loadCalllogForT9')
edit(settings+'LandscapeSettings',r'^    invoke-virtual .*WindowSmt;->setStatusBarColorForce.*')
edit(manager+'MainActivity$b',r'(?s)(^\.method protected varargs a\(\[Ljava/lang/Void;\)Ljava/lang/Boolean;\n).*?^\.end method',r'\1    .locals 1\n    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;\n    return-object v0\n.end method')
algo='apps/camera/cc/tt/camtes/libnative/nativeimp/NativeDeflickerAlgo'
stub(algo,'nativeSetup|nativeFinalize')
stub(algo,'nativeProcess','const/4 v0, -0x1\n    return v0')
stub(step+'util/Utils','isSidebarEnable','invoke-static {p0}, Lport/Edge;->enabled(Landroid/content/Context;)Z\n    move-result v0\n    return v0')
stub(step+'util/Utils','switchSidebar','invoke-static {p0,p1}, Lport/Edge;->toggle(Landroid/content/Context;Z)V\n    return-void')
f=step+'setting/SettingActivity'
if 'Lport/Edge;' not in Path(f+'.smali').read_text():
 edit(f,r'(^    invoke-super .*BaseActivity;->onResume\(\)V)',r'\1\n    invoke-static {p0}, Lport/Edge;->resume(Landroid/content/Context;)V')
stub(phone+'dialpad/DialpadFragment','setDailpadLeftMode')
stub(settings+'WallpaperCache','fetch')
stub(settings+'bluetooth/MapProfile$MapServiceListener','onServiceConnected')
edit('apps/camera/com/android/camera2/mvp/model/CameraModel',r'(sget-object v1, [^\n]*KEY_VIRTUAL_CAMERA_SUPPORT:[^\n]*\n\n)(    invoke-virtual)',r'\1    const/4 v0, 0x0\n\2')
stub(settings+'MainSettingsFragment$SettingItem','setViewInfo')
p=Path('apps/camera/com/smartisanos/glutil/renderer/YuvGlProgram.smali')
p.write_text(''.join(re.sub(r'(\d+\.\d+)f\b',r'\1',l) if 'gl_FragColor' in l else l for l in p.read_text().splitlines(True)))
for p in Path(settings).glob('MainSettingsFragment*.smali'):
 edit(str(p)[:-6],r'^    invoke-virtual .*ViewSmt;->setPointerEventCallback.*')
stub(settings+'deviceinfo/StorageStateReceiver','onReceive')
stub(step+'comm/BootCompleteReceiver','onReceive','invoke-static {p1}, Lport/Edge;->resume(Landroid/content/Context;)V\n    return-void')
edit(phone+'dialpad/DialpadFragment','getRingerModeExternal','getRingerMode')
stub(settings+'SettingsApplication','init')
stub(settings+'eyesprotection/DateTimeChangedReceiver','onReceive')
stub(settings+'settingitemsprovider/DatabaseHelper','loadTNTSettings')
stub(settings+'SettingsTracker','trackAll')
edit(phone+'dialpad/DialpadFragment',r'invoke-virtual \{v1, p1, v0\}, Lcom/android/contacts/dialpad/DigitsEditText;->onKeyDown\(ILandroid/view/KeyEvent;\)Z','invoke-static {v1, p1, v0}, Lport/Bridge;->digit(Landroid/widget/EditText;ILandroid/view/KeyEvent;)V')
if 'Lport/Bridge;' not in Path(settings+'MainSettingsFragment.smali').read_text():
 edit(settings+'MainSettingsFragment',r'(^\.method public onClick\(Landroid/view/View;\)V\n    .registers 12)',r'\1\n    invoke-static {p1}, Lport/Bridge;->open(Landroid/view/View;)Z\n    move-result v0\n    if-eqz v0, :original_click\n    return-void\n    :original_click')
stub(settings+'deviceinfo/ExternalManageDetail','createSdFileManagerIntent','new-instance v0, Landroid/content/Intent;\n    invoke-direct {v0}, Landroid/content/Intent;-><init>()V\n    return-object v0')
stub(phone+'SpecialCharSequenceMgr','handleAdnEntry',zero)
# Global search's OEM indexer cannot enumerate private hardware on this image.
stub(settings+'settingitemsprovider/DatabaseHelper$2','run')
stub(settings+'MainSettingsFragment','setWifiTitle','''iget-object v0, p0, Lcom/android/settings/MainSettingsFragment;->mContext:Landroid/content/Context;
    invoke-static {v0}, Lport/Bridge;->wifi(Landroid/content/Context;)Ljava/lang/String;
    move-result-object v0
    iget-object p0, p0, Lcom/android/settings/MainSettingsFragment;->mWlan:Lcom/android/settings/MainSettingsFragment$SettingItem;
    if-eqz p0, :done
    iput-object v0, p0, Lcom/android/settings/MainSettingsFragment$SettingItem;->mSubTitle:Ljava/lang/String;
    :done
    return-void''')
# No proprietary MIME association database on AOSP. Use the system chooser.
stub(settings+'applications/PreferredSettingsUtils','getFileType','new-instance v0, Ljava/util/ArrayList;\n    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V\n    return-object v0')
stub(phone+'util/SmartisanApi','isSameCustomTheme','const/4 v0, 0x1\n    return v0')
stub(phone+'calllog/CallLogReceiver','onReceive')
stub(settings+'settingitemsprovider/DatabaseHelper','onUpdateDelayTimeOut')
