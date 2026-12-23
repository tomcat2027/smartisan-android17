from pathlib import Path
d=Path('v16')
def src(n):return Path('v15',n+'.java').read_text()
def out(n,s):(d/(n+'.java')).write_text(s)
out('PhoneStatusBar',src('PhoneStatusBar').replace(' public native boolean state',' public native Object attach(android.view.View window);\n public native boolean state'))
out('BarState',src('BarState').replace(' private PhoneStatusBar phone;', ''' private PhoneStatusBar phone;
 private java.lang.ref.WeakReference<View> attached=new java.lang.ref.WeakReference<>(null);
 static synchronized boolean attach(View v){
  BarState b=displays.get(0);
  if(b==null||b.phone==null||!v.isAttachedToWindow()||v.getDisplay().getDisplayId()!=0)return false;
  if(b.attached.get()==v)return true;
  try{
   Object component=b.phone.attach(v);
   if(component==null)return false;
   b.attached=new java.lang.ref.WeakReference<>(v);
   Log.i("R2Flow","attached "+component.getClass().getSimpleName()+" to "+v.getClass().getSimpleName());
   return true;
  }catch(RuntimeException|LinkageError e){Log.w("R2Flow","component fallback",e);return false;}
 }'''))
out('Tray',src('Tray').replace('   for(Entry e:entries.values()){\n    if(summary', '''  }
  void reindex(){
   Set<String> open=expanded;
   grouped.clear();
   for(Entry e:entries.values())e.row.children.clear();
   for(Entry e:entries.values()){
    if(summary''').replace('   List<StatusBarNotification> output','   reindex();\n   List<StatusBarNotification> output').replace('group snapshot','group index'))
s=src('Panel').replace('  top=new java.lang.ref.WeakReference<>(bar);','  bar.post(()->BarState.attach(bar));\n  top=new java.lang.ref.WeakReference<>(bar);')
s=s.replace('if(active!=null&&!active.qs&&!active.searching)active.refresh();','if(active!=null){active.flow=null;if(!active.qs)active.refresh();}')
s=s.replace(' void notices(){',''' Flow flow;
 void redraw(){
  int pos=resultList==null?0:resultList.getScrollY();
  if(resultList!=null)root.removeView(resultList);
  notices();
  ScrollView current=resultList;
  current.post(()->current.scrollTo(0,pos));
 }
 void notices(){''')
a=s.index('  StatusBarNotification[] all=null;')
b=s.index('  final Tray.Groups groups=built;',a)
s=s[:a]+'''  StatusBarNotification[] all=null;
  Tray.Groups built=null;
  try{
   if(flow==null&&service!=null){
    all=service.getActiveNotifications();
    if(all!=null)flow=new Flow(this,all);
   }
   if(flow!=null){
    if(filter.isEmpty()){built=flow.groups;all=built.visible();}
    else all=flow.groups.entries.values().stream().map(e->e.notification).toArray(StatusBarNotification[]::new);
   }
  }catch(RuntimeException|LinkageError e){
   flow=null;built=null;android.util.Log.w("R2Flow","snapshot fallback",e);
   try{if(service!=null)all=service.getActiveNotifications();}catch(Exception ignored){}
  }
  if(all==null||all.length==0){
   if(!searching){
    TextView empty=new TextView(this);empty.setGravity(17);empty.setTextColor(ink);empty.setTextSize(0,x(36));
    empty.setText(all==null?"开启通知使用权":"暂无通知");list.addView(empty,-1,y(400));
    if(all==null)empty.setOnClickListener(v->go(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
   }
   return;
  }
'''+s[b:]
s=s.replace('groups.toggle(item);root.removeView(resultList);notices();','groups.toggle(item);redraw();')
s=s.replace('if(active!=this)return;active=null;', 'if(active!=this)return;flow=null;active=null;')
out('Panel',s)
p=d/'PhoneStatusBar.java'
p.write_text(p.read_text().replace(' public native Object attach',' public native void queue(Object q,boolean add);\n public native Object attach'))
p=d/'BarState.java'
p.write_text(p.read_text().replace(' private PhoneStatusBar phone;', ''' private PhoneStatusBar phone;
 private static PhoneStatusBar registeredPhone;
 private static Object registeredQueue;
 public static synchronized void queue(int id,Object queue){
  if(id!=0)return;
  BarState b=displays.get(id);
  if(b==null||b.phone==null||registeredPhone==b.phone)return;
  try{
   if(registeredPhone!=null)registeredPhone.queue(registeredQueue,false);
   b.phone.queue(queue,true);
   registeredPhone=b.phone;registeredQueue=queue;
   Log.i("R2Flow","PhoneStatusBar subscribed");
  }catch(RuntimeException|LinkageError e){Log.w("R2Flow","queue fallback",e);}
 }'''))
p=d/'Panel.java'
p.write_text(p.read_text().replace('if(display!=0||!gesture', 'if(!Flow.enabled(false)||display!=0||!gesture').replace('if(action==0){\n    shown=false;', 'if(action==0){\n    shown=false;').replace('if(c.getSystemService(KeyguardManager.class).isKeyguardLocked()||Settings.Secure.getInt','if(!Flow.enabled(false)||c.getSystemService(KeyguardManager.class).isKeyguardLocked()||Settings.Secure.getInt').replace('new Panel(c,firstX>bar.getWidth()*.68f)','new Panel(c,Flow.enabled(true)&&firstX>bar.getWidth()*.68f)').replace('  if(page==qs', '  if(!Flow.enabled(page))return;\n  if(page==qs'))
