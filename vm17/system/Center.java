package local.r2os.kit;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.provider.Settings;
import android.service.notification.*;
import android.net.wifi.WifiManager;
import android.location.LocationManager;
import android.media.AudioManager;
import java.util.*;
import java.io.*;
import java.lang.ref.WeakReference;

public class Center extends Activity{
 static WeakReference<Center> page=new WeakReference<>(null);
 static Feed service;
 public static class Feed extends NotificationListenerService{
  void refresh(){Center c=page.get();if(c!=null&&!c.qs)c.render();}
  public void onListenerConnected(){service=this;refresh();}
  public void onListenerDisconnected(){service=null;refresh();}
  public void onNotificationPosted(StatusBarNotification n){refresh();}
  public void onNotificationRemoved(StatusBarNotification n){refresh();}
 }
 public static class Tile extends SystemKit.Calc{protected String target(){return "local.r2os.kit/.Center";}}
 FrameLayout root;
 boolean qs;
 float sx,sy;
 int ink=0xff666666, blue=0xff388aff;
 HashMap<String,Drawable.ConstantState> cache=new HashMap<>();
 public void onCreate(Bundle b){
  super.onCreate(b);getWindow().setDecorFitsSystemWindows(false);
  getWindow().getDecorView();getWindow().getInsetsController().hide(WindowInsets.Type.systemBars());
  root=new FrameLayout(this);root.setBackgroundColor(0xffc8c8c8);setContentView(root);
  root.addOnLayoutChangeListener((v,l,t,r,bm,ol,ot,or,ob)->{if(r!=or||bm!=ob)render();});
  page=new WeakReference<>(this);
 }
 public void onResume(){super.onResume();render();}
 public void onPause(){super.onPause();if(page.get()==this)page.clear();}
 int x(int a){return Math.round(a*root.getWidth()/1080f);}
 int y(int a){return Math.round(a*root.getHeight()/2340f);}
 void put(View v,int l,int t,int w,int h){
  FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(x(w),y(h));p.leftMargin=x(l);p.topMargin=y(t);root.addView(v,p);
 }
 GradientDrawable box(int c,int border,int radius){
  GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(x(radius));if(border!=0)d.setStroke(x(2),border);return d;
 }
 TextView text(String s,int size,int color,int l,int t,int w,int h){
  TextView v=new TextView(this);v.setText(s);v.setTextSize(0,x(size));v.setTextColor(color);v.setGravity(17);v.setSingleLine(true);put(v,l,t,w,h);return v;
 }
 Drawable asset(String name){
  if(cache.containsKey(name))return cache.get(name).newDrawable();
  try(InputStream in=getAssets().open(name+".png")){
   Drawable d=Drawable.createFromStream(in,name);if(d!=null&&d.getConstantState()!=null)cache.put(name,d.getConstantState());return d;
  }catch(Exception e){return null;}
 }
 void go(String action){
  try{startActivity(new Intent(action));}catch(Exception e){startActivity(new Intent(Settings.ACTION_SETTINGS));}
 }
 void render(){
  if(root==null||root.getWidth()==0)return;
  page=new WeakReference<>(this);
  root.removeAllViews();
  text("",1,0,0,0,1080,122).setBackgroundColor(Color.BLACK);
  TextClock time=new TextClock(this);time.setFormat12Hour("H:mm");time.setFormat24Hour("H:mm");time.setTypeface(Typeface.create("sans-serif-light",0));time.setTextSize(0,x(100));time.setTextColor(ink);time.setGravity(19);put(time,54,130,275,163);
  Calendar now=Calendar.getInstance();
  text(android.text.format.DateFormat.format("a",now).toString(),30,ink,335,166,75,54);
  text(android.text.format.DateFormat.format("EEE   MM.dd",now).toString(),28,ink,336,209,212,50);
  TextView gear=text(qs?"⚙":"",60,ink,942,139,142,141);
  if(!qs){ImageView search=new ImageView(this);search.setImageResource(android.R.drawable.ic_menu_search);search.setColorFilter(ink);put(search,984,180,60,60);}
  gear.setOnClickListener(v->go(Settings.ACTION_SETTINGS));
  text("",1,0,0,301,1080,2).setBackgroundColor(0x14000000);
  if(qs)switches();else notices();
  View footer=text("",1,0,0,2163,1080,177);footer.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xffc4c4c4,0xffe6e6e6}));
  for(int i=0;i<2;i++){
   boolean right=i==1;TextView tab=text(right?"☷  开关":"☰  通知",33,ink,34+i*505,2194,507,72);
   tab.setBackground(box(qs==right?0x10000000:0x03ffffff,0x16000000,9));
   tab.setOnClickListener(v->{qs=right;render();});
  }
 }
 void notices(){
  ScrollView scroll=new ScrollView(this);LinearLayout list=new LinearLayout(this);list.setOrientation(1);scroll.addView(list);put(scroll,33,321,1014,1826);
  StatusBarNotification[] all=null;try{if(service!=null)all=service.getActiveNotifications();}catch(Exception ignored){}
  if(all==null||all.length==0){
   TextView empty=text(all==null?"开启通知使用权":"暂无通知",36,ink,60,450,960,150);
   if(all==null)empty.setOnClickListener(v->go(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));return;
  }
  for(StatusBarNotification item:all){
   Notification n=item.getNotification();if((n.flags&Notification.FLAG_GROUP_SUMMARY)!=0||(n.flags&Notification.FLAG_LOCAL_ONLY)!=0&&n.extras.isEmpty())continue;
   LinearLayout row=new LinearLayout(this);row.setGravity(16);row.setBackground(box(Color.WHITE,0,22));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,y(150));lp.bottomMargin=y(15);list.addView(row,lp);
   ImageView im=new ImageView(this);try{im.setImageDrawable(n.getSmallIcon().loadDrawable(this));im.setColorFilter(blue);}catch(Exception ignored){}
   im.setPadding(x(42),x(42),x(42),x(42));row.addView(im,x(150),x(150));
   LinearLayout lines=new LinearLayout(this);lines.setOrientation(1);row.addView(lines,new LinearLayout.LayoutParams(0,-2,1));
   for(String key:new String[]{Notification.EXTRA_TITLE,Notification.EXTRA_TEXT}){
    TextView tv=new TextView(this);tv.setSingleLine(true);tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
    tv.setText(n.extras.getCharSequence(key,key.equals(Notification.EXTRA_TITLE)?item.getPackageName():""));tv.setTextSize(0,x(31));tv.setTextColor(key.equals(Notification.EXTRA_TITLE)?ink:0xff949494);lines.addView(tv);
   }
   row.setOnClickListener(v->{try{if(n.contentIntent!=null)n.contentIntent.send();else startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,item.getPackageName()));}catch(Exception e){go("android.settings.NOTIFICATION_SETTINGS");}});
   if(item.isClearable())row.setOnLongClickListener(v->{if(service!=null)service.cancelNotification(item.getKey());return true;});
  }
 }
 String[] names="飞行模式 无线网络 蜂窝移动数据 VPN 个人热点 蓝牙 投屏 定位服务 夜间护眼 阅读模式 屏幕常亮 自动亮度 振动 静音 免打扰模式 省电模式 锁屏设置 手电筒 实时字幕 自动旋转屏幕".split(" ");
 String[] ids="airplane wifi signal vpn hotspot bluetooth wireless_tnt location night_shift reading_mode screen_neveroff auto_brightness vibrate mute undisturb battery_save lock_screen flashlight realtime_subtitle auto_rotation".split(" ");
 String[] actions="AIRPLANE_MODE_SETTINGS WIFI_SETTINGS DATA_ROAMING_SETTINGS VPN_SETTINGS TETHER_SETTINGS BLUETOOTH_SETTINGS CAST_SETTINGS LOCATION_SOURCE_SETTINGS NIGHT_DISPLAY_SETTINGS ACCESSIBILITY_SETTINGS DISPLAY_SETTINGS DISPLAY_SETTINGS SOUND_SETTINGS SOUND_SETTINGS ZEN_MODE_SETTINGS BATTERY_SAVER_SETTINGS SECURITY_SETTINGS DISPLAY_SETTINGS CAPTIONING_SETTINGS AUTO_ROTATE_SETTINGS".split(" ");
 static boolean torch;
 int read(String k){return Settings.System.getInt(getContentResolver(),k,0);}
 boolean state(int i){
  try{switch(i){
   case 0:return Settings.Global.getInt(getContentResolver(),"airplane_mode_on")==1;
   case 1:return getSystemService(WifiManager.class).isWifiEnabled();
   case 2:return Settings.Global.getInt(getContentResolver(),"mobile_data",0)==1;
   case 5:return Settings.Global.getInt(getContentResolver(),"bluetooth_on",0)==1;
   case 7:return getSystemService(LocationManager.class).isLocationEnabled();
   case 8:return Settings.Secure.getInt(getContentResolver(),"night_display_activated",0)==1;
   case 10:return read("screen_off_timeout")>=1200000;
   case 11:return read("screen_brightness_mode")==1;
   case 12:return read("vibrate_when_ringing")==1;
   case 13:return getSystemService(AudioManager.class).getRingerMode()!=2;
   case 14:return getSystemService(NotificationManager.class).getCurrentInterruptionFilter()>1;
   case 15:return getSystemService(PowerManager.class).isPowerSaveMode();
   case 17:return torch;
   case 19:return read("accelerometer_rotation")==1;
  }}catch(Exception ignored){}return false;
 }
 void toggle(int i){
  if(i==17){
   try{android.hardware.camera2.CameraManager cm=getSystemService(android.hardware.camera2.CameraManager.class);
    for(String id:cm.getCameraIdList())if(Boolean.TRUE.equals(cm.getCameraCharacteristics(id).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE))){cm.setTorchMode(id,!torch);torch=!torch;render();return;}
   }catch(Exception ignored){}Toast.makeText(this,"当前相机没有可用闪光灯",0).show();return;
  }
  if(i==16){go(Settings.ACTION_SECURITY_SETTINGS);return;}
  if((i==10||i==11||i==19)&&Settings.System.canWrite(this)){
   Settings.System.putInt(getContentResolver(),i==10?"screen_off_timeout":i==11?"screen_brightness_mode":"accelerometer_rotation",i==10?(state(i)?60000:1200000):(state(i)?0:1));render();return;
  }
  go("android.settings."+actions[i]);
 }
 void switches(){
  for(int i=0;i<20;i++){
   int k=i,l=32+i%4*257,t=330+i/4*302;boolean on=state(i);
   String flag=on?"on":"off";
   View bg=text("",1,0,l-6,t-7,254,300);bg.setBackground(asset("qs_toggle_"+flag+"_bg.9"));
   ImageView im=new ImageView(this);im.setImageDrawable(asset("smartisan_qs_"+ids[i]+"_"+flag));put(im,l+85,t+72,72,72);
   text(names[i],30,on?blue:ink,l,t+153,242,69);bg.setOnClickListener(v->toggle(k));
  }
  text("",1,0,33,1850,1014,123).setBackground(box(0xffcdcdcd,0x19000000,18));
  ImageView sun=new ImageView(this);sun.setImageDrawable(asset("brightness_icon"));put(sun,68,1880,64,64);
  SeekBar slider=new SeekBar(this){
   protected synchronized void onDraw(Canvas canvas){
    Paint brush=new Paint(Paint.ANTI_ALIAS_FLAG);
    float gap=getWidth()/40f,h=getHeight()/2f;
    for(int j=0;j<40;j++){brush.setColor((j+.5f)*255/40f<=getProgress()?blue:0xffe3e3e3);canvas.drawRoundRect((j+.3f)*gap,h-x(10),(j+.7f)*gap,h+x(10),x(4),x(4),brush);}
   }
  };slider.setPadding(0,0,0,0);slider.setMax(255);slider.setProgress(read("screen_brightness"));slider.setProgressTintList(android.content.res.ColorStateList.valueOf(blue));put(slider,169,1860,850,106);
  slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar s,int n,boolean user){if(user){WindowManager.LayoutParams p=getWindow().getAttributes();p.screenBrightness=Math.max(.05f,n/255f);getWindow().setAttributes(p);}}
   public void onStartTrackingTouch(SeekBar s){}
   public void onStopTrackingTouch(SeekBar s){if(Settings.System.canWrite(Center.this))Settings.System.putInt(getContentResolver(),"screen_brightness",Math.max(12,s.getProgress()));else go(Settings.ACTION_DISPLAY_SETTINGS);}
  });
 }
 float downX,downY;
 public boolean dispatchTouchEvent(MotionEvent e){
  if(e.getActionMasked()==0){downX=e.getX();downY=e.getY();}
  if(e.getActionMasked()==1){
   float dx=e.getX()-downX,dy=e.getY()-downY;
   if(Math.abs(dx)>x(260)&&Math.abs(dx)>Math.abs(dy)*2&&downY<y(1830)){qs=dx<0;render();return true;}
   if(dy< -y(260)&&downY>y(2000)){finish();return true;}
  }return super.dispatchTouchEvent(e);
 }
}
