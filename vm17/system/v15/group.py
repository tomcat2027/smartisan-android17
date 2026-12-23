from pathlib import Path
import re
for f in Path('v15/orig').rglob('NotificationGroupManager*.smali'):
 s=f.read_text()
 if f.stem=='NotificationGroupManager':
  # Window alerts remain exclusively with the host. Never rewrite framework override keys.
  skip=r'handleSuppressedSummaryHeadsUpped|isGroupNotFullyVisible|onEntryBecomingChild|shouldIsolate|onHeadsUp\w+|setHeadsUpManager|updateOverrideGroupKey'
  s=re.sub(r'(?ms)^\.method [^\n]*? (?:'+skip+r')\(.*?^\.end method','',s)
  s=re.sub(r'(?m)^.*(?:HeadsUpManager|->handleSuppressedSummaryHeadsUpped|->onEntryBecomingChild).*$', '',s)
  assert 'HeadsUp' not in s and 'NotificationInflater' not in s
 s=s.replace('Lcom/android/systemui/statusbar/NotificationData$Entry;', 'Lr2/Tray$Entry;').replace('Lcom/android/systemui/statusbar/ExpandableNotificationRow;', 'Lr2/Tray$Row;')
 s=s.replace('Lcom/android/systemui/', 'Lr2/oem/').replace('Ldagger/', 'Lr2/di/').replace('Ljavax/inject/', 'Lr2/inject/')
 (Path('v15/factory')/f.name).write_text(s)
