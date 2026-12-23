# 坚果 R2 系统界面 10 · Android 17

使用根目录「打开锤子系统实验版.command」返回 R2OS。实验机使用公开测试签名、可写系统层并关闭了 verity，请勿登录真实账号。仅支持本项目 API 37、1080 × 2340、440 dpi、端口 5584 的镜像。演示见 dist/Smartisan-R2OS-10/index.html，上一版见 README-09.md。

## 已接入的原版代码和资源

沿用 09 的 SystemUIService、部分启动流程、时间、电池、信号、通知、锁屏和动画。10 增加 RingtonePlayer 音频注册片段和 PowerUI 电量区间判断，保留 17 的回调、阈值及告警。RecentsPsp 的 TaskView 两个缩放方法在 classes5.dex，TaskMotion.java 只用于编译，不打入包。

竖屏最近任务使用 R2 的 84 dp 侧距、26.4 dp 圆角、48 dp 图标和清理按钮，快照由系统提供，按需加载。点击走 startActivityFromRecents，上划请求移除单项，清理多项需再次点击。横屏、锁屏和固定任务时交还平台处理。菜单和音量控件接在现有对话框上。只有识别到三项电源操作时才显示定制菜单。锁屏使用平台验证器，图案背景与原生触点对齐，复杂密码输入框使用原厂九宫格拉伸图片。生物识别未录入。

## 重建

沿用 09 的开发目录 .work/port/os 和 SDK。保留 v9 构建结果、v6/ui10.dex、ui17 和 ui17base。将此目录 v10 的文件同步到 os/v10，按顺序执行 bash v10/extract、bash v10/asm、bash v10/build。首次执行 hooks.py 保存改动前的 smali，请保留 .base 供重复构建。构建与部署分别进行。bash v10/stage 会安装并重启唯一的 R2OS，退回旧界面可用 bash v9/stage。bash v10/verify 检查设备文件与本地 APK、原图、动画和现有服务。演示脚本需要已解锁的桌面，最近使用的应用为计算器和时钟。

独立的 authsuite 会临时更改锁屏凭据，仅限当次另获授权后在无密码实验机运行。不会被构建、启动和演示脚本调用。认证过程中不要停止实验机。凭据清除前的恢复文件仅保留在 os/v10/temporary.lock，禁止归档。

## 范围

Android 17 仍负责进程、窗口、任务、通知、认证和硬件服务，尚未直接运行完整 Android 11 厂商 PhoneStatusBar、RecentsPsp 或厂商 system_server。状态栏、任务背景、音量外围控件、电源排列和锁屏认证仍有差别。未验证真实低电量告警、硬件交互、紧急呼叫及批量清理。

## 铃声

在 .work/port/os/v10/tones 提取了 16 首 R2 音频。此 AVD 的系统可写层只有约 5 MB 可用，已写入 /product/media/audio/ringtones 下的 R2_Banjo、R2_Djembe、R2_JumpNotes、R2_aiDeLaoGong、R2_beiJinJiDeYouXi 五首 OGG。系统选择器沿用 Android 17，默认值仍为 Flutey Phone。系统可写层剩余约 36 KB，不要继续向该层写入大文件。未向共享存储的 Ringtones 目录导入。

本轮认证在修正最近任务恢复接口之前测试。最终版保留同一套认证代码，重启后复核无凭据。最近任务、音量、电源和下拉菜单使用最终版实测，录屏截取前 30 秒。
