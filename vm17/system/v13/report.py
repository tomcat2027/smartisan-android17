from pathlib import Path
from html import escape
from zipfile import ZipFile
from hashlib import sha256
import csv,re,shutil
v=Path('v13')
d=Path('../../../dist/Smartisan-R2OS-13')
d.mkdir(exist_ok=True,parents=True)
rows=[x for x in csv.DictReader(open('v12/paths.tsv'),delimiter='\t') if x['status']=='unresolved']
assert len(rows)==21
refs=[x['reference'] for x in rows]
direct={refs.index(x[2:].strip())+1 for x in open(v/'host.tsv') if x.startswith('D\t') and x[2:].strip() in refs}
assert direct=={5,6,7,8,9,10,12,16,17,18,19,20}
notes=['根据请求的状态栏可见性推导全屏','结合导航栏请求和滑动临时显示行为推导沉浸状态','新回调不消费旧 IME 令牌','转接 mShowImeSwitcherButton，未测试多键盘切换']+['R2 国内资源配置 • '+s for s in ['CMCC 关','CT 关','CU 关','CDMA 关','国内版 开','美国版 关']]+['补入 SystemIcon 类型，已验证构造','单卡环境返回 1','缺少高通性能服务','缺少原厂按键回调','缺少窗口管理扩展','保留 DELTA 枚举','虚拟机识别为非 DELTA','已收到服务连接回调','已创建代理','多卡开关返回关','改用 display 包下的单参数转换']
items=''
with open(d/'mapping.tsv','w') as f:
 w=csv.writer(f,delimiter='\t')
 w.writerow(['id','result','note','reference','path'])
 for i,(x,n) in enumerate(zip(rows,notes),1):
  kind='同签名' if i in direct else '待补' if i in (13,14,15) else '调用适配'
  w.writerow([i,kind,n,x['reference'],x['path']])
  items+=f'<details><summary>{i:02}　{kind}　{n}</summary><code>{escape(x["reference"])}</code><p>{escape(x["path"])}</p></details>'
lines=[x for x in (v/'window.log').read_text().splitlines() if re.search('R2Register:|R2WindowTest:',x)]
(d/'windows.log').write_text('\n'.join(lines)+'\n')
states=[]
for line in lines:
 a=dict(re.findall(r'(\w+)=(\w+)',line))
 if 'R2Register:' in line and a.get('display')=='0':
  if 'fullscreen' in a: bars=(a['fullscreen']=='false',a['immersive']=='false')
  if 'vis' in a or 'ime' in a: ime=bool(int(a.get('vis',a.get('ime')))&2)
 if 'step' in a:
  app=tuple(a[k]=='true' for k in ('status','nav','ime'))
  assert int(a['step'])==len(states) and app==(*bars,ime),line
  states.append(app)
assert states==[(1,1,0),(0,1,0),(0,0,0),(1,1,0),(1,1,1),(1,1,0)]
assert 'DONE' in lines[-1]
live=(v/'live.log').read_text()
after=(v/'after.log').read_text()
for s in ['BaseStatusBar.start dispatch display=0','SMS parser Binder connected','SystemIcon construction PASS','phones=1 multi=false','DELTA=false','DOMESTIC=true','converted=102']: assert s in live
for s in ['Status: ok','SmsParseService c:com.android.systemui','ANR or crash events in available buffer: 0']: assert s in after
for file in ['ui.apk','sms/offline.apk']: assert sha256((v/file).read_bytes()).hexdigest() in after
with ZipFile(v/'SmsParser.apk') as src,ZipFile(v/'sms/offline.apk') as dst:
 assert src.read('classes.dex')==dst.read('classes.dex')
for file in ['features.tsv','live.log','after.log']: shutil.copy(v/file,d/file)
table=''.join('<tr><td>'+label+'</td>'+''.join('<td>'+('显示' if b else '隐藏')+'</td>' for b in state)+'</tr>' for label,state in zip(['初始','全屏','沉浸','恢复','唤起键盘','收起键盘'],states))
(d/'index.html').write_text(f"""<!doctype html><html lang=zh-CN><meta charset=utf-8><meta name=viewport content="width=device-width,initial-scale=1"><title>R2OS 13 · 注册接口验证</title>
<style>body{{background:#16181d;color:#e7e9ec;max-width:940px;margin:5vh auto;padding:0 5%;font:16px/1.7 system-ui;overflow-wrap:anywhere}}b,a,code{{color:#8bdcce}}section{{display:flex;gap:5%;align-items:center}}video{{width:31%;border-radius:18px}}article{{flex:1}}table{{width:100%;text-align:left}}td,th,details{{padding:9px 0;border-bottom:1px solid #394049}}summary{{cursor:pointer}}p{{color:#bdc4cd}}@media(max-width:680px){{section{{display:block}}video{{width:70%;margin:0 15%}}}}</style>
<b>R2OS　/　13　　 ANDROID 17　·　API 37</b><h1>状态栏注册结果已接入</h1>
<p>Android 17 负责唯一一次注册与窗口渲染。移入了原厂 BaseStatusBar.start() 的结果分发片段。完整原厂主进程、依赖注入和通知栈仍未独立运行。</p>
<section><video controls muted playsinline src="windows.mp4"></video><article><h2>主屏窗口验证　6 / 6</h2>
<table><tr><th>场景</th><th>状态栏</th><th>导航栏</th><th>键盘</th></tr>{table}</table>
<p>逐步比对应用可见区域与系统回调。沉浸判断仅在本测试的滑动临时显示模式下核对。未验证外接屏和多输入法。录屏采自解析服务隔离前的同一套注册逻辑，未关闭安全窗口保护。</p><a href="windows.log">窗口事件</a>　<a href="windows.mp4">查看录屏</a></article></section>
<h2>启动路径上的 21 项引用</h2><b>12 项同签名　·　6 项调用适配　·　3 项待补</b><p>展开查看符号和调用路径。同签名指安装包中找到对应定义，无法说明所有业务行为一致。调用适配仅覆盖已移入的调用点。</p>{items}
<h2>最终重启检查</h2><p>初版解析服务包名冲突导致短信应用崩溃。改用独立包名并补入执行器依赖后，原厂服务主 DEX 与来源一致，SystemUI 收到 Binder 连接，短信列表启动成功。未读取短信或测试内容解析。该次启动可用日志中无崩溃或 ANR。</p>
<a href="mapping.tsv">依赖表</a>　<a href="features.tsv">配置</a>　<a href="live.log">启动日志</a>　<a href="after.log">服务与包校验</a></html>""")
print('PASS',len(direct),len(states))
