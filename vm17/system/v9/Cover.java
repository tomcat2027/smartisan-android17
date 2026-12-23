package local.r2os.kit;
import android.app.*;
import android.content.*;
import android.os.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;
import java.io.*;
public class Cover extends Activity{
 FrameLayout cover;
 KeyguardManager km;
 int width;
 float start;
 boolean leaving;
 int px(int v){return Math.round(width*v/1080f);}
 Drawable art(String name){
  try(InputStream s=getAssets().open(name)){return Drawable.createFromStream(s,name);}
  catch(Exception e){return null;}
 }
 TextClock label(String small,String full,int size){
  TextClock c=new TextClock(this);c.setFormat12Hour(small);c.setFormat24Hour(full);
  c.setSingleLine();c.setIncludeFontPadding(false);c.setGravity(Gravity.CENTER);
  c.setTextSize(0,px(size));c.setTextColor(Color.WHITE);c.setShadowLayer(px(4),0,px(2),0x88000000);
  return c;
 }
 public void onCreate(Bundle state){
  super.onCreate(state);km=getSystemService(KeyguardManager.class);
  if(km.isDeviceSecure()){finish();return;}
  setShowWhenLocked(true);getWindow().setDecorFitsSystemWindows(false);
  getWindow().getDecorView();getWindow().getInsetsController().hide(WindowInsets.Type.navigationBars());
  width=getWindowManager().getCurrentWindowMetrics().getBounds().width();
  cover=new FrameLayout(this);setContentView(cover);
  ImageView wall=new ImageView(this);wall.setScaleType(ImageView.ScaleType.CENTER_CROP);wall.setImageDrawable(art("lock.jpg"));cover.addView(wall,-1,-1);
  View shade=new View(this);shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0,0x21000000,0x74000000}));
  cover.addView(shade,new FrameLayout.LayoutParams(-1,px(425),Gravity.BOTTOM));
  LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER);
  TextClock time=label("h:mm","HH:mm",96);time.setTypeface(Typeface.create("sans-serif-light",0));
  bar.addView(time);TextClock half=label("a","",33);half.setPadding(px(12),px(31),0,0);bar.addView(half);
  LinearLayout date=new LinearLayout(this);date.setOrientation(1);date.setGravity(17);date.setPadding(px(24),0,0,0);
  date.addView(label("EEEE","EEEE",27));date.addView(label("MM.dd","MM.dd",27));bar.addView(date);
  FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-2,px(174),81);lp.bottomMargin=px(15);cover.addView(bar,lp);
  FrameLayout.LayoutParams[] corners=new FrameLayout.LayoutParams[2];
  for(int i=0;i<2;i++){
   String name=i==1?"camera":"calculator";ImageView v=new ImageView(this);
   StateListDrawable icons=new StateListDrawable();
   icons.addState(new int[]{android.R.attr.state_pressed},art(name+"_icon_actived.png"));icons.addState(new int[]{},art(name+"_icon.png"));
   v.setImageDrawable(icons);v.setContentDescription(i==1?"相机":"计算器");
   FrameLayout.LayoutParams icon=new FrameLayout.LayoutParams(px(153),px(153),i==0?83:85);
   corners[i]=icon;icon.leftMargin=icon.rightMargin=px(18);icon.bottomMargin=px(24);cover.addView(v,icon);
   v.setOnClickListener(z->dismiss(name));
  }
  cover.setOnApplyWindowInsetsListener((v,insets)->{
   int bottom=Math.max(px(120),insets.getInsetsIgnoringVisibility(WindowInsets.Type.navigationBars()).bottom);
   lp.bottomMargin=px(15)+bottom;
   for(FrameLayout.LayoutParams icon:corners)icon.bottomMargin=px(24)+bottom;
   v.requestLayout();return insets;
  });
 }
 public void onWindowFocusChanged(boolean focused){
  super.onWindowFocusChanged(focused);
  if(focused&&!leaving){
   WindowInsetsController w=getWindow().getInsetsController();
   if(w!=null){w.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);w.hide(WindowInsets.Type.navigationBars());}
  }
 }
 protected void onResume(){super.onResume();if(km!=null&&km.isDeviceSecure())finish();}
 void restore(){
  leaving=false;
  cover.animate().translationY(0).setDuration(230).setInterpolator(new DecelerateInterpolator(1.8f)).start();
 }
 void dismiss(String target){
  if(leaving)return;
  if(km.isDeviceSecure()||!km.isKeyguardLocked()){finish();return;}
  leaving=true;
  km.requestDismissKeyguard(this,new KeyguardManager.KeyguardDismissCallback(){
   public void onDismissSucceeded(){
    if(isFinishing()||isDestroyed())return;
    if(target!=null)try{startActivity(new Intent().setComponent(ComponentName.unflattenFromString(target.equals("camera")?"com.r2smart.camera2/com.android.camera.CameraLauncher":"com.smartisanos.calculator/.Calculator")));}catch(Exception ignored){}
    int id=getResources().getIdentifier("lock_screen_exit","anim",getPackageName());
    Animation exit=AnimationUtils.loadAnimation(Cover.this,id);
    exit.setAnimationListener(new Animation.AnimationListener(){
     public void onAnimationStart(Animation a){android.util.Log.i("R2Cover","lock_screen_exit duration="+a.getDuration());}
     public void onAnimationRepeat(Animation a){}
     public void onAnimationEnd(Animation a){finish();overridePendingTransition(0,0);}
    });
    cover.startAnimation(exit);
   }
   public void onDismissError(){finish();}
   public void onDismissCancelled(){restore();}
  });
 }
 public boolean onTouchEvent(MotionEvent e){
  if(leaving)return true;
  float distance=start-e.getRawY();
  switch(e.getActionMasked()){
   case 0:cover.animate().cancel();start=e.getRawY();break;
   case 2:cover.setTranslationY(-Math.min(px(240),Math.max(0,distance)*.45f));break;
   case 1:if(distance>px(160))dismiss(null);else restore();break;
   case 3:restore();break;
  }
  return true;
 }
}
