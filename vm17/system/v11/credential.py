"""One-use UI regression for an explicitly authorised, uncredentialed R2OS test AVD."""
import os,re,secrets,subprocess as sp,sys,time
from pathlib import Path
def adb(cmd):
 p=sp.run(['adb','shell'],input=(cmd+'\n').encode(),capture_output=True,timeout=35)
 if p.returncode:raise RuntimeError("device operation failed")
 return p.stdout.decode(errors='replace').strip()
def check():
 if os.environ.get("ANDROID_SERIAL")!="emulator-5584" or adb("getprop ro.boot.qemu.avd_name")!="R2OS" or adb("getprop sys.boot_completed")!="1":raise RuntimeError('R2OS only')
def credential():
 return re.search(r'CredentialType: (\w+)',adb('dumpsys lock_settings'))[1]
def state():
 return adb('dumpsys activity service com.android.systemui/.SystemUIService')
def panel():
 for _ in range(7):
  s=state()
  if 'mBouncerShowing=true' in s:return s
  time.sleep(.6)
 raise RuntimeError('Authentication window unavailable')
def grid(s):
 # Gather only the bounds of the existing OS input view and its ancestors.
 stack={}
 for line in s.splitlines():
  m=re.match(r'^( +)[\w.$]+\{\S+ \S+ \S+ (-?\d+),(-?\d+)-(-?\d+),(-?\d+)',line)
  if not m:continue
  depth=len(m[1]);x,y,r,b=map(int,m.groups()[1:])
  stack={k:v for k,v in stack.items() if k<depth}
  stack[depth]=x,y
  if 'app:id/lockPatternView}' in line:
   return sum(a for a,b in stack.values()),sum(b for a,b in stack.values()),r-x,b-y
 raise RuntimeError('no lockPatternView')
check()
mode=sys.argv[1]
if mode not in ('pin','pattern','password') or credential()!='NONE':raise RuntimeError('Existing lock or unsupported test')
secret=Path('v11/temporary.lock')
if mode=='pin':code=str(100000+secrets.randbelow(900000))
elif mode=='password':code='Z'+secrets.token_hex(5)+'d9'
else:
 path=[(i%3,i//3) for i in [0,1,2,5,8,7]]
 if secrets.randbelow(2):path.reverse()
 for _ in range(secrets.randbelow(4)):path=[(2-y,x) for x,y in path]
 code=''.join(str(y*3+x+1) for x,y in path)
with os.fdopen(os.open(secret,os.O_WRONLY|os.O_CREAT|os.O_EXCL,0o600),'w') as f:f.write(code)
try:
 adb('locksettings set-'+mode+' '+code)
 if credential()!=mode.upper():raise RuntimeError('test credential not set')
 print('R2OS',mode,'set',flush=True)
 adb('input keyevent 223;sleep 3;input keyevent 224;sleep 2;input swipe 510 1830 510 250 480;sleep 2')
 s=panel()
 print('mBouncerShowing=true',flush=True)
 if mode=='pin':
  def rect(k):
   m=re.search(r' (\d+),(\d+)-(\d+),(\d+) #[^ ]+ app:id/'+k+r'\}',s)
   return list(map(int,m.groups()))
  offset=sum(rect(n)[1] for n in ['view_flipper','keyguard_pin_view','pin_container'])
  def tap(n):
   x,y,r,b=rect(n)
   assert r-x==312 and b-y==198
   return 'input tap %d %d'%((r+x)//2,offset+(b+y)//2)
  adb(';'.join(tap('key'+i) for i in code)+';'+tap('key_enter'))
 elif mode=='password':
  if 'app:id/passwordEntry' not in s and 'KeyguardPasswordView{' not in s:raise RuntimeError('missing password entry')
  print('Android password entry present',flush=True)
  adb('input text '+code+';sleep .4;input keyevent ENTER')
 else:
  x,y,w,h=grid(s)
  print('pattern bounds',x,y,w,h,flush=True)
  if not (0<=x<x+w<=1080 and 0<=y<y+h<=2340 and w>400 and h>400):raise RuntimeError('grid bounds')
  pts=[(int(x+(a+.5)*w/3),int(y+(b+.5)*h/3)) for a,b in path]
  actions=['DOWN']+['MOVE']*(len(pts)-1)+['UP']
  adb(';'.join('input touchscreen motionevent %s %d %d'%(act,*point) for act,point in zip(actions,pts+pts[-1:])))
 time.sleep(4)
 for _ in range(6):
  focus=adb('dumpsys window |grep -E "mDreamingLockscreen|mCurrentFocus"')
  if 'mDreamingLockscreen=false' in focus and 'mBouncerShowing=false' in state() and 'NotificationShade' not in focus:
   print('unlock PASS',focus,flush=True);break
  time.sleep(1)
 else:raise RuntimeError('unlock not confirmed')
finally:
 check()
 if credential()!='NONE':adb('locksettings clear --old '+code)
 if credential()!='NONE':raise RuntimeError('check test lock cleanup')
 secret.unlink()
 print('CredentialType: NONE',flush=True)
