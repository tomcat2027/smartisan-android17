from pathlib import Path
p=Path("v6/orig/com/smartisanos/keyguard/KeyguardStatusProvider.smali")
s=p.read_text().replace('invoke-static {}, Lcom/smartisanos/utils/Utils;->getContext()', 'invoke-virtual {p0}, Landroid/content/ContentProvider;->getContext()')
i=s.index('    invoke-static {v0}, Lcom/smartisanos/keyguard/KeyguardUpdateMonitor;')
j=s.index('    :goto_32',i)
s=s[:i]+'''    invoke-static {v0}, Llocal/r2os/Status;->unavailable(Landroid/content/Context;)Z
    move-result v0
    const/4 v1, 0x0
    const/4 v2, 0x1

'''+s[j:]
s=s.replace('    .line 21\n','''    invoke-virtual {p0}, Landroid/content/ContentProvider;->getContext()Landroid/content/Context;
    move-result-object v0
    const-string v1, "com.smartisanos.keyguard.ACCESS_CALL"
    const-string v2, "keyguard status"
    invoke-virtual {v0,v1,v2}, Landroid/content/Context;->enforceCallingOrSelfPermission(Ljava/lang/String;Ljava/lang/String;)V
''')
s=s.replace('.line 16\n    const/4 v0, 0x0','.line 16\n    const/4 v0, 0x1')
Path('v6/provider/KeyguardStatusProvider.smali').write_text(s)
