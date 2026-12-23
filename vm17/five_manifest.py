import struct
def isolate(k,m):
 b=bytearray(m)
 def u(x):return struct.unpack_from('<I',b,x)[0]
 def h(x):return struct.unpack_from('<H',b,x)[0]
 def put(x,val):struct.pack_into('<I',b,x,val)
 pos=8
 found=0
 while pos<len(b):
  if h(pos)==0x102:
   start=pos+16+h(pos+24)
   count=h(pos+28)
   for a in range(start,start+20*count,20):
    if k=='step' and u(a+16)==25 and u(a+12)==0x10000008:
     put(a+16,27)
    if not found and b'android.uid.' in bytes(b[:pos]).replace(b'\0',b'') and u(a+12)==0x3000008:
     j=8+u(28)+u(8+h(10)+4*u(a+4))
     if b[j+2:j+2+h(j)*2].decode('utf-16le')=='sharedUserId':
      struct.pack_into('<H',b,pos+28,count-1)
      put(pos+4,u(pos+4)-20)
      put(4,len(b)-20)
      del b[a:a+20]
      found=1
      break
  pos+=u(pos+4)
 assert found
 if k in ['phone','settings']:
  name='contacts' if k=='phone' else 'settings'
  for suffix in ('','.files'):
   a='com.android.'+name+suffix+'\0'
   b=b.replace(a.encode('utf-16le'),a.replace('android','r2smart').encode('utf-16le'))
 if k=="phone":
  old="android.permission.CALL_PRIVILEGED"
  new="android.permission.READ_CALL_LOG"
  pos=b.index(old.encode("utf-16le"))
  struct.pack_into("<H",b,pos-2,len(new))
  b[pos:pos+2*len(old)]=new.encode("utf-16le").ljust(2*len(old),bytes(1))
 return b
