import struct,zipfile,sys,pathlib
k=sys.argv[1]
with zipfile.ZipFile('../raw/'+k+'.apk') as z:
 m=z.read('AndroidManifest.xml')
if k=='recorder':
 s=struct.pack('<III',0xffffffff,0x10000008,23)
 assert m.count(s)==2,m.count(s)
 m=m.replace(s,struct.pack('<III',0xffffffff,0x10000008,27))
if k=='calendar':
 def move(a,b):
  global m
  assert len(a)==len(b)
  for enc in ('utf-16le','utf8'):
   m=m.replace((a+'\0').encode(enc),(b+'\0').encode(enc))
 move('com.android.calendar','com.r2smart.calendar')
 move('com.android.calendar.CalendarRecentSuggestionsProvider','com.r2smart.calendar.CalendarRecentSuggestionsProvider')
if k=='camera':
 for enc in ['utf8','utf-16le']:
  m=m.replace(('com.android.camera2'+chr(0)).encode(enc),('com.r2smart.camera2'+chr(0)).encode(enc))
if k=='gallery':
 for enc in ['utf8','utf-16le']:
  m=m.replace(('com.android.gallery3d\0').encode(enc),('com.r2smart.gallery3d\0').encode(enc))
if k=='browser':
 # Redirect the bookmark provider without changing the package name.
 m=bytearray(m)
 def u(x):return struct.unpack_from('<I',m,x)[0]
 def h(x):return struct.unpack_from('<H',m,x)[0]
 names=[]
 for i in range(u(16)):
  j=8+u(28)+u(8+h(10)+4*i)
  names.append(m[j+2:j+2+h(j)*2].decode('utf-16le'))
 pos=8
 changed=0
 while pos<len(m):
  if h(pos)==0x102:
   start=pos+16+h(pos+24)
   for a in range(start,start+20*h(pos+28),20):
    if names[u(a+4)]=='authorities' and names[u(a+16)]=='com.android.browser':
     idx=names.index('com.android.browser.BrowserActivity')
     for offset in (8,16):struct.pack_into('<I',m,a+offset,idx)
     changed+=1
  pos+=u(pos+4)
 assert changed==1
if k in ("step","settings","phone"):
 from five_manifest import isolate
 m=isolate(k,m)
pathlib.Path('AndroidManifest.xml').write_bytes(m)
