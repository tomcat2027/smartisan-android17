from pathlib import Path
def baseline(rel):
 p=Path('ui17base/com/android/'+rel+'.smali')
 b=Path('v7')/(p.name+'.base')
 if not b.exists():b.write_bytes(p.read_bytes())
 return p,b.read_text()
for mode in ('Pattern','Password'):
 p,s=baseline('keyguard/Keyguard'+mode+'View')
 i=s.index('.method public final onFinishInflate()V')
 if mode=='Pattern':
  k='->setDotSizes(II)V'
  a=s.index(k,i)+len(k)
  extra='''
    const/4 v1, 0x2
    const/16 v2, 0x38
    invoke-virtual {v0,v1,v2}, Lcom/android/internal/widget/LockPatternView;->setDotSizes(II)V
    invoke-static {v0}, Lr2/Appearance;->pattern(Landroid/view/View;)V
'''
 else:
  k='->mPasswordEntry:Landroid/widget/TextView;'
  a=s.index(k,i)+len(k)
  extra='''
    invoke-static {v0}, Lr2/Appearance;->password(Landroid/widget/TextView;)V
'''
 p.write_text(s[:a]+extra+s[a:])
p,s=baseline('systemui/biometrics/AuthContainerView')
i=s.index('    :goto_a0\n')+len('    :goto_a0\n')
s=s[:i]+'''    invoke-static {v0,v4,v6}, Lr2/Appearance;->sensors(Landroid/view/View;Ljava/lang/Object;Ljava/lang/Object;)V
'''+s[i:]
p.write_text(s)
