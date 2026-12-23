from pathlib import Path
import re
p=Path('apps/files/com/smartisan/filemanager/FileManagerApplication.smali')
s=p.read_text();p.write_text(re.sub(r'    invoke-virtual \{v0, p0\}, Lcom/smartisan/filemanager/network/smb/mode/SmbProxy;->a\(Landroid/content/Context;\)V','    nop',s))
exec(open('patch.py').read().split("stub('ext")[0])
stub('apps/files/com/smartisan/filemanager/FileManagerApplication','initNetwork')
stub('apps/files/com/smartisan/filemanager/network/provider/NetworkDocumentsProvider','onCreate',zero)
stub('apps/files/com/smartisan/filemanager/data/UserOperationFileDataHelper$3','run')
