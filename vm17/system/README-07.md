# R2OS 07 · Android 17

双击项目根目录的「打开锤子系统实验版.command」。仅使用 R2OS，端口 5584，分辨率 1080 × 2340，密度 440。实验机使用公开测试签名及可写系统层，关闭了 verity，不应存储个人凭据和真实账号。测试对照见 dist/Smartisan-R2OS-07/index.html。

## 桌面

依据本地坚果 R2 8.5.3 混合镜像的实测截图 dist/r2-live/home.png。保留 com.smartisanos.launcher、原厂 OpenGL 渲染与翻页，移植浅蓝主题和主题目录。设置 launcher_grid_theme 为 0 以避免缺少透明主题时回退黑色，launcher_mode 为 20，启动器内部单页枚举为 9。仅在这台固定分辨率、三键导航的竖屏模拟器上选择 2160x1080_480dpi 布局，避免开机首次测量未扣除导航栏。时制切到 12 小时，按键采用系统三键导航。日历等组件把厂商包名映射到移植版，保持原始 Activity 名。现有 17 个应用中 13 个位于首页，电话、浏览器、短信和一步放入常驻栏。原版的邮件、欢喜云缺失，启动器会自动填补空格。原有模拟器工具移至后页。原始桌面数据库及偏好已备份在本机工作区，不随报告分发。

## SystemUI 和认证

在 06 版主进程的基础上，通过 KeyguardPatternView、KeyguardPasswordView 和 AuthContainerView 接入原版图案底图、密码输入框以及指纹和人脸图像。系统负责触摸、输入、错误反馈、校验与防截屏。生物识别装饰只在系统实际提供对应传感器和图标控件时加载，保留 Android 状态前景。无生物样本，未实测认证动画。通知面板按 NavigationBars Insets 避开导航栏。仍有 Android 17 原生组件，未整体替换系统框架或厂商硬件服务。

本次授权的一次性图案和密码测试已结束。credential.py 仅用于用户明确允许修改凭据的无锁独立 R2OS，不属于普通启动和部署步骤。每项测试在 finally 中清除随机临时凭据并确认系统为 NONE，临时文件不进入源码和报告。测试时仍保留防截屏。不得将此脚本用于个人设备。

## 电话服务

上次两次超时时主线程均为 Runnable，分别位于运营商配置监听初始化及包管理器通知路径，未发现固定死锁点。optimize 使用 Android 包管理器为 com.android.phone 和 com.android.providers.telephony 执行 speed 编译。未关闭广播、电话服务或响应超时检测。重启实测记录见报告，测试不能排除宿主机负载等因素。

## 开发环境

在 06 版 .work/port/os 工作区保留现有 ui17base、homesrc、v6 和各原始包。将此目录的 v7 同步到工作区，使用前版 SDK、JDK、签名及 ANDROID_SERIAL=emulator-5584。原始主题包位于上级目录的 lightblue.apk 和 com.smartisanos.launcher.themes.apk。v7 下各 shell 文件用 bash 调用。

- theme 和 catalogbuild 重打包两个原厂主题清单。hbuild 重新组装启动器。desk 仅用于首次迁移旧的 12 格布局，需要实验机 adb root，在写入前保留原始文件。不能在已迁移或有用户自定义文件夹的环境反复执行。完成迁移后使用 adb unroot。
- asm、build 和 stage 依次构建及分阶段更新 SystemUI，stage 会自动重启。optimize 应用于更新电话系统包后的实验机。phone 与 verify 检查进程、签名和资源。demo 从桌面开始，要求无锁且 12 小时制、三键导航和布局已就绪。
- 07 脚本只适用于当前虚拟机版本。旧版背景及构建依赖见 README-06.md。
