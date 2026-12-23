package r2;
public class GraphTest {
 public static void main(String[] args){
  try{
   android.os.Looper.prepareMainLooper();
   for(String name:new String[]{"r2.oem.statusbar.ExpandableNotificationRow","com.android.systemui.statusbar.notification.headsup.HeadsUpManagerImpl$HeadsUpEntry","com.android.systemui.statusbar.notification.headsup.HeadsUpManagerImpl","com.android.systemui.navigationbar.NavigationBarControllerImpl","com.android.systemui.statusbar.window.StatusBarWindowView","com.android.systemui.application.impl.SystemUIApplicationImpl"}){
    Class.forName(name,false,GraphTest.class.getClassLoader()).getDeclaredMethods();
    System.out.println("PASS "+name);
   }
  }catch(Throwable t){t.printStackTrace();System.exit(1);}
 }
}
