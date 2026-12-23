# R2OS 14 · 原厂状态控制器与 Dagger

在单台 R2OS（API 37、emulator-5584）部署，沿用第 13 版的注册与独立解析服务。上版说明见 README-13.md。实验系统使用公开测试签名且关闭了 verity，请勿登录真实账户。

## 实际范围

从原厂 DaggerSystemUIRootComponent 中抽取两个 Provider 的初始化，保留 UiEventLogger、原厂 Factory、DoubleCheck、状态控制器及其监听器实现。按显示实例隔离作用域，移至独立命名空间避免类冲突。PhoneStatusBar.java 与 Registration.java 只用于编译，运行时 smali 由 port.py 生成。原厂 PhoneStatusBar 的 23 参数构造器未整体运行，只移入第 8 个参数对应的赋值和完整 topAppWindowChanged 方法。锁屏与通知栏的状态从 Android 17 在释放监听器锁后单向送入控制器。旧按键硬件初始化未进入该分支，平台继续负责认证。

独立 app_process 测试仅加载控制器分支，没有启动第二个 SystemUI 服务。首次测试因动画类缺失退出。补入原厂 TweenInterpolator 一组 24 个类后通过。最终启动证据与独立测试分开保存。尚未移入原厂完整通知栈、窗口和全部 Dagger 组件。后续从 deps.tsv 和 members.tsv 中的通知分组、自动隐藏、明暗图标三组开始，不应将同名类直接注入旧构造器。

## 复核与构建

这是依赖现有工程的增量源码。将 v14 放入 .work/port/os，从该目录运行，保留 v12 索引、v13 的 ui、factory、原始反汇编、已签名解析服务和既有构建环境。无需重启即可复核已有产物。运行 bash v14/index、bash v14/verify、python3 v14/scan.py 和 python3 v14/report.py。

重建按顺序通过 bash 执行 v14 下的 decode、tween、core、factory-build、build。设置 ANDROID_SERIAL=emulator-5584，仅在有新构建时执行 bash v14/check >v14/check2.log 2>&1。部署脚本 deploy 仅用于从匹配的第 13 版升级，会重启系统。当前已升级，无需重新执行。启动后正常返回桌面，再执行 bash v14/audit >v14/audit.log 并将系统桌面截屏保存到 v14/screen.png，最后运行复核流程。资料包不含密钥、原厂二进制或系统镜像。
