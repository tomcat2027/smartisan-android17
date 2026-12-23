from pathlib import Path
from collections import defaultdict,deque
import csv
d=Path('v12')
R=defaultdict(list)
with (d/'r2.tsv').open() as f:
 for line in f:
  if line.startswith('R\t'):
   _,caller,callee=line.strip().split('\t')
   if callee.startswith('Lcom/android/systemui/') or '->' in callee:R[caller].append(callee)
gap={row['reference'] for row in csv.DictReader((d/'gaps.tsv').open(),delimiter='\t')}
added={row['new_signature'] for row in csv.DictReader((d/'delta.tsv').open(),delimiter='\t')}
root='Lcom/android/systemui/statusbar/phone/PhoneStatusBar;->start()V'
assert root in R
paths={root:[root]}
q=deque([root])
while q:
 x=q.popleft()
 for y in R[x]:
  if y in paths or (y not in R and y not in gap):continue
  paths[y]=paths[x]+[y]
  if y in R:q.append(y)
with (d/'paths.tsv').open('w') as out:
 print('hops\tstatus\treference\tpath',file=out)
 for y,p in paths.items():
  if y in gap:print(len(p)-1,'provided' if y in added else 'unresolved',y,' → '.join(p[:-1]),sep='\t',file=out)
print('reachable references',len(gap&paths.keys()),'provided',len(added&paths.keys()))
