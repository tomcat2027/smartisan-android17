# R2OS 12 · SystemUI 启动与窗口过渡

在同一台 R2OS 实验机（Android 17、API 37、端口 5584）验证。入口是项目根目录的「打开锤子系统实验版.command」。系统使用公开测试签名并关闭了 verity，不宜登录真实账户。报告和录屏见 dist/Smartisan-R2OS-12/index.html。旧版本说明保留在 README-11.md。

## 原厂入口与实际宿主

原厂 SystemUIService.onCreate 调用 SystemUIApplication.startServicesIfNeeded。SystemUIFactory 通过 config_systemUIServiceComponents 读取 16 个组件，其中一项间接引用 config_systemUIVendorServiceComponent。原厂解析器优先使用 ContextComponentHelper.resolveSystemUI，再尝试构造器。状态栏依赖 BaseStatusBar、旧 Dagger 与通知栈。在 17 版 SystemUIApplicationImpl 系统用户路径中，保留平台 startServicesIfNeeded，随后按原厂清单建立进程内适配计划。只有 NotificationChannels 和 PhoneStatusBar 条目映射到已有 FactorySignals、FactoryTime、FactoryPower，其他服务不启动第二份。首次测试发现系统启动入口调用了两次，最终版缓存计算结果，保留原服务防重入逻辑。

从原厂 framework.jar 与 smartisanos.jar 提取 SystemUiDecoration、Parcelable 创建器及 UIHandler。只去除不适用于普通 APK 的隐藏 API 标记。声明文件 UIHandler.java、SystemUiDecoration.java 只参与 javac，实际实现打入 classes5.dex。通知中心切到原厂主线程调度。状态栏电池沿用 Android 17 提供的前景色，通过原厂对象保存和复制，未接管全系统取色策略。兼容层仅在 SystemUI 内生效，应用类加载器和 system_server 不会自动得到这些类。

窗口动画由 WM Shell TransitionAnimationHelper 的默认属性分支选择。保留显式应用动画、空动画和半透明分支，沿用系统初始化、时长缩放和终止流程。20 个属性复用 16 个已部署的原版资源。命中的 8 个属性在本次选择前后时长相同。日志中的 oldMs 与 newMs 是同次调用的 computeDurationHint，不能代表渲染耗时或整机提升。其他 12 个槽位只有资源与映射检查。录屏来自首次构建，最终版仅修改启动计划缓存，final-runtime.log 与 finalcheck.log 是最终版的独立记录。verify.log 中摘要属于最终版，动画覆盖统计来自首轮 runtime.log。

## 依赖核对口径

Index.java 使用 dexlib2 读取定义、父类、接口与方法体中的方法、字段和类型引用。services.tsv 是与 11 版宿主直接比对的结果，按整个类计数。gaps.tsv 枚举原厂 com.android.systemui 命名空间方法体中的外部平台候选，按目标签名去重。delta.tsv 仅记本轮在宿主新增的直接签名。paths.tsv 从 PhoneStatusBar.start() 沿精确方法引用广度优先追踪。静态路径包括条件分支，不能证明实际执行，未模拟所有虚调用、反射、JNI、权限、Binder 事务与资源解析。并非所有未解析符号都会阻止启动。没有修改锁屏认证逻辑或设置临时密码。

后续先处理 BaseStatusBar.start 读取的 RegisterStatusBarResult 旧字段。Android 17 有 mShowImeSwitcherButton、mRequestedVisibleTypes、mBehavior 和 mTransientBarTypes，需要对比输入法、沉浸模式与临时状态栏的真实回调。不存在可直接替换 mImeToken 的同义字段。继续使用现有系统状态栏注册，避免向系统重复注册旧版 Binder。原版整套主进程与旧 system_server 尚未迁入。

## 复现

使用 11 版开发环境和构建结果，在 .work/port/os 同步此目录 v12 下的源文件。使用 Android Studio JBR、SDK 37、build-tools 36 和现有 ../ 下的 dexlib2 等依赖。导出 ANDROID_SERIAL=emulator-5584。所有命令在 os 目录执行，脚本使用 bash。

1. 运行 bash v12/inventory、bash v12/index、python3 v12/analyze.py。以 11 版 APK 和 17 版实际启动类库为基线。不同系统镜像需要新的 boot 目录，避免混用旧缓存。
2. 运行 bash v12/asm 和 bash v12/build。以完整的 11 版 smali 工作区为起点，首次运行使用 macOS APFS 写时复制。asm 写入独立副本，v11 文件保留。签名后对比全部五个 DEX。
3. 运行 bash v12/finalindex 和 python3 v12/paths.py。部署时 bash v12/stage 分阶段安装并重启，回退用 bash v11/stage。安装操作仅针对该实验机。
4. 在已解锁的测试桌面录制时用 bash v12/test >v12/test.log 2>&1 和 bash v12/switch >v12/switch.log 2>&1。随后用 adb logcat -d -s R2Bridge:I R2Motion:I R2SystemUI:I R2Factory:I R2Boot:I >v12/runtime.log 保存本轮记录。bash v12/video 输出视频。
5. 最终构建启动后用 bash v12/finish >v12/finalcheck.log 2>&1 验证一次性初始化，再执行 bash v12/verify >v12/verify.log 2>&1 和 python3 v12/report.py。本次演示与实测数据已归档，分析后续缺口无需重复运行 UI 测试。
