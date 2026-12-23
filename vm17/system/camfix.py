from pathlib import Path
import re
def patch(path,method,body):
 p=Path('cam/com/android/camera2/'+path+'.smali')
 s,n=re.subn(r'(^\.method [^\n]* '+re.escape(method)+r'\n).*?^\.end method',lambda m:m[1]+body+'\n.end method',p.read_text(),flags=re.M|re.S)
 assert n==1
 p.write_text(s)
patch('app/utils/CameraUtil','setVibrateEffect(I)V','    .locals 0\n    return-void')
patch('../../smartisanos/smtpp/MainModule','applyCaptureVendorTag(Lcom/smartisanos/smtutil/SMTRequest;)V','    .locals 0\n    return-void')
act='mvp/ui/activity/CameraActivity'
p=Path('cam/com/android/camera2/'+act+'.smali')
s=Path('../apps/camera/com/android/camera2/'+act+'.smali').read_text()
p.write_text(re.sub(r'(^\.method protected onPause\(\)V\n    .registers \d+)',r'\1\n    invoke-static {}, Lport/Capture;->stop()V',s,flags=re.M))
for method in ['onPhotoButtonClick()V','onVideoButtonClick()V']:
 patch(act,method,'    .locals 0\n    invoke-static {p0}, Lport/Capture;->click(Landroid/app/Activity;)V\n    return-void')
