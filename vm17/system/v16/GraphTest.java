package r2;
import java.lang.reflect.*;
public class GraphTest {
 public static void main(String[] a){
  try{
   android.os.Looper.prepareMainLooper();
   Class<?> root=Class.forName("r2.oem.dagger.DaggerSystemUIRootComponent");
   Object holder=root.getConstructor().newInstance();
   Object builder=root.getMethod("get").invoke(holder);
   var type=Class.forName("r2.oem.statusbar.phone.dagger.StatusBarComponent$Builder");
   try{type.getMethod("build").invoke(builder);throw new AssertionError();}
   catch(InvocationTargetException e){if(!(e.getCause() instanceof IllegalStateException))throw e;}
   System.out.println("PASS missing window rejected");
   if(builder==root.getMethod("get").invoke(holder))throw new AssertionError();
   System.out.println("PASS new component builder per request");
   for(String name:new String[]{"com.android.systemui.statusbar.CommandQueue","com.android.systemui.statusbar.CommandQueue$H","com.android.systemui.statusbar.NotificationListener","r2.oem.Events","r2.Flow"}){
    Class.forName(name,false,GraphTest.class.getClassLoader()).getDeclaredMethods();
    System.out.println("PASS load "+name);
   }
  }catch(Throwable t){t.printStackTrace();System.exit(1);}
 }
}
