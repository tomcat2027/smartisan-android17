from pathlib import Path
import re
sub=Path('com/android/systemui/statusbar/phone')
src=Path('v15/orig')/sub
def method(s,name):
 return re.search(r'(?ms)^\.method[^\n]*? '+re.escape(name)+r'\(.*?^\.end method',s)[0]
def port(name):
 orig=(src/(name+'.smali')).read_text()
 f=sub/(name+'Impl.smali')
 host=(Path('v14/ui')/f).read_text()
 def put(n):
  s=method(orig,n).replace('/'+name+';', '/'+name+'Impl;')
  return s
 return put,host,Path('v15/ui')/f
get,h,f=port('AutoHideController')
status='Lcom/android/systemui/statusbar/core/StatusBarOrchestrator$setUpAutoHide$1;'
for n in ['touchAutoHide','checkUserAutoHide','cancelAutoHide','scheduleAutoHide','userAutoHide']:
 s=get(n).replace('invoke-direct {p0}, Lcom/android/systemui/statusbar/phone/AutoHideControllerImpl;->isAny','invoke-virtual {p0}, Lcom/android/systemui/statusbar/phone/AutoHideControllerImpl;->isAny')
 s=s.replace('->mAutoHide:Ljava/lang/Runnable;','->mAutoHide:Lcom/android/systemui/statusbar/phone/AutoHideControllerImpl$$ExternalSyntheticLambda0;')
 if n=='checkUserAutoHide':
  s=s.replace('->mStatusBar:Lcom/android/systemui/statusbar/AutoHideUiElement;', '->mStatusBar:'+status).replace('invoke-interface {v1}, Lcom/android/systemui/statusbar/AutoHideUiElement;->shouldHideOnTouch','invoke-virtual {v1}, '+status+'->shouldHideOnTouch',1)
 if n in ['touchAutoHide','checkUserAutoHide']:
  s=s.replace(s.splitlines()[0],method(h,n).splitlines()[0])
  h=h.replace(method(h,n),s)
 else:
  if n!='cancelAutoHide':
   # Keep Android accessibility timeouts and a single host callback.
   s=s.replace('.registers 5','.registers 6').replace('const-wide/16 v2,','const/16 v2,')
   s=s.replace('    invoke-virtual {v0, v1, v2, v3}', '''    iget-object v3,p0,Lcom/android/systemui/statusbar/phone/AutoHideControllerImpl;->mAccessibilityManager:Landroid/view/accessibility/AccessibilityManager;
    const/4 v4,0x4
    invoke-virtual {v3,v2,v4},Landroid/view/accessibility/AccessibilityManager;->getRecommendedTimeoutMillis(II)I
    move-result v3
    invoke-static {v2,v3},Lr2/Tray;->timeout(II)V
    int-to-long v2,v3
    invoke-virtual {v0, v1, v2, v3}''')
  h+='\n'+s+'\n'
assert h.count('Tray;->timeout')==2
f.write_text(h)
get,h,f=port('LightBarController')
h=h.replace(method(h,'isLight'),get('isLight').replace('private static','public static'))
# Use the R2 per-region pass. Retain every dark area instead of just the last one.
old=method(h,'updateStatus')
o=get('updateStatus')
loop=o[o.index('    :cond_3b\n'):o.index('    :cond_54\n')]
loop=re.sub(r'    iget-object v9, p0, .*?->mAppearanceRegions:.*','    move-object v9,p1',loop)
loop=loop.replace('    move v2, v4','''    aget-object v9,p1,v4
    invoke-virtual {v9},Lcom/android/internal/view/AppearanceRegion;->getBounds()Landroid/graphics/Rect;
    move-result-object v9
    invoke-virtual {v2,v9},Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z''')
tail=old[old.index('    :cond_24\n'):]
new=old.splitlines()[0]+'''
    .registers 13
    array-length v0,p1
    const/4 v1,0x0
    new-instance v2,Ljava/util/ArrayList;
    invoke-direct {v2},Ljava/util/ArrayList;-><init>()V
    const/16 v5,0x8
'''+loop+'''
    :cond_54
    invoke-static {v0,v1},Lr2/Tray;->regions(II)V
    move-object v1,v2
    const/4 v2,0x0
'''+tail
assert '->isLight(III)' in new and '->add(' in new
f.write_text(h.replace(old,new))
