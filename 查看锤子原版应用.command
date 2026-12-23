#!/bin/bash
set -eu
cd "$(dirname "$0")"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
export PATH="$ANDROID_HOME/platform-tools:$PATH"
export ANDROID_SERIAL=emulator-5578
if ! adb get-state 2>/dev/null |grep -q '^device$';then
  ./打开锤子安卓17虚拟机.command >.work/port/menu-vm.log 2>&1 &
  adb wait-for-device
fi
until [ "$(adb shell -n getprop sys.boot_completed |tr -d '\r')" = 1 ];do sleep 2;done
test "$(adb shell -n getprop ro.build.version.sdk|tr -d '\r')" = 37
apps=(home settings step phone manager camera calendar recorder calculator clock weather wallet notes files writer browser sms gallery)
titles=(锤子桌面 设置 一步 电话 手机管理 相机 日历 录音机 计算器 时钟 天气 卡包 便签 文件管理器 写作Beta 浏览器 短信 相册)
while true;do
  printf '\n选择要在安卓 17 虚拟机中打开的应用\n'
  for ((i=0;i<${#apps[@]};i++));do printf '%2d  %s\n' "$i" "${titles[i]}";done
  read -r -p '输入编号，按回车退出  ' choice || break
  [ -n "$choice" ] || break
  [[ "$choice" =~ ^([0-9]|1[0-7])$ ]] || continue
  key=${apps[choice]}
  case "$key" in
    home) adb shell -n input keyevent HOME;continue;;
    settings) c=com.r2smart.settings/com.android.settings.Settings;;
    phone) c=com.r2smart.contacts/com.android.contacts.activities.DialtactsActivity;;
    camera) c=com.r2smart.camera2/com.android.camera.CameraLauncher;;
    calendar) c=com.r2smart.calendar/com.android.calendar.AllInOneActivity;;
    gallery) c=com.r2smart.gallery3d/com.android.gallery3d.app.Gallery;;
    browser) c=com.android.browser/.BrowserActivity;;
    *) c=$(awk -v k="$key" '$1==k{print $2}' vm17/acts);;
  esac
  adb shell -n am start -n "$c" || echo '未能打开应用'
done
