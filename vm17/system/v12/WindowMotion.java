package r2;
import android.content.Context;
import android.util.Log;
import android.view.animation.*;
import java.util.concurrent.atomic.AtomicInteger;
public final class WindowMotion {
 private static volatile Context app;
 private static final AtomicInteger events=new AtomicInteger();
 private static final String TAG="R2Motion";
 // WindowAnimation styleable indices verified against this system image by the build script.
 static final String[] resources={
  "activity_open_enter","activity_open_exit","activity_close_enter","activity_close_exit",
  "task_open_enter","task_open_exit","task_close_enter","task_close_exit",
  "task_open_enter","task_open_exit","task_close_enter","task_close_exit",
  "wallpaper_open_enter","wallpaper_open_exit","wallpaper_close_enter","wallpaper_close_exit",
  "wallpaper_intra_open_enter","wallpaper_intra_open_exit","wallpaper_intra_close_enter","wallpaper_intra_close_exit"
 };
 static final int[] ids=new int[resources.length];
 static void init(Context c){
  try{
   for(int i=0;i<ids.length;i++){
    int id=c.getResources().getIdentifier(resources[i],"anim","android");
    if(id==0||AnimationUtils.loadAnimation(c,id)==null)throw new IllegalStateException(resources[i]);
    ids[i]=id;
   }
   app=c;
   Log.i(TAG,"validated "+ids.length+" default window animation slots");
  }catch(RuntimeException|LinkageError e){Log.w(TAG,"keeping platform defaults",e);}
 }
 public static void handler(Object h,Object info){
  if(h!=null&&events.getAndIncrement()<120)Log.i(TAG,"handler="+h.getClass().getSimpleName());
 }
 public static Animation select(Animation original,int attr,boolean translucent){
  Context c=app;
  if(c==null||original==null||translucent||attr<4||attr>23)return original;
  try{
   int index=attr-4;
   Animation r2=AnimationUtils.loadAnimation(c,ids[index]);
   if(events.get()<120)Log.i(TAG,"default attr="+attr+" xml="+resources[index]+" oldMs="+original.computeDurationHint()+" newMs="+r2.computeDurationHint());
   return r2;
  }catch(RuntimeException|LinkageError ignored){return original;}
 }
}
