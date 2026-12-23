from pathlib import Path
import re
d=Path('v12')
p=Path('com/android/systemui/application/impl/SystemUIApplicationImpl.smali')
s=(Path('ui17base')/p).read_text()
a=s.index('    const-string v0, "r2.FactoryTime"')
b=s.index('    move-result-object v0',a)
(d/'base'/p).write_text(s[:a]+'''    invoke-static {p0}, Lr2/FrameworkBridge;->services(Landroid/content/Context;)[Ljava/lang/String;
'''+s[b:])
shell=d/'shellall/com/android/wm/shell/transition'
p=shell/'TransitionAnimationHelper.smali'
s=p.read_text()
key='    invoke-virtual {v3, v2, v8}, Lcom/android/internal/policy/TransitionAnimation;->loadDefaultAnimationAttr(IZ)Landroid/view/animation/Animation;\n\n    move-result-object v1'
assert s.count(key)==1
p.write_text(s.replace(key,key+'''

    invoke-static {v1,v2,v8}, Lr2/WindowMotion;->select(Landroid/view/animation/Animation;IZ)Landroid/view/animation/Animation;
    move-result-object v1'''))
p=shell/'Transitions.smali'
s=p.read_text()
for reg,handler,info,label in [('v1','v4','v5','bc'),('v2','v18','v19','28a')]:
 i=s.index('->startAnimation(Landroid/os/IBinder;') if reg=='v1' else s.rindex('->startAnimation(Landroid/os/IBinder;')
 key='    if-eqz '+reg+', :cond_'+label+'\n'
 a=s.index(key,i)+len(key)
 assert a-i<530
 s=s[:a]+f'''
    invoke-static/range {{{handler} .. {info}}}, Lr2/WindowMotion;->handler(Ljava/lang/Object;Ljava/lang/Object;)V
'''+s[a:]
p.write_text(s)
for file in ['smartisanos/util/UIHandler','com/android/internal/statusbar/SystemUiDecoration','com/android/internal/statusbar/SystemUiDecoration$1']:
 src=(d/'legacy'/(file+'.smali')).read_text()
 src=re.sub(r'(?m)^(\.(?:field|method) [^\n]*?)\b(?:blacklist|whitelist|test-api|core-platform-api) ',lambda m:m[1],src)
 src=re.sub(r'(?m)^(\.(?:field|method) [^\n]*?)\b(?:core-platform-api |test-api )+',r'\1',src)
 (d/'factory'/(file.split('/')[-1]+'.smali')).write_text(src)
