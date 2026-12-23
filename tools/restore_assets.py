"""Restore exact application assets from locally supplied APKs. Never overwrite."""
from hashlib import sha256
from pathlib import Path
from zipfile import ZipFile

root = Path(__file__).resolve().parents[1]
pending = {}
for line in (root / "tools/assets.tsv").read_text().splitlines():
    digest, size, name = line.split("\t")
    dest = root / "assets" / name
    if dest.exists():
        if sha256(dest.read_bytes()).hexdigest() != digest:
            raise SystemExit(f"Local asset differs, kept untouched: {name}")
        continue
    pending.setdefault((int(size), digest), []).append(dest)

sizes = {size for size, digest in pending}
for apk in sorted((root / ".work/raw").glob("*.apk")):
    if not pending:
        break
    with ZipFile(apk) as archive:
        for entry in archive.infolist():
            if entry.file_size not in sizes or not entry.filename.startswith("res/"):
                continue
            data = archive.read(entry)
            for dest in pending.pop((len(data), sha256(data).hexdigest()), []):
                dest.parent.mkdir(parents=True, exist_ok=True)
                with dest.open("xb") as stream:
                    stream.write(data)

if pending:
    missing = [str(p.relative_to(root)) for paths in pending.values() for p in paths]
    raise SystemExit(f"Missing {len(missing)} assets. Check .work/raw/*.apk\n" + "\n".join(missing))
print("Application resources verified. Supply launcher icons separately in assets/.")
