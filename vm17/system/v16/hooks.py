from pathlib import Path
import re
base=Path('com/android/systemui/statusbar')
def read(n,src='v15/ui'):return (Path(src)/base/(n+'.smali')).read_text()
def write(n,s):(Path('v16/ui')/base/(n+'.smali')).write_text(s)
def method(s,sig):return re.search(r'(?ms)^\.method [^\n]* '+re.escape(sig)+r'\n.*?^\.end method',s)[0]
q=read('CommandQueue')
for sig in ['animateExpandNotificationsPanel()V','animateCollapsePanels()V','animateCollapsePanels(IZ)V','animateExpandSettingsPanel(Ljava/lang/String;)V']:
 old=method(q,sig)
 body=method(read('CommandQueue','v16/orig'),sig).replace('->mHandler:Landroid/os/Handler;', '->mHandler:Lcom/android/systemui/statusbar/CommandQueue$H;')
 q=q.replace(old,old.splitlines()[0]+body[body.index('\n'):])
write('CommandQueue',q)
s=read('CommandQueue$H')
for label,code in [('ab3',3),('a76',5),('a92',4)]:
 marker='    :sswitch_'+label+'\n'
 assert s.count(marker)==1
 body='    const/4 v0,0x4\n    invoke-static {v0},Lr2/Flow;->command(I)Z\n' if code==4 else f'''    invoke-virtual {{p0}},Lcom/android/systemui/statusbar/CommandQueue;->panelsEnabled()Z
    move-result v0
    if-eqz v0,:stock_{label}
    const/4 v0,{code}
    invoke-static {{v0}},Lr2/Flow;->command(I)Z
    move-result v0
    if-eqz v0,:stock_{label}
    return-void
    :stock_{label}
'''
 s=s.replace(marker,marker+body)
write('CommandQueue$H',s)
n=read('NotificationListener')
for name,label,target in [('Posted','63','post'),('Removed','77','remove'),('RankingUpdate','18','rank')]:
 i=n.index('.method public final onNotification'+name+'(')
 j=n.index('.end method',i)
 b=n[i:j].replace('    invoke-static {p0}, Lr2/Panel;->listener(Landroid/service/notification/NotificationListenerService;)V','')
 marker='    :cond_'+label+'\n'
 assert b.count(marker)==1
 call='    invoke-static {p0,p1},Lr2/Flow;->rank(Landroid/service/notification/NotificationListenerService;Landroid/service/notification/NotificationListenerService$RankingMap;)V' if name=='RankingUpdate' else '    invoke-static {p0,p1,p2},Lr2/Flow;->'+target+'(Landroid/service/notification/NotificationListenerService;Landroid/service/notification/StatusBarNotification;Landroid/service/notification/NotificationListenerService$RankingMap;)V'
 n=n[:i]+b.replace(marker,marker+call+'\n')+n[j:]
write('NotificationListener',n)
# Host addCallback already replays disabled state. Preserve the R2 entry point without replaying twice.
old=method(read('CommandQueue','v16/orig'),'addCallbacks(Lcom/android/systemui/statusbar/CommandQueue$Callbacks;)V')
q+='\n'+old[:old.index('    .line 394')]+'    return-void\n.end method\n'
write('CommandQueue',q)
s=read('core/CommandQueueInitializer')
anchor='    invoke-static {v5,v1}, Lr2/BarState;->start(ILjava/lang/Object;)V'
assert s.count(anchor)==1
write('core/CommandQueueInitializer',s.replace(anchor,anchor+'''
    iget-object v2,p0,Lcom/android/systemui/statusbar/core/CommandQueueInitializer;->commandQueue:Lcom/android/systemui/statusbar/CommandQueue;
    invoke-static {v5,v2},Lr2/BarState;->queue(ILjava/lang/Object;)V'''))
