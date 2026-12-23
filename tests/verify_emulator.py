from pathlib import Path
import subprocess as sp, re, hashlib, time
import sys

serial = sys.argv[1]


def adb(*args):
    return sp.check_output(["adb", "-s", serial, *args], timeout=32).decode().strip()


d = Path("dist")
with (d / "verification.log").open("w") as log:
    print(
        adb(
            "shell",
            "getprop ro.build.version.sdk; getprop ro.build.version.release; wm size; wm density",
        ),
        file=log,
    )
    for line in Path("apps.txt").read_text().splitlines():
        k = line.split()[0]
        apk = d / (k + ".apk")
        pkg = "local.r2." + k
        component = pkg + "/r2." + k.capitalize()
        print(k, flush=True)
        info = sp.check_output(["aapt", "dump", "badging", apk], text=True)
        assert "targetSdkVersion:'37'" in info and "versionName='0.3'" in info
        sp.run(["apksigner", "verify", apk], check=True)
        sha = hashlib.sha256(apk.read_bytes()).hexdigest()
        base = adb("shell", "pm path " + pkg).split("package:")[1]
        assert adb("shell", "sha256sum " + base).startswith(sha)
        state = adb(
            "shell",
            "am force-stop " + pkg + "; am start -W -f 0x10008000 -n " + component,
        )
        time.sleep(0.55)
        focus = adb("shell", "dumpsys window | grep mCurrentFocus")
        print(pkg + "  " + sha, state, focus, sep="\n", file=log, flush=True)
        assert component in focus and "Status: ok" in state
        adb("shell", "am force-stop " + pkg)
    crash = adb("logcat", "-b", "crash", "-d")
    assert "Process: local.r2." not in crash, crash[:450]
    print("All 17 verified", flush=True)
