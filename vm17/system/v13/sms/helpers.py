import re
from pathlib import Path
for src in Path('../legacy/smartisanos/util').glob('*.smali'):
 if src.stem.startswith(('JSONUtils','ExecutorUtils')):
  s=re.sub(r'(?m)^(\.(?:class|method|field) .*)',lambda m:re.sub(r'\b(blacklist|whitelist|core-platform-api|test-api|greylist(?:-max-\w+)?) ','',m[0]),src.read_text())
  Path('api',src.name).write_text(s)
# Offline profile: no Smartisan account identifier is supplied.
Path('api/Utils.smali').write_text('''.class public Lsmartisanos/util/Utils;
.super Ljava/lang/Object;
.method public static getSmartisanID(Landroid/content/Context;)Ljava/lang/String;
    .registers 1
    const-string p0,""
    return-object p0
.end method
''')
