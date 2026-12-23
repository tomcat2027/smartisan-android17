from zipfile import ZipFile
from pathlib import Path
from hashlib import sha256
import subprocess
fw=ZipFile('android.apk')
overlay=ZipFile('foundation.apk')
files=[n for n in overlay.namelist() if n.startswith('res/anim/')]
assert len(files)==71
assert all('res/anim/'+name+'.xml' in files for name in ('activity_open_enter','activity_close_exit','lock_screen_exit','dialog_enter','input_method_enter','toast_exit'))
for n in sorted(files):
    src=n.replace('/activity_', '/smartisan_activity_')
    if src not in fw.namelist(): src=n
    import struct
    data=fw.read(src)
    refs={0x010e000a:0x010e0020,0x010e000b:0x010e0021,0x010c0022:0x010c0025,0x010c0023:0x010c0026,0x010c0024:0x010c0027,0x010c002c:0x010c0031,0x010c002d:0x010c0032}
    durations={0x010e00b4:233,0x010e00b6:116,0x010e0104:220}
    if n.split('/')[-1].startswith(('dialog_', 'popup_', 'lock_screen_enter','screen_rotate_', 'launch_task_behind_')):
        for before,after in {**refs,**durations}.items():
            data=data.replace(struct.pack('<HBBI',8,0,1,before),struct.pack('<HBBI',8,0,16 if before in durations else 1,after))
    assert overlay.read(n)==data,n
    print('MATCH' if data==fw.read(src) else 'REMAPPED',src,'->',n)
ui=ZipFile('com.android.systemui.apk')
icons={sha256(ui.read(n)).digest():n for n in ui.namelist() if n.startswith('res/drawable-400dpi') and n.endswith('.png')}
shade=ZipFile('shade.apk')
for n in shade.namelist():
    if n.endswith('.png'):
        print('MATCH',icons[sha256(shade.read(n)).digest()],'->',n)
