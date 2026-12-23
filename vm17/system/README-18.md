# R2OS v18 · PhoneStatusBar 与原厂窗口树

基于 [v17](README-17.md) 的 Android 17 ARM64 实验机。仅使用 R2OS（API 37）。两个测试运行在不同进程，目的和结果如下。

| 位置 | 验证结果 | 仍有的限制 |
| --- | --- | --- |
| 实际显示的 Android 17 SystemUI | 下拉通知、右侧开关和系统命令展开三次都挂载到移植的 StatusBarWindowView，关闭后窗口引用均清空。进程号保持一致，检查时事件缓冲区未见崩溃或 ANR | 使用移植的窗口根、布局参数及边距方法，内容仍为 SmartisanQSContainer 和适配网格 |
| 独立 app_process | 原包 PhoneStatusBar 构造成功，原厂 Dagger 根组件与 StatusBarComponent 构建成功。原厂 inflateStatusBarWindow 加载 super_status_bar.xml，离屏布局 1080 × 2340 | 未调用 start()、注册第二个状态栏或向 WindowManager 添加这棵树。没有验证独立主进程启动、渲染和输入 |

## 原厂构造与布局证据

[OemTest.java](v18/OemTest.java) 在构造前检查全部 [23 个参数的运行时类型](v18/bindings.tsv)。第 18、20 项最近任务与分屏为 Optional.empty()。第 12 项 AssistManager 是延迟对象，未触发实例化。第 19 项实际调用了原厂 Provider 并用返回的构建器绑定窗口。DisplayMetrics、状态控制器、PowerManager、分组管理器、广播分发器和配置控制器共六个字段按对象身份复核。

窗口根有 10 个直接子节点，递归计数含根共 123 个节点，含 NotificationPanelView 和 NotificationStackScrollLayout。四个 ViewStub 保持延迟状态。离屏布局通过不能证明像素一致。

[兼容补丁](v18/compat.py) 改接 RemoteViews.InteractionHandler，使用系统用户解锁状态近似旧版仅核心应用判断，仅用于已启动实验机。Smartisan 专有功能机模式视为不可用。独立进程没有系统服务生命周期，未启用旧悬浮工具栏窗口、用户切换、导航模式、刘海、电池、误触识别与统计相关的部分监听。自动填充未接入，时钟文字按像素限制初始字号。[资源映射](v18/resources.py) 按名称重定位开关背景、导航栏尺寸与返回描述。上述调整仅适用于隔离实验，不能把该预览补丁作为常驻服务部署。

## 复核与增量构建

沿用 v17 本地工作目录 .work/port/os 和测试签名环境。需自备匹配的原包、原厂 framework.jar 与 smartisanos.jar、原版和 API 37 的资源索引 orig.res 与 fw17.res、v12 类型索引、v13 原始类、v14 动画类、v17 产物和 Android 17 SDK。将 v18 复制到工作目录。所有命令从该目录执行，指定 ANDROID_SERIAL=emulator-5584。

- 已有日志时仅运行 `python3 v18/verify.py`，核对两条路径的九组断言。原始日志及截图保留在本地。
- 单独验证构造及 XML 时运行 `bash v18/decode` 和 `bash v18/oem-test >v18/oem.log 2>&1`。测试使用临时目录，退出后清除设备上的测试文件，不安装原包。
- 重建托管窗口时依次以 bash 运行 v18/decode、v18/factory-build、v18/build、v18/check，最后一步输出重定向至 v18/check.log。只有仍使用匹配 v17 的专用可恢复实验机才需要运行 v18/deploy，部署会重启。已安装 v18 时跳过。
- 解锁无个人数据的实验机并返回桌面后运行 `bash v18/test` 和 `bash v18/audit >v18/audit.log`。测试会截屏、开合面板。请勿连接日用设备。

## 下一个边界

在受系统管理的进程中恢复前述监听，接通 PhoneStatusBar.start() 的功能检测与 BaseStatusBar.start() 的注册结果。保留唯一状态栏注册，先在现有宿主内验证原厂窗口绑定、通知数据、触摸和关闭，再考虑切换默认服务。构造与静态布局已通过，可直接利用现有日志定位后续差异。
