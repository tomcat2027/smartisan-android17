#!/bin/bash
set -eu
cd "$(dirname "$0")/.work/port/os"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
export ANDROID_SERIAL=emulator-5584
if ! adb devices |grep -q '^emulator-5584[[:space:]]';then
  bash launch >system-window.log 2>&1 &
  vm=$!
fi
for ((i=0;i<100;i++));do
  if [ -n "${vm:-}" ] && ! kill -0 "$vm" 2>/dev/null;then tail -8 system-window.log;exit 1;fi
  if [ "$(adb shell -n getprop sys.boot_completed 2>/dev/null|tr -d '\r')" = 1 ];then break;fi
  sleep 2
done
adb emu avd name |grep -q R2OS || { echo '5584 端口未连接 R2OS';exit 1; }
test "$(adb shell -n getprop ro.build.version.sdk |tr -d '\r')" = 37
if ! adb shell -n cmd overlay list |grep 'local.r2os'|grep -q '\[x\] local.r2os.shade';then
  echo '正在重新装载 R2OS 系统资源，虚拟机会自动重启。'
  bash systeminstall </dev/null
fi
adb emu power ac on >/dev/null
adb emu sensor set light 500 >/dev/null
adb shell -n input keyevent 224
echo 'R2OS 已启动。锁屏上滑解锁，屏幕右侧的短条可展开一步。'
if [ -n "${vm:-}" ];then wait "$vm";fi
