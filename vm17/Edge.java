package port;
import android.content.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.provider.Settings;
import java.util.*;
public final class Edge {
 static View edge;
 static int dp(Context c,int n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 public static boolean enabled(Context c){return c.getSharedPreferences("edge17",0).getBoolean("active",false);}
 public static void toggle(Context c,boolean on){
  c.getSharedPreferences("edge17",0).edit().putBoolean("active",on).apply();
  show(c,false);
 }
 public static void resume(Context c){show(c,false);}
 static void show(Context host,boolean expanded){
  Context c=host.getApplicationContext();
  WindowManager wm=c.getSystemService(WindowManager.class);
  if(edge!=null){wm.removeViewImmediate(edge);edge=null;}
  if(!enabled(c)||!Settings.canDrawOverlays(c))return;
  LinearLayout box=new LinearLayout(c);
  box.setOrientation(LinearLayout.VERTICAL);
  GradientDrawable bg=new GradientDrawable();
  bg.setColor(expanded?0xf02c2e32:0x99555a62);bg.setCornerRadius(dp(c,10));
  box.setBackground(bg);
  if(expanded){
   Set<String> names=new LinkedHashSet<>();
   try{
    Class<?> cls=Class.forName("com.smartisanos.sidebar.util.AppManager");
    Object manager=cls.getMethod("getInstance",Context.class).invoke(null,c);
    for(Object item:(List<?>)cls.getMethod("getAddedAppItem").invoke(manager))
     names.add((String)item.getClass().getMethod("getPackageName").invoke(item));
   }catch(Exception e){android.util.Log.w("Edge17","App list",e);}
   names.addAll(Arrays.asList("com.smartisanos.calculator","com.smartisanos.recorder","com.r2smart.gallery3d","com.android.mms","com.smartisanos.filemanager","com.smartisanos.clock"));
   for(String pkg:names){
    if(box.getChildCount()>=8)break;
    Intent launch=c.getPackageManager().getLaunchIntentForPackage(pkg);
    if(launch==null)continue;
    try{
     ImageView icon=new ImageView(c);int pad=dp(c,7);icon.setPadding(pad,pad,pad,pad);
     icon.setImageDrawable(c.getPackageManager().getApplicationIcon(pkg));
     icon.setContentDescription(c.getPackageManager().getApplicationLabel(c.getPackageManager().getApplicationInfo(pkg,0)));
     icon.setOnClickListener(v->{show(c,false);try{c.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}catch(ActivityNotFoundException ignored){}});
     box.addView(icon,dp(c,56),dp(c,56));
    }catch(android.content.pm.PackageManager.NameNotFoundException ignored){}
   }
   TextView close=new TextView(c);close.setText("×");close.setTextSize(24);close.setTextColor(Color.WHITE);close.setGravity(Gravity.CENTER);close.setOnClickListener(v->show(c,false));box.addView(close,dp(c,56),dp(c,44));
  }else{
   box.setContentDescription("一步应用边栏");
   box.setOnClickListener(v->show(c,true));
  }
  WindowManager.LayoutParams p=new WindowManager.LayoutParams(dp(c,expanded?56:10),expanded?-2:dp(c,76),2038,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
  p.gravity=Gravity.RIGHT|Gravity.CENTER_VERTICAL;
  try{wm.addView(box,p);edge=box;}catch(RuntimeException e){android.util.Log.w("Edge17","Overlay",e);}
 }
}
