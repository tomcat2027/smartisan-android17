from pathlib import Path
import csv,re
from collections import defaultdict
v=Path('v14')
phone='Lcom/android/systemui/statusbar/phone/PhoneStatusBar;'
base='Lcom/android/systemui/statusbar/BaseStatusBar;'
s=Path('v13/orig/com/android/systemui/statusbar/phone/PhoneStatusBar.smali').read_text()
s=s.split('.method public constructor <init>(',1)[1].split('.end method')[0]
names={int(i):name for i,name in re.findall(r'\.(?:local|param) p(\d+), "([^"]+)"',s)}
assert len(names)==23
types=re.findall('L[^;]+;',s.split(')')[0])
signature=''.join(re.findall('"([^"]+)"',s.split('Ldalvik/annotation/Signature;')[1].split('.end annotation')[0]))
actual=re.findall(r'L[^;<]+(?:<L[^;]+;>)?;',signature)
assert len(actual)==len(types)==23
owners=[t.split('<')[1][:-1] if '<' in t else t for t in actual]
members=defaultdict(set)
for line in open('v12/r2.tsv'):
 if not line.startswith(('R\t'+phone+'->','R\t'+base+'->')):continue
 ref=line.rstrip().split('\t')[2]
 if '->' in ref:members[ref.split('->')[0]].add(ref)
classes=set()
defs=set()
for file in (v/'host.tsv',Path('v12/platform.tsv')):
 for line in file.open():
  if line.startswith('C\t'):classes.add(line.split('\t')[1])
  if line.startswith('D\t') and line.split('->')[0][2:] in owners:defs.add(line[2:].strip())
with (v/'deps.tsv').open('w') as out,(v/'members.tsv').open('w') as detail:
 w=csv.writer(out,delimiter='\t')
 t=csv.writer(detail,delimiter='\t')
 w.writerow(['slot','name','signature','target','original_type_found','direct_exact','direct_total','binding'])
 t.writerow(['slot','direct_member','exact_definition'])
 for i,owner in enumerate(owners,1):
  refs=members[owner]
  w.writerow([i,names[i],actual[i-1],owner,owner in classes,len(refs&defs),len(refs),'OEM state slice' if i==8 else 'outside slice'])
  for ref in sorted(refs):t.writerow([i,ref,ref in defs])
