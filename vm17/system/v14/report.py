from pathlib import Path
from hashlib import sha256
import csv,shutil,html,re
v=Path('v14')
d=Path('../../../dist/Smartisan-R2OS-14')
d.mkdir(parents=True,exist_ok=True)
audit=(v/'audit.log').read_text()
live=(v/'live.log').read_text()
pid=re.search('pid=(\\d+)',audit)[1]
assert sha256((v/'ui.apk').read_bytes()).hexdigest() in audit and 'buffer: 0' in audit
assert 'fallback' not in live and all(x.split()[2]==pid for x in live.splitlines() if ' R2' in x)
for x in ('scoped controller reused','onStateChanged display=0 state=1','onStateChanged display=0 state=0','immersive=true','immersive=false','SMS parser Binder connected'):assert x in live,x
assert (v/'check2.log').read_text().count('PASS ')==8
assert (v/'verify.log').read_text().count('PASS ')==7
for n in ['screen.png','audit.log','live.log','check2.log','verify.log','deps.tsv','members.tsv','edges.tsv']:shutil.copy(v/n,d/n)
rows=list(csv.DictReader(open(v/'deps.tsv'),delimiter='\t'))
assert len(rows)==23
data=''
for row in rows:
 i=row['slot']
 label='已接入原厂状态分支' if i=='8' else ('找到同名类型' if row['original_type_found']=='True' else '未找到同名类型')
 pair=row['direct_exact']+' / '+row['direct_total'] if row['direct_total']!='0' else '—'
 data+=f'<tr><td>{i}</td><td>{row["name"]}<small>{html.escape(row["signature"])}</small></td><td>{label}</td><td>{pair}</td></tr>'
(d/'index.html').write_text(f"""<!doctype html><html lang=zh-CN><meta charset=utf-8><meta name=viewport content="width=device-width,initial-scale=1"><title>R2OS 14 · 原厂状态控制器</title>
<style>body{{background:#14181d;color:#eef2f6;max-width:1040px;margin:5vh auto;padding:0 5%;font:16px/1.75 system-ui;overflow-wrap:anywhere}}b,a,tr:nth-child(8){{color:#83e0c4}}section{{display:flex;gap:6%;align-items:center}}img{{width:100%;border-radius:16px}}section>a{{width:27%}}article{{flex:1}}table{{width:100%;text-align:left;border-collapse:collapse}}td,th{{padding:10px 6px;border-bottom:1px solid #3a4352}}p,small{{color:#bcc8d6}}small{{display:block;font:12px/1.5 monospace}}@media(max-width:740px){{section{{display:block}}img{{width:58%;margin:0 21%}}table{{font-size:13px;table-layout:fixed}}th:first-child{{width:6%}}th:nth-child(2){{width:46%}}}}</style>
<b>R2OS　/　14　　 ANDROID 17 · API 37</b>
<h1>原厂状态控制器已收到系统回调</h1>
<section><a href="screen.png"><img src="screen.png" alt="重启后返回锤子桌面"></a><article>
<h2>单台 R2OS · SystemUI PID {pid}</h2>
<p>左图为虚拟机重启后的桌面。Android 17 继续管理窗口、通知与认证。已接入原厂状态控制器及相关 Dagger 工厂，完整原厂 SystemUI 尚未独立启动。</p>
<b>启动与状态变化</b><p>每个显示实例由原厂 DoubleCheck 缓存控制器。原厂 PhoneStatusBar.topAppWindowChanged 完整方法通过状态控制器通知监听器。系统进程实测锁屏、退出锁屏和沉浸状态变化，未出现回退。重启后的事件缓冲区未见崩溃或 ANR。</p>
<b>独立测试进程 · 8 项通过</b><p>首次测试因缺失 TweenInterpolator 退出，补入原厂插值器及内部类后通过。覆盖显示编号过滤、去重、独立实例以及三种状态。第二显示编号和锁屏下展开通知由测试程序输入，未连接第二块屏幕。</p>
<a href="live.log">系统日志</a>　<a href="audit.log">安装校验</a>　<a href="check2.log">独立测试</a>　<a href="verify.log">DEX 检查</a></article></section>
<h2>指纹按键与初始化</h2><p>本次移入的路径不包含 FingerPrintAction 初始化。未移植高通性能服务与两个厂商按键接口，未修改 Android 认证及安全窗口策略。动画插值类已可加载，未验证全局动画视觉一致性。</p>
<h2>PhoneStatusBar 构造参数</h2><p>仅第 8 项通过精简构造器接入。下表按原始命名空间比较 PhoneStatusBar 和 BaseStatusBar 直接引用与主机 DEX、启动类库中的定义。第 8 项已在 r2.oem 命名空间验证。破折号表示未检出该类型的直接成员引用。此表不追踪继承和间接调用，同名类型也不保证兼容。</p>
<a href="deps.tsv">23 项参数</a>　<a href="members.tsv">原始签名对照</a>　<a href="edges.tsv">最终 DEX 引用</a>
<table><thead><tr><th>位</th><th>参数与类型</th><th>检查结果</th><th>原名匹配</th></tr></thead><tbody>{data}</tbody></table></html>""")
