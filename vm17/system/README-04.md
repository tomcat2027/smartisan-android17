# R2OS 04 · Android 17

从项目根目录运行「打开锤子系统实验版.command」。仅供隔离的 R2OS userdebug 模拟器调试，已关闭该虚拟机的 verity 并使用 AOSP 测试密钥，勿存放真实账户、凭据或个人资料。离线对照页在 dist/Smartisan-R2OS-04/index.html。

## 本轮集成

- Android 17 SystemUI 承载原厂 SmartisanQSContainer 和兼容视图。顶边左侧进入通知，右侧进入开关，沉浸模式通过临时状态栏入口进入。通知页支持搜索，底部上划收起。时间随系统制式显示，按钮使用原版资源。17 个应用各测了一侧下拉及返回，详见 matrix.log。
- 无密码机的 Cover 使用本地壁纸和退出动画。安全锁仍由 Android Keyguard 处理。NumPadKey 仅替换数字绘制，保留系统点击、无障碍及认证，资源异常时回退。R2Auth 独立副本使用临时 PIN 走通系统解锁，输入通过模拟器按键事件完成，随后清除。安全页防截屏保留。未逐键验证触摸，也未覆盖图案、密码和生物识别。
- 原厂壁纸数据库初始化和资源包已接入。兼容层采用默认黑色机身配置，原全局配置写入改成本地偏好。SystemKit 从 93 条记录里查找 three_horse，用 Android 壁纸管理器应用，加载失败时用内置图。未移植云同步和专有硬件服务。
- 40 个动画资源中 35 个与原版字节一致，5 个修改资源引用。部分过渡仍由 Android Shell 或应用控制。旧版说明及依赖见 README-03.md 和 README-02.md。

## 在已有 03 开发环境中重建

使用 03 版的 SDK、JDK、原始系统包及本机测试签名。将本目录同步至 .work/port/os 并从该目录运行。wp.apk 是原厂 com.smartisanos.wallpaperprovider，另需 com.smartisanos.wallpapers.apk、com.smartisanos.keyguard.apk。使用干净的反汇编目录和与原版一致的 Sys17.apk。overlayinstall 会重新挂载实验机系统分区并重启。

```sh
export ANDROID_SERIAL=emulator-5584
bash v4/prepare
bash kitbuild
python3 overlay.py
bash v4/asm
bash v4/build
bash v4/wallbuild
bash v4/overlayinstall
bash v4/kitdeploy
bash v4/verify
python3 v4/matrix.py
bash v4/demo
```

clone 和 authcheck 仅用于无个人资料的专用 R2Auth 副本，不能在主机上设置测试凭据。authproof.log 附两机 SystemUI 摘要。分发的对照包只包含截图、视频、按键图和验证日志。
