import os,re,subprocess as sp
from pathlib import Path
assert os.environ["ANDROID_SERIAL"]=="emulator-5586"
assert sp.check_output(["adb","emu","avd","name"]).splitlines()[0]==b"R2Auth"
s=Path("v5/layout").read_text()
assert 'mBouncerShowing=true' in s
def rect(k):
 m=re.search(r' (\d+),(\d+)-(\d+),(\d+) #[^ ]+ app:id/'+k+r'\}',s)
 return list(map(int,m.groups()))
offset=sum(rect(n)[1] for n in ['view_flipper','keyguard_pin_view','pin_container'])
def tap(n):
 x,y,r,b=rect(n)
 assert r-x==312 and b-y==198
 return 'input tap %d %d'%((r+x)//2,offset+(b+y)//2)
code=Path("v4/testcode").read_text().strip()
assert len(code)==6 and code.isdigit()
cmd=[tap('key'+i) for i in code]+[tap('key_enter')]
proc=sp.run(['adb','shell'],input=(' && '.join(cmd)+'\n').encode(),stdout=sp.DEVNULL)
assert proc.returncode==0
print("6 touchscreen taps and confirmation dispatched")
