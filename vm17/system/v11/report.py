from pathlib import Path
import re
d=Path('../../../dist/Smartisan-R2OS-11')
head=(d.parent/'Smartisan-R2OS-10/index.html').read_text().split('<main>')[0]
head=re.sub('<title>.*?</title>','<title>坚果 R2 · 系统界面 11</title>',head)
def row(*items):
 return '<section>'+''.join(f'<figure><figcaption>{title}</figcaption><a href="{img}.png"><img src="{img}.png" alt="{title}"></a></figure>' for title,img in items)+'</section>'
html=head+'''<style>
#compare{display:grid;grid-template-columns:repeat(3,1fr);gap:2.5%;margin:1.6rem 0}
#compare figure{position:relative;overflow:hidden;margin:0;border-radius:16px}
#compare img{display:block;width:100%;border-radius:0}
#compare .new{position:absolute;inset:0;clip-path:inset(0 0 0 var(--split,35%))}
#compare figure:after{content:"";position:absolute;left:var(--split,35%);top:0;bottom:0;width:2px;background:white}
input{width:100%;accent-color:#93c8ff}label{display:flex;justify-content:space-between}
</style><main><small>R2OS　/　ANDROID 17　　11</small>
<h1>最近任务、音量和电源菜单</h1>
<p>同一台 R2OS 虚拟机的两版截图。拖动滑块查看改动，左边是 10 版，右边是 11 版。两版都是安卓 17 移植实验，未使用原厂真机截图作基准。</p>
<label for="split"><span>10 版</span><span>11 版</span></label>
<input id="split" type="range" value="35" min="0" max="100" aria-label="两版截图分界" oninput="document.getElementById('compare').style.setProperty('--split',this.value+'%')">
<div id="compare">'''
for key,title in [('recent','最近任务'),('volume','媒体音量'),('power','电源菜单')]:
 html+=f'<figure><img src="old-{key}.png" alt="10 版{title}"><img class="new" src="{key}.png" alt="11 版{title}"></figure>'
html+='''</div><h2>操作录屏</h2><article><video controls playsinline preload="metadata" poster="locked.png" src="system.mp4"></video><div>
<p>上滑解锁，打开计算器。从桌面进入最近任务，横滑后恢复时钟。再用音量键、电源组合键和顶部下拉检查三个系统窗口。</p>
<p><a href="system.mp4">打开视频</a></p>
<p>三种临时凭据均已验证并清除。未录入生物信息，认证过程不录屏。认证验证后调整了音量和电源菜单的绘制时机，已逐一比对两次构建的认证代码。</p></div></article><h2>11 版原图</h2><p>点击截图查看 1080 × 2340 原图。</p>'''
html+=row(('实时模糊背景','recent'),('音量刻度','volume'),('电源与取消按钮','power'))
html+=row(('流量节省开启、旋转锁定','restricted'),('恢复原有设置','switches'),('系统铃声列表','ringtones'))
html+=row(('无密码锁屏','locked'),('桌面','desktop'),('通知中心','shade'))
html+='''<h2>哪些部分已经验证</h2>
<p>原厂旋转锁定和流量节省控制器已在 SystemUI 中注册。两项状态先后开启并恢复，快捷开关页面同步变化。电源菜单已点测取消，不执行关机、重启和紧急呼叫。音量显示使用真实媒体流。</p>
<p>系统目录中保留 5 首，另有 11 首放进 Ringtones。16 首均已核对文件摘要和系统媒体库，默认铃声未更改。未逐首试听。</p>
<p>认证测试用触控输入 PIN 和图案，复杂密码使用系统按键事件。三项均解锁进入桌面并逐项清除。没有采集生物特征。</p>
<p>本次仍使用 Android 17 系统宿主和认证验证器，完整厂商 SystemUI、底层服务和专有硬件接口尚未移植，界面未达到逐像素一致。</p>
<p><a href="verify.log">系统检查</a>　<a href="auth.log">解锁与清除</a>　<a href="parity.log">认证代码核对</a>　<a href="authart.log">认证资源</a>　<a href="policies.log">控制器回调</a>　<a href="after.log">铃声列表</a>　<a href="demo.log">窗口记录</a></p></main></html>'''
for ref in re.findall(r'(?:href|src)="([^"]+)"',html):assert (d/ref).is_file(),ref
(d/'index.html').write_text(html)
