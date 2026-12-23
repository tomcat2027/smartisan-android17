import hashlib,subprocess as sp
from pathlib import Path
d=Path('dist/Smartisan-VM17')
src=Path('.work/port')
def adb(line):
 return sp.check_output(['adb','-s','emulator-5578','shell',line],text=True).strip()
assert adb('getprop ro.build.version.sdk')=='37'
home=adb('cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME')
assert 'com.smartisanos.launcher/.Launcher' in home
with (d/'verification.txt').open('w') as out:
 print(adb('getprop ro.build.fingerprint; wm size; wm density'),home,sep='\n',file=out)
 for k in 'launcher calculator clock notes writer weather wallet files recorder gallery calendar browser sms settings phone step manager camera'.split():
  apk=src/('aligned.apk' if k=='launcher' else 'apps/'+k+'.apk')
  pkg='com.smartisanos.'+('filemanager' if k=='files' else k)
  pkg={'gallery':'com.r2smart.gallery3d','calendar':'com.r2smart.calendar','browser':'com.android.browser','sms':'com.android.mms','settings':'com.r2smart.settings','phone':'com.r2smart.contacts','step':'com.smartisanos.sidebar','manager':'com.smartisanos.security','camera':'com.r2smart.camera2'}.get(k,pkg)
  target=adb('pm path '+pkg).split('package:')[1]
  sha=hashlib.sha256(apk.read_bytes()).hexdigest()
  assert adb('sha256sum '+target).startswith(sha),k
  sp.run(['apksigner','verify',apk],check=True)
  print(pkg,sha,file=out)
  print(k,flush=True)
