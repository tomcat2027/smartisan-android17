from pathlib import Path
import re
for name in ['j','theme/a']:
 p=Path('homesrc/com/smartisanos/launcher/'+name+'.smali')
 b=Path('v8')/(p.stem+'.base')
 if not b.exists():b.write_bytes(p.read_bytes())
 s=b.read_text()
 paths=iter(['p1','p0'] if name=='j' else ['v12','v11'])
 def patch(m):
  return '    invoke-static {'+m[1]+', '+next(paths)+'}, Lport/Swipe;->tile(Ljava/io/InputStream;Ljava/lang/String;)Landroid/graphics/Bitmap;'
 s,n=re.subn(r'    invoke-static \{(\w+)\}, Landroid/graphics/BitmapFactory;->decodeStream\(Ljava/io/InputStream;\)Landroid/graphics/Bitmap;',patch,s)
 assert n==2
 p.write_text(s)
