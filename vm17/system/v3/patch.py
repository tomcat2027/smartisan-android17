from pathlib import Path
import re
base=Path('ui17/com/android/systemui')
def add(path,method,code):
 p=base/(path+'.smali')
 b=Path('v3')/(p.name+'.base')
 if not b.exists():b.write_bytes(p.read_bytes())
 text=b.read_text()
 for name,src in zip(method,code):
  text,n=re.subn(r'(^\.method [^\n]* '+name+r'\([^\n]*\n    .registers \d+\n)',r'\1\n    '+src+'\n',text,flags=re.M)
  assert n==1,name
 p.write_text(text)
add('statusbar/NotificationListener',['onListenerConnected','onNotificationPosted','onNotificationRemoved'],['invoke-static {p0}, Lr2/Panel;->listener(Landroid/service/notification/NotificationListenerService;)V']*3)
add('statusbar/window/StatusBarWindowView',['onAttachedToWindow'],['invoke-static {p0}, Lr2/Panel;->bind(Landroid/view/View;)V'])
p=base/'statusbar/window/StatusBarWindowView.smali'
with p.open('a') as f:f.write("""
.method public dispatchTouchEvent(Landroid/view/MotionEvent;)Z
    .locals 1
    invoke-static {p0,p1}, Lr2/Panel;->pull(Landroid/view/View;Landroid/view/MotionEvent;)Z
    move-result v0
    if-nez v0, :consume
    invoke-super {p0,p1}, Landroid/widget/FrameLayout;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z
    move-result v0
    :consume
    return v0
.end method
""")
p=Path('v3/orig/com/android/systemui/qs/SmartisanQSContainer.smali')
s=p.read_text().replace('Lcom/android/systemui/qs/QSPanel;', 'Lr2/Panel$Grid;')
s=s.replace('sget v0, Lcom/android/systemui/R$id;->smartisan_quick_settings_panel:I','const v0, 0x00a317')
s=s.replace('protected onFinishInflate','public onFinishInflate')
s=re.sub(r'(?ms)^\.method public (?:setHost|setPanelView|setQsExpansion)\(.*?^\.end method','',s)
s=re.sub(r'(?m)^\.field private mPanelView:.*$','',s)
out=Path('v3/qs/SmartisanQSContainer.smali');out.parent.mkdir(exist_ok=True);out.write_text(s)
add('statusbar/data/repository/StatusBarModePerDisplayRepositoryImpl$commandQueueCallback$1',['showTransient'],['invoke-static {p1,p2,p3}, Lr2/Panel;->transientBar(IIZ)V'])
