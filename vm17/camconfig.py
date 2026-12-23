import re,zipfile,json
s=zipfile.ZipFile('../raw/camera.apk').read('assets/CameraConfig.json').decode()
d=json.loads(re.sub(r'//[^\n]*','',s))
d['cameraList']=[{'cameraId':1,'cameraType':'BackCamera','facing':'Back'}]
for m in d['moduleList']:
 m.update(defaultCamera='BackCamera',backCameras=[dict(cameraType='BackCamera',minZoom=1,maxZoom=1,minRulerIndex=0,maxRulerIndex=1)],frontCameras=[],qcfaCameras=[])
open('assets/CameraConfig.json','w').write(json.dumps(d))
