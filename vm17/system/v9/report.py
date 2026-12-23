from pathlib import Path
import re
d=Path('../../../dist/Smartisan-R2OS-09')
head=(d.parent/'Smartisan-R2OS-08/index.html').read_text().split('<main>')[0]
head=re.sub('<title>.*?</title>','<title>坚果 R2 · 系统界面 09</title>',head)
def row(*items):
 return '<section>'+''.join(f'<figure><figcaption>{title}</figcaption><a href="{img}.png"><img src="{img}.png" alt="{title}"></a></figure>' for title,img in items)+'</section>'
html=head+'''<style>article a{margin-right:1em} table{border-collapse:collapse;width:100%}th,td{border-bottom:1px solid #314155;text-align:left;vertical-align:top;padding:14px 10px}th{width:25%;font-weight:500;color:#88caff}summary{cursor:pointer;color:#88caff}details{margin:20px 0}details section{margin-top:20px}</style>
<main><small>R2OS　/　ANDROID 17　　09</small><h1>从锁屏到通知中心</h1>
<p>来自同一台 R2OS 虚拟机的实测截图。点击图片查看 1080 × 2340 原图。</p>'''
html+=row(('无密码锁屏','locked'),('从计算器下拉','notifications'),('快捷开关','switches'))
html+='''<h2>29 秒操作录屏</h2><article><video controls playsinline preload="metadata" poster="locked.png" src="system.mp4"></video><div>
<p>00:00　锁屏短滑回弹，上滑进入桌面</p>
<p>00:05　打开计算器，从顶部下拉</p>
<p>00:12　侧滑移除测试通知，切到开关</p>
<p>00:16　短拉回弹，再收起面板</p>
<p>00:21　桌面右侧下拉直达开关，横滑返回通知</p>
<a href="system.mp4">打开视频</a><a href="demo.log">窗口记录</a></div></article>
<h2>与 08 版对照</h2><p>两组图片均为移植版实测。没有同一场景的原厂逐帧参考，无法据此判定像素完全一致。</p>'''
html+=row(('08 · 锁屏','lockbefore'),('09 · 锁屏','locked'),('09 · 解锁后','desktop'))
html+='''<p>时间与状态栏统一使用系统时制。星期和日期移至右侧。底部快捷键使用原厂正常态和按压态图片，避开三键导航。退出使用原版 200 毫秒上移动画。此页仅用于无密码模式，设有密码时由系统认证。</p>'''
html+=row(('08 · 通知中心','before'),('09 · 通知中心','ready'),('09 · 右侧下拉','right'))
html+='''<p>保留上方状态栏，用原厂素材替换底部文字符号。<a href="remaining.png">滑掉测试通知后</a>仍保留“一步”的常驻提示。<a href="left.png">横滑返回通知页</a>后可上滑收起。</p>
<h2>移植范围与验证</h2>
<table><tr><th>SystemUI 主进程</th><td>在 Android 17 的 SystemUI 进程中运行原厂启动入口和部分服务循环。本轮接入原厂通知渠道创建逻辑和下次闹钟控制器。启动后四个手机通知渠道均存在，闹钟控制器返回当前无闹钟。未测试实际闹钟响铃。</td></tr>
<tr><th>状态栏</th><td>按系统上报等级显示原厂信号素材。异常信号状态沿用 Android 17 绘制。已校验 6 张信号、8 张通知标签和 200 张电量素材。</td></tr>
<tr><th>动画</th><td>框架覆盖包从 71 项增至 91 项，新增最近任务、搜索栏、半透明窗口、壁纸过渡等。已核对安装包及启用状态。各场景能否触发仍受 Android 17 窗口管理器影响。</td></tr>
<tr><th>底层服务</th><td>分词、勿扰测试词新增查询删除、生物识别可用性查询通过。未录入指纹或人脸。本次启动日志中崩溃与无响应事件均为零。</td></tr>
<tr><th>尚未完成</th><td>原版 PhoneStatusBar、通知栈和锁屏认证尚未完整替换。最近任务、音量、电源、铃声、屏幕装饰等仍由 Android 17 运行。未验证原厂硬件服务。</td></tr></table>
<p><a href="final.log">设备校验与服务测试</a>　<a href="motion.log">动画映射</a>　<a href="host.log">Android 17 组件记录</a></p>
<p>本页仅含实验结果。设备使用公开测试签名，已关闭系统完整性校验，请勿登录真实账号。</p></main></html>'''
for item in re.findall(r'(?:src|href|poster)="([^"]+)"',html):
 assert (d/item).stat().st_size>0,item
(d/'index.html').write_text(html)
