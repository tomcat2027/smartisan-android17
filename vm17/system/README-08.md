# R2OS 08 · Android 17

使用项目根目录的「打开锤子系统实验版.command」。本次只使用 R2OS，端口 5584。实验镜像采用公开测试签名，已关闭 verity，不适合存储个人数据或登录真实账号。效果对照在 dist/Smartisan-R2OS-08/index.html。前一版实现见 README-07.md。

## 邮件与 Exchange

本机 8.5.3 固件 system.img 中的 system/app/EmailSmartisan/EmailSmartisan.apk 与 Exchange2.apk 作为输入。保留原包名、清单和原厂资源，加入现有 R2 兼容运行库，使用本地调试签名。Android 17 只接受注册过的内容提供方，邮件 UI 的通知改走邮件已声明的 .notifier。原厂输入框改接应用自带的无障碍兼容库，账户设置页适配浅色状态栏。Exchange 缺少日历读写权限时推迟旧版本日历迁移，保留版本号，下次启动可重试。没有授予权限或绑定账号。未验证服务器授权、收发信、附件和日历同步。欢喜云及其共享组件均未保留。

## 桌面和系统界面

沿用原厂浅蓝纹理包和 OpenGL 翻页。启动器加载 270 × 350 的格子时，从内侧两像素处采样以淡化深色接缝。原厂数据库自动紧排，邮件在第二排第三格，欢喜云位置由后续应用填补。一步沿用当前兼容侧栏，右缘中部保留 10 × 76 dp 点击区，按下显示反馈，松手展开。

原厂 SystemUIApplication 的服务初始化循环新增 FactoryPower。提取 R2 SmartisanBatteryController.onReceive 中电量、供电、充电和满电分支，交给 Android 17 状态栏显示。电池图像从原包按电量和省电模式加载，系统仍管理充电状态、无障碍、权限和生命周期。此适配依赖当前 API 37 镜像的视图结构。未整体替换 Android SystemUI、系统框架和硬件服务。

## 开发重建

在原 07 版 .work/port/os 环境同步本目录 v8 脚本，使用前版 SDK、JDK、签名，ANDROID_SERIAL 为 emulator-5584。以下 shell 脚本均用 bash 执行。

1. 将原厂 EmailSmartisan.apk 和 Exchange2.apk 放入 v8。依次执行 v8/app exchange 和 v8/app mail。需要上级目录的 classes2 至 classes5、assets/r2.apk 和 smali 工具。
2. v8/edge 与 v8/hbuild 分别更新一步和启动器。v8/desk 仅用于本实验机从 07 版新增邮件后的首次排序，限定原始 30 条无文件夹记录并备份原数据库。需要临时 adb root，完成后 adb unroot。已有自定义桌面不要重复执行。
3. v8/asm、v8/build、v8/stage 依次重组、签名和分阶段安装 SystemUI。stage 将重启实验机。v8/verify 校验七个安装包和资源，v8/battery 短暂模拟电量后恢复，v8/demo 录制操作。测试脚本只适用于当前无个人数据、无账号的实验环境。
