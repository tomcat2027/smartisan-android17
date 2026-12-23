# 坚果 R2 系统界面 11 · Android 17

本机用项目根目录「打开锤子系统实验版.command」返回 R2OS。演示与前后对照位于 dist/Smartisan-R2OS-11/index.html。只针对 R2OS、端口 5584、Android 17 API 37、1080 × 2340、440 dpi。实验镜像使用公开测试签名、可写系统层并关闭了 verity，避免登录真实账号。前版历史和环境准备见 README-10.md。

## 进程与服务

沿用 10 的启动入口及系统宿主。将原厂 classes10.dex 的 RotationLockControllerImpl 和 DataSaverControllerImpl 连同接口、回调、内部类放入 classes5.dex 的 r2.nativeui。仅对类名和网络策略监听器父类做版本适配，使用 Android 17 的 NetworkPolicyManager.Listener 提供新接口默认实现。FactorySignals.start 负责启动。Policy 读取旋转锁定和后台数据限制状态，通知快捷开关刷新。原有 Android 17 平台策略和权限继续生效。

最近任务通过 Android 窗口模糊接口处理背景，不支持时使用原版透视布局渐变。调整卡片、按钮位置及翻页速度阈值，应用名保留在无障碍描述。音量按实际音频流显示刻度。中文电源菜单识别三个原生动作后按原厂次序显示关机、重启、取消，紧急呼叫保留在标题栏。其他布局使用平台界面。

锁屏沿用 Android 17 验证器和安全窗口。PIN 背景覆盖原生默认背景，每个视图只加载一次。数字、按压态、图案和复杂密码框继续使用原版资源。未录入生物特征，未对受保护窗口进行截图或逐像素比对。

完整的 Android 11 PhoneStatusBar、厂商 system_server 和硬件依赖仍未移植。音量外围控件、原生调度、系统铃声选择器、锁屏认证逻辑继续使用 Android 17。未测试关机、重启菜单动作、紧急呼叫及批量清理。

## 复现

在 .work/port/os 使用 10 的 SDK 和构建结果。将本目录 v11 文件同步到 os/v11，依次运行 bash v11/asm、bash v11/build 和 bash v11/stage。最后一步分阶段安装并重启 R2OS，退回旧界面可用 bash v10/stage。请保留 v10 的 classes.dex、classes2.dex、factory、assets/r2、tasks.dex、tones 以及旧版源文件。

- bash v11/tones 检查系统目录中 5 首 R2 铃声，向共享 Ringtones 追加另外 11 首。已有同名文件仅校验，哈希不符则中止。bash v11/picker 打开选择器并取消，核对重启后的曲目数和默认值。
- bash v11/policies 只在后台数据不限且已启用自动旋转的 R2OS 上测试，结束时恢复两项设置。
- bash v11/authsuite 会逐项更改实验机凭据，需要单独授权。保持临时文件 v11/temporary.lock 在本机，不得打包。在凭据清除前不要断开设备。不会由构建或演示自动调用。
- bash v11/demo 需要无密码桌面及最近使用的计算器和时钟。bash v11/video 转码并校验视频，bash v11/verify 检查资源、进程、服务和崩溃记录。

本轮在初次验证认证后又修正了音量与电源菜单的首帧绘制。bash v11/checkauth 以 v11/first.apk 和最终 ui.apk 对比三组 dex 与认证类。首版 APK 仅保存在本机开发目录。两次构建之间不重复设置凭据。bash v11/report 使用 dist 中已有的 10 版截图、各项验证生成的日志和 11 版截图制作演示包。
