from pathlib import Path
import re,hashlib,shutil,csv
v=Path('v16')
d=Path('../../../dist/Smartisan-R2OS-16')
d.mkdir(parents=True,exist_ok=True)
a=(v/'audit.log').read_text()
s=(v/'live.log').read_text()
t=(v/'test.log').read_text()
pid=re.search(r'pid=(\d+)',a)[1]
assert hashlib.sha256((v/'ui.apk').read_bytes()).hexdigest() in a and 'buffer: 0' in a
assert 'fallback' not in s and all(line.split()[2]==pid for line in s.splitlines() if ' R2' in line)
assert s.count('snapshot entries=')==1 and s.count('PhoneStatusBar subscribed')==1
assert all(x in s for x in ('disable callback','attached StatusBarComponentImpl to StatusBarWindowView','expand 3','expand 5','collapse'))
events=re.findall(r'(snapshot|add|update|remove) entries=(\d+)',s)
assert any(k=='update' and n==events[i-1][1] for i,(k,n) in enumerate(events))
assert [k for k,n in events].count('remove')==3 and ('add','4') in events
windows=re.findall(r'Window\{(\w+) u0 SmartisanQSContainer',t)
assert len(windows)==7 and len(set(windows))==1 and t.rstrip().endswith('Success')
assert (v/'verify.log').read_text().count('PASS ')==17
for n in ('audit.log','live.log','verify.log','edges.tsv','check2.log','test.log'):shutil.copy(v/n,d/n)
frames=[('start','单条子通知'),('group','新增第二条，自动成组'),('expanded','点按展开'),('updated','同编号更新，保持展开'),('removed','撤回第二条'),('clear','清除测试通知'),('settings','切换快捷设置')]
cards=''
for i,(key,caption) in enumerate(frames,1):
 n=key+'.png';shutil.copy(v/n,d/n)
 cards+=f'<a href="{n}"><img src="{n}" alt="{caption}">{i:02}　{caption}</a>'
with (d/'deps.tsv').open('w') as f:
 w=csv.writer(f,delimiter='\t')
 w.writerow(['slot','parameter','scope'])
 status={'2':'原厂着色判断与区域遍历','3':'原厂计时调度与触摸判断','8':'原厂状态控制器及工厂','9':'面板实例内增量分组','17':'共享宿主队列，原厂面板消息及回调适配','19':'原厂构建器，宿主状态栏窗口'}
 for row in csv.DictReader(open('v14/deps.tsv'),delimiter='\t'):
  w.writerow([row['slot'],row['name'],status.get(row['slot'],'尚未接入原厂构造路径')])
(d/'index.html').write_text(f"""<!doctype html><html lang=zh-CN><meta charset=utf-8><meta name=viewport content="width=device-width,initial-scale=1"><title>R2OS 16 · 状态栏和通知事件</title>
<style>body{{background:#151b24;color:#f4f6fa;max-width:1000px;margin:5vh auto;padding:0 5%;font:16px/1.8 system-ui}}a,b{{color:#8ee2ca}}p{{color:#c3ceda}}section{{display:grid;grid-template-columns:repeat(3,1fr);gap:26px 3%}}section a{{text-decoration:none;font-size:15px}}img{{width:100%;display:block;border-radius:12px;margin-bottom:10px}}@media(max-width:680px){{section{{grid-template-columns:1fr 1fr}}section a{{font-size:13px}}}}h2{{margin-top:2em}}</style>
<b>R2OS　/　16　　 ANDROID 17　·　API 37</b>
<h1>同一窗口中的通知更新</h1>
<p>R2OS 单台虚拟机，SystemUI 进程号 {pid}。测试期间只读取一次初始列表。后续事件更新原厂分组管理器，界面重画通知列表，面板窗口一直保持打开。通知总数包括测试摘要和一步的常驻通知。</p>
<section>{cards}</section>
<h2>已接入的范围</h2>
<p>CommandQueue 使用原厂展开通知、展开设置和收起的消息方法。现有 Android 17 队列负责投递，PhoneStatusBar 通过兼容入口订阅回调，收到面板可用状态。原厂 StatusBarComponent 构建器接入现有窗口，并未创建原厂整套窗口。</p>
<p>SmartisanNotificationListenerService 的新增、更新和移除分支接入原厂分组管理器。独立排名回调和窗口状态变化已检查调用关系，尚未单独触发验证。悬浮通知、远程回复、认证和通知服务注册仍由平台管理。完整原厂主进程尚未独立启动。</p>
<h2>复核记录</h2>
<a href="deps.tsv">23 个构造参数</a>　<a href="live.log">系统回调</a>　<a href="test.log">窗口标识</a>　<a href="audit.log">安装校验</a>　<a href="check2.log">加载检查</a>　<a href="verify.log">17 条调用检查</a>　<a href="edges.tsv">DEX 引用</a></html>""")
