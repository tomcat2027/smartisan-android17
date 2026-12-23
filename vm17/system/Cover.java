package local.r2os.kit;
import android.app.*;
import android.content.*;
import android.os.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.io.*;
public class Cover extends Activity{
 float y;
 boolean leaving;
 FrameLayout cover;
 KeyguardManager km;
 public void onCreate(Bundle state){
  super.onCreate(state);km=getSystemService(KeyguardManager.class);
  if(km.isDeviceSecure()){finish();return;}
  setShowWhenLocked(true);getWindow().setDecorFitsSystemWindows(false);
  getWindow().getDecorView();getWindow().getInsetsController().hide(WindowInsets.Type.navigationBars());
  FrameLayout f=new FrameLayout(this);setContentView(f);cover=f;
  ImageView wall=new ImageView(this);wall.setScaleType(ImageView.ScaleType.CENTER_CROP);
  try(InputStream s=getAssets().open("lock.jpg")){wall.setImageBitmap(BitmapFactory.decodeStream(s));}catch(Exception ignored){}
  f.addView(wall,-1,-1);int w=getWindowManager().getCurrentWindowMetrics().getBounds().width();
  for(int i=0;i<2;i++){
   TextClock c=new TextClock(this);String fmt=i==0?"H:mm":"EEEE   MM.dd";c.setFormat12Hour(fmt);c.setFormat24Hour(fmt);c.setGravity(17);c.setTextColor(-1);c.setTextSize(0,w*(i==0?.084f:.032f));c.setShadowLayer(6,0,2,0x55000000);
   FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-2,-2,81);lp.bottomMargin=w*(i==0?35:137)/1080;f.addView(c,lp);
  }
  for(int i=0;i<2;i++){
   ImageView v=new ImageView(this);String name=i==1?"camera":"calculator";
   try(InputStream s=getAssets().open(name+"_icon.png")){v.setImageBitmap(BitmapFactory.decodeStream(s));}catch(Exception ignored){}
   int a=w/6;v.setPadding(a/4,a/4,a/4,a/4);FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(a,a,i==0?83:85);f.addView(v,lp);
   v.setOnClickListener(z->dismiss(name));
  }
 }
 void dismiss(String target){
  if(leaving)return;
  if(!km.isKeyguardLocked()){finish();return;}
  km.requestDismissKeyguard(this,new KeyguardManager.KeyguardDismissCallback(){
   public void onDismissSucceeded(){
    if(target!=null)try{startActivity(new Intent().setComponent(ComponentName.unflattenFromString(target.equals("camera")?"com.r2smart.camera2/com.android.camera.CameraLauncher":"com.smartisanos.calculator/.Calculator")));}catch(Exception ignored){}
    leaving=true;
    cover.animate().translationY(-cover.getHeight()).alpha(0f).setDuration(200)
      .setInterpolator(new android.view.animation.AccelerateInterpolator())
      .withEndAction(()->{finish();overridePendingTransition(0,0);}).start();
   }
   public void onDismissError(){finish();}
  });
 }
 public boolean onTouchEvent(MotionEvent e){
  if(e.getAction()==0)y=e.getY();if(e.getAction()==1&&y-e.getY()>160)dismiss(null);return true;
 }
}
