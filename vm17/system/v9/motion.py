from pathlib import Path
import re,zipfile,subprocess,struct,sys
sys.path.insert(0,'.')
from overlay import sign
orig=Path('orig.res').read_text()
target=Path('fw17.res').read_text()
root=Path('v9/foundation')
assets=root/'res/anim'
assets.mkdir(parents=True,exist_ok=True)
(root/'res/values').mkdir(exist_ok=True)
for f in ['AndroidManifest.xml','res/values/dims.xml']:
 (root/f).write_bytes((Path('foundation')/f).read_bytes())
def mapping(s):
 return dict(re.findall(r'^    resource (0x[0-9a-f]+) (\S+)',s,re.M))
old=mapping(orig);new={n:k for k,n in mapping(target).items()}
with zipfile.ZipFile('foundation.apk') as previous,zipfile.ZipFile('android.apk') as r2:
 data={n:previous.read(n) for n in previous.namelist() if n.startswith('res/anim/')}
 before=len(data)
 for k in 'app_starting_exit recent_enter recent_exit recents_fade_in recents_fade_out resolver_close_anim search_bar_enter search_bar_exit swipe_window_enter swipe_window_exit tooltip_enter tooltip_exit translucent_enter translucent_exit voice_layer_enter voice_layer_exit wallpaper_enter wallpaper_exit options_panel_enter options_panel_exit'.split():
  f='res/anim/'+k+'.xml'
  assert 'anim/'+k in new
  blob=r2.read(f)
  tree=subprocess.check_output(['aapt','dump','xmltree','android.apk',f],text=True)
  for ref in set(re.findall(r'@(0x[\da-f]+)',tree)):
   name=old[ref]
   assert name.startswith(('integer/','interpolator/','anim/')),name
   if ref==new.get(name):continue
   match=struct.pack('<HBBI',8,0,1,int(ref,16))
   assert match in blob
   if name.startswith('integer/'):
    duration=int(re.search('resource '+ref+' '+name+r'[^\n]*\n\s+\(\) (\d+)',orig)[1])
    patch=struct.pack('<HBBI',8,0,16,duration)
   else:patch=struct.pack('<HBBI',8,0,1,int(new[name],16))
   blob=blob.replace(match,patch)
   print(k,name,ref,patch.hex())
  data[f]=blob
for f in data:(root/f).write_text('<alpha xmlns:android="http://schemas.android.com/apk/res/android" android:duration="1" android:fromAlpha="1" android:toAlpha="1"/>')
def run(*args):subprocess.run(args,check=True)
run('aapt2','compile','--dir',root/'res','-o','v9/res.zip')
run('aapt2','link','--no-resource-deduping','--no-resource-removal','-I','fw17.apk','--manifest',root/'AndroidManifest.xml','-o','v9/base.apk','v9/res.zip')
with zipfile.ZipFile('v9/base.apk') as base,zipfile.ZipFile('v9/foundation.unsigned','w') as out:
 assert set(data)<=set(base.namelist())
 for n in base.namelist():out.writestr(n,data.get(n,base.read(n)))
sign('v9/foundation')
with zipfile.ZipFile('v9/foundation.apk') as apk:assert all(apk.read(k)==v for k,v in data.items())
print('framework motion',before,len(data))
