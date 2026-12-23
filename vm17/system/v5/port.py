from pathlib import Path
import re
def baseline(name):
 p=Path('ui17base/com/android/'+name+'.smali')
 b=Path('v5')/(p.name+'.base')
 if not b.exists():b.write_bytes(p.read_bytes())
 return p,b.read_text()
p,s=baseline('systemui/SystemUIService')
old=Path('v5/orig/com/android/systemui/SystemUIService.smali').read_text()
def method(src,n):
 return re.search(r'(?ms)^\.method public (?:final )?'+n+r'\(.*?^\.end method',src)[0]
entry=method(old,'onCreate').replace('Lcom/android/systemui/SystemUIApplication;', 'Lcom/android/systemui/application/impl/SystemUIApplicationImpl;').replace('startServicesIfNeeded()', 'startSystemUserServicesIfNeeded()').replace('.registers 2','.registers 9')
host=method(s,'onCreate')
entry=entry[:entry.index('    .line 38')]+'''    const-string v0, "R2Boot"
    const-string v1, "Smartisan SystemUIService.onCreate -> Android 17 system user services started"
    invoke-static {v0,v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

'''+host[host.index('    iget-object v0, p0,'):]
s=s.replace(host,entry).replace(method(s,'onBind'),method(old,'onBind'))
p.write_text(s)
p,s=baseline('keyguard/KeyguardPINView')
assert ' onLayout(' not in s
p.write_text(s+'''
.method protected onLayout(ZIIII)V
    .locals 0
    invoke-super/range {p0 .. p5}, Lcom/android/keyguard/KeyguardPinBasedInputView;->onLayout(ZIIII)V
    invoke-static {p0}, Lr2/Grid;->arrange(Landroid/view/View;)V
    return-void
.end method
''')
