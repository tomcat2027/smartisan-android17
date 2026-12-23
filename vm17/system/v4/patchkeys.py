from pathlib import Path
p=Path('ui17base/com/android/keyguard/NumPadKey.smali')
b=Path('v4/key.base')
if not b.exists(): b.write_bytes(p.read_bytes())
p.write_text(b.read_text()+"""
.method protected dispatchDraw(Landroid/graphics/Canvas;)V
    .locals 2
    iget v0, p0, Lcom/android/keyguard/NumPadKey;->mDigit:I
    invoke-static {p0,p1,v0}, Lr2/Visual;->key(Landroid/view/View;Landroid/graphics/Canvas;I)Z
    move-result v1
    if-nez v1, :painted
    invoke-super {p0,p1}, Landroid/view/ViewGroup;->dispatchDraw(Landroid/graphics/Canvas;)V
    :painted
    return-void
.end method
""")
p=Path('ui17/com/android/systemui/statusbar/policy/Clock.smali')
b=Path('v4/clock.base')
if not b.exists():b.write_bytes(p.read_bytes())
s=b.read_text()
i=s.index('.method public final updateClock()V')
pos=s.index('    invoke-virtual {p0}, Landroid/widget/TextView;->getText()',i)
p.write_text(s[:pos]+'''    invoke-static {p0, v0}, Lr2/Visual;->time(Landroid/widget/TextView;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
    move-result-object v0

'''+s[pos:])
