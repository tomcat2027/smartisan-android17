from pathlib import Path
p=Path("apps/gallery-secondary/com/smartisanos/picture/service/ServiceReceiver.smali")
s=p.read_text()
if ':boot_start' not in s:
 s=s.replace('    invoke-virtual {p1, v0}, Landroid/content/Context;->startService','    :boot_start\n    invoke-virtual {p1, v0}, Landroid/content/Context;->startService')
 s=s.replace('Landroid/content/ComponentName;\n\n    return-void','''Landroid/content/ComponentName;
    :boot_end
    .catch Ljava/lang/IllegalStateException; {:boot_start .. :boot_end} :defer
    return-void
    :defer
    move-exception v0
    const-string p1, "Gallery17"
    const-string p2, "Background scan deferred until foreground"
    invoke-static {p1, p2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    return-void''')
 p.write_text(s)
