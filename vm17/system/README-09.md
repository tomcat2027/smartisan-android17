# R2OS 09 · Android 17

双击项目根目录「打开锤子系统实验版.command」。本轮只使用 R2OS，端口 5584，1080 × 2340，密度 440。对照和视频在 dist/Smartisan-R2OS-09/index.html。上版资料见 README-08.md。实验系统使用公开测试签名和可写系统层，已关闭 verity，请勿登录真实账号。

## 系统进程

沿用 08 的 SystemUIService 入口与原厂启动循环。在 com.android.systemui 内新增 FactorySignals，读取原版 classes10.dex 里的 NotificationChannels 和 NextAlarmControllerImpl，隔离重名类，重定向资源编号及服务基类。原厂四个手机渠道只补缺项，不覆盖用户已有通知偏好。下次闹钟由控制器监听，存在时显示在面板。测试时没有闹钟，已验证初始空回调。

Android 17 继续负责系统进程、通知权限和系统窗口。原版 PhoneStatusBar 依赖 Android 11 厂商接口、旧通知栈和依赖注入，未完整替换。信号绘制使用当前有效等级，飞行模式、无服务、异常和载波切换等特殊状态优先保留系统逻辑。通知页使用原厂按钮及按压态，单条清除只处理可移除的通知，右侧下拉打开开关。锁屏遮罩仅用于无密码模式，认证始终由 Android Keyguard 执行。

## 开发与还原

使用原 08 开发环境 .work/port/os，先同步此目录 v9 的脚本与 Java 文件。SDK 与签名条件同 08。脚本均在 os 目录用 bash 调用。构建依赖此前工作区中的 ui17base、v6 的原始 dex 与资源、v7 钩子、v8 控制器、kit 资源和 71 项动画的 foundation.apk。

1. 运行 v9/asm、v9/build 和 v9/kitbuild。最后一步会在 R2OS 更新锁屏组件。保留原有 kit.apk 作为回退版本。
2. python3 v9/motion.py 生成新的系统动画覆盖包。按名称映射跨版本资源编号，冲突的整数时长写入原厂数值。
3. v9/deploy 只在匹配旧文件摘要的 R2OS 上替换 /product/overlay/R2OSfoundation.apk，临时 adb root，完成后 adb unroot。v9/stage 分阶段更新 SystemUI 并重启。原 08 的回退包为 foundation.apk、kit.apk、v8/ui.apk。
4. v9/demo 需从无密码的测试桌面运行，使用一次性本地通知 r2ui09，录制触控路径。v9/verify 核对签名、设备文件摘要和原包素材，调用分词、勿扰、锁屏状态测试。勿扰探针只写入并立即移除自己的随机测试词。
