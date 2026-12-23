package r2;
import android.util.*;
import r2.oem.statusbar.phone.PhoneStatusBar;
import android.view.*;
import r2.nativeui.Registration;

// Mirrors only the presentation fields. Android retains ownership of the Binder and IME.
public final class BarState {
 static final String TAG="R2Register";
 private static final SparseArray<BarState> displays=new SparseArray<>();
 public final int mDisplayId;
 public boolean mAppFullscreen,mAppImmersive;
 private int appearance,regions,vis=-1,back=-1;
 private boolean navIme,switcher;
 private int changes;
 private PhoneStatusBar phone;
 private static int lastState;
 int delivered,observed;
 BarState(int id){
  mDisplayId=id;
  try{
   phone=new PhoneStatusBar(this,id);
   Log.i("R2Graph","display="+id+" scoped controller reused; listener attached");
  }catch(RuntimeException|LinkageError e){Log.e("R2Graph","factory fallback",e);}
 }
 public void top(int id,boolean full,boolean immersive){
  if(id!=mDisplayId)return;
  if(phone!=null){
   try{phone.topAppWindowChanged(id,full,immersive);return;}
   catch(RuntimeException|LinkageError e){Log.e("R2Graph","window fallback",e);phone=null;}
  }
  mAppFullscreen=full;mAppImmersive=immersive;
 }
 public void onState(int value){
  observed=value;
  Log.i("R2Graph","onStateChanged display="+mDisplayId+" state="+value);
 }
 private void forward(int value){
  try{if(phone!=null)phone.state(value);}
  catch(RuntimeException|LinkageError e){Log.e("R2Graph","state fallback",e);}
 }
 public static synchronized void state(int value){
  if(value<0||value>2)return;
  lastState=value;
  BarState b=displays.get(0);
  if(b!=null)b.forward(value);
 }
 private static int read(Object result,String name){
  try{return result.getClass().getField(name).getInt(result);}
  catch(ReflectiveOperationException e){throw new IllegalStateException(name,e);}
 }
 static boolean full(int types){return (types&WindowInsets.Type.statusBars())==0;}
 static boolean immersive(int types,int behavior){
  return (types&WindowInsets.Type.navigationBars())==0 &&
   behavior==WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE;
 }
 public static boolean fullscreen(Object r){return full(read(r,"mRequestedVisibleTypes"));}
 public static boolean immersive(Object r){return immersive(read(r,"mRequestedVisibleTypes"),read(r,"mBehavior"));}
 public static synchronized void start(int id,Object result){
  if(result==null)return;
  try{
   BarState b=new BarState(id);
   Registration.dispatch(b,result);
   displays.put(id,b);
   if(id==0)b.forward(lastState);
   Log.i(TAG,"BaseStatusBar.start dispatch display="+id+" appearance="+b.appearance+" regions="+b.regions+" navIme="+b.navIme+" fullscreen="+b.mAppFullscreen+" immersive="+b.mAppImmersive+" ime="+b.vis+" switcher="+b.switcher);
  }catch(RuntimeException|LinkageError e){Log.w(TAG,"registration fallback",e);}
 }
 public void onSystemBarAppearanceChangedSmt(int id,int flags,Object[] cuts,boolean nav,Object decoration){
  if(id!=mDisplayId)return;
  appearance=flags;regions=cuts==null?0:cuts.length;navIme=nav;
 }
 public void setFullscreenState(boolean f,boolean i){
  mAppFullscreen=f;mAppImmersive=i;
  if(delivered++<32)Log.i("R2Graph","onFullscreenStateChanged display="+mDisplayId+" fullscreen="+f+" immersive="+i);
 }
 public void setImeWindowStatus(int id,int v,int disposition,boolean show){
  if(id!=mDisplayId||(vis==v&&back==disposition&&switcher==show))return;
  vis=v;back=disposition;switcher=show;
  if(changes++<32)Log.i(TAG,"ime display="+id+" vis="+v+" back="+back+" switcher="+show);
 }
 public static synchronized void ime(int id,int value,int disposition,boolean show){
  BarState b=displays.get(id);if(b!=null)b.setImeWindowStatus(id,value,disposition,show);
 }
 public static synchronized void attributes(int id,int flags,Object[] areas,boolean nav,int behavior,int types){
  BarState b=displays.get(id);if(b==null)return;
  try{
   b.onSystemBarAppearanceChangedSmt(id,flags,areas,nav,null);
   b.top(id,full(types),immersive(types,behavior));
  }catch(RuntimeException|LinkageError e){displays.remove(id);Log.w(TAG,"attributes fallback",e);}
 }
 public static synchronized boolean isFullscreen(int id){
  BarState b=displays.get(id);return b!=null&&b.mAppFullscreen;
 }
}
