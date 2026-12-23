from pathlib import Path
import re
d=Path('../../../dist/Smartisan-R2OS-06')
old=(d.parent/'Smartisan-R2OS-05/index.html').read_text()
s=old[:old.index('<main>')]+'''<main><header><div><small>R2OS　/　06　　ANDROID 17</small><h1>原厂时钟接入<br>系统通知中心</h1><p>原厂日期控制器和时间线程在 Android 17 的 SystemUI 主进程里运行。录屏从计算器下拉进入通知中心，切换快捷开关，随后熄屏、唤醒并回到计算器。</p><p>本次保留系统的 24 小时制。原版截图使用 12 小时制。视频中的短暂黑屏为熄屏过程。</p><a href="system.mp4">单独查看录屏 ↗</a></div><video controls playsinline preload="metadata" poster="notify.png" src="system.mp4"></video></header>
<section><h2>原版与移植版</h2><div id="tabs"></div><p id="note"></p><div class="pair" id="compare"></div></section>
<section><h2>认证页触控区域</h2><p>下面按系统控件树坐标绘制，显示数字键、删除键和确认键的位置。它不是认证页截图。安全窗口继续禁止截屏。</p><div class="pair"><figure><svg viewBox="0 0 1080 1000" style="background:#292d33;width:100%;border-radius:12px">'''
log=(d/'auth.log').read_text()
keys=re.findall(r' (\d+),(\d+)-(\d+),(\d+) #[^ ]+ app:id/(key\d|delete_button|key_enter)\}',log)
assert len(keys)==12
for x,y,r,b,k in keys:
 x,y,r,b=map(int,(x,y,r,b))
 label={'delete_button':'删除','key_enter':'确认'}.get(k,k[-1])
 s+=f'<rect x="{x}" y="{y-480}" width="{r-x}" height="{b-y}" rx="22" fill="#566371"/><text x="{(x+r)//2}" y="{(y+b)//2-455}" font-size="70" text-anchor="middle" fill="white">{label}</text>'
s+='''</svg><figcaption>实测触控范围 · 每键 312 × 198 px</figcaption></figure><div><p>本机模拟触控输入六位临时 PIN 并确认，成功返回桌面。临时 PIN 已清除。系统日志记录了原厂数字键和圆点绘制路径。</p><p>保留 Android 17 的认证流程、确认键及紧急呼叫入口。图案、复杂密码、指纹和人脸的完整原厂界面仍未移植。</p></div></div></section>
<section><h2>运行记录</h2><p>原厂服务启动循环经适配后接入 Android 17。主进程仍使用 Android 17 的应用框架、窗口管理和安全服务。启动期间系统电话进程两次响应超时，随后恢复。应用测试未拨打真实电话。</p><nav>'''
for n,t in [('boot','启动和时间线程'),('auth','临时 PIN 测试'),('provider','锁屏状态查询'),('verify','安装与进程检查'),('retest','应用复测'),('demo','录屏窗口记录')]:
 s+=f'<a href="{n}.log">{t}</a>'
s+='</nav></section>'+old[old.index('<script>'):]
(d/'index.html').write_text(s)
for name in re.findall('(?:href|src|poster)="([\\w.]+)"',s):
 assert (d/name).stat().st_size,name
