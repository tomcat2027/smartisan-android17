package r2;
import android.content.Context;
import android.os.Parcel;
import android.util.Log;
import com.android.internal.statusbar.SystemUiDecoration;
import smartisanos.util.UIHandler;
import java.io.*;
import java.util.*;

public final class FrameworkBridge {
 static final String TAG="R2Bridge";
 private static volatile SystemUiDecoration current;
 static volatile boolean ready;
 private static String[] plan;
 public static synchronized String[] services(Context c){
  if(plan==null)plan=readPlan(c);
  return plan.clone();
 }
 private static String[] readPlan(Context c){
  try{
   List<String> components=new ArrayList<>();
   try(BufferedReader reader=new BufferedReader(new InputStreamReader(c.getAssets().open("r2/components.txt"),"UTF-8"))){
    String line;while((line=reader.readLine())!=null)components.add(line);
   }
   if(components.size()!=16||new HashSet<>(components).size()!=16)throw new IOException("unexpected service list");
   LinkedHashSet<String> modules=new LinkedHashSet<>();
   for(String component:components){
    switch(component){
     case "com.android.systemui.util.NotificationChannels":modules.add("r2.FactorySignals");break;
     case "com.android.systemui.statusbar.phone.PhoneStatusBar":
      modules.add("r2.FactoryTime");modules.add("r2.FactoryPower");break;
    }
   }
   if(modules.size()!=3)throw new IOException("missing original components");
   WindowMotion.init(c);
   try{
    SystemUiDecoration sample=new SystemUiDecoration(c.getPackageName(),-1,-1,0,0,SystemUiDecoration.COLOR_PICKER_CHANGE);
    Parcel parcel=Parcel.obtain();
    try{
     sample.writeToParcel(parcel,0);parcel.setDataPosition(0);
     SystemUiDecoration decoded=SystemUiDecoration.CREATOR.createFromParcel(parcel);
     if(!sample.equals(decoded)||!sample.equals(decoded.clone())||parcel.dataAvail()!=0)throw new IllegalStateException("parcel mismatch");
    }finally{parcel.recycle();}
    if(UIHandler.getHandler().getLooper()!=c.getMainLooper())throw new IllegalStateException("looper mismatch");
    ready=true;
    UIHandler.post(()->Log.i(TAG,"original UIHandler on main; SystemUiDecoration parcel + clone PASS"));
   }catch(RuntimeException|LinkageError e){Log.w(TAG,"framework fallback",e);}
   Log.i(TAG,"R2 config components="+components.size()+" adapters="+modules);
   return modules.toArray(new String[0]);
  }catch(Exception|LinkageError e){
   Log.w(TAG,"using previous startup list",e);
   return new String[]{"r2.FactoryTime","r2.FactoryPower","r2.FactorySignals"};
  }
 }
 public static int icon(int color){
  if(!ready)return color;
  SystemUiDecoration old=current;
  if(old==null||old.mIconAndTextColor!=color){
   SystemUiDecoration next=new SystemUiDecoration("com.android.systemui",color,color,0,0,SystemUiDecoration.COLOR_PICKER_CHANGE);
   current=next.clone();if(old==null)Log.i(TAG,"status bar decoration bound");
   return next.mIconAndTextColor;
  }
  return old.mIconAndTextColor;
 }
}
