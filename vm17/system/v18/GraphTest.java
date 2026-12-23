package r2;
public class GraphTest {
 public static void main(String[] args) throws Exception {
  android.os.Looper.prepareMainLooper();
  String base="r2.oem.statusbar.phone.";
  Class<?> root=Class.forName(base+"StatusBarWindowView");
  Class<?> phone=Class.forName(base+"PhoneStatusBar");
  for(String name:new String[]{base+"PhoneStatusBar",base+"StatusBarWindowView",base+"StatusBarWindowView$LayoutParams",base+"dagger.StatusBarComponent$Builder","r2.oem.dagger.DaggerSystemUIRootComponent$StatusBarComponentBuilder","r2.Panel"}){
   Class<?> c=Class.forName(name,false,GraphTest.class.getClassLoader());
   c.getDeclaredMethods();c.getDeclaredConstructors();
   System.out.println("PASS "+name);
  }
  Class.forName(base+"dagger.StatusBarComponent$Builder").getMethod("statusBarWindowView",root);
  phone.getMethod("attach",root);
  if(phone.getMethod("getStatusBarWindow").getReturnType()!=root)throw new AssertionError();
  System.out.println("PASS typed window graph");
 }
}
