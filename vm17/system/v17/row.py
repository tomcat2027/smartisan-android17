from pathlib import Path
import re,zipfile
v=Path('v17')
s=(v/'orig/com/android/systemui/statusbar/ExpandableNotificationRow.smali').read_text()
def extract(n):return re.search(r'(?ms)^\.method public '+n+r'\(.*?^\.end method',s)[0]+'\n'
row='Lr2/oem/statusbar/ExpandableNotificationRow;'
body='''.class public Lr2/oem/statusbar/ExpandableNotificationRow;
.super Landroid/widget/LinearLayout;
.field public mStatusBarNotification:Landroid/service/notification/StatusBarNotification;
.field public mIsSummaryWithChildren:Z
.field public mChildrenExpanded:Z
.field public children:Ljava/util/List;
.method public constructor <init>(Landroid/content/Context;)V
    .registers 2
    invoke-direct {p0,p1}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V
    return-void
.end method
'''
m=extract('isClearable')
m=m[:m.index('    .line 1245')]+f'    iget-object v0,p0,{row}->children:Ljava/util/List;\n'+m[m.index('    .line 1247'):]
body+=m+extract('areChildrenExpanded')+extract('isSummaryWithChildren')
(v/'factory/OEM_ExpandableNotificationRow.smali').write_text(body.replace('Lcom/android/systemui/statusbar/ExpandableNotificationRow;',row))
assets=v/'assets/r2'
assets.mkdir(parents=True,exist_ok=True)
with zipfile.ZipFile('com.android.systemui.apk') as z:
 for kind in ['','child_','child_tail_','header_']:
  name='notification_'+kind+'material_bg.9.png'
  data=z.read('res/drawable-xxhdpi-v4/'+name)
  assert b'npTc' in data
  (assets/name).write_bytes(data)
s=Path('v16/Panel.java').read_text().replace('package r2;', 'package r2;\nimport r2.oem.statusbar.ExpandableNotificationRow;')
a=s.index('  final Tray.Groups groups=built;')
s=s[:a]+'''  Map<String,ExpandableNotificationRow> rows=new HashMap<>();
  for(StatusBarNotification item:all){
   if(!android.os.Process.myUserHandle().equals(item.getUser()))continue;
   ExpandableNotificationRow r=new ExpandableNotificationRow(this);
   r.mStatusBarNotification=item;
   r.children=new ArrayList<>();
   rows.put(item.getKey(),r);
  }
  if(built!=null)for(Tray.Row group:new HashSet<>(built.grouped.values())){
   ExpandableNotificationRow parent=rows.get(group.entry.key);
   if(parent==null)continue;
   parent.mChildrenExpanded=group.expanded;
   parent.mIsSummaryWithChildren=!group.children.isEmpty();
   for(Tray.Row child:group.children){
    ExpandableNotificationRow r=rows.get(child.entry.key);
    if(r==null){r=new ExpandableNotificationRow(this);r.mStatusBarNotification=child.entry.notification;}
    parent.children.add(r);
   }
  }
'''+s[a:]
a=s.index('   LinearLayout row=new LinearLayout(this);row.setGravity(16);')
b=s.index('   ImageView im=',a)
s=s[:a]+'''   ExpandableNotificationRow row=rows.get(item.getKey());
   row.setGravity(16);
   Tray.Row parent=groups==null?null:groups.grouped.get(item.getKey());
   boolean child=!header&&parent!=null;
   boolean last=child&&parent.children.get(parent.children.size()-1).entry.key.equals(item.getKey());
   boolean expanded=row.isSummaryWithChildren()&&row.areChildrenExpanded();
   String style=expanded?"header_":child?(last?"child_tail_":"child_"):"";
   Drawable bg=asset("notification_"+style+"material_bg.9");
   row.setBackground(bg!=null?bg:box(Color.WHITE,0,22));
   row.setPadding(0,0,0,0);
   Port.trace("row "+style+" ninePatch="+(bg instanceof NinePatchDrawable));
   int height=Math.round(60*getResources().getDisplayMetrics().density);
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,Math.max(height,y(150)));
   lp.bottomMargin=expanded||(child&&!last)?0:y(15);list.addView(row,lp);
'''+s[b:]
s=s.replace('if(item.isClearable()){','if(row.isClearable()){').replace('iconLp.setMargins(x(28),','iconLp.setMargins(x(child?74:28),')
(v/'Panel.java').write_text(s)
