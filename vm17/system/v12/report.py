from pathlib import Path
import csv,html,shutil,zipfile,re
p=Path('v12')
d=Path('../../../dist/Smartisan-R2OS-12')
d.mkdir(exist_ok=True)
def data(f):return list(csv.reader((p/f).open(),delimiter='\t'))[1:]
def table(headers,rows):
 def cells(r,tag):return '<tr>'+''.join(f'<{tag}>{html.escape(str(v))}</{tag}>' for v in r)+'</tr>'
 return '<div class="scroll"><table><thead>'+cells(headers,'th')+'</thead><tbody>'+''.join(cells(r,'td') for r in rows)+'</tbody></table></div>'
services=data('services.tsv')
gaps=data('gaps.tsv')
motion=data('motion.tsv')
paths=data('paths.tsv')
assert len(services)==19 and len(paths)==21 and len(gaps)==548 and len(data('delta.tsv'))==14
assert 'single bridge initialization PASS' in (p/'finalcheck.log').read_text()
assert all(r[3]=='True' for r in motion)
head='''<!doctype html><html lang="zh-CN"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>R2OS 12 · 系统依赖与动画</title>
<style>body{margin:auto;background:#121820;color:#e5edf8;font:16px/1.8 system-ui;max-width:1060px;padding:5vw}small,a,th{color:#98cff9}h1{font-size:clamp(28px,4vw,48px);line-height:1.2}h2{border-top:1px solid #374459;padding-top:26px;margin-top:46px}.scroll{overflow:auto}table{border-collapse:collapse;width:100%;font:14px/1.6 ui-monospace,monospace}th,td{text-align:left;white-space:nowrap;padding:8px 13px;border-bottom:1px solid #304155}tbody tr:hover{background:#213247}video{width:min(100%,300px);border-radius:14px}section{display:flex;gap:3%;flex-wrap:wrap}article{flex:1;min-width:225px}code{color:#acccec;overflow-wrap:anywhere}a{margin-right:14px}input{font:inherit;width:93%;padding:7px;border:1px solid #53718a;border-radius:6px;background:#1f2c39;color:white}</style><main>
<small>R2OS 12　 /　ANDROID 17　 /　API 37</small>
<h1>从启动入口追到状态栏</h1>
<p>R2 原厂 SystemUI 的 11 个 DEX、3 个厂商框架包与实验机的 52 个启动类库、11 版 SystemUI 逐签名对照。12 版补入 14 个原先缺失的引用目标。Android 17 仍管理宿主进程和安全窗口。</p>
<h2>原厂如何启动</h2>
<p><code>SystemUIService.onCreate → SystemUIApplication.startServicesIfNeeded → SystemUIFactory.getSystemUIServiceComponents → ContextComponentHelper.resolveSystemUI → SystemUI.start</code></p>
<p>原版工厂从资源数组读取 16 个组件。旧版 Dagger 图未能提供实例时会尝试构造器。12 版在构建时解析该数组，在 Android 17 系统用户启动路径中据此选择已有的 3 个适配模块。未直接启动旧版 Dagger 图。原厂 SystemUiDecoration 与 UIHandler 已载入宿主进程，前者通过 Parcel 往返与复制验证，接入状态栏电池着色，后者处理通知中心主线程回调。</p>
<h2>阻止原厂状态栏直接启动的依赖</h2>
<p>按 PhoneStatusBar 整个类统计，直接引用了 175 个其他 SystemUI 类型。321 个直接平台符号中原先有 16 项无法匹配，其中 10 项已由原厂 SystemUiDecoration 补齐。仍有 6 项直接缺口。另有 646 个 SystemUI 内部符号无法在 11 版宿主按原名解析，包含改名、删除或签名不同的成员。</p>
'''
missing=[line.split(' ',1)[1] for line in (p/'delta.log').read_text().splitlines() if line.startswith('unresolved ')]
assert len(missing)==6
head+=table(['仍缺失的直接平台引用'],[[s] for s in missing])
head+='''<p>从 PhoneStatusBar.start() 逐方法追踪还可到达 21 项未解析的外部引用。这个范围包含父类等间接调用，不是前表的加总。最先遇到的 BaseStatusBar.start() 读取旧版 RegisterStatusBarResult 的四个字段，不能把 Android 17 返回对象按旧版字段直接解释。</p>'''
head+=table(['原字段','Android 17 适配方向（待实现）'],[['mAppFullscreen','结合 mRequestedVisibleTypes 与实际 Insets 可见性'],['mAppImmersive','结合 mBehavior 和临时系统栏状态'],['mImeToken','改接当前 IME 生命周期，禁止伪造令牌'],['mShowImeSwitcher','核对 mShowImeSwitcherButton 及输入法状态语义']])
head+='<details><summary>展开 21 项启动路径缺口</summary>'+table(['调用跳数','签名'],[(r[0],r[2]) for r in paths])+'</details>'
head+='<h2>启动入口与 16 个原厂组件</h2><p>同名仅表示类名存在。下表显示移植前的静态基线，未判定权限和运行时行为。</p>'
head+=table(['组件','宿主同名类','直接 UI 类型','平台引用','平台未解析','UI 未解析'],[(r[0].removeprefix('com.android.systemui.'),'有' if r[1]=='True' else '无',*r[2:6]) for r in services])
head+='''<h2>窗口动画实测</h2><section><article><video src="raw.mp4" controls preload="metadata" playsinline></video><p>桌面、计算器、通知中心、时钟与设置</p></article><article><video src="switch.mp4" controls preload="metadata" playsinline></video><p>已运行任务之间切换</p></article></section>
<p>20 个窗口属性映射到 16 个原厂 XML，逐文件与已部署的框架覆盖包比对一致。观测到 8 个属性。表中时长为同一次窗口切换里默认动画和显式选择动画的时长提示，单位为毫秒，未测量真机帧率。两路时长一致，不能据此认定观感已改善。首轮录屏后仅缓存了启动计划，最终版复测了初始化与桌面往返。</p>'''
head+=table(['属性编号','Android 17 属性','原厂资源','命中次数','默认 / 显式'],[(r[0],r[1],r[2],r[4],r[5]) for r in motion])
head+='''<h2>查询外部引用缺口</h2><p>548 项来自原厂 SystemUI 命名空间的方法体引用，按目标去重。包括可选分支和不同机型的代码。14 项已补，签名匹配不等于完整服务可用。分析不覆盖所有动态分派、反射、资源与原生库。</p><input id="filter" type="search" placeholder="按类名或方法搜索，例如 InsetsState"><div id="refs">'''
added={r[1] for r in data('delta.tsv')}
head+=table(['状态','引用方法数','目标签名'],[('已补' if r[1] in added else '未解析',r[0],r[1]) for r in gaps])
head+='''</div><script>document.getElementById('filter').oninput=function(){let q=this.value.toLowerCase();for(let tr of document.querySelectorAll('#refs tbody tr'))tr.hidden=!tr.textContent.toLowerCase().includes(q)}</script><h2>核验资料</h2>'''
for f in 'services.tsv calls.tsv paths.tsv gaps.tsv delta.tsv motion.tsv runtime.log final-runtime.log finalcheck.log verify.log test.log switch.log counts.log'.split():
 shutil.copyfile(p/f,d/f);head+=f'<a href="{f}">{f}</a>'
(d/'index.html').write_text(head+'</main></html>')
for target in re.findall('(?:href|src)="([^"]+)"',head):assert (d/target).is_file()
with zipfile.ZipFile(str(d)+'.zip','w',compression=zipfile.ZIP_DEFLATED) as z:
 for f in sorted(d.iterdir()):
  if f.is_file() and not f.name.startswith('.'):z.write(f,d.name+'/'+f.name)
