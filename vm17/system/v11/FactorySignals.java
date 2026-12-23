package r2;
import android.app.*;
import android.content.*;
import android.graphics.*;import android.graphics.drawable.Drawable;
import android.util.Log;
import java.util.*;
import java.lang.reflect.*;
public final class FactorySignals extends Module {
 final Context context;
 static volatile AlarmManager.AlarmClockInfo next;
 Object alarms,channels;
 public FactorySignals(Context c){context=c;}
 public static String general(){return Locale.getDefault().getLanguage().equals("zh")?"常规消息":"General Messages";}
 public static void missing(NotificationManager m,List<NotificationChannel> requested){
  ArrayList<NotificationChannel> add=new ArrayList<>();
  for(NotificationChannel c:requested)if(m.getNotificationChannel(c.getId())==null)add.add(c);
  if(!add.isEmpty())m.createNotificationChannels(add);
  int n=0;for(NotificationChannel c:requested)if(m.getNotificationChannel(c.getId())!=null)n++;
  Log.i("R2Signals","NotificationChannels present="+n+" created="+add.size());
 }
 public void start(){
  load();Policy.start(context);
  try{
   Class<?> cl=Class.forName("r2.nativeui.NotificationChannels");
   channels=cl.getConstructor(Context.class).newInstance(context);
   cl.getMethod("start").invoke(channels);
  }catch(Exception|LinkageError e){Log.w("R2Signals","channels",e);}
  try{
   Class<?> cl=Class.forName("r2.nativeui.NextAlarmControllerImpl");
   alarms=cl.getConstructor(Context.class).newInstance(context);
   Class<?> cb=Class.forName("r2.nativeui.NextAlarmController$NextAlarmChangeCallback");
   Object listener=Proxy.newProxyInstance(cb.getClassLoader(),new Class[]{cb},(o,m,args)->{
    switch(m.getName()){
     case "onNextAlarmChanged":next=(AlarmManager.AlarmClockInfo)args[0];Log.i("R2Signals","NextAlarmController callback scheduled="+(next!=null));break;
     case "equals":return o==args[0];case "hashCode":return System.identityHashCode(o);case "toString":return "R2AlarmListener";
    }
    return null;
   });
   cl.getMethod("addCallback",cb).invoke(alarms,listener);
  }catch(Exception|LinkageError e){Log.w("R2Signals","alarms",e);}
 }
 static volatile Bitmap[] bars;
 static int prior=-1;
 private void load(){
  Bitmap[] a=new Bitmap[6];
  for(int i=0;i<6;i++)try(java.io.InputStream s=context.getAssets().open("r2/stat_sys_signal_"+i+".png")){
   if((a[i]=BitmapFactory.decodeStream(s))==null)return;
  }catch(Exception ex){Log.w("R2Signals","art",ex);return;}
  bars=a;
 }
 public static boolean signal(Drawable source,Canvas c,Paint ink){
  int level=source.getLevel(),value=level&255,steps=(level>>8)&255;
  Rect b=source.getBounds();
  if(bars==null||level>>>16!=0||steps<2||value>=steps||b.isEmpty()||b.width()>90)return false;
  int n=Math.round(5f*value/(steps-1));
  Bitmap art=bars[n]; Paint brush=new Paint(Paint.FILTER_BITMAP_FLAG);
  brush.setColorFilter(new PorterDuffColorFilter(ink.getColor(),PorterDuff.Mode.SRC_IN));
  int w=Math.min(b.width(),Math.round(b.height()*1.18f)),h=Math.round(w*32f/38);
  int x=b.centerX()-w/2,y=b.centerY()-h/2;
  c.drawBitmap(art,null,new Rect(x,y,x+w,y+h),brush);
  if(prior!=n){prior=n;Log.i("R2Signals","signal state="+value+"/"+steps+" image="+n);}
  return true;
 }
}
