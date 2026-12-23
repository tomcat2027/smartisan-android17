# R2OS 06 · Android 17

项目只使用 R2OS（emulator-5584）。从项目根目录双击「打开锤子系统实验版.command」。它是关闭 verity、使用公开测试签名及可写系统层的独立开发机，不适合存放个人凭据、真实账户或其他敏感数据。实测资料见 dist/Smartisan-R2OS-06/index.html。

## 移植范围

- v6/core.py 保留 Android 17 主服务注册，在 SystemUIApplicationImpl 中加入从原厂 SystemUIApplication.startServicesIfNeeded 适配的幂等检查、反射构造、启动、计时与服务数组。只为接入的组件调用这一循环。旧版 Dagger、DumpManager、开机完成分发和系统安全策略仍使用 Android 17 机制。上版 SystemUIService 入口继续使用。
- 原厂 TimeTickHandler、DateTimeController、接收器和回调由 v6/extract 与 clock.py 提取，通知栏采用 SmartisanStatusBarExpandedHeader 的时间、日期、星期和时段更新方法。月份和格式从原厂资源表读取。UIHandler 改用主线程，Android 17 处理时制设置。两个 Java 声明桩只参与编译，运行时从 classes5.dex 加载适配的原厂类。
- 安全认证页沿用系统 Keyguard，PIN 输入指示和删除图标增加原版素材。触控测试仅限无凭据实验机。禁止安全窗口截屏，报告以系统测得的几何位置展示键区。原生确认键、紧急呼叫、图案、复杂密码和生物识别流程保留。未验证生物硬件。
- com.smartisanos.keyguard 包只装入原厂 KeyguardStatusProvider 及适配层。保留签名权限并检查 call 的调用者。使用 BiometricManager 的可用性结果替代厂商指纹与人脸锁定状态组合。它不执行认证。测试时未录入生物信息。
- 主机启动期间 com.android.phone 两次响应超时，此后进程恢复，Provider、计算器、拨号、短信和设置完成验证。没有拨打真实电话。未验证冷启动稳定性和其余应用的全部功能。

## 从本地 05 版构建目录更新

依赖与输入见 README-05.md，需要 05 版已打补丁的 ui17base 和 v5/orig、v5/classes2.dex、v4/qs。将本目录下的 v6 同步至 .work/port/os/v6，在 .work/port/os 下使用原 SDK、JDK 和本地测试密钥。保留 05 的 APK 以便回退。stage 会重启实验机。

```sh
export ANDROID_SERIAL=emulator-5584
bash v6/extract
bash v6/asm
bash v6/build
bash v6/stage
bash v6/providerbuild
bash v6/demo
bash v6/retest
bash v6/verify
```

本次单独授权的临时 PIN 测试不纳入普通更新流程。auth 只用于明确允许更改锁屏设置且无既有凭据的 R2OS。它在退出时清除临时 PIN，核对 CredentialType 为 NONE 再移除临时文件。不要把工作目录或任何测试凭据加入版本库。report.py 使用本地 05 页面样式及 06 已归档文件生成离线对照页。
