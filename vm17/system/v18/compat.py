"""Compatibility overlay for the isolated constructor and window probe."""
from pathlib import Path
import sys
v=Path(sys.argv[1])
v.mkdir(exist_ok=True)
s=Path('v13/orig/com/android/systemui/statusbar/phone/PhoneStatusBar.smali').read_text()
old='''    invoke-interface {v0}, Landroid/content/pm/IPackageManager;->isOnlyCoreApps()Z

    move-result v1'''
assert s.count(old)==1
s=s.replace(old,'''    invoke-static {}, Lr2/OemTest;->onlyCoreApps()Z
    move-result v1''')
(v/'PhoneStatusBar.smali').write_text(s)
base=Path('v13/orig/com/android/systemui/statusbar/BaseStatusBar.smali').read_text()
handler=Path('v18/orig/com/android/systemui/statusbar/BaseStatusBar$5.smali').read_text()
assert '.method public onClickHandler(' in handler
for name,body in [('BaseStatusBar',base),('BaseStatusBar$5',handler)]:
    body=body.replace('RemoteViews$OnClickHandler;', 'RemoteViews$InteractionHandler;')
    body=body.replace('.method public onClickHandler(','.method public onInteraction(')
    (v/(name+'.smali')).write_text(body)
# The original floating toolbar owns a legacy fake Window. Do not create a
# second policy window. Classifier observers are deferred below.
window=Path('v17/orig/com/android/systemui/statusbar/phone/StatusBarWindowView.smali').read_text()
a=window.index('    new-instance v1, Lcom/android/systemui/statusbar/phone/StatusBarWindowView$2;')
b=window.index('    invoke-virtual {p0, v0}',a)
window=window[:a]+window[b:]
(v/'StatusBarWindowView.smali').write_text(window)
orig=Path('v18/orig/com/android/systemui/statusbar')
queue=(orig/'CommandQueue.smali').read_text()
# R2OS has no Smartisan-only feature-phone mode. Do not interpret general
# Android power saving as a request to disable the phone UI.
a=queue.index('    invoke-static {p1}, Lcom/android/systemui/statusbar/policy/PowerSaveController;->getInstance')
b=queue.index('    .line 384',a)
assert 'isFeaturePhoneMode()Z' in queue[a:b]
(v/'CommandQueue.smali').write_text(queue[:a]+'    const/4 v1, 0x0\n'+queue[b:])
# Constructor-only experiment, not a service. Keep field initializers and
# secondary-user Intent, omit observer/receiver activation and settings writes.
def preview(name,spans):
    s=(orig.parent/(name+'.smali') if name.startswith(('analytics/','classifier/')) else orig/(name+'.smali')).read_text()
    start=s.index('constructor <init>(')
    for first,last in spans:
        a=s.index('    .line '+str(first)+'\n',start)
        b=s.index('    .line '+str(last)+'\n',a)
        assert b<s.index('.end method',start)
        s=s[:a]+s[b:]
    (v/(name.split('/')[-1]+'.smali')).write_text(s)
preview('policy/UserSwitcherController',[(119,120),(123,133),(135,157)])
preview('policy/StatusBarController',[(76,81)])
nav=(orig/'phone/NavigationModeController.smali').read_text()
a=nav.index('    .line 107\n')
b=nav.index('    return-void',a)
assert 'updateCurrentInteractionMode' in nav[a:b]
(v/'NavigationModeController.smali').write_text(nav[:a]+nav[b:])
text=(v/'TextViewSmt.smali').read_text()
a=text.index('    .line 73\n',text.index(' setMaxTextSize('))
b=text.index('    .line 74\n',a)
assert 'getSmtEx()' in text[a:b]
(v/'TextViewSmt.smali').write_text(text[:a]+'''    invoke-virtual {p1}, Landroid/widget/TextView;->getTextSize()F
    move-result v0
    cmpl-float v0,v0,p2
    if-lez v0,:within_limit
    const/4 v0,0
    invoke-virtual {p1,v0,p2}, Landroid/widget/TextView;->setTextSize(IF)V
    :within_limit
'''+text[b:])
preview('policy/SmartisanBatteryController',[(145,159)])

preview('analytics/DataCollector',[(85,101)])
preview('classifier/HumanInteractionClassifier',[(92,98)])
preview('classifier/FalsingManager',[(90,96)])
