package port;
import android.app.*;
import android.view.*;
import android.content.*;
import android.os.*;
public class Swipe {
 static float x,y;
 static boolean handled;
 static void show(Activity a,String name){
  try{a.startActivity(new Intent().setClassName("local.r2os.kit","local.r2os.kit."+name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS));}
  catch(Exception e){android.util.Log.e("R2Home","show",e);}
 }
 public static boolean touch(Activity a,MotionEvent e){
  float d=a.getResources().getDisplayMetrics().density;
  switch(e.getActionMasked()){
   case 0:x=e.getRawX();y=e.getRawY();handled=false;break;
   case 2:
    if(!handled&&e.getPointerCount()==1&&y<310*d&&e.getRawY()-y>43*d&&e.getRawY()-y>2*Math.abs(e.getRawX()-x)){
     handled=true;MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);
     a.getWindow().superDispatchTouchEvent(cancel);cancel.recycle();
     show(a,"Center");
    }
  }
  return handled;
 }
 public static void sleep(Activity a){
  if(!a.getSystemService(PowerManager.class).isInteractive()&&!a.getSystemService(KeyguardManager.class).isDeviceSecure())show(a,"Cover");
 }
}
