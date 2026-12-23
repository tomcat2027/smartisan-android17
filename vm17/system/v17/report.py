from pathlib import Path
import re,hashlib,shutil
v=Path('v17')
d=Path('../../../dist/Smartisan-R2OS-17')
d.mkdir(parents=True,exist_ok=True)
def read(n):return (v/n).read_text()
a=read('audit.log')
s=read('live.log')
pid=re.search(r'pid=(\d+)',a)[1]
assert hashlib.sha256((v/'ui.apk').read_bytes()).hexdigest() in a and 'buffer: 0' in a
assert 'fallback' not in s and all(line.split()[2]==pid for line in s.splitlines() if ' R2' in line)
assert all(x in s for x in ['window margins','nav getNavigationBarView','nav checkNavBarModes','nav touchAutoDim','heads up sticky','remove entries=','emulator using default renderer priority'])
assert s.count('ninePatch=true')==4
assert read('check.log').count('PASS ')==6 and read('verify.log').count('PASS ')==17
assert 'Success' in read('cleanup.log')
heads=read('heads.log')
assert '5000 ms' in heads and 'PEEK allowed' in heads and 'createRemoveRunnable => remove entry' in heads
for n in ['startup.txt','audit.log','live.log','heads.log','verify.log','edges.tsv','check.log','cleanup.log']:shutil.copy(v/n,d/n)
def gallery(items):
 out=''
 for key,desc in items:
  name=key+'.png'
  shutil.copy(v/name,d/name)
  out+=f'<a href="{name}"><img src="{name}" alt="{desc}">{desc}</a>'
 return '<section>'+out+'</section>'
(d/'index.html').write_text(f"""<!doctype html><html lang=zh-CN><meta charset=utf-8><meta name=viewport content="width=device-width,initial-scale=1"><title>R2OS 17 · 通知与窗口</title>
<style>body{{background:#151b24;color:#f1f4fa;max-width:940px;margin:5vh auto;padding:0 5%;font:16px/1.85 system-ui}}a,b{{color:#96ded2}}p{{color:#c4cfdf}}section{{display:flex;justify-content:center;gap:3%}}section a{{flex:1;max-width:285px;text-align:center;text-decoration:none;font-size:14px}}img{{width:100%;border-radius:12px;display:block;margin-bottom:10px}}h2{{margin-top:2em}}@media(max-width:560px){{section{{overflow:auto;justify-content:start}}section a{{min-width:67%}}}}</style>
<b>R2OS　/　17　　 ANDROID 17　·　API 37</b>
<h1>通知行、悬浮提示与系统栏</h1>
<p>单台 R2OS 实验机，SystemUI 进程号 {pid}。本版继续在 Android 17 的进程中移入原厂逻辑。完整的原厂主进程和窗口树仍未独立启动。</p>
<h2>通知行</h2><p>使用原厂普通、组头、中间、末尾四种九宫格背景，已与原 APK 逐字节核对。移入原厂展开状态及递归清除判断，内容仍用适配布局。下图仅滑走一条本地测试通知，系统常驻项保持不变。</p>
{gallery([('folded','折叠'),('expanded','展开'),('swipe','滑动删除一条')])}
<h2>悬浮通知</h2><p>首次提醒被开机冷却机制抑制。待冷却结束后，系统使用原厂 5000 毫秒基础时长，包含触摸保护的实际显示时间约 5.7 秒。已接入原厂驻留判断分支，外观、通知权限、无障碍和远程回复仍由 Android 17 管理。</p>
{gallery([('alert','测试通知显示'),('expired','自动收起后')])}
<h2>窗口与导航</h2><p>原厂子视图边距计算接入系统窗口，保留顶部安全距离。导航栏视图查询、自动变暗入口和模式检查有运行日志。结束动画和模式过渡只验证了按显示屏查找的调用，动画执行与任务栏回退继续由平台处理。</p>
<h2>启动检查</h2><p>旧版冷启动记录了一次 ANR，主线程当时位于 GPU 优先级查询。新版在模拟器上使用默认渲染优先级，保留真机原路径。此次重启后的可用日志未见 ANR 或崩溃，单次结果不能证明长期稳定性。</p>
<a href="startup.txt">旧版堆栈</a>　<a href="audit.log">安装核验</a>　<a href="live.log">运行记录</a>　<a href="heads.log">悬浮计时</a>　<a href="verify.log">调用与资源</a>　<a href="edges.tsv">DEX 引用</a>　<a href="check.log">类加载</a>　<a href="cleanup.log">测试包清理</a></html>""")
