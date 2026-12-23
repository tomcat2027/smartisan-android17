# R2OS 15 · 通知分组、自动隐藏和明暗图标

在 R2OS（emulator-5584，API 37）部署。上版说明见 README-14.md。实验系统使用公开测试签名且关闭了 verity，请勿登录真实账户。报告位于 dist/Smartisan-R2OS-15/index.html。

## 集成位置

第 9 个参数涉及的 NotificationGroupManager 通过原厂工厂按面板快照创建，适配当前用户的通知行与监听器。编译期 Java 声明位于子包，D8 只打入 r2 根包中的 Java 实现，运行时从 classes5 加载原厂分组方法。悬浮提醒与系统分组键保留平台管理。实时增量更新、锁屏分组同步和原厂通知行布局尚未接入。

第 2 和第 3 个参数使用现有宿主实例。controllers.py 把原厂 isLight 和区域遍历接入 LightBarControllerImpl，让宿主处理多个矩形和图标过渡。AutoHideControllerImpl 使用原厂触摸检查、调度和取消方法，沿用一个系统回调和无障碍超时。两栏同时临时显示的事件不含手势方向，panel.py 让首次滑动只显示系统栏，避免底边滑动误开通知中心。原厂 23 参数构造器仍未直接运行。后续优先检查 CommandQueue 回调适配和通知分组的变更事件。

## 增量构建

依赖已有工程的 v14 反汇编、factory、Java 源码及上版构建缓存。将 v15 放入 .work/port/os，在该目录运行。已有产物可直接 bash v15/verify 和 python3 v15/report.py。源码包不含系统镜像、原厂 APK 或签名密钥。

从 v14 升级时，依次用 bash 执行 v15 下的 decode、core、factory-build、build。设置 ANDROID_SERIAL=emulator-5584 后，运行 bash v15/check >v15/check.log 2>&1。deploy 仅接受 v14 的包哈希，执行后会重启。当前已升级，无需重装。新构建在无凭据、1080×2340 的实验机上用 probe/build 构建测试包，test 验证面板与图标，auto 单独测试沉浸模式。两者会卸载各自安装的临时测试包。确认屏幕无私人通知再采集画面。最后运行 bash v15/audit >v15/audit.log、bash v15/verify >v15/verify.log 和 python3 v15/report.py。报告对本次测试机上的通知行数和计时值作了断言。
