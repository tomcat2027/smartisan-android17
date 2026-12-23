from PIL import Image
from statistics import median
from pathlib import Path
d=Path('../../../dist/Smartisan-R2OS-08')
with (d/'grid.txt').open('w') as out:
 print('三个纵向边界 x=270,540,810。逐行比较边界两个像素与两侧像素的平均灰度差，y=165…1759。取绝对值的中位数，灰度范围 0–255。仅测量纵向接缝，不能代表整体像素相似度。',file=out)
 for f in ['reference','before','final']:
  im=Image.open(d/(f+'.png')).convert('L')
  assert im.size==(1080,2340)
  diffs=[abs(im.getpixel((x-1,y))+im.getpixel((x,y))-im.getpixel((x-4,y))-im.getpixel((x+3,y)))/2 for x in (270,540,810) for y in range(165,1760)]
  print(f,median(diffs),file=out)
