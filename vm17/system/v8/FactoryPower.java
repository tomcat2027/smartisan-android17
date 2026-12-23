package r2;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.util.Log;
import java.io.*;
import java.lang.ref.WeakReference;
public final class FactoryPower extends Module {
 private static WeakReference<TextView> clock=new WeakReference<>(null);
 private static int level=-1;
 private static boolean powered;

 private final Context app;
 public FactoryPower(Context c){app=c;}
 public void start(){
  try{
   BroadcastReceiver receiver=(BroadcastReceiver)Class.forName("com.android.systemui.statusbar.policy.SmartisanBatteryController").getConstructor().newInstance();
   app.registerReceiver(receiver,new IntentFilter(Intent.ACTION_BATTERY_CHANGED),Context.RECEIVER_NOT_EXPORTED);
   app.registerReceiver(new BroadcastReceiver(){
    public void onReceive(Context c,Intent i){TextView t=clock.get();if(t!=null)render(t);}
   },new IntentFilter(android.os.PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),Context.RECEIVER_NOT_EXPORTED);
   Log.i("R2Factory","SmartisanBatteryController registered");
  }catch(Exception|LinkageError e){Log.e("R2Factory","battery",e);}
 }
 public static void change(int n,boolean plugged,boolean charging,boolean full){
  level=n;powered=plugged||charging||full;
  TextView t=clock.get();if(t!=null)t.post(()->render(t));
 }
 public static void bind(TextView t){
  t.post(()->{
   if(!t.isAttachedToWindow()||t.getRootView().getHeight()>180)return;
   clock=new WeakReference<>(t);
   if(t.getTextSize()<34)t.setTextSize(0,34);
   render(t);
  });
 }
 static void render(TextView t){
  if(!t.isAttachedToWindow())return;
  try{
   ViewGroup icons=t.getRootView().findViewById(0x7f0a089e);
   if(icons==null||icons.getChildCount()<2)return;
   View last=icons.getChildAt(icons.getChildCount()-1);
   if(!last.getClass().getName().equals("androidx.compose.ui.platform.ComposeView"))return;
   ViewGroup v=(ViewGroup)last;
   if(v==null||v.getChildCount()!=1){return;}
   View body=v.getChildAt(0);
   Drawable previous=v.getForeground();
   if(previous!=null&&!(previous instanceof Art))return;
   boolean saver=t.getContext().getSystemService(android.os.PowerManager.class).isPowerSaveMode();
   if(powered||level<1||level>100||v.getWidth()>85){
    if(previous instanceof Art){v.setForeground(null);body.setAlpha(1f);}return;
   }
   if(previous instanceof Art&&((Art)previous).percent==level&&((Art)previous).saving==saver){v.invalidate();return;}
   Bitmap b;
   try(InputStream in=t.getContext().getAssets().open("r2/smaritisan_stat_sys_"+(saver?"powersave_":"")+"battery_"+level+".png")){b=BitmapFactory.decodeStream(in);}
   if(b==null)return;
   Art icon=new Art(b,t,saver);
   v.setForeground(icon);body.setAlpha(0f);
   v.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener(){
    int tint;
    public boolean onPreDraw(){
     if(v.getForeground()!=icon||!v.isAttachedToWindow()){
      ViewTreeObserver tree=t.getViewTreeObserver();if(tree.isAlive())tree.removeOnPreDrawListener(this);
     }else if(tint!=t.getCurrentTextColor()){tint=t.getCurrentTextColor();icon.invalidateSelf();}
     return true;
    }
   });
   Log.i("R2Factory","battery rendered "+level+" width="+v.getWidth());
  }catch(Exception e){Log.w("R2Factory","status",e);}
 }
 static class Art extends Drawable {
  final int percent=level;final Bitmap image;final TextView text;
  final Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG);
  final boolean saving; Art(Bitmap b,TextView v,boolean saver){image=b;text=v;saving=saver;}
  public void draw(Canvas c){
   Rect r=getBounds();int w=Math.min(56,r.width()),h=Math.min(42,r.height()+6);
   int x=r.centerX()-w/2,y=r.centerY()-h/2;
   paint.setColorFilter(saving?null:new PorterDuffColorFilter(text.getCurrentTextColor(),PorterDuff.Mode.SRC_IN));
   c.drawBitmap(image,null,new Rect(x,y,x+w,y+h),paint);
  }
  public int getOpacity(){return PixelFormat.TRANSLUCENT;}
  public void setAlpha(int a){paint.setAlpha(a);}
  public void setColorFilter(ColorFilter f){paint.setColorFilter(f);}
 }
}
