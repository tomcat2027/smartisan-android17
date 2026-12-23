# R2OS 03 · Android 17 SystemUI

本地启动入口为项目根目录「打开锤子系统实验版.command」。R2OS 是独立的 API 37 userdebug 虚拟机，端口 5584，使用可写系统层，关闭了该机 verity，采用公开的 AOSP 测试签名。只用于开发调试，不放入真实账号或敏感数据。启动器不启用电脑麦克风。

## 实现与边界

- Android 17 SystemUI 保留系统服务契约、用户认证与系统窗口权限。由 StatusBarWindowView 处理全局下拉，沉浸式界面还接收状态栏临时显示事件。注册原生 NotificationListener 后直接取当前用户通知，窗口类型为 STATUS_BAR_SUB_PANEL。普通应用顶部右侧约三分之一打开开关页，其余打开通知页，全屏临时状态栏入口默认打开通知页。底部上划关闭。
- 原版 com.android.systemui.qs.SmartisanQSContainer 来自锤子 SystemUI 的 classes10.dex。保留布局测量、展开和监听逻辑，将旧 QSPanel 替换为本地兼容视图，移除无法调用的旧版宿主、面板关联和展开位移接口。原厂图标和按钮背景直接打入目标 SystemUI。Panel.head 与 panelgen.py 组合 Center.java 生成进程内实现，SmartisanQSContainer.java 只用于编译，实际运行的是经适配的原厂类。
- 桌面下滑和快捷磁贴保留第二版的应用入口。系统顶边直接在 SystemUI 内显示。由于 SystemUI 是常驻进程，更新使用与这台 AVD 一致的 AOSP 测试证书和 staged 安装，复核安装包摘要与实际窗口归属。原厂完整进程及所有厂商服务尚未移植。
- 系统熄屏事件在无安全凭据的实验机中启动 Cover。解锁通过 KeyguardManager，未接管密码或生物认证。冷启动、配置安全凭据、通话等特殊系统场景仍可能显示原生锁屏。
- Extensions.java 仅初始化原厂本地动作规则。四个签名权限保护的提供器对应桌面、用户配置、应用配置与动作映射。实测返回原厂日历图标、配置记录数和 wheel_to_touch 规则。规则读取成功不代表已实现桌面模式的全部输入事件。未开启厂商推送、同步与全局监控。
- 录像以 MediaRecorder MIC 采集单声道 48 kHz AAC。普通 launch 移除了 -no-audio，若没有接入任何音源仍会录到静音。v3/simboot 仅在测试时启用虚拟麦克风测试音。测试音音量很高，请优先使用降音量预览。录音未使用宿主麦克风。

## 构建与测试

第二版依赖和本地 SDK 环境见 README-02.md。保留本机已有 .work/port/os 中的 Sys17.apk、原厂 APK、v3 目录、smali 工具、kit 资源以及 aosp 下与实验机匹配的测试证书和测试密钥。密钥不随项目和演示包分发。此构建仅适配当前系统镜像。首次安装需先按前版准备应用和资源。

以下从仓库根目录开始。设置 SDK 环境后执行。日常启动不需要重建。

```bash
set -e
export ANDROID_SERIAL=emulator-5584
mkdir -p .work/port/os/v3
cp vm17/system/{Capture.java,Extensions.java,expandbuild,launch} .work/port/os/
cp vm17/system/v3/* .work/port/os/v3/
cd .work/port/os
bash camera
bash expandbuild
bash v3/prepare
bash v3/assemble
adb reboot
bash v3/bootcheck
bash v3/verify
```

更新申请成功后必须使用 adb reboot 并等待暂存安装完成，切勿直接终止模拟器。曾遇到冷关机导致暂存包损坏，已用同一已签名构建恢复并验证安装结果。系统默认启动使用普通音频模式。需要单独复现测试音时，在实验机已退出时运行 bash v3/simboot，再在同一目录另一个终端执行 bash v3/bootcheck。确认相机弹窗已经由使用者处理后，可运行 bash v3/recordmic。v3/verify 使用本地 mic.mp4 作为媒体校验样本。

在已解锁、1080 × 2340 的 R2OS 上，python3 v3/matrix.py 检查 17 个应用的顶部下拉和收回，bash v3/full 检查全屏相册，bash v3/locks 检查三款应用熄屏再唤醒。bash v3/demo 录制跨应用演示。完整结果在 dist/Smartisan-R2OS-03。
