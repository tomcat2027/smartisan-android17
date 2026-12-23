from pathlib import Path
import re
d=Path('v13')
def patch(sub,old,new):
 f='com/android/systemui/statusbar/'+sub+'.smali'
 s=(Path('ui17')/f).read_text()
 assert s.count(old)==1,sub
 (d/'ui'/f).write_text(s.replace(old,new))
k='    iget v2, v1, Lcom/android/internal/statusbar/RegisterStatusBarResult;->mTransientBarTypes:I'
patch('core/CommandQueueInitializer',k,'''    invoke-static {v5,v1}, Lr2/BarState;->start(ILjava/lang/Object;)V

'''+k)
f=Path('com/android/systemui/statusbar/CommandQueue.smali')
s=(Path('ui17')/f).read_text()
for method,body in [('onSystemBarAttributesChanged','invoke-static/range {p1 .. p6}, Lr2/BarState;->attributes(II[Ljava/lang/Object;ZII)V'),('setImeWindowStatus','invoke-static {p1,p2,p3,p4}, Lr2/BarState;->ime(IIIZ)V')]:
 i=s.index('\n',s.index('.registers',s.index('.method public final '+method+'(')))
 s=s[:i]+'\n    '+body+'\n'+s[i:]
(d/'ui'/f).write_text(s)
