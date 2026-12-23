# R2OS 17 · 通知和窗口

仅用于 R2OS（emulator-5584，API 37）。这是使用公开测试签名且关闭 verity 的实验环境，请勿登录真实账户。上版见 README-16.md。报告见 dist/Smartisan-R2OS-17/index.html。

## 范围

原厂 ExpandableNotificationRow 的清除判断与分组字段在 classes5 中运行，父类改用 LinearLayout，编译声明不打包。四种背景来自 R2 SystemUI。第 11 个参数涉及的导航任务通过宿主实例按屏幕调度。状态栏窗口只移入子视图边距逻辑。悬浮通知保留平台窗口，接入原厂驻留条件和时长。原厂 23 参数构造器和完整主进程尚未独立工作。

旧版启动超时的主线程在 SurfaceControl.getGPUContextPriority。base-build 只在 ro.kernel.qemu 为真时跳过可选优先级调整，沿用默认值。后续应继续观察冷启动，优先补入通知内容布局和悬浮通知视图。

## 复核和增量构建

在现有 .work/port/os 下使用 v17，依赖上版缓存及 v12/base。已有实测记录可直接运行 python3 v17/report.py。重建按顺序用 bash 执行 v17 下的 decode、base-build、core、factory-build、build。设置 ANDROID_SERIAL=emulator-5584 后运行 bash v17/check >v17/check.log 2>&1。deploy 仅用于 v16 升级，执行会重启。当前版本已安装。

probe/build 生成本地测试应用。仅在无凭据、无私人通知的 1080×2340 实验机运行 test。查看 folded.png 确认首行是测试组后执行 expand，查看 expanded.png 确认首个子项后执行 swipe。开机通知冷却结束后执行 heads。完成或中断后执行 bash v17/cleanup >v17/cleanup.log 核验包哈希并卸载。执行 bash v17/audit >v17/audit.log、bash v17/verify >v17/verify.log 后生成报告。增量包不含密钥、APK 或系统镜像。
