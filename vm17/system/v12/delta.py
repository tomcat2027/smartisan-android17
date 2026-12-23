from pathlib import Path
import csv
root=Path('v12')
with (root/'gaps.tsv').open() as f:
 rows=list(csv.DictReader(f,delimiter='\t'))
focus={a['reference'] for a in rows}
old=set();new=set()
for dest,n in [(old,'host'),(new,'final')]:
 with (root/(n+'.tsv')).open() as f:
  for row in f:
   t,v,*_=row.rstrip().split('\t')
   if v in focus and t in ('D','C'):dest.add(v)
phone={a['reference'] for a in csv.DictReader((root/'calls.tsv').open(),delimiter='\t') if '/phone/PhoneStatusBar;->' in a['caller'] and a['domain']=='platform' and a['resolution'].startswith('missing')}
added=new-old
with (root/'delta.tsv').open('w') as out:
 print('component\tnew_signature',file=out)
 for a in rows:
  ref=a['reference']
  if ref in added:print('PhoneStatusBar' if ref in phone else 'SystemUI',ref,sep='\t',file=out)
print('PhoneStatusBar platform matches gained',len(phone&(new-old)),'of',len(phone))
for ref in sorted(phone-new):print('unresolved',ref)
