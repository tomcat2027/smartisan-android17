from pathlib import Path
import re,subprocess as sp,zipfile,os
fw=zipfile.ZipFile('android.apk')
ui=zipfile.ZipFile('com.android.systemui.apk')
def sign(name):
 sp.run(['zipalign','-f','4',name+'.unsigned',name+'.apk'],check=True)
 sp.run(['apksigner','sign','--ks',os.path.expanduser('~/.android/debug.keystore'),'--ks-pass','pass:android',name+'.apk'],check=True)
def build(name,target,dims):
 root=Path(name);res=root/'res'
 for d in ['values','anim','drawable-400dpi']:(res/d).mkdir(parents=True,exist_ok=True)
 (root/'AndroidManifest.xml').write_text(f'<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="local.r2os.{name}"><uses-sdk android:minSdkVersion="28" android:targetSdkVersion="37"/><overlay android:targetPackage="{target}" android:isStatic="true" android:priority="825"/><application android:hasCode="false" /></manifest>')
 (res/'values/dims.xml').write_text('<resources>'+''.join(f'<dimen name="{key}">{v}</dimen>' for key,v in dims.items())+'</resources>')
 anims={}
 if target=='android':
  old=Path('orig.res').read_text()
  new=Path('fw17.res').read_text()
  import struct
  for a in fw.namelist():
   if not re.fullmatch(r'res/anim/(activity|task|wallpaper|wallpaper_intra|activity_translucent)_(open|close)_(enter|exit).xml',a) and not re.fullmatch(r'res/anim/(dialog|toast|input_method(_extract|_fancy)?|lock_screen(_behind)?|popup|submenu|screen_user|dock_bottom)_(enter|exit)(_[a-z_]+)?\.xml',a):continue
   if 'anim/'+Path(a).stem+'\n' not in new:continue
   source=a.replace("res/anim/activity_","res/anim/smartisan_activity_")
   if source not in fw.namelist():source=a
   tree=sp.check_output(['aapt','dump','xmltree','android.apk',source],text=True)
   data=fw.read(source)
   for ref in re.findall(r'@(0x[\da-f]+)',tree):
    entry=re.search('resource '+ref+' (\\S+)',old)[1]
    if 'resource '+ref+' '+entry not in new:
     assert entry in ('integer/config_activityDefaultDur','integer/config_activityShortDur'),entry
     match=re.search('resource (0x[0-9a-f]+) '+entry+r'\b',new)
     assert match,entry
     key=struct.pack('<HBBI',8,0,1,int(ref,16))
     replacement=struct.pack('<HBBI',8,0,1,int(match[1],16))
     assert key in data or replacement in data
     data=data.replace(key,replacement)
     print('REMAP',source,entry,ref,match[1])
   (root/a).write_text('<alpha xmlns:android="http://schemas.android.com/apk/res/android" android:duration="1" android:fromAlpha="1" android:toAlpha="1"/>')
   anims[a]=data
 else:
  for dest,src in [('stat_sys_ringer_vibrate','stat_sys_ringer_vibrate'),('stat_sys_ringer_silent','stat_sys_ringer_silent'),('stat_sys_dnd','stat_sys_ringer_disturb'),('stat_sys_alarm','stat_sys_alarm'),('stat_sys_data_bluetooth_connected','stat_sys_data_bluetooth_connected'),('stat_sys_airplane_mode','stat_sys_airplane_mode'),('ic_qs_dnd_on','smartisan_qs_undisturb_on'),('ic_qs_wifi_disconnected','smartisan_qs_wifi_off')]:
   files=[f for f in ui.namelist() if f.startswith('res/drawable-400dpi') and f.endswith('/'+src+'.png')]
   if files:(res/'drawable-400dpi'/(dest+'.png')).write_bytes(ui.read(files[0]))
 sp.run(['aapt2','compile','--dir',str(res),'-o',name+'.zip'],check=True)
 sp.run(['aapt2','link','--no-resource-deduping','--no-resource-removal','-I','fw17.apk','--manifest',str(root/'AndroidManifest.xml'),'-o',name+'.raw',name+'.zip'],check=True)
 with zipfile.ZipFile(name+'.raw') as z,zipfile.ZipFile(name+'.unsigned','w') as out:
  for f in z.namelist():out.writestr(f,anims.get(f,z.read(f)))
 print(name,len(anims))
 sign(name)
if __name__=='__main__':
 build('foundation','android',dict(status_bar_height_portrait='120px',status_bar_height_default='120px',status_bar_icon_size='22dp'))
 build('shade','com.android.systemui',dict(status_bar_icon_drawing_size='17dp',status_bar_clock_size='14.5sp',status_bar_padding_start='19dp',status_bar_padding_end='18dp',status_bar_height='120px',status_bar_padding_top='0dp',notification_corner_radius='10dp',notification_corner_radius_small='8dp',notification_scrim_corner_radius='12dp',notification_side_paddings_single='10dp',qs_corner_radius='10dp',qs_tile_text_size='12sp',common_tile_default_active_icon_corner_radius='8dp',common_tile_default_inactive_icon_corner_radius='8dp',common_tile_default_inactive_tile_corner_radius='10dp',common_tile_default_active_tile_corner_radius='10dp',common_tile_default_tile_height='60dp',common_tile_default_toggle_target_size='48dp',common_tile_default_large_tile_icon_size='26dp',small_clock_text_size='48dp',large_clock_text_size='92dp',keyguard_clock_top_margin='24dp'))
