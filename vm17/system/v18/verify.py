"""Check independent process and live host evidence separately. No device changes."""
from pathlib import Path
import re,hashlib
v=Path("v18")
def read(name):
    return (v/name).read_text()
def require(ok,label):
    if not ok:raise SystemExit("FAIL "+label)
    print("PASS "+label)
oem=read("oem.log")
slots=re.findall(r"^SLOT (\d+) (\S+) (\S+)$",oem,re.M)
require([int(item[0]) for item in slots]==list(range(1,24)) and all(x[2]!='unbound' for x in slots),"23 typed constructor arguments (2 empty optionals)")
require("PASS constructed com.android.systemui.statusbar.phone.PhoneStatusBar" in oem and oem.count("PASS retained ")==6,"OEM constructor + six retained fields")
require("PASS original Dagger root" in oem and "COMPONENT com.android.systemui.dagger.DaggerSystemUIRootComponent$StatusBarComponentImpl" in oem,"OEM Dagger root and window component")
require("TREE com.android.systemui.statusbar.phone.StatusBarWindowView children=10" in oem and oem.count("NODE 1 android.view.ViewStub")==4,"OEM root and four deferred stubs")
require("NODE 1 com.android.systemui.statusbar.phone.NotificationPanelView" in oem and "NODE 3 com.android.systemui.statusbar.stack.NotificationStackScrollLayout" in oem and "NODES 123\n" in oem,"OEM notification panel and stack, 123 nodes")
require("LAYOUT 1080x2340" in oem and "BLOCK" not in oem,"off-screen layout")
require(read("check.log").count("PASS ")==7,"host type graph")
tree=read("tree.log")
require(tree.count("attached r2.oem.statusbar.phone.StatusBarWindowView > SmartisanQSContainer > Grid")==3 and tree.count("released=true")==3 and "fallback" not in tree,"live window cycles")
audit=read("audit.log")
require(hashlib.sha256((v/"ui.apk").read_bytes()).hexdigest() in audit and "buffer: 0" in audit,"installed host APK and event buffer")
