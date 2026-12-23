#!/bin/bash
set -e
cd "$(dirname "$0")"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
export ANDROID_AVD_HOME="$PWD/.work/port/avds"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
if adb devices | grep -q '^emulator-5578[[:space:]]'; then
  echo '5578 端口已有模拟器在运行，请先查看现有窗口。'
  exit 0
fi
exec emulator -avd R237 -port 5578 -no-snapshot -gpu swiftshader_indirect -no-metrics -no-audio -no-boot-anim -memory 3072 -cores 4
