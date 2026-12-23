"""Map private framework resource references by name for local inflation."""
from pathlib import Path
from zipfile import ZipFile
import re,struct
def drawable(path):
    matches=re.findall(r'(?m)^\s*resource (0x[0-9a-f]+) drawable/switch_track_material$',Path(path).read_text())
    assert len(matches)==1
    return struct.pack('<I',int(matches[0],16))
name='res/layout/status_bar_toggle_slider.xml'
with ZipFile('com.android.systemui.apk') as apk:
    xml=apk.read(name)
old=drawable('orig.res')
assert xml.count(old)==1
dest=Path('v18/resources',name)
dest.parent.mkdir(parents=True,exist_ok=True)
dest.write_bytes(xml.replace(old,drawable('fw17.res')))
# A Res_value reference has size 8, res0=0, dataType=TYPE_REFERENCE.
def remap(data,keys):
    def names(path):
        return {k:struct.pack('<I',int(n,16)) for n,k in re.findall(r'(?m)^\s*resource (0x[0-9a-f]+) (\S+)$',Path(path).read_text())}
    old,new=names('orig.res'),names('fw17.res')
    prefix=bytes([8,0,0,1])
    refs={prefix+old[k]:prefix+new[k] for k in keys}
    assert all(x in data for x in refs)
    return re.sub(b'|'.join(re.escape(x) for x in refs),lambda m:refs[m[0]],data)
with ZipFile('com.android.systemui.apk') as apk:
    for item,keys in [('resources.arsc',['dimen/navigation_bar_height','dimen/navigation_bar_width']),('res/layout/qs_customize_panel_content.xml',['string/action_bar_up_description'])]:
        Path('v18/resources',item).write_bytes(remap(apk.read(item),keys))
