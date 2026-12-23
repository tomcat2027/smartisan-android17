from pathlib import Path
import re,shutil
d=Path('../../../dist/Smartisan-R2OS-08')
d.mkdir(exist_ok=True)
for f in 'final power mail fields protocol return edgeopen end shade prompt'.split():
 shutil.copyfile('v8/'+f+'.png',d/(f+'.png'))
for f in 'demo battery verify'.split():
 shutil.copyfile('v8/'+f+'.log',d/(f+'.log'))
import runpy
runpy.run_path("v8/measure.py")
previous=(d.parent/'Smartisan-R2OS-07/index.html').read_text()
head=previous.split('<main>')[0].replace('桌面对照 · 07','桌面与邮件 · 08')
def row(keys):
 return '<section>'+''.join(f'<figure><figcaption>{title}</figcaption><a href="{img}.png"><img src="{img}.png" alt="{title}"></a></figure>' for title,img in keys)+'</section>'
html=head+'''<main><small>SMARTISAN OS　/　ANDROID 17　　08</small><h1>坚果 R2 桌面与原厂邮件</h1>
<p>R2 8.5.3 混合镜像与 Android 17 实验机实测。点击截图可查看 1080 × 2340 原图。</p>'''
html+=row([('R2 参考','reference'),('上版桌面','before'),('本次桌面','final')])
html+='''<p>原厂邮件已回到第二排第三格。沿用浅蓝主题，淡化格子边缘，按下一步把手时才显示反馈。按要求移除欢喜云后，启动器自动紧排，卡包及后续应用前移一格。状态栏仍显示模拟器的实时移动网络，三键导航由 Android 17 提供。</p>
<p>纵向网格线与两侧的灰度差中位数从 35.5 降到 2.5，参考图为 0.5。<a href="grid.txt">测量方法</a></p><h2>原厂邮件 7.1.0</h2>'''
html+=row([('添加账户','mail'),('其他邮箱','fields'),('手动设置','protocol')])
html+='''<p>实测从桌面打开邮件，进入其他邮箱和账户类型选择。已安装 Exchange。未授权日历访问或登录账号，收发邮件和同步仍待验证。旧版邮件可能多次触发<a href="prompt.png">通知权限提示</a>，录制时用返回键收起。</p>
<h2>虚拟机操作录屏</h2><article><video controls playsinline preload="metadata" poster="final.png" src="system.mp4"></video><div>
<p><b>R2OS · Android 17</b><br>打开邮件，查看手动设置，从邮件下拉通知中心，返回桌面后触发右侧一步。</p>
<a href="system.mp4">打开视频</a>　<a href="demo.log">前台窗口记录</a>
<p>此包只含实测结果。实验机使用公开测试签名，已关闭系统完整性校验，请勿在其中使用个人数据或真实账号。</p></div></article>
<h2>系统界面</h2>'''
html+=row([('电量调至 62%','power'),('邮件页下拉','shade'),('展开一步','edgeopen')])
html+='''<p>原厂电量控制器的广播处理已在 SystemUI 中运行。实测电量从 100% 切换到 62% 后恢复。<a href="battery.log">电量日志</a>　<a href="return.png">从邮件返回桌面</a>　<a href="end.png">收起一步</a></p>
<p>校验了七个安装包、200 张电量图片、295 项浅蓝主题纹理，以及原厂邮件与 Exchange 的资源和清单。<a href="verify.log">查看校验日志</a></p>
<p>当前保留 Android 17 的窗口、认证、充电状态和多项系统服务，完整原厂 SystemUI 与底层服务仍未全部移植。</p></main></html>'''
for a in re.findall('(?:href|src|poster)="([^"]+)"',html):
 assert (d/a).stat().st_size>0,a
(d/'index.html').write_text(html)
