import sqlite3,shutil,re
from pathlib import Path
root=Path("v7")
shutil.copyfile(root/'original.db',root/'desk.db')
db=sqlite3.connect(root/'desk.db')
rows=list(db.execute('SELECT _id,packageName,folderIndex FROM table_iteminfos ORDER BY pageIndex,cellIndex'))
assert all(f==-1 for _,_,f in rows)
pkgs={p:k for k,p,_ in rows}
assert len(rows)==len(pkgs)
dock=['com.r2smart.contacts','com.android.browser','com.android.mms','com.smartisanos.sidebar']
order=['com.r2smart.gallery3d','com.r2smart.camera2','com.r2smart.calendar','com.r2smart.settings',
 'com.smartisanos.calculator','com.smartisanos.recorder',None,'com.smartisanos.clock',
 'com.smartisanos.weather',None,'com.smartisanos.wallet','com.smartisanos.security',
 'com.smartisanos.notes','com.smartisanos.filemanager','com.smartisanos.writer']
with db:
 db.execute("UPDATE table_iteminfos SET newlyInstalled=0")
 for page,items in [(-2,dock),(0,order),(1,[p for _,p,_ in rows if p not in dock+order])]:
  for cell,pkg in enumerate(items):
   if pkg:
    assert cell<20
    db.execute('UPDATE table_iteminfos SET pageIndex=?,cellIndex=? WHERE _id=?',(page,cell,pkgs[pkg]))
 db.execute('UPDATE table_pageinfos SET pageIndex=-1 WHERE pageIndex=2')
assert db.execute('PRAGMA integrity_check').fetchone()==('ok',)
db.close()
s=(root/'original.xml').read_text()
s,n=re.subn('("prefs_key_launcher_mode" value=")12"',r'\g<1>9"',s)
assert n==1
(root/'desk.xml').write_text(s)
