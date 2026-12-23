from pathlib import Path
import re
def source(rel):
 p=Path('ui17base/com/android/'+rel+'.smali')
 b=Path('v6')/(p.name+'.base')
 if not b.exists():b.write_bytes(p.read_bytes())
 return p,b.read_text()
p,s=source('systemui/application/impl/SystemUIApplicationImpl')
host='Lcom/android/systemui/application/impl/SystemUIApplicationImpl;'
src=Path('v5/orig/com/android/systemui/SystemUIApplication.smali').read_text()
reg=re.search(r'(?ms)^\.method private startServicesIfNeeded.*?^\.end method',src)[0]
def cut(start,end):
 global reg
 a=reg.index(start);b=reg.index(end,a)
 reg=reg[:a]+reg[b:]
cut('    invoke-static/range {p0 .. p0}', '    array-length v0, v3')
cut('    iget-object v0, v1, Lcom/android/systemui/SystemUIApplication;->mBootCompleteCache','    const-string v5, "SystemUIService"')
cut('    iget-object v12, v1,','    invoke-static {v9}, Ljava/lang/Class;->forName')
cut('    :cond_e0\n','    add-int/lit8 v8, v8, 0x1')
reg=reg.replace('    add-int/lit8 v8, v8, 0x1','    :cond_e0\n    add-int/lit8 v8, v8, 0x1')
cut('    iget-object v5, v1, Lcom/android/systemui/SystemUIApplication;->mRootComponent','    invoke-virtual {v6}, Landroid/util/TimingsTraceLog;->traceEnd')
reg=reg.replace("    invoke-static {v5, v0}, Landroid/util/Log;->v(Ljava/lang/String;Ljava/lang/String;)I","")
reg=re.sub(r'(?m)^    \.(?:line|local|end local|restart local|param).*\n','',reg)
reg=reg.replace('Lcom/android/systemui/SystemUIApplication;',host).replace('Lcom/android/systemui/SystemUI;', 'Lr2/Module;').replace('mServices','mFactoryServices').replace('startServicesIfNeeded','startFactoryServices')
assert 'mRootComponent' not in reg
i=s.index('.field ')
s=s[:i]+'.field private mFactoryServices:[Lr2/Module;\n.field private mFactoryServicesStarted:Z\n'+s[i:]
a=s.index('.method public final startSystemUserServicesIfNeeded()')
i=s.index('    return-void',s.index('->startServicesIfNeeded(',a))
s=s[:i]+'''    :r2_begin
    const-string v0, "r2.FactoryTime"
    filled-new-array {v0}, [Ljava/lang/String;
    move-result-object v0
    const-string v1, "SmartisanStartServices"
    invoke-direct {p0,v1,v0}, '''+host+'''->startFactoryServices(Ljava/lang/String;[Ljava/lang/String;)V
    :r2_end
    .catch Ljava/lang/Throwable; {:r2_begin .. :r2_end} :r2_error
    return-void
    :r2_error
    move-exception v0
    const-string v1, "R2Factory"
    const-string v2, "optional service failed"
    invoke-static {v1,v2,v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
'''+s[i:]
p.write_text(s+'\n'+reg+'\n')
p,s=source('keyguard/PinShapeNonHintingView')
assert ' dispatchDraw(' not in s
p.write_text(s+'''
.method protected dispatchDraw(Landroid/graphics/Canvas;)V
    .locals 1
    invoke-static {p0,p1}, Lr2/PinArt;->dots(Landroid/view/ViewGroup;Landroid/graphics/Canvas;)Z
    move-result v0
    if-nez v0, :done
    invoke-super {p0,p1}, Landroid/widget/LinearLayout;->dispatchDraw(Landroid/graphics/Canvas;)V
    :done
    return-void
.end method
''')
p,s=source('keyguard/NumPadButton')
assert ' dispatchDraw(' not in s
# NumPadButton is an ImageButton. Only change the delete glyph, leave submit and semantics intact.
p=Path('v5/Grid.java')
Path('v6/Grid.java').write_text(p.read_text().replace('  if(!shown)', '  PinArt.decorate(cells[9]);\n  if(!shown)'))
