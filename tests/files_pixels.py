from PIL import Image
from pathlib import Path
import csv


def markers(p):
    a = Image.open(p).convert("RGB")
    rows = []
    assert a.size == (1080, 2340)
    for y in range(240, 1760):
        pts = [
            x
            for x in range(8, 137)
            if max(a.getpixel((x, y))) - min(a.getpixel((x, y))) > 58
        ]
        if pts:
            if not rows or y - rows[-1][1] > 5:
                rows.append([y, y, min(pts), max(pts)])
            else:
                r = rows[-1]
                r[1] = y
                r[2] = min(r[2], min(pts))
                r[3] = max(r[3], max(pts))
    return rows


a = markers("reference/files.png")
b = markers("dist/screens/files.png")
assert a == b and len(a) == 8, (a, b)
with open("dist/files-pixels.csv", "w", encoding="utf-8-sig") as f:
    w = csv.writer(f)
    w.writerow(
        [
            "彩色区域",
            "原图上",
            "原图下",
            "原图左",
            "原图右",
            "实测上",
            "实测下",
            "实测左",
            "实测右",
        ]
    )
    for name, r, s in zip(
        "全部文件 下载 图片 音乐 视频 文档 安装文件 压缩包".split(), a, b
    ):
        w.writerow([name] + r + s)
print("pixel bounds", len(a))
