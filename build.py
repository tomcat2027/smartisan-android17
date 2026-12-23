import os, subprocess, shutil, sys, concurrent.futures
from pathlib import Path
from zipfile import ZipFile

sdk = Path(os.environ.get("ANDROID_HOME", Path.home() / "Library/Android/sdk"))
bt = sdk / "build-tools/36.0.0"
jar = sdk / "platforms/android-37.0/android.jar"
if not jar.exists():
    jar = next(Path(".work").glob("android-*/android.jar"), jar)
assert jar.exists(), "Install platforms;android-37.0"
key = Path.home() / ".android/debug.keystore"
if not key.exists():
    key.parent.mkdir(exist_ok=True)
    subprocess.run(
        [
            "keytool",
            "-genkeypair",
            "-keystore",
            key,
            "-alias",
            "androiddebugkey",
            "-keyalg",
            "RSA",
            "-storepass",
            "android",
            "-keypass",
            "android",
            "-dname",
            "CN=Android Debug",
            "-validity",
            "10000",
        ],
        check=True,
    )
out = Path("dist")
out.mkdir(exist_ok=True)
classes = Path(".work/classes")
if classes.exists():
    shutil.rmtree(classes)
classes.mkdir(parents=True)


def run(*args):
    subprocess.run(args, check=True)


zxing = Path("lib/zxing-core-3.5.3.jar")
run(
    "javac",
    "-encoding",
    "UTF-8",
    "-source",
    "11",
    "-target",
    "11",
    "-classpath",
    str(jar) + os.pathsep + str(zxing),
    "-d",
    classes,
    *Path("src").glob("*.java"),
)


def build(line):
    k, name, _ = line.split()
    if len(sys.argv) > 1 and k not in sys.argv[1:]:
        return
    assert (classes / "r2" / (k.capitalize() + ".class")).exists(), k
    d = Path(".work/build") / k
    if d.exists():
        shutil.rmtree(d)
    res = d / "res/drawable-xxhdpi"
    res.mkdir(parents=True)
    shutil.copyfile("assets/" + k + ".png", res / "icon.png")
    perm = dict(
        weather="INTERNET",
        browser="INTERNET",
        recorder="RECORD_AUDIO",
        camera="CAMERA",
        clock="com.android.alarm.permission.SET_ALARM",
    ).get(k, "")
    permission = (
        '<uses-permission android:name="'
        + ("android.permission." if "." not in perm else "")
        + perm
        + '"/>'
        if perm
        else ""
    )
    if k == "gallery":
        permission = '<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" android:maxSdkVersion="32"/>'
        for name_suffix in (
            "READ_MEDIA_IMAGES",
            "READ_MEDIA_VIDEO",
            "READ_MEDIA_VISUAL_USER_SELECTED",
        ):
            permission += (
                f'<uses-permission android:name="android.permission.{name_suffix}"/>'
            )
    if k == "camera":
        permission += (
            '<uses-permission android:name="android.permission.RECORD_AUDIO"/>'
        )
    if k == "step":
        permission = (
            '<uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW"/>'
        )
    share = (
        '<intent-filter><action android:name="android.intent.action.SEND"/><category android:name="android.intent.category.DEFAULT"/><data android:mimeType="text/plain"/></intent-filter>'
        if k in ["step", "writer", "notes"]
        else ""
    )
    (d / "AndroidManifest.xml").write_text(
        f"""<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="local.r2.{k}" android:versionCode="3" android:versionName="0.3">
 <uses-sdk android:minSdkVersion="30" android:targetSdkVersion="37"/>{permission}
 <application android:label="{name}" android:icon="@drawable/icon" android:theme="@android:style/Theme.Material.Light.NoActionBar" android:allowBackup="false" android:usesCleartextTraffic="false">
 <activity android:name="r2.{k.capitalize()}" android:exported="true" android:windowSoftInputMode="adjustResize">
 <intent-filter><action android:name="android.intent.action.MAIN"/><category android:name="android.intent.category.LAUNCHER"/></intent-filter>{share}
 </activity></application></manifest>"""
    )
    run(bt / "aapt2", "compile", "--dir", d / "res", "-o", d / "res.zip")
    art = Path("assets") / k
    apk = d / "raw.apk"
    run(
        bt / "aapt2",
        "link",
        "-I",
        jar,
        "--manifest",
        d / "AndroidManifest.xml",
        "-o",
        apk,
        d / "res.zip",
        *(["-A", art] if art.exists() else []),
    )
    names = ["Base", k.capitalize()]
    if k in ["writer", "notes", "step"]:
        names.append("Journal")
    run(
        bt / "d8",
        "--min-api",
        "30",
        "--lib",
        jar,
        "--output",
        d,
        *([zxing] if k == "wallet" else []),
        *[f for f in (classes / "r2").glob("*.class") if f.stem.split("$")[0] in names],
    )
    with ZipFile(apk, "a") as z:
        z.write(d / "classes.dex", "classes.dex")
    run(bt / "zipalign", "-f", "4", apk, d / "aligned.apk")
    target = out / (k + ".apk")
    run(
        bt / "apksigner",
        "sign",
        "--ks",
        key,
        "--ks-pass",
        "pass:android",
        "--v4-signing-enabled",
        "false",
        "--out",
        target,
        d / "aligned.apk",
    )
    run(bt / "apksigner", "verify", target)
    print(name, flush=True)


with concurrent.futures.ThreadPoolExecutor(4) as pool:
    list(pool.map(build, Path("apps.txt").read_text().splitlines()))
