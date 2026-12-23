# R2OS 02 · Android 17 实验机

双击项目根目录的「打开锤子系统实验版.command」。从锤子桌面图标区域向下划打开通知中心。底部切换通知和开关，从底部上划关闭。顶边下拉保留 Android 17 的系统面板。回到桌面后按电源键关屏再唤醒，可看到三匹马锁屏，上滑由系统处理解锁。只对无安全凭据的桌面熄屏场景启用 Cover。冷启动及其他应用熄屏可能看到系统原生锁屏。

所有操作只针对本机预先配置的 R2OS 调试克隆 emulator-5584。实验机采用可写系统层并已关闭 verity。系统组件会获得该虚拟机的通知使用权，用于实时显示本机通知，未添加联网权限。可在系统通知使用权页面关闭。不可用于存放敏感信息。

## 本地构建

本目录依赖现有 .work/port/os 原厂资源与前一阶段的本地应用构建目录。未附带 ROM、原厂 APK 或密钥。home.apk 是加入下滑手势前的移植版 Launcher，expandService.apk 为原厂扩展服务。android.apk、com.android.systemui.apk、com.smartisanos.keyguard.apk、com.smartisanos.wallpapers.apk、fileService.apk 和 bootanimation.zip 来自原机。fw17.apk 是目标系统 framework-res.apk。

从仓库根目录运行。前四行只配置环境，第五行开始复制维护的脚本。只做校验时执行到 checkresources.py 即可。

```bash
export ANDROID_HOME="$HOME/Library/Android/sdk" ANDROID_SERIAL=emulator-5584
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$ANDROID_HOME/build-tools/36.0.0:$PATH"
set -e
cp vm17/system/{*.java,*.py,camera,configure,filebuild,filespatch,kitbuild,launch,recordcamera,recordos,settingsfix,systeminstall,verify,tour,testcapture,homebuild,expandbuild,install2} .work/port/os/
cd .work/port/os
bash verify
python3 checkresources.py
```

下面的命令会重新安装调试包、设置通知监听与锁屏壁纸、修改快捷开关顺序并重启克隆。configure 仅用于首次屏保配置，应在 install2 前执行。已有实验机日常使用无需重建。

```bash
aapt2 dump resources android.apk >orig.res
aapt2 dump resources fw17.apk >fw17.res
python3 overlay.py
python3 checkresources.py
bash camera
bash settingsfix
bash filebuild
bash expandbuild
bash homebuild
bash install2
bash systeminstall
adb unroot
adb wait-for-device
bash verify
```

## 复测

- 在已解锁的实验机上运行 bash tour。手势按 1080 × 2340、440 dpi 布置。检查 Cover、Center、自动旋转和系统 Wi-Fi 页。
- 仅在已自行处理相机联网提示并处于拍照页时运行 bash testcapture。此脚本会在模拟器中拍照和录像，下载 DCIM/Camera 目录。输出为 JPEG 和无音轨 H.264 MP4。拍照读取下一帧完整 YUV 数据，录像使用经过降采样的画面。相机界面已精简为拍照和录像两种模式。
- 查看 dist/Smartisan-R2OS-02/index.html 和 verification.txt。系统 APK、原始资源逐文件核对、实际媒体信息及本轮截屏均有记录。Android 系统进程、凭据验证、窗口管理以及原厂硬件服务仍有差异。原厂扩展服务只注册桌面调用与用户配置提供器，未启用推送、账号同步或全局监控。
