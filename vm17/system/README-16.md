# R2OS 16 · 系统队列、窗口组件与通知事件

在 R2OS 单台实验机（emulator-5584，API 37）部署。上版说明见 README-15.md。沿用公开测试签名与关闭 verity 的实验环境，请勿登录真实账户。验证资料位于 dist/Smartisan-R2OS-16/index.html。

## 运行边界

PhoneStatusBar 的第 17 个参数通过共享 CommandQueue 适配，宿主 addCallback 已经回放初始禁用状态，旧 addCallbacks 只转发一次。接入了原厂 disable 和 setWindowState 的显示过滤和状态字段。原厂面板消息方法移入宿主，主屏解锁且允许展开时转到 Smartisan 面板，收起命令继续通知宿主。第 19 个参数由现有精简根组件提供原厂 Builder，使用已挂载的 Android 17 窗口替代旧窗口类型。原组件为标记接口，构建成功不代表原厂全部视图已移入。

面板打开时取得初始列表，后续通过系统通知插件过滤后的回调更新同一个分组管理器。Events.java 仅供编译，实际分发代码由 port.py 从原厂监听器的子通知启用分支提取。保留平台的远程输入、悬浮通知与系统监听服务。48 毫秒内合并重绘，当前仍重建列表视图。独立排名更新和窗口状态变化只验证了 DEX 引用。完整 23 参数构造器和原厂进程未独立运行。后续应接入原厂通知行和导航栏控制器，先验证独立窗口状态回调。

## 增量工程

依赖现有 v15 解码和构建缓存、v14 的参数表及上版工具。在 .work/port/os 下依次用 bash 运行 v16 内的 decode、core、factory-build、build。指定 ANDROID_SERIAL=emulator-5584。新构建用 bash v16/check >v16/check2.log 2>&1 做独立加载检查，通过后可从 v15 执行 deploy。部署会重启，已安装版本不需要再次部署。

测试限无凭据、无私人通知的本项目 1080×2340 虚拟机。先运行 bash v16/probe/build，再运行 bash v16/test >v16/test.log 2>&1。测试使用固定坐标展开首组，结束即卸载临时测试包。运行 bash v16/audit >v16/audit.log、bash v16/verify >v16/verify.log、python3 v16/report.py 汇总证据。已有记录仅需最后一步。资料包不含密钥、原厂二进制及镜像。
