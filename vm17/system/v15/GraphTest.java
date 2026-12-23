package r2;
import android.app.Notification;
import android.service.notification.StatusBarNotification;
import java.util.*;
public class GraphTest{
 static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);System.out.println("PASS "+label);}
 static StatusBarNotification item(int id)throws Exception{
  Notification n=new Notification();var key=Notification.class.getDeclaredField("mGroupKey");key.setAccessible(true);key.set(n,"test15");
  if(id==1)n.flags|=Notification.FLAG_GROUP_SUMMARY;
  return new StatusBarNotification("local.r2os.test","local.r2os.test",id,null,2000,0,0,n,android.os.Process.myUserHandle(),0L);
 }
 public static void main(String[] args){
  try{run();}catch(Throwable t){t.printStackTrace();System.exit(1);}
 }
 static void run()throws Exception{
  android.os.Looper.prepareMainLooper();
  String p="com.android.systemui.statusbar.phone.";
  Class.forName(p+"AutoHideControllerImpl").getDeclaredMethod("scheduleAutoHide");
  var light=Class.forName(p+"LightBarControllerImpl").getDeclaredMethod("isLight",int.class,int.class,int.class);
  for(int mode=0;mode<=6;mode++)for(int flag:new int[]{0,8,16,24})
   if((boolean)light.invoke(null,flag,mode,8)!=((mode==0||mode==6)&&(flag&8)!=0))throw new AssertionError();
  check(true,"28 light combinations");
  var a=item(1);var b=item(2);var c=item(3);
  Set<String> opened=new HashSet<>();
  var g=new Tray.Groups(new StatusBarNotification[]{a,b},opened);
  check(Arrays.equals(g.visible(),new StatusBarNotification[]{b}),"single child suppression");
  g=new Tray.Groups(new StatusBarNotification[]{b,a,c},opened);
  check(Arrays.equals(g.visible(),new StatusBarNotification[]{a}),"children before summary");
  check(g.toggle(a)&&opened.contains(a.getKey()),"expand callback");
  g=new Tray.Groups(new StatusBarNotification[]{a,b,c},opened);
  check(Arrays.equals(g.visible(),new StatusBarNotification[]{a,b,c}),"expanded order");
  check(!g.toggle(a)&&opened.isEmpty(),"collapse callback");
  g.manager.onEntryRemoved(g.entries.get(c.getKey()));
  check(g.manager.isSummaryOfSuppressedGroup(a),"remove recalculates suppression");
  g=new Tray.Groups(new StatusBarNotification[]{b,c},opened);
  check(g.visible().length==2,"orphan children remain visible");
 }
}
