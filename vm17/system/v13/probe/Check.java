package local.r2os.windowcheck13;
import android.app.Activity;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import android.util.Log;
import android.graphics.Color;
public class Check extends Activity {
 LinearLayout root;TextView title,body;EditText input;int step;
 final String[] names={"普通窗口","隐藏状态栏","沉浸模式","恢复系统栏","显示输入法","收起输入法"};
 public void onCreate(Bundle b){
  super.onCreate(b);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  root=new LinearLayout(this);root.setGravity(Gravity.CENTER);root.setOrientation(1);root.setBackgroundColor(0xfff4f6fa);root.setPadding(66,0,66,0);
  TextView tag=new TextView(this);tag.setText("R2OS   /   13     ·     WINDOW TEST");tag.setTextColor(0xff3164ab);tag.setTextSize(14);root.addView(tag);
  title=new TextView(this);title.setTextColor(0xff192c4b);title.setTextSize(28);title.setPadding(0,24,0,48);root.addView(title);
  body=new TextView(this);body.setTextColor(0xff435576);body.setTextSize(17);body.setGravity(Gravity.CENTER);body.setLineSpacing(16,1);root.addView(body);
  input=new EditText(this);input.setHint("仅验证键盘开合，不输入内容");input.setTextSize(16);input.setSingleLine();input.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);input.setVisibility(View.GONE);root.addView(input);
  setContentView(root);root.postDelayed(this::change,1200);
 }
 void change(){
  if(isFinishing()||isDestroyed())return;
  if(step==6){Log.i("R2WindowTest","DONE");finishAndRemoveTask();return;}
  title.setText(names[step]);body.setText("检查窗口状态…");
  WindowInsetsController c=root.getWindowInsetsController();
  switch(step){
   case 0:c.show(WindowInsets.Type.systemBars());break;
   case 1:c.hide(WindowInsets.Type.statusBars());break;
   case 2:c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);c.hide(WindowInsets.Type.systemBars());break;
   case 3:c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_DEFAULT);c.show(WindowInsets.Type.systemBars());break;
   case 4:input.setVisibility(View.VISIBLE);input.requestFocus();input.postDelayed(()->c.show(WindowInsets.Type.ime()),250);break;
   case 5:c.hide(WindowInsets.Type.ime());input.clearFocus();break;
  }
  root.postDelayed(this::check,1650);
 }
 String state(boolean b){return b?"显示":"隐藏";}
 void check(){
  if(isFinishing()||isDestroyed())return;
  WindowInsets w=root.getRootWindowInsets();
  boolean s=w.isVisible(WindowInsets.Type.statusBars()),n=w.isVisible(WindowInsets.Type.navigationBars()),i=w.isVisible(WindowInsets.Type.ime());
  Log.i("R2WindowTest","step="+step+" status="+s+" nav="+n+" ime="+i);
  body.setText("状态栏　"+state(s)+"\n导航栏　"+state(n)+"\n输入法　"+state(i));
  step++;root.postDelayed(this::change,1350);
 }
}
