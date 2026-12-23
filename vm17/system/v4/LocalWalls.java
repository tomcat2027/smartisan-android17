package local.r2os;
import android.app.Application;
import android.content.*;
public final class LocalWalls extends Application {
 static SharedPreferences prefs;
 protected void attachBaseContext(Context base){
  super.attachBaseContext(base);
  prefs=base.createDeviceProtectedStorageContext().getSharedPreferences("gallery",MODE_PRIVATE);
 }
 public static String getString(ContentResolver unused,String key){return prefs.getString(key,null);}
 public static boolean putString(ContentResolver unused,String key,String value){return prefs.edit().putString(key,value).commit();}
}
