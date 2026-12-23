from pathlib import Path
import re
d=Path('../../../dist/Smartisan-R2OS-10')
head=(d.parent/'Smartisan-R2OS-09/index.html').read_text().split('<main>')[0]
head=re.sub('<title>.*?</title>','<title>坚果 R2 · 系统界面 10</title>',head)
def row(*items):
 return '<section>'+''.join(f'<figure><figcaption>{title}</figcaption><a href="{img}.png"><img src="{img}.png" alt="{title}"></a></figure>' for title,img in items)+'</section>'
html=head+'''<main><small>R2OS　/　ANDROID 17　　10</small>
<h1>从计算器切回时钟</h1>
<p>同一台 R2OS 实验机，1080 × 2340，440 dpi。点击任一截图查看原始分辨率。当前版本沿用 Android 17 的系统进程，接入 R2 原厂代码片段与资源。</p>'''
html+=row(('最近任务 · 计算器','recent'),('横向滑动 · 时钟','second'),('电源菜单','power'))
html+='''<h2>30 秒操作录屏</h2><article><video controls playsinline preload="metadata" poster="locked.png" src="system.mp4"></video><div>
<p>00:00　无密码锁屏上滑，进入桌面</p>
<p>00:05　打开计算器并返回</p>
<p>00:10　滑动最近任务，恢复时钟</p>
<p>00:18　音量条和电源菜单</p>
<p>00:26　下拉通知中心，再回桌面</p>
<p><a href="system.mp4">打开视频</a></p></div></article>'''
html+=row(('媒体音量 · 5 格','volume'),('系统选择器 · 列表底部','ringtones'),('通知中心','shade'))
html+='''<h2>锁屏认证</h2><p>本轮 PIN、图案、复杂密码各解锁一次，每次清除后均确认无凭据。PIN 和图案使用模拟触控，复杂密码使用系统输入事件。未录入生物特征。仅展示无密码锁屏，认证窗口保留防截屏。</p>'''
html+=row(('无密码锁屏','locked'),('原厂桌面','desktop'))
html+='''<h2>验证范围</h2>
<p>最近任务使用原厂缩放函数、卡片尺寸和清理图标。修复设备重启后只能看到卡片、无法恢复时钟的问题。音量从 5 调至 6 再还原。电源菜单只测试打开和取消。未执行清空任务、关机、重启或紧急呼叫。</p>
<p>本次新增的 61 张资源与原包字节一致，不能据此判定界面逐像素一致。系统音频服务已注册，5 首原厂铃声进入系统目录，默认铃声保持不变。剩余 11 首仍在本地。选择器、外围音量控件、认证和任务管理仍由 Android 17 支持。完整厂商 SystemUI 和底层服务尚未移植完成。</p>
<p><a href="verify.log">系统检查</a>　<a href="auth.log">认证与清除</a>　<a href="levels.log">音量变化</a>　<a href="catalog.log">铃声目录</a>　<a href="demo.log">窗口切换</a></p></main></html>'''
(d/'index.html').write_text(html)
for ref in re.findall(r'(?:href|src)="([^"]+)"',html):assert (d/ref).is_file(),ref
