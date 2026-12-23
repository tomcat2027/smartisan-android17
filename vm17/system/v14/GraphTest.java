package r2;
public final class GraphTest {
 static void check(boolean ok,String label){
  if(!ok)throw new AssertionError(label);
  System.out.println("PASS "+label);
 }
 public static void main(String[] args)throws Exception{
  try{run();}catch(Throwable t){t.printStackTrace();System.exit(1);}
 }
 static void run()throws Exception{
  if(android.os.Looper.myLooper()==null)android.os.Looper.prepareMainLooper();
  BarState a=new BarState(0),b=new BarState(2);
  a.top(2,true,true);
  check(!a.mAppFullscreen&&a.delivered==0,"reject wrong display");
  a.top(0,true,false);
  check(a.mAppFullscreen&&!a.mAppImmersive&&a.delivered==1,"controller listener");
  a.top(0,true,false);
  check(a.delivered==1,"suppress duplicate");
  b.top(2,true,true);
  check(b.delivered==1&&b.mAppImmersive&&!a.mAppImmersive,"independent scopes");
  a.top(0,false,false);
  check(a.delivered==2&&!a.mAppFullscreen&&b.mAppFullscreen,"restore without cross-talk");
  var field=BarState.class.getDeclaredField("phone");
  field.setAccessible(true);
  var phone=(r2.oem.statusbar.phone.PhoneStatusBar)field.get(a);
  check(phone.state(1)&&a.observed==1&&!phone.state(1),"keyguard state + dedup");
  check(phone.state(2)&&a.observed==2,"locked shade state");
  check(phone.state(0)&&a.observed==0,"shade state");
 }
}
