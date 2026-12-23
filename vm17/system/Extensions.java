package local.r2os;
import android.app.Application;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.database.Cursor;
public class Extensions extends Application {
 public void onCreate(){
  super.onCreate();
  new Thread(this::initialize,"SmartisanConfig").start();
 }
 void initialize(){
  try{
   Class<?> action=Class.forName("com.smartisanos.expandservice.appconfig.a");
   java.lang.reflect.Method setup=action.getDeclaredMethod("b",Context.class);
   setup.setAccessible(true);setup.invoke(null,this);
   ContentResolver cr=getContentResolver();
   try(Cursor rows=cr.query(Uri.parse("content://com.smartisanos.expandservice.appconfig/config/com.smartisanos.launcher"),null,null,null,null)){
    Log.i("R2Config","launcher config count="+(rows==null?"unavailable":rows.getCount()));
   }
   Bundle query=new Bundle();
   query.putString("pkg","com.zhihu.android");query.putBoolean("force",true);
   Bundle reply=cr.call(Uri.parse("content://com.smartisanos.expandservice.action_mapping"),"get_action_mapping_config",null,query);
   String actionRule=reply==null?null:reply.getString("rule");
   Log.i("R2Config","factory wheel_to_touch rule="+(actionRule!=null&&actionRule.contains("wheel_to_touch")));
  }catch(Exception|LinkageError e){Log.w("R2Config","initialize",e);}
 }
}
