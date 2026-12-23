from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import hashlib, shutil, subprocess, sys

d = Path("dist")
subprocess.run([sys.executable, "preview.py"], check=True)
shutil.copy("README.md", d)
shutil.copy("lib/LICENSE-2.0.txt", d)
apks = sorted(d.glob("*.apk"))
assert len(apks) == 17
(d / "SHA256SUMS.txt").write_text(
    "".join(
        hashlib.sha256(p.read_bytes()).hexdigest() + "  " + p.name + "\n" for p in apks
    )
)


def bundle(label, items):
    path = d / ("Smartisan-Android17-" + label + ".zip")
    tmp = path.with_suffix(".tmp")
    with ZipFile(tmp, "w", ZIP_DEFLATED) as z:
        for item in items:
            p = Path(item)
            for f in sorted(p.rglob("*")) if p.is_dir() else [p]:
                if (
                    f.is_file()
                    and not f.name.startswith(".")
                    and "__pycache__" not in f.parts
                    or f.name == ".clang-format"
                ):
                    z.write(f, f.name if label == "APKs" else str(f))
    with ZipFile(tmp) as z:
        assert z.testzip() is None
    tmp.replace(path)


extras = [
    d / n for n in ["launch.log", "files-pixels.csv", "anchors.csv"] if (d / n).exists()
]
bundle(
    "APKs",
    apks
    + [
        d / n
        for n in ["preview.html", "README.md", "LICENSE-2.0.txt", "SHA256SUMS.txt"]
    ]
    + extras,
)
bundle(
    "source",
    [
        "src",
        "assets",
        "lib",
        "apps.txt",
        "build.py",
        "build.sh",
        "package.py",
        "README.md",
        "preview.py",
        ".clang-format",
        "reference",
        "tests",
        "dist/screens",
        "dist/checks",
    ]
    + extras,
)
