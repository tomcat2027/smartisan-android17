package r2;
import android.content.*;
import android.app.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.os.*;
import android.util.Log;
import java.util.ArrayList;
import java.util.concurrent.*;
public final class Overview extends FrameLayout{
 static Overview shown;
 static final ExecutorService worker=Executors.newSingleThreadExecutor();
 final WindowManager wm;
 final ActivityManager am;
 final int width,height,card,gap,top;
 final ArrayList<ActivityManager.RecentTaskInfo> tasks=new ArrayList<>();
 final LinearLayout row;
 final HorizontalScrollView strip;
 volatile boolean closing;boolean confirm;
 final BroadcastReceiver receiver=new BroadcastReceiver(){
  public void onReceive(Context c,Intent i){close();}
 };
 int dp(float x){return Math.round(getResources().getDisplayMetrics().density*x);}
 public static boolean toggle(Context c){
  try{
   if(shown!=null){shown.close();return true;}
   if(c.getSystemService(KeyguardManager.class).isKeyguardLocked()||c.getSystemService(ActivityManager.class).getLockTaskModeState()!=0)return false;
   if(c.getResources().getConfiguration().orientation!=1)return false;
   return new Overview(c).open();
  }catch(Exception|LinkageError e){Log.w("R2Tasks","system fallback",e);return false;}
 }
 Overview(Context c)throws Exception{
  super(c);wm=c.getSystemService(WindowManager.class);am=c.getSystemService(ActivityManager.class);
  Rect bounds=wm.getCurrentWindowMetrics().getBounds();width=bounds.width();height=bounds.height();
  card=width-2*dp(84);gap=dp(21.6f);top=dp(124);
  row=new LinearLayout(c);
  strip=new HorizontalScrollView(c){
   int origin,direction;
   public void fling(int v){direction=Math.abs(v)>=dp(600)?Integer.signum(v):0;}
   public boolean onTouchEvent(MotionEvent e){
    if(e.getActionMasked()==0){direction=0;origin=Math.round(getScrollX()/(float)(card+gap));}
    boolean ok=super.onTouchEvent(e);
    if(e.getActionMasked()==1||e.getActionMasked()==3){
     int target=Math.round(getScrollX()/(float)(card+gap));
     if(e.getActionMasked()==1&&target==origin)target+=direction;
     final int x=Math.max(0,Math.min(tasks.size()-1,target))*(card+gap);
     post(()->smoothScrollTo(x,0));
    }
    return ok;
   }
  };
  strip.setHorizontalScrollBarEnabled(false);strip.setOverScrollMode(OVER_SCROLL_NEVER);
  strip.addView(row,-2,-1);row.setPadding((width-card-gap)/2,0,(width-card-gap)/2,0);
  strip.setOnScrollChangeListener((v,x,y,a,b)->scale(x));
  setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xff0e091c,0xff171829,0xff1e2433}));
  setOnClickListener(v->close());
  for(ActivityManager.RecentTaskInfo item:am.getRecentTasks(24,0)){
   if(item.baseIntent==null||item.baseIntent.hasCategory(Intent.CATEGORY_HOME)||item.baseIntent.hasCategory("android.intent.category.RECENTS"))continue;
   if((item.baseIntent.getFlags()&Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)!=0)continue;
   ComponentName who=item.baseActivity!=null?item.baseActivity:item.baseIntent.getComponent();
   if(who==null||who.getPackageName().equals("com.smartisanos.launcher")||who.getPackageName().equals("com.android.launcher3")||who.getPackageName().equals("local.r2os.kit"))continue;
   if(item.getClass().getField("userId").getInt(item)!=android.os.Process.myUserHandle().hashCode())continue;
   if(item.persistentId<0)continue;
   try{addTask(item,who);}catch(Exception e){Log.w("R2Tasks","skip unavailable activity");}
  }
  LayoutParams lp=new LayoutParams(-1,Math.min(height-top-dp(120),Math.round(card*height/(float)width)+dp(58.4f)));lp.topMargin=top-dp(58.4f);addView(strip,lp);
  ImageButton clear=new ImageButton(c);clear.setBackground(null);clear.setScaleType(ImageView.ScaleType.FIT_CENTER);
  clear.setPadding(0,0,0,0);clear.setImageDrawable(Controls.pair(c,"recents_clear_bt_normal","recents_clear_bt_pressed"));
  clear.setContentDescription("清理最近任务");LayoutParams button=new LayoutParams(dp(57.6f),dp(57.6f),81);button.bottomMargin=dp(112);addView(clear,button);
  TextView note=new TextView(c);note.setTextColor(0xffeeeeee);note.setTextSize(14);note.setGravity(17);
  LayoutParams label=new LayoutParams(-1,dp(34),81);label.bottomMargin=dp(75);addView(note,label);
  clear.setOnClickListener(v->{
   if(!confirm){confirm=true;note.setText("再次点击清理最近任务");postDelayed(()->{confirm=false;note.setText("");},2600);return;}
   for(ActivityManager.RecentTaskInfo task:tasks)remove(task.persistentId);close();
  });
  if(tasks.isEmpty()){clear.setVisibility(GONE);strip.setVisibility(GONE);TextView empty=new TextView(c);empty.setText("暂无最近任务");empty.setGravity(17);empty.setTextColor(-1);empty.setTextSize(16);addView(empty,-1,-1);}
 }
 final java.util.Map<View,Preview> previews=new java.util.HashMap<>();
 final class Preview{
  final ImageView screen;
  final Drawable fallback;
  final int tid;
  int generation;
  boolean loaded;
  Preview(ImageView v,Drawable f,int id){screen=v;fallback=f;tid=id;}
  void update(boolean near){
   if(near==loaded)return;
   loaded=near;
   int token=++generation;
   if(!near){screen.setScaleType(ImageView.ScaleType.CENTER_INSIDE);screen.setImageDrawable(fallback);return;}
   load(screen,tid,this,token);
  }
 }
 void scale(int x){
  for(int i=0;i<row.getChildCount();i++){
   View v=row.getChildAt(i);
   Preview preview=previews.get(v);
   if(preview!=null)preview.update(Math.abs(i-x/(float)(card+gap))<=2);
   float offset=Math.min(1,Math.abs(i-x/(float)(card+gap)));
   float f=TaskMotion.fraction(offset),n=TaskMotion.scale(f);
   v.setScaleX(n);v.setScaleY(n);v.setAlpha(1-.25f*f);
  }
 }
 void addTask(ActivityManager.RecentTaskInfo item,ComponentName who)throws Exception{
  Context c=getContext();android.content.pm.PackageManager pm=c.getPackageManager();
  android.content.pm.ActivityInfo info=pm.getActivityInfo(who,0);
  CharSequence name=info.applicationInfo.loadLabel(pm);Drawable icon=info.applicationInfo.loadIcon(pm);
  LinearLayout outer=new LinearLayout(c);outer.setOrientation(1);outer.setGravity(1);
  ImageView badge=new ImageView(c);badge.setImageDrawable(icon);outer.addView(badge,dp(48),dp(48));
  ImageView screen=new ImageView(c);screen.setScaleType(ImageView.ScaleType.CENTER_INSIDE);screen.setImageDrawable(icon);
  GradientDrawable bg=new GradientDrawable();bg.setColor(0xffe6e6e6);bg.setCornerRadius(dp(26.4f));
  screen.setBackground(bg);screen.setClipToOutline(true);screen.setElevation(dp(3));
  LinearLayout.LayoutParams pic=new LinearLayout.LayoutParams(card,0,1);pic.topMargin=dp(10.4f);outer.addView(screen,pic);
  badge.setContentDescription(name);
  int tid=item.persistentId;
  outer.setContentDescription(name);outer.setOnClickListener(v->{
   if(c.getSystemService(KeyguardManager.class).isKeyguardLocked()){close();return;}
   try{
    Object service=Class.forName("android.app.ActivityTaskManager").getMethod("getService").invoke(null);
    int result=(int)Class.forName("android.app.IActivityTaskManager")
      .getMethod("startActivityFromRecents",int.class,Bundle.class).invoke(service,tid,null);
    if(result<0)throw new IllegalStateException("start result "+result);
    Log.i("R2Tasks","switch "+tid+" result="+result);
    close();
   }catch(Exception e){Log.w("R2Tasks","switch failed",e);Toast.makeText(c,"无法恢复该任务",Toast.LENGTH_SHORT).show();}
  });
  outer.setOnTouchListener(new OnTouchListener(){
   float startX,startY;boolean drag;
   public boolean onTouch(View v,MotionEvent e){
    float delta=e.getRawY()-startY;
    switch(e.getActionMasked()){
     case 0:startY=e.getRawY();startX=e.getRawX();drag=false;break;
     case 2:if(!drag&&delta< -dp(12)&&-delta>Math.abs(e.getRawX()-startX)*1.3f){drag=true;v.getParent().requestDisallowInterceptTouchEvent(true);v.cancelLongPress();}
      if(drag){v.setTranslationY(Math.min(0,delta));return true;}break;
     case 1:case 3:if(drag){
      v.setPressed(false);
      if(e.getActionMasked()==1&&delta< -dp(140)&&remove(tid)){
       v.animate().translationY(-height).setDuration(170).withEndAction(()->{previews.remove(v);row.removeView(v);tasks.remove(item);if(tasks.isEmpty())close();else scale(strip.getScrollX());}).start();
      }else v.animate().translationY(0).setDuration(160).start();return true;
     }
    }return false;
   }
  });
  LinearLayout.LayoutParams cell=new LinearLayout.LayoutParams(card,-1);cell.leftMargin=gap/2;cell.rightMargin=gap-gap/2;
  row.addView(outer,cell);tasks.add(item);
  previews.put(outer,new Preview(screen,icon,tid));
 }
 void load(ImageView screen,int tid,Preview preview,int token){
  Context c=getContext();
  worker.execute(()->{
   try{
    if(closing||c.getSystemService(KeyguardManager.class).isKeyguardLocked())return;
    Class<?> wrapper=Class.forName("com.android.systemui.shared.system.ActivityManagerWrapper");
    Object data=wrapper.getMethod("getTaskThumbnail",int.class).invoke(null,tid);
    if(data==null||!data.getClass().getField("isRealSnapshot").getBoolean(data))return;
    Bitmap shot=(Bitmap)data.getClass().getField("thumbnail").get(data);
    if(shot!=null)post(()->{if(!closing&&token==preview.generation&&screen.isAttachedToWindow()){screen.setScaleType(ImageView.ScaleType.CENTER_CROP);screen.setImageBitmap(shot);}});
   }catch(Exception|LinkageError e){Log.d("R2Tasks","thumbnail unavailable");}
  });
 }
 boolean remove(int id){
  try{Object service=Class.forName("android.app.ActivityTaskManager").getMethod("getService").invoke(null);
   return (boolean)Class.forName("android.app.IActivityTaskManager").getMethod("removeTask",int.class).invoke(service,id);
  }catch(Exception e){Log.w("R2Tasks","remove",e);return false;}
 }
 boolean open(){
  IntentFilter events=new IntentFilter(Intent.ACTION_CLOSE_SYSTEM_DIALOGS);events.addAction(Intent.ACTION_SCREEN_OFF);
  events.addAction("android.intent.action.USER_SWITCHED");
  getContext().registerReceiver(receiver,events,Context.RECEIVER_NOT_EXPORTED);
  WindowManager.LayoutParams p=new WindowManager.LayoutParams(-1,-1,2017,WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,PixelFormat.TRANSLUCENT);
  p.setTitle("R2Recents");p.setFitInsetsTypes(0);p.layoutInDisplayCutoutMode=3;
  try{wm.addView(this,p);}catch(RuntimeException e){getContext().unregisterReceiver(receiver);throw e;}
  shown=this;
  try{
   if(wm.isCrossWindowBlurEnabled()){
    p.flags|=WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
    p.setBlurBehindRadius(dp(32));wm.updateViewLayout(this,p);
    setBackgroundColor(0x90000000);
   }
  }catch(RuntimeException ignored){}
  post(()->{if(!closing&&findOnBackInvokedDispatcher()!=null)findOnBackInvokedDispatcher().registerOnBackInvokedCallback(0,this::close);});
  post(()->{if(!closing)scale(0);});setAlpha(0);setTranslationY(dp(32));animate().alpha(1).translationY(0).setDuration(220).start();
  Log.i("R2Tasks","opened tasks="+tasks.size());return true;
 }
 public boolean dispatchKeyEvent(KeyEvent e){if(e.getKeyCode()==4){if(e.getAction()==1)close();return true;}return super.dispatchKeyEvent(e);}
 void close(){
  if(closing)return;closing=true;shown=null;getContext().unregisterReceiver(receiver);
  if(getParent()!=null)wm.removeViewImmediate(this);
 }
}
