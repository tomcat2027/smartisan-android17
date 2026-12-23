# R2OS 13 · 状态栏注册兼容

唯一验证目标是 R2OS（emulator-5584，API 37）。这是公开测试签名、已关闭 verity 的实验系统，请勿登录真实账户。上版见 README-12.md。本次报告在 dist/Smartisan-R2OS-13/index.html。

## 已移入的边界

hook.py 从 Android 17 的 CommandQueueInitializer 获取每个屏幕的注册结果，不额外注册 Binder。port.py 抽取 R2 BaseStatusBar.start 第 939–946 行对应的结果分发片段，转接外观、顶层窗口和 IME。保留 PhoneStatusBar 的屏幕过滤和去重，使用 BarState 保存状态。Registration.java 仅供编译，运行时代码由第五个 DEX 提供。Android 17 仍负责窗口、通知栈和输入法令牌。旧依赖注入图与完整 PhoneStatusBar 尚未启动。

上版路径表中 21 个未解引用的处理结果见 mapping.tsv。直接定义按最终 DEX 签名比对，调用适配仅覆盖移入代码。虚拟机未提供高通 BoostFramework 或原厂 IWindowManagerSmtEx 和 ISmtKeyCodeCallback。下一步应先分离 FingerPrintAction 的可选硬件初始化，再接入原厂状态栏控制器，不能将无回调视为支持。

## 复核与构建

这是增量源码与证据包，不含系统镜像、原厂 APK、密钥或构建缓存。将 v13 放在既有 .work/port/os 下，从该目录运行。依赖上版 v12 构建产物、paths.tsv、vendor.tsv、ui17、R2 提取目录 /tmp/smartisan_flash、Android SDK 37、JDK、smali 工具和 ffmpeg。保留本机签名环境。已有构建与日志可单独运行 python3 v13/report.py，不必重启或重测。

按顺序通过 bash 运行 v13 下的 extract、decode、sms/decode、core、factory-build、sms/build、build、index。部署仅针对已配置的实验机，设置 ANDROID_SERIAL=emulator-5584。sms/install 仅在首次部署且独立包不存在时使用，stage 会暂存 SystemUI 更新并重启。待系统启动完成后，在无凭据的实验机运行 bash v13/after >v13/after.log。需要重新采集窗口证据时才运行 probe/build、test、video。最后运行 python3 v13/report.py，检查包哈希、服务主 DEX、引用和窗口状态。

## 已知限制

本轮窗口录屏取自短信服务隔离前的构建。最终重启单独复核注册分发、服务连接及短信列表启动。初次沿用原包名导致短信应用绑定冲突，解析器也缺少执行器。已卸载冲突测试包，补入依赖，使用独立包名、签名校验和调用权限。未授予网络和短信权限，未验证内容解析。未覆盖多屏、多输入法或真机指纹按键。
