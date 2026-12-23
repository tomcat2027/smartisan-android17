from pathlib import Path
import re,zipfile
text=Path('v12/android/com/android/internal/R$styleable.smali').read_text()
k=4
with zipfile.ZipFile('v9/foundation.apk') as z:
 for group,ops in [('activity',['Open','Close']),('task',['Open','Close','ToFront','ToBack']),('wallpaper',['Open','Close']),('wallpaperIntra',['Open','Close'])]:
  for op in ops:
   for side in ('Enter','Exit'):
    entry=group+op+side
    assert int(re.search('WindowAnimation_'+entry+r'Animation:I = (0x\w+)',text)[1],16)==k,entry
    file=re.sub('[A-Z]',lambda m:'_'+m[0].lower(),entry.replace('ToFront','Open').replace('ToBack','Close'))
    assert z.read('res/anim/'+file+'.xml')
    k+=1
assert k==24
print('20 styleable indices and all XML entries present')
