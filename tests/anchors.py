"""Measure visible edges outside the original consent dialogs at 1080 x 2340."""

from pathlib import Path
from PIL import Image
import csv


def measure(folder):
    def pixels(name):
        im = Image.open(folder / (name + ".png")).convert("RGB")
        assert im.size == (1080, 2340)
        return im.load()

    w = pixels("weather")

    def blue(x, y):
        r, g, b = w[x, y]
        return b - r > 25

    yield "天气卡片上沿", next(y for y in range(410, 510) if blue(500, y))
    yield "天气卡片左沿", next(x for x in range(100) if blue(x, 520))
    r = pixels("recorder")
    line = [
        (x, y)
        for y in range(500, 1700)
        for x in range(534, 546)
        if r[x, y][0] - r[x, y][1] > 100
    ]
    for axis, label in enumerate(["横", "纵"]):
        values = [point[axis] for point in line]
        yield "录音红线" + label + "起点", min(values)
        yield "录音红线" + label + "终点", max(values)
    p = pixels("writer")
    for n, y in [(1, 410), (2, 740), (4, 1410)]:
        threshold = p[280, y - 15][0] * 0.60
        ink = [
            (i, j)
            for i in range(38, 330)
            for j in range(y - 13, y + 54)
            if p[i, j][0] < threshold
        ]
        yield f"写作第{n}张标题左沿", min(i for i, j in ink)
        yield f"写作第{n}张标题上沿", min(j for i, j in ink)


reference = dict(measure(Path("reference")))
current = dict(measure(Path("dist/screens")))
with open("dist/anchors.csv", "w", encoding="utf-8-sig") as f:
    rows = csv.writer(f)
    rows.writerow(["测量位置", "原版 px", "重建版 px", "偏差 px"])
    for title, value in reference.items():
        delta = current[title] - value
        rows.writerow([title, value, current[title], delta])
        print(title, value, current[title], delta)

# Keep exact card and playhead geometry. Text antialiasing can shift the
# first visible pixel even at the same baseline on a different system font.
for title, value in reference.items():
    tolerance = 2 if title.startswith("写作") else 0
    assert abs(current[title] - value) <= tolerance, title
