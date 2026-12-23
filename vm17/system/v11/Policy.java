package r2;
import android.content.Context;
import android.util.Log;
import java.lang.reflect.Proxy;

final class Policy {
 private static Object rotation,data;
 static volatile Boolean locked,restricted;
 static void start(Context c){
  try{rotation=register(c,true);}catch(Exception|LinkageError e){Log.w("R2Policy","rotation unavailable",e);}
  try{data=register(c,false);}catch(Exception|LinkageError e){Log.w("R2Policy","data saver unavailable",e);}
 }
 static Object register(Context c,boolean rotate)throws Exception{
  String name=rotate?"RotationLockController":"DataSaverController";
  Class<?> impl=Class.forName("r2.nativeui."+name+"Impl");
  Class<?> cb=Class.forName("r2.nativeui."+name+(rotate?"$RotationLockControllerCallback":"$Listener"));
  Object service=impl.getConstructor(Context.class).newInstance(c);
  Object handler=Proxy.newProxyInstance(cb.getClassLoader(),new Class[]{cb},(o,m,args)->{
   switch(m.getName()){
    case "equals":return o==args[0];
    case "hashCode":return System.identityHashCode(o);
    case "toString":return name;
    case "onRotationLockStateChanged":locked=(Boolean)args[0];break;
    case "onDataSaverChanged":restricted=(Boolean)args[0];break;
    default:return null;
   }
   Log.i("R2Policy",name+" "+args[0]);
   Panel p=Panel.active;
   if(p!=null&&p.qs)p.window.post(()->{if(Panel.active==p&&p.qs&&!p.searching)p.refresh();});
   return null;
  });
  impl.getMethod(rotate?"addRotationLockControllerCallback":"addCallback",cb).invoke(service,handler);
  return service;
 }
}
