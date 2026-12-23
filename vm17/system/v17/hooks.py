from pathlib import Path
import re
d=Path('v17')
pkg='com/android/systemui/'
sb=pkg+'statusbar/'
def read(name,where='v16/ui'):return Path(where,name+'.smali').read_text()
def save(name,s):(d/'ui'/(name+'.smali')).write_text(s)
def method(s,n):return re.search(r'(?ms)^\.method[^\n]* '+n+r'\(.*?^\.end method',s)[0]
def orig(name,n):return method(read(sb+name,'v17/orig'),n)
def log(msg):return '    const-string v0,"'+msg+'"\n    invoke-static {v0},Lr2/Port;->trace(Ljava/lang/String;)V\n'
# Bridge the R2 child inset loop to FrameLayout, including Android's waterfall top inset.
name=sb+'window/StatusBarWindowView'
s=read(name)
old=method(s,'onApplyWindowInsets')
s=s.replace(old,old[:old.rindex("\n",0,old.index("->getChildCount"))+1]+f'''    invoke-direct {{p0}},L{name};->applyMargins()V
    return-object p1
.end method''')
m=orig('phone/StatusBarWindowView','applyMargins')
m=m[:m.index('    .line 146')]+log('window margins')+m[m.index('    .line 147'):]
m=m[:m.index('    iget-boolean v4, v3,')]+m[m.index('    iget v4, v3,'):]
m=m.replace(sb+'phone/StatusBarWindowView$LayoutParams','android/widget/FrameLayout$LayoutParams').replace(sb+'phone/StatusBarWindowView',name)
m=m.replace('    if-eq v4, v5, :cond_3d',f'''    if-ne v4,v5,:cond_32
    iget v4,v3,Landroid/widget/FrameLayout$LayoutParams;->topMargin:I
    iget v5,p0,L{name};->mTopInset:I
    if-eq v4,v5,:cond_3d''')
m=m.replace('    .line 156',f'''    iget v4,p0,L{name};->mTopInset:I
    iput v4,v3,Landroid/widget/FrameLayout$LayoutParams;->topMargin:I
    .line 156''')
save(name,s+'\n'+m+'\n')
# Per-display dispatch. Keep the taskbar delegates and optimized Android 17 animation bodies.
name=pkg+'navigationbar/NavigationBarControllerImpl'
s=read(name)
for fn in ['getNavigationBarView','checkNavBarModes','finishBarAnimations','touchAutoDim','transitionTo']:
 old=method(s,fn)
 m=orig('NavigationBarController',fn)
 m=m.replace(sb+'NavigationBarController',name).replace(sb+'phone/NavigationBarFragment',pkg+'navigationbar/views/NavigationBar').replace(sb+'phone/NavigationBarView',pkg+'navigationbar/views/NavigationBarView')
 if fn=='getNavigationBarView':
  m=re.sub(r'    invoke-virtual \{v0\}, .*?->getView\(\)Landroid/view/View;\s+move-result-object v1','    iget-object v1,v0,Lcom/android/systemui/util/ViewController;->mView:Landroid/view/View;',m)
  m=m.replace('.method public ','.method public final ')
 elif fn=='checkNavBarModes':
  m=m.replace('.method public ','.method public final ').replace('    :cond_d\n','    return-void\n    :cond_d\n'+old.split('    :cond_e\n')[1].split('.end method')[0]).replace('    return-void\n    return-void','    return-void')
 else:
  mark='    check-cast v0, Lcom/android/systemui/navigationbar/views/NavigationBar;'
  assert mark in old and mark in m
  m=old[:old.index('    iget-object v0, p0,')]+m[m.index('    iget-object v0, p0,'):m.index(mark)]+old[old.index(mark):]
 m=m.replace('    iget-object v0, p0,',log('nav '+fn)+'    iget-object v0, p0,',1)
 s=s.replace(old,m)
save(name,s)
# Reuse the vendor sticky decision after modern remote-input and guts guards.
name=sb+'notification/headsup/HeadsUpManagerImpl$HeadsUpEntry'
s=read(name)
old=method(s,'isSticky')
m=orig('policy/HeadsUpManager$HeadsUpEntry','isSticky')
tail=m[m.index('    iget-object v0, p0,'):]
tail=tail.replace(sb+'policy/HeadsUpManager$HeadsUpEntry',name).replace('->entry:', '->mEntry:').replace('->expanded:', '->mExpanded:').replace('->remoteInputActive:', '->mRemoteInputActive:').replace(sb+'NotificationData$Entry',sb+'notification/collection/NotificationEntry')
tail=re.sub(r'    iget-object v0, v0, [^\n]+->row:.*\n','',tail)
tail=tail.replace(sb+'ExpandableNotificationRow;->isPinned',sb+'notification/collection/NotificationEntry;->isRowPinned')
tail=tail.replace('    :cond_e','    :oem_check').replace('    :cond_1f','    :oem_yes').replace('    :cond_1d','    :oem_no').replace('    :goto_1f','    :oem_yes2').replace('    :goto_20','    :oem_end')
tail=tail.replace(':cond_e',':oem_check').replace(':cond_1f',':oem_yes').replace(':cond_1d',':oem_no').replace(':goto_1f',':oem_yes2').replace(':goto_20',':oem_end')
guard=old[old.index('    iget-object v0, p0,',old.index('->mExpanded:Z')):old.index('    :cond_29\n')].replace(':cond_29',':oem_check')
tail=tail.replace('    if-nez v0, :oem_yes','    if-eqz v0, :oem_check\n'+guard,1)
tail=tail[:tail.index('    iget-object v0, p0,',tail.index('->mRemoteInputActive:Z'))]+old[old.index('    iget-object p0, p0,'):old.index('    :cond_36\n')]+old[old.index('    :cond_36\n'):]
tail=tail.replace(':oem_yes',':goto_38')
new=old[:old.index('    :cond_e\n')]+'    :cond_e\n'+log('heads up sticky')+tail
assert 'isPromotedOngoing' in new and 'hasFullScreenIntent' in new
save(name,s.replace(old,new))
name=sb+'notification/headsup/HeadsUpManagerImpl'
s=read(name)
res=Path('com.android.systemui.res').read_text()
for key,field in [('decay','mAutoDismissTime'),('minimum_time','mMinimumDisplayTimeDefault')]:
 value=int(re.search('integer/heads_up_notification_'+key+r'\s+\(\) (\d+)',res)[1])
 mark=f'    iput p2, p0, L{name};->{field}:I'
 assert s.count(mark)==1
 s=s.replace(mark,f'    const/16 p2,{value}\n'+mark)
save(name,s)
