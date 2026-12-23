# R2OS v17 · 通知行、悬浮通知与系统栏

沿用 [v16](README-16.md) 的事件流和窗口组件。Android 17 继续托管 SystemUI。原厂 PhoneStatusBar 的完整构造与整个窗口树仍有依赖缺口。

- [row.py](v17/row.py) 从本地原版 DEX 提取通知行展开与递归清除逻辑，按通知分组选择四种九宫格背景。内容排版仍由适配层提供。
- [hooks.py](v17/hooks.py) 适配窗口边距、导航栏控制器与悬浮通知驻留判断。[base-build](v17/base-build) 在模拟器上沿用默认渲染优先级。
- 本地 API 37 实验记录中，[check](v17/check) 的 6 项加载检查和 [verify](v17/verify) 的 13 项调用关系、4 项资源字节比对通过。上述检查不能证明完整原厂 SystemUI 已独立运行或界面逐像素一致。

## 增量构建条件

脚本按本地 macOS 工作目录编写。将 vm17/system 下的版本目录复制到独立的 .work/port/os 工作区，从该目录执行。需要自行准备 Android 17 SDK、smali 和 baksmali 依赖、匹配的 Sys17.apk、原厂 com.android.systemui.apk、实验系统签名材料及前序构建产物。主要依赖包括 v6/ui10.dex、v12/base 与 assets、v13/sms/offline.apk、v16 的 ui、factory、DEX 和生成的 Java 文件。仓库不提供这些本地输入。

在前序工程已经构建完成时依次运行 bash v17/decode、bash v17/base-build、bash v17/core、bash v17/factory-build、bash v17/build。先运行 bash v17/verify 做离线核对。设备检查绑定 R2OS 和 ANDROID_SERIAL=emulator-5584，bash v17/check 的输出需保存在 v17/check.log。

[deploy](v17/deploy) 会核对上一版 APK 和检查记录，随后暂存安装并重启。仅限有恢复快照的专用实验机。测试脚本会发出测试通知、模拟划动并截屏，使用前应确保设备内没有个人信息。报告生成逻辑见 [report.py](v17/report.py)。
