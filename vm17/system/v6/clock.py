from pathlib import Path
import re,shutil,json
base=Path('v6/orig/com/android/systemui')
out=Path('v6/factory');out.mkdir(exist_ok=True)
for f in [*base.glob('statusbar/policy/*DateTime*.smali'),base/'core/TimeTickHandler.smali',Path('v4/qs/SmartisanQSContainer.smali')]:
 shutil.copy(f,out/f.name)
policy='Lcom/android/systemui/statusbar/policy/DateTimeController'
header='Lcom/android/systemui/statusbar/phone/SmartisanStatusBarExpandedHeader;'
orig=(base/'statusbar/phone/SmartisanStatusBarExpandedHeader.smali').read_text()
h=f'''.class public {header}
.super Ljava/lang/Object;
.implements {policy}$IDateTimeControllerCallback;
.field public mContext:Landroid/content/Context;
.method public constructor <init>()V
 .locals 0
 invoke-direct {{p0}}, Ljava/lang/Object;-><init>()V
 return-void
.end method
'''
for field in ['AmPm','Date','Day','Time','Weather']:
 h+=f'.field public mHeader{field}:Landroid/widget/TextView;\n'
for method in ['updateAmPm','updateDate','updateDay','updateTime']:
 h+=re.search(r'(?ms)^\.method public '+method+r'\(.*?^\.end method',orig)[0]+'\n'
h=h.replace('invoke-direct {p0, v0}, '+header+'->setDateContentDescritption(Landroid/widget/TextView;)V','invoke-static {v0}, Lr2/FactoryTime;->describe(Landroid/widget/TextView;)V')
(out/'SmartisanStatusBarExpandedHeader.smali').write_text(h)
resources=Path('v6/res').read_text()
names=[]
def number(m):
 n=m[2]
 if n not in names:names.append(n)
 return 'const/16 '+m[1]+', '+str(names.index(n))
for name in ['DateTimeController','SmartisanStatusBarExpandedHeader']:
 p=out/(name+'.smali')
 s=re.sub(r'sget (v\d+), Lcom/android/systemui/R\$string;->(\w+):I',number,p.read_text())
 s=re.sub(r'invoke-virtual (\{[vp]\d+, [vp]\d+\}), L(android/content/(?:res/Resources|Context));->getString\(I\)',r'invoke-static \1, Lr2/FactoryTime;->word(Ljava/lang/Object;I)',s)
 s=s.replace('Lcom/android/systemui/util/LogUtil;->i(Ljava/lang/String;Ljava/lang/String;)V','Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I').replace('Lsmartisanos/util/UIHandler;->post','Lr2/FactoryTime;->post').replace('Lcom/android/systemui/util/GenericUtil;->is24HourFormat','Landroid/text/format/DateFormat;->is24HourFormat')
 p.write_text(s)
def value(n,locale):
 a=resources.split(' string/'+n+'\n',1)[1].split('    resource ',1)[0]
 items=dict(re.findall(r'\(([^)]*)\) "(.*?)"',a))
 return items.get(locale,items[''])
data=''.join('static final String[] '+key+'={'+','.join(json.dumps(value(n,lang),ensure_ascii=False) for n in names)+'};\n' for key,lang in [('zh','zh-rCN'),('en',''),('ja','ja'),('ko','ko')])
Path('v6/FactoryTime.java').write_text(Path('v6/Time.src').read_text().replace('/* resources */',data))
s=Path('v4/Panel.java').read_text()
a=s.index('   TextClock time=');b=s.index('   ImageView btn=',a)
s=s[:a]+'''   TextView time=text("",100,ink,54,133,286,163);time.setGravity(19);time.setTypeface(Typeface.create("sans-serif-light",0));
   TextView half=text("",30,ink,340,167,110,54);half.setGravity(19);
   TextView day=text("",28,ink,340,209,100,50);day.setGravity(19);
   TextView date=text("",28,ink,445,209,180,50);date.setGravity(19);
   FactoryTime.attach(time,half,day,date);
'''+s[b:]
Path('v6/Panel.java').write_text(s)
