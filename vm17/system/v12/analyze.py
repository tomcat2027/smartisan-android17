from pathlib import Path
from collections import defaultdict,Counter
import re,csv
d=Path('v12')
def descriptor(s):return 'L'+s.replace('.','/')+';'
def name(s):return s[1:-1].replace('/','.')
res=Path('com.android.systemui.res').read_text()
vendor=re.search(r'string/config_systemUIVendorServiceComponent\n\s+\(\) "([^"]+)"',res)[1]
roots=re.findall('"([^"]+)"',res.split('array/config_systemUIServiceComponents\n')[1].split(']')[0].replace('@string/config_systemUIVendorServiceComponent','"'+vendor+'"'))
assert len(roots)==16
prefix='com.android.systemui.'
roots=[prefix+n for n in ('SystemUIService','SystemUIApplication','SystemUIFactory')]+roots
(d/'components.txt').write_text('\n'.join(roots[3:])+'\n')
defs={};classes={};edges=defaultdict(set)
for key in ('r2','vendor','host','platform'):
 defs[key]=set();classes[key]={}
 with (d/(key+'.tsv')).open() as f:
  for line in f:
   parts=line.rstrip('\n').split('\t')
   if parts[0]=='C':
    _,c,parent,ifs=parts
    classes[key][c]=[i for i in [parent,*ifs.split(',')] if i and i!='null']
   elif parts[0]=='D':defs[key].add(parts[1])
   elif parts[0]=='R':
    _,caller,ref=parts
    if ref.startswith('L'):edges[caller.split('->')[0]].add((caller,ref))
def matches(key,ref):
 c,_,sig=ref.partition('->')
 if c not in classes[key]:return 'missing-class'
 if not sig or ref in defs[key]:return 'exact'
 if not sig.startswith('<'):
  queue=classes[key][c].copy();seen=set()
  while queue:
   v=queue.pop()
   if v in seen:continue
   seen.add(v)
   if v+'->'+sig in defs[key]:return 'inherited'
   queue.extend(classes[key].get(v,[]))
 return 'missing-member'
def output(n):
 f=open(d/n,'w');return csv.writer(f,delimiter='\t',lineterminator='\n'),f
summary,sf=output('services.tsv');details,df=output('calls.tsv');block,bf=output('gaps.tsv')
summary.writerow(['component','hostClass','R2_direct_UI_types','platform_symbols','unresolved_platform','unresolved_host_UI','other_symbols'])
details.writerow(['caller','reference','domain','resolution'])
block.writerow(['unique_callers','reference','resolution','example'])
missing=defaultdict(set)
for root in roots:
 c=descriptor(root)
 types,platform,bad,internal,other=[set() for _ in range(5)]
 for caller,ref in sorted(edges[c]):
  owner=ref.split('->')[0]
  if owner==c:continue
  if owner.startswith('Lcom/android/systemui/'):
   domain='UI';types.add(owner);status=matches('host',ref)
   if status.startswith('missing'):internal.add(ref)
  elif owner in classes['vendor'] or owner.startswith(('Landroid/','Lcom/android/internal/','Lsmartisanos/','Ljava/')) and owner not in classes['r2']:
   domain='platform';platform.add(ref);status=matches('platform',ref)
   if status.startswith('missing'):bad.add(ref)
  else:
   domain='library';status=matches('host',ref);other.add(ref)
  details.writerow([caller,ref,domain,status])
 summary.writerow([root, c in classes['host'],len(types),len(platform),len(bad),len(internal),len(other)])
for c,calls in edges.items():
 for caller,ref in calls:
  owner=ref.split('->')[0]
  if owner not in classes['r2'] and (owner in classes['vendor'] or owner.startswith(('Landroid/','Lcom/android/internal/','Lsmartisanos/'))) and matches('platform',ref).startswith('missing'):missing[ref].add(caller)
for r,s in sorted(missing.items(),key=lambda a:(-len(a[1]),a[0])):block.writerow([len(s),r,matches('platform',r),min(s)])
for f in [sf,df,bf]:f.close()
print('classes', {k:len(v) for k,v in classes.items()},'gaps',len(missing),'R2 vendor facade',sum(r.startswith('Lsmartisanos/') for r in missing))
