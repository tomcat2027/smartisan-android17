from pathlib import Path
p=Path('v15/Panel.java')
s=Path('v14/Panel.java').read_text()
s=s.replace(' void notices(){',''' final java.util.Set<String> openGroups=new java.util.HashSet<>();
 void notices(){''')
a=s.index('  for(StatusBarNotification item:all)')
b=s.index('   if(!filter.isEmpty()',a)
s=s[:a]+'''  Tray.Groups built=null;
  if(filter.isEmpty())try{
   Tray.Groups next=new Tray.Groups(all,openGroups);
   all=next.visible();built=next;
  }catch(RuntimeException|LinkageError e){android.util.Log.w("R2Tray","groups fallback",e);}
  final Tray.Groups groups=built;
  for(StatusBarNotification item:all){if(!item.getUser().equals(android.os.Process.myUserHandle()))continue;
   Notification n=item.getNotification();
   boolean header=Tray.summary(item);
   if(header&&groups==null)continue;
   if(!header&&(n.flags&Notification.FLAG_LOCAL_ONLY)!=0&&n.extras.isEmpty())continue;
'''+s[b:]
a=s.index('   row.setOnClickListener(v->{try{if(n.contentIntent')
s=s[:a]+'''   if(header){
    Tray.Row group=groups.grouped.get(item.getKey());
    TextView count=new TextView(this);count.setTextColor(blue);count.setTextSize(0,x(30));count.setGravity(17);
    count.setText(group.children.size()+(group.expanded?"  ▴":"  ▾"));
    row.addView(count,x(118),-1);
    row.setContentDescription((group.expanded?"收起":"展开")+group.children.size()+"条通知");
    row.setOnClickListener(v->{groups.toggle(item);root.removeView(resultList);notices();});
    continue;
   }
'''+s[a:]
p.write_text(s)
# A combined transient request can originate at either edge. Let the
# actual status bar touch target handle the subsequent downward drag.
s=p.read_text()
needle='  if(display!=0||!gesture||(types&WindowInsets.Type.statusBars())==0)return;'
assert s.count(needle)==1
s=s.replace(needle,needle+'''
  if((types&WindowInsets.Type.navigationBars())!=0)return;''')
p.write_text(s)
