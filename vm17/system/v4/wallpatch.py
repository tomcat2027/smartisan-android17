from pathlib import Path
import re
base=Path('v4/srcwp/com/smartisanos/wallpaperprovider')
for p in base.glob('*.smali'):
 s=p.read_text()
 if 'Lsmartisanos/util/LogTag;->' in s:
  s=re.sub(r'Lsmartisanos/util/LogTag;->([de])\(Ljava/lang/String;Ljava/lang/String;\)V',r'Landroid/util/Log;->\1(Ljava/lang/String;Ljava/lang/String;)I',s)
 if p.name=='Utils.smali':
  for name,value in [('getDeviceColor','black'),('getDefaultWallpaperName','three_horse'),('getDefaultLauncherWallpaperName','wallpaper_preview_1')]:
   s,n=re.subn(r'(^\.method public static '+name+r'\(.*?\)Ljava/lang/String;\n).*?^\.end method',r'\1    .locals 1\n    const-string v0, "'+value+r'"\n    return-object v0\n.end method',s,flags=re.M|re.S)
   assert n==1
 if p.name=='WallpaperProvider$WallpaperDbHelper.smali':
  s,n=re.subn(r'    new-array v5, v13, \[Lsmartisanos/util/DeviceType;.*?    move-result v5','    const/4 v14, 0x0\n    const/4 v5, 0x1',s,flags=re.S)
  assert n==1
 if p.name=='WallpaperProvider.smali':
  s=re.sub(r'    invoke-static \{p3\}, Lsmartisanos/app/wallpaper/TabletWallpaperHelper;->getInstance.*?    move-result p3','    const/4 p3, 0x0',s,flags=re.S)
 if p.name.startswith("WallpaperProvider"):
  s=re.sub(r"Landroid/provider/Settings\$(Global|System);->(get|put)String\(",r" Llocal/r2os/LocalWalls;->\2String(",s)
 p.write_text(s)
