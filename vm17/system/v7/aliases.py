from pathlib import Path
for f in ['data/o','b0/b']:
 p=Path('homesrc/com/smartisanos/launcher/'+f+'.smali')
 base=Path('v7')/(p.stem+'.base')
 if not base.exists():base.write_bytes(p.read_bytes())
 s=base.read_text()
 for name in ('calendar','camera2','gallery3d','settings','contacts'):
  s=s.replace('"com.android.'+name+'"','"com.r2smart.'+name+'"')
 p.write_text(s)
# The 1080x2340 guest reports the full height until Taskbar has registered
# its bottom inset. Select the same original portrait layout on both starts.
p=Path('homesrc/com/smartisanos/launcher/data/l.smali')
base=Path('v7/layout.base')
if not base.exists():base.write_bytes(p.read_bytes())
s=base.read_text()
i=s.index('.method public static a(Landroid/content/res/Resources;)Ljava/lang/String;')
j=s.index('    :cond_2c\n',i)+len('    :cond_2c\n')
s=s[:j]+'''    const-string p0, "2160x1080_480dpi"
'''+s[j:]
p.write_text(s)
