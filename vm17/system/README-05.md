# R2OS 05 · Android 17

本地双击项目根目录的「打开锤子系统实验版.command」。仅用于独立的 R2OS 开发虚拟机，使用 AOSP 公开测试签名及可写系统层，已在该实验机关闭 verity。请勿放入真实账号或个人凭据。前置环境见 README-04.md 及更早版本。

## 范围

- v5/port.py 从原厂 SystemUI classes10.dex 提取 SystemUIService 的 onCreate 与 onBind。启动调用转到 Android 17 SystemUIApplicationImpl 的系统用户服务入口，保留 Android 17 依赖注入、调试和异常处理。两代入口逻辑接近，这一步没有移植整套旧 SystemUIApplication 或旧版状态栏服务。通知中心沿用已移植的原厂 SmartisanQSContainer。
- v5/Grid.java 按原版 easy_password_keyboard.xml 在竖屏重排系统数字键，1080 宽度使用 36 px 外边距、12 px 内间距与 222 px 行高。按键实测 312 × 198。保留原生删除、确认、紧急呼叫及身份校验。小屏和横屏回退。独立 R2Auth 通过模拟触控输入随机临时 PIN 后退出锁屏。安全页禁止截屏，对照页仅展示控件位置。测试结束清除临时 PIN 并关机。
- 防骚扰与离线分词保留原厂 Provider，使用签名权限限定客户端，不申请联网、电话、短信或通讯录权限。防骚扰库已验证三张表与测试关键词的写入、读取和删除。未开启实际拦截。原厂分词引擎只有 ARM32，使用参考机现有 ARM64 BreakIterator 兼容库，分词边界会有差异。
- v5/motion.py 在 04 版基础上生成覆盖包，新增旋转、后台任务、跨用户、语音和梦境动画。71 份资源中 55 份字节相同，16 份重映射了引用或内联原版毫秒值。系统窗口管理、应用或桌面仍可能改用其他动画。

## 在已有 04 版开发目录复现

从项目根目录将 vm17/system/v5 同步到 .work/port/os/v5，在 .work/port/os 下沿用 04 的环境与所有本地构建输入，包括已完成 v4/asm 的 ui17base、v4/classes2.dex、v4/qs、原始 SystemUI 与本机测试密钥。另需参考机原厂 NoDisturb.apk 和 TextParticiple.apk 分别放入 v5/dnd.apk 和 v5/text.apk，以及参考机 /system/lib64/libwordsegment.so 放入 v5。不要把测试密钥和系统包加入代码仓库。

```sh
export ANDROID_SERIAL=emulator-5584
bash v5/asm
python3 v5/motion.py
python3 v5/overlay.py
python3 v5/check.py
bash v5/install
bash v5/verify
bash v5/demo
python3 v5/matrix.py
```

install 将更新服务、挂载实验机系统层、写入动画覆盖包并重新启动。v5/auth 和 v5/touch.py 仅用于独立的无凭据 R2Auth 副本，禁止在个人设备上运行。部署 05 前先在副本使用 v5/stage 复核。安装器会验证 SystemUI 摘要，构建脚本会逐项比较包内四个 DEX。
