from pathlib import Path
import re,shutil,hashlib,csv,html
v=Path('v15')
d=Path('../../../dist/Smartisan-R2OS-15')
d.mkdir(exist_ok=True,parents=True)
audit=(v/'audit.log').read_text()
live=(v/'live.log').read_text()
pid=re.search('pid=(\\d+)',audit)[1]
assert hashlib.sha256((v/'ui.apk').read_bytes()).hexdigest() in audit and 'buffer: 0' in audit
assert 'fallback' not in live and all(x.split()[2]==pid for x in live.splitlines() if ' R2' in x)
for x in ('auto requested=2250 effective=2250','regions=1 dark=0','regions=1 dark=1','scoped controller reused'):assert x in live,x
assert re.findall(r'group snapshot groups=1 rows=(\d+)',live)[-3:]==['2','4','2']
assert (v/'before.png').read_bytes()==(v/'hidden.png').read_bytes()!=(v/'shown.png').read_bytes()
assert (v/'verify.log').read_text().count('PASS ')==10
assert (v/'check.log').read_text().count('PASS ')==8
for n in ['verify.log','check.log','audit.log','live.log','edges.tsv']:shutil.copy(v/n,d/n)
notes=['原厂区域遍历与判断，Android 17 接收外观回调','系统提供栏模式，原厂判断透明模式','保留平台指纹解锁策略','移入外部触摸判断，未单独实测 350 毫秒分支','仍由平台管理恢复','沿用现有状态栏绑定','仍由平台管理暂停','原厂调度和取消，实测请求 2250 毫秒','原厂工厂构建分组管理器','保留方法，未接入系统转储','查找摘要行，使用适配的数据对象','原厂分组判断','原厂摘要判断','原厂单子项抑制策略','保留方法，面板按快照重建','悬浮通知仍由平台处理','已接原厂分组回调','保留方法，未接锁屏联动','保留系统分组键，不重写']
refs=[r for r in csv.reader(open('v14/members.tsv'),delimiter='\t') if r[0] in ('2','3','9')]
assert len(refs)==len(notes)
rows=''
with open(d/'mapping.tsv','w') as f:
 w=csv.writer(f,delimiter='\t');w.writerow(['slot','reference','integration'])
 for (i,ref,_),note in zip(refs,notes):
  w.writerow([i,ref,note])
  rows+=f'<tr><td>{i}</td><td>{html.escape(ref.split("->")[1].split("(")[0])}</td><td>{note}</td></tr>'
def gallery(pairs):
 parts=[]
 for f,t in pairs:
  n=f+'.png'
  shutil.copy(v/n,d/n)
  parts.append(f'<a href="{n}"><img src="{n}" alt="{t}">{t}</a>')
 return '<section>'+''.join(parts)+'</section>'
(d/'index.html').write_text(f"""<!doctype html><html lang=zh-CN><meta charset=utf-8><meta name=viewport content="width=device-width,initial-scale=1"><title>R2OS 15 · 通知与状态栏</title>
<style>body{{background:#121820;color:#f1f4fa;max-width:930px;margin:5vh auto;padding:0 5%;font:16px/1.8 system-ui;overflow-wrap:anywhere}}a,b{{color:#91dacc}}h2{{margin-top:2em}}section{{display:flex;gap:3%;justify-content:center}}section a{{flex:1;max-width:280px;text-align:center;text-decoration:none}}img{{display:block;width:100%;border-radius:14px;margin-bottom:8px}}table{{width:100%;text-align:left;table-layout:fixed;border-collapse:collapse}}td,th{{padding:9px 4px;border-bottom:1px solid #354455}}p,td{{color:#becbd9}}th:first-child{{width:9%}}@media(max-width:600px){{section,table{{font-size:13px}}}}</style>
<b>R2OS　/　15　　ANDROID 17　·　API 37</b>
<h1>通知分组与状态栏控制</h1>
<p>同一台 R2OS 虚拟机，最终启动后 SystemUI 进程号 {pid}。现有下拉面板使用原厂分组管理器，两个状态栏控制器的部分方法已移入 Android 17 实现。原厂 PhoneStatusBar 的完整构造器和独立主进程仍未启动。</p>
<h2>通知分组</h2><p>测试应用发送两条本地通知及一条摘要。点按标题展开，再点收起。下方还有一步的常驻通知。面板按当前用户的活动通知重建分组，搜索时直接展示匹配子项。</p>
{gallery([('panel','初始折叠'),('expanded','展开两条通知'),('folded','再次收起')])}
<h2>临时系统栏</h2><p>全屏时从底边上滑，未误开通知中心。计时器请求 2250 毫秒，系统无障碍建议值相同。等待三秒后画面与起始截图逐字节相同。两栏一起隐藏时先滑出系统栏，再从顶部下拉。普通应用一次下拉即可。</p>
{gallery([('before','沉浸模式'),('shown','临时显示'),('hidden','等待三秒后')])}
<h2>明暗图标</h2><p>原厂判断和区域遍历接入系统着色器。独立测试覆盖 28 种组合，屏幕实测单区域浅色与深色背景。多区域分屏尚未实测。</p>
{gallery([('light','浅底深色图标'),('dark','深底浅色图标')])}
<h2>构造参数 2、3、9 涉及的 19 项引用</h2>
<p>下表区分运行路径、保留方法和平台职责。独立测试采自修正手势前的构建，手势修正后重新采集以上全部画面和系统日志。测试包已卸载。</p>
<a href="mapping.tsv">引用表</a>　<a href="live.log">系统回调</a>　<a href="audit.log">部署核验</a>　<a href="check.log">独立测试</a>　<a href="verify.log">调用检查</a>　<a href="edges.tsv">DEX 明细</a>
<table><thead><tr><th>位置</th><th>原厂方法</th><th>本轮处理</th></tr></thead><tbody>{rows}</tbody></table></html>""")
