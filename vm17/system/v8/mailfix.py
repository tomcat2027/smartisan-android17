from pathlib import Path
import sys
if sys.argv[1]=='exchange':
 p=Path("v8/exchange/com/android/exchange/VersionUpdater.smali")
 s=p.read_text()
 if ':r2_defer' not in s:
  pos=s.index('    const-string v1, "Updater.xml"')
  p.write_text(s[:pos]+''.join('''    const-string v1, "android.permission.%s_CALENDAR"
    invoke-virtual {v0, v1}, Landroid/content/Context;->checkSelfPermission(Ljava/lang/String;)I
    move-result v2
    if-nez v2, :r2_defer
'''%a for a in ['READ','WRITE'])+'''    goto :r2_ready
    :r2_defer
    return-void
    :r2_ready
'''+s[pos:])
else:
 for name in ['PasswordEditText','PasswordEditText$TouchHelper','QuickDeleteEditText','QuickDeleteEditText$TouchHelper']:
  p=Path('v8/widgets/smartisanos/widget/'+name+'.smali')
  s=p.read_text().replace('Lcom/android/internal/widget/ExploreByTouchHelper;', 'Landroid/support/v4/widget/ExploreByTouchHelper;').replace('Landroid/view/accessibility/AccessibilityNodeInfo;', 'Landroid/support/v4/view/accessibility/AccessibilityNodeInfoCompat;')
  s=s.replace('invoke-virtual {p1, v0}, Landroid/util/IntArray;->add(I)V','''invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
    move-result-object v0
    invoke-interface {p1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z''').replace('Landroid/util/IntArray;', 'Ljava/util/List;')
  s=s.replace('invoke-virtual {p0, v0}, Lsmartisanos/widget/QuickDeleteEditText;->setAccessibilityDelegate(Landroid/view/View$AccessibilityDelegate;)V','invoke-static {p0, v0}, Landroid/support/v4/view/ViewCompat;->setAccessibilityDelegate(Landroid/view/View;Landroid/support/v4/view/AccessibilityDelegateCompat;)V')
  s=s.replace('invoke-virtual {p0, v1}, Lsmartisanos/widget/PasswordEditText;->setAccessibilityDelegate(Landroid/view/View$AccessibilityDelegate;)V','invoke-static {p0, v1}, Landroid/support/v4/view/ViewCompat;->setAccessibilityDelegate(Landroid/view/View;Landroid/support/v4/view/AccessibilityDelegateCompat;)V')
  p.write_text(s)
 p=Path('v8/mail/com/android/email/activity/setup/AccountSetupActivity.smali')
 s=p.read_text()
 if ' onWindowFocusChanged(Z)V' not in s:
  p.write_text(s+'''
.method public onWindowFocusChanged(Z)V
 .locals 2
 invoke-super {p0,p1}, Lcom/android/mail/ui/ShortcutKeyActicity;->onWindowFocusChanged(Z)V
 if-eqz p1, :done
 invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
 move-result-object v0
 invoke-virtual {v0}, Landroid/view/Window;->getInsetsController()Landroid/view/WindowInsetsController;
 move-result-object v0
 if-eqz v0, :done
 const/16 v1, 0x8
 invoke-interface {v0,v1,v1}, Landroid/view/WindowInsetsController;->setSystemBarsAppearance(II)V
 :done
 return-void
.end method
''')
