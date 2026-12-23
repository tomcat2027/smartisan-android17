import os,subprocess as sp,time,pathlib,re
assert os.environ['ANDROID_SERIAL']=='emulator-5584'
def adb(*args):return sp.check_output(['adb',*args],timeout=30).decode().strip()
def sh(line):return adb('shell',line)
assert adb('emu','avd','name').splitlines()[0]=='R2OS'
assert sh('getprop ro.build.version.sdk')=='37'
def focus():
 return sh('dumpsys window|grep mCurrentFocus|head -1').split('u0 ')[-1].rstrip('}')
def check(name,sec=3):
 end=time.time()+sec
 while time.time()<end:
  f=focus()
  if name in f:return f
  time.sleep(.22)
 return f
def snap(name):
 pathlib.Path('v4/'+name+'.png').write_bytes(sp.check_output(['adb','exec-out','screencap','-p']))
for n,k in enumerate('calculator settings clock calendar recorder files gallery camera notes writer weather wallet phone browser sms step manager'.split()):
 pkg='com.smartisanos.'+('filemanager' if k=='files' else k)
 pkg={'gallery':'com.r2smart.gallery3d','calendar':'com.r2smart.calendar','browser':'com.android.browser','sms':'com.android.mms','settings':'com.r2smart.settings','phone':'com.r2smart.contacts','step':'com.smartisanos.sidebar','manager':'com.smartisanos.security','camera':'com.r2smart.camera2'}.get(k,pkg)
 target=sh(f'cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.LAUNCHER {pkg}').splitlines()[-1]
 if '/' not in target: print(k,'no launcher',target,flush=True);continue
 sh('input keyevent HOME;sleep .22;am start -W -n '+target)
 time.sleep(.78 if k!='camera' else 3)
 a=check(pkg,1.5)
 if pkg not in a:print(k,'foreground',a,flush=True);continue
 x=881 if n%2 else 410
 sh(f'input swipe {x} 2 {x} 1460 365;sleep .68')
 b=check('SmartisanQSContainer')
 if 'SmartisanQSContainer' in b:
  if k in ('calculator','settings','camera','gallery'):snap(k+'Panel')
  sh('input swipe 530 2230 535 260 385;sleep .62')
 c=check(pkg,1.4)
 print(k,a,b,c,'PASS' if b=='SmartisanQSContainer' and pkg in c else 'CHECK',flush=True)
sh('input keyevent HOME')
