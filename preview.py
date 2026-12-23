"""Create an offline A/B view of original and rebuilt screens at their native aspect ratio."""

from pathlib import Path
from base64 import b64encode
import json

out = Path("dist")


def uri(path):
    return "data:image/png;base64," + b64encode(path.read_bytes()).decode()


examples = {
    "camera": {"拍照": "camera", "最近拍摄": "thumb", "录像": "video"},
    "gallery": {
        "照片": "albumphotos",
        "文件夹": "albums",
        "相册内容": "folder",
        "视频": "albumvideo",
        "预览": "albumview",
        "播放": "albumplay",
    },
    "wallet": {"会员卡": "wallet", "条形码": "barcode"},
    "weather": {"实时预报": "weather", "城市搜索": "search"},
    "files": {"目录管理": "files"},
    "calendar": {
        "日历设置": "preferences",
        "周一起始": "monday",
        "同日多条日程": "calendar",
    },
    "writer": {"文稿": "writer"},
    "notes": {"便签": "notes"},
    "sms": {"草稿": "sms"},
    "phone": {"号码编辑": "dialed"},
    "browser": {"标签页": "browser"},
    "calculator": {"计算结果": "sum", "手势导航": "gestural"},
    "recorder": {"录音中": "recording", "暂停": "paused", "录音列表": "playback"},
}
apps = {}
for line in Path("apps.txt").read_text().splitlines():
    key, name, _ = line.split()
    ref = Path("reference") / (key + ".png")
    apps[key] = [
        name,
        uri(out / "screens" / (key + ".png")),
        uri(ref) if ref.exists() else None,
        {
            label: uri(out / "checks" / (stem + ".png"))
            for label, stem in examples.get(key, {}).items()
            if (out / "checks" / (stem + ".png")).is_file()
        },
    ]
html = """<!doctype html><html lang="zh-CN"><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Smartisan · Android 17 界面对照</title>
<style>
*{box-sizing:border-box}body{margin:0;background:#eeefef;color:#252727;font-family:system-ui,sans-serif}main{max-width:960px;padding:32px;margin:auto;display:grid;grid-template-columns:1fr minmax(265px,385px);gap:50px}small{letter-spacing:.12em;color:#56636b}h1{font-size:30px;letter-spacing:.02em;margin:14px 0}p{font-size:14px;line-height:1.75;color:#56636b}nav{display:flex;flex-wrap:wrap;gap:8px;margin:24px 0}button{font:inherit;font-size:14px;cursor:pointer;padding:9px 13px;border:1px solid #ccd0d1;background:white;border-radius:8px;color:#303638}button.active{color:white;background:#293947;border-color:#293947}label{display:flex;justify-content:space-between;font-size:13px}input{width:100%;accent-color:#315873}figure{margin:0;position:relative;aspect-ratio:6/13;box-shadow:0 14px 32px #16171d24;overflow:hidden;border-radius:12px;touch-action:pan-y}img{width:100%;height:100%;position:absolute;inset:0;pointer-events:none;user-select:none}i{position:absolute;height:100%;width:2px;background:#db522a;top:0}#hint{min-height:54px}section{align-self:start;position:sticky;top:30px}@media(max-width:720px){main{display:block;padding:18px}section{position:static}nav{gap:5px;margin:12px 0}button{font-size:12px;padding:6px 9px}figure{max-width:380px;margin:auto}h1{font-size:23px}}
#actions{display:flex;gap:5px;flex-wrap:wrap;margin:16px 0}#actions button{font-size:13px;padding:7px 10px}#actions button.active{background:#835332}#hint{max-width:440px}figure img[hidden],figure i[hidden]{display:none}
dialog{padding:0;border:0;max-width:95vw;max-height:90vh;overflow:auto}dialog::backdrop{background:#101820aa}#detail{position:relative;width:1080px;height:2340px}#dismiss{position:sticky;top:8px;left:8px;z-index:2;box-shadow:0 1px 10px #0003}#overlay[hidden]{display:none}</style>
<main><section><small>SMARTISAN OS 8.5.3　/　ANDROID 17</small><h1 id="heading"></h1>
<p>1080 × 2340 模拟器实测截图。状态栏和导航栏由各自系统绘制。时钟、时间、权限、联网状态等动态内容会影响比对结果。</p><nav></nav>
<div id="actions"></div><div id="control"><label><span>左侧 · 原版</span><span>右侧 · 重建版</span></label><input type="range" value="50" aria-label="分隔线位置"></div><p id="hint"></p><button id="zoom">查看原始尺寸</button>
<dialog><button id="dismiss">关闭</button><div id="detail"><img id="full"><img id="overlay"></div></dialog>
</section><figure><img id="now" alt="重建版"><img id="before" alt="原版"><i></i></figure></main>
<script>
const data=DATASET, get=q=>document.querySelector(q), slider=get('input'), fig=get('figure');
function paint(){get('#before').style.clipPath='inset(0 '+(100-slider.value)+'% 0 0)';get('i').style.left=slider.value+'%'}
function select(k,mode='首页'){
const [name,current,original,tests]=data[k],ref=mode==='首页'?original:null;
get('#heading').textContent=name;
get('#now').src=tests[mode]||current;
get('#actions').replaceChildren();
for(const label of ['首页',...Object.keys(tests)]){
 const btn=document.createElement('button');btn.textContent=label;btn.classList.toggle('active',mode===label);
 btn.onclick=()=>select(k,label);get('#actions').append(btn)
}

get('#before').hidden=get('i').hidden=get('#control').hidden=!ref;
if(ref)get('#before').src=ref;
const reasons={camera:'原版启动时无法取得 Smartisan 相机设备。已核对原包快门、镜头切换和闪光灯资源。',gallery:'原版无法挂载媒体存储。已核对照片、视频及全部相册的空状态图标与文案。',sms:'原版停留在空白启动页。已核对短信空状态布局、提示文案和新建按钮。'};
const blocked=['notes','writer','wallet','weather','manager','calendar','browser'].includes(k);
get('#hint').textContent=mode!=='首页'?'Android 17 功能实测。示例内容来自隔离测试设备。':!ref?reasons[k]:blocked?'原版保留了首次使用提示。仅能核对未遮挡区域和原包资源，遮挡位置未验证。':'拖动分隔线比较两版。动态内容、系统区域和可用功能会有差异。';
for(const b of document.querySelectorAll('button'))b.classList.toggle('active',b.dataset.key===k);paint()}
for(const [k,[n]] of Object.entries(data)){const b=document.createElement('button');b.textContent=n;b.dataset.key=k;b.onclick=()=>select(k);get('nav').append(b)}
slider.oninput=paint;fig.onpointerdown=e=>{fig.setPointerCapture(e.pointerId);drag(e)};fig.onpointermove=e=>{if(fig.hasPointerCapture(e.pointerId))drag(e)};
function drag(e){slider.value=100*(e.clientX-fig.getBoundingClientRect().left)/fig.clientWidth;paint()}
get('#zoom').onclick=()=>{
const overlay=get('#overlay'),modal=get('dialog');
get('#full').src=get('#now').src;overlay.hidden=get('#before').hidden;
if(!overlay.hidden){overlay.src=get('#before').src;overlay.style.clipPath=get('#before').style.clipPath}
modal.showModal();modal.scrollTop=0;modal.scrollLeft=0
}
get('#dismiss').onclick=()=>get('dialog').close()
select('recorder')
</script></html>"""
(out / "preview.html").write_text(
    html.replace("DATASET", json.dumps(apps, ensure_ascii=False))
)
