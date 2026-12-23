package local.r2os.traycheck15;
import android.app.*;
import android.os.Bundle;
import android.view.*;
import android.widget.TextView;
public class Check extends Activity {
 TextView text;
 int step=-1;
 public void onCreate(Bundle b){
  super.onCreate(b);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  text=new TextView(this);text.setGravity(17);text.setTextSize(22);setContentView(text);
  if(getIntent().getBooleanExtra("auto",false)){step=1;text.postDelayed(this::next,600);return;}
  NotificationManager m=getSystemService(NotificationManager.class);
  m.createNotificationChannel(new NotificationChannel("demo","R2OS 测试",NotificationManager.IMPORTANCE_LOW));
  for(int i=0;i<3;i++)m.notify(20+i,new Notification.Builder(this,"demo")
   .setSmallIcon(android.R.drawable.ic_dialog_info).setGroup("demo").setGroupSummary(i==2)
   .setContentTitle(new String[]{"第一条测试通知","第二条测试通知","R2OS 通知分组"}[i])
   .setContentText(i==2?"点按展开或收起":"本地测试 · 无需联网").build());
  text.setOnTouchListener((v,e)->{if(e.getActionMasked()==MotionEvent.ACTION_DOWN&&Math.abs(e.getY()-v.getHeight()/2f)<250)next();return true;});text.post(this::next);
 }
 void next(){
  step=(step+1)%3;
  WindowInsetsController c=text.getWindowInsetsController();
  c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
  if(step==2)c.hide(WindowInsets.Type.systemBars());else c.show(WindowInsets.Type.systemBars());
  int flag=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
  c.setSystemBarsAppearance(step==0?flag:0,flag);
  text.setBackgroundColor(step==0?0xfff6f7fa:0xff172945);
  text.setTextColor(step==0?0xff203450:0xffffffff);
  text.setText("R2OS   /   15\n\n"+new String[]{"浅色背景 · 深色图标","深色背景 · 浅色图标","临时系统栏 · 自动隐藏"}[step]);
 }
}
