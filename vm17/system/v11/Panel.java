package r2;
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
import com.android.systemui.qs.SmartisanQSContainer;
public class Panel extends ContextThemeWrapper {
 static final Handler main=new Handler(Looper.getMainLooper());
 static final String TAG="R2SystemUI";
 static volatile NotificationListenerService service;
 static Panel active;
 static boolean registered;
 static java.lang.ref.WeakReference<View> top=new java.lang.ref.WeakReference<>(null);
 public static void transientBar(int display,int types,boolean gesture){
  android.util.Log.d(TAG,"transient "+display+" types="+types+" gesture="+gesture);
  if(display!=0||!gesture||(types&WindowInsets.Type.statusBars())==0)return;
  main.post(()->{
   View bar=top.get();
   if(bar==null||active!=null)return;
   Context c=bar.getContext();
   if(c.getSystemService(KeyguardManager.class).isKeyguardLocked()||!c.getSystemService(PowerManager.class).isInteractive()||Settings.Secure.getInt(c.getContentResolver(),"user_setup_complete",0)==0)return;
   try{new Panel(c,false);}catch(Throwable e){android.util.Log.w(TAG,"fullscreen",e);}
  });
 }
 static float firstX,firstY;
 static boolean shown,tracking;
 final Grid root;
 final SmartisanQSContainer window;
 final WindowManager wm;
 boolean qs,searching;
 String filter="";
 ScrollView resultList;
 void switchTo(boolean page){
  if(page==qs&&!searching)return;
  searching=false;filter="";qs=page;refresh();
  for(int i=0;i<root.getChildCount();i++){
   View v=root.getChildAt(i);
   int top=((FrameLayout.LayoutParams)v.getLayoutParams()).topMargin;
   if(top>y(305)&&top<y(2150)){
    v.setTranslationX(x(page?62:-62));v.setAlpha(.3f);
    v.animate().translationX(0).alpha(1f).setDuration(175).start();
   }
  }
 }
 void search(){
  searching=!searching;filter="";refresh();
 }
 void header(){
  if(!searching){
   TextView time=text("",100,ink,54,133,286,163);time.setGravity(19);time.setTypeface(Typeface.create("sans-serif-light",0));
   TextView half=text("",30,ink,340,167,110,54);half.setGravity(19);
   TextView day=text("",28,ink,340,209,100,50);day.setGravity(19);
   TextView date=text("",28,ink,445,209,180,50);date.setGravity(19);
   FactoryTime.attach(time,half,day,date);
   AlarmManager.AlarmClockInfo alarm=FactorySignals.next;
   if(alarm!=null){
    ImageView bell=new ImageView(this);bell.setImageDrawable(asset("stat_sys_alarm"));bell.setColorFilter(ink);put(bell,688,198,42,42);
    TextView upcoming=text(android.text.format.DateFormat.getTimeFormat(this).format(new Date(alarm.getTriggerTime())),32,ink,735,180,186,76);
    upcoming.setOnClickListener(v->{try{finish();alarm.getShowIntent().send();}catch(Exception ignored){}});
   }
   ImageView btn=new ImageView(this);btn.setContentDescription(qs?"设置":"搜索通知");
   StateListDrawable icons=new StateListDrawable();
   icons.addState(new int[]{android.R.attr.state_pressed},asset(qs?"noti_setting_btn_bg_pressed":"statusbar_expand_header_search_pressed"));
   icons.addState(new int[]{},asset(qs?"noti_setting_btn_bg_normal":"statusbar_expand_header_search_btn"));
   btn.setImageDrawable(icons);
   if(!qs){btn.setColorFilter(ink);btn.setPadding(0,y(20),0,y(20));}
   put(btn,945,143,142,140);
   btn.setOnClickListener(v->{if(qs)go(Settings.ACTION_SETTINGS);else search();});
  }else{
   EditText entry=new EditText(this);entry.setHint("搜索通知");entry.setTextColor(ink);entry.setSingleLine(true);
   entry.setTextSize(0,x(38));entry.setPadding(x(36),0,x(36),0);entry.setBackground(box(0xffefefef,0x16000000,20));
   entry.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING|android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
   put(entry,35,159,857,105);
   text("取消",36,blue,900,145,158,132).setOnClickListener(v->search());
   entry.addTextChangedListener(new android.text.TextWatcher(){
    public void beforeTextChanged(CharSequence a,int b,int c,int d){}
    public void onTextChanged(CharSequence a,int b,int c,int d){}
    public void afterTextChanged(android.text.Editable a){filter=a.toString().toLowerCase(Locale.ROOT);if(resultList!=null)root.removeView(resultList);notices();}
   });
   entry.post(()->{if(active==this&&entry.isAttachedToWindow()){entry.requestFocus();getSystemService(android.view.inputmethod.InputMethodManager.class).showSoftInput(entry,0);}});
  }
 }
 int ink=0xff666666,blue=0xff388aff;
 HashMap<String,Drawable.ConstantState> cache=new HashMap<>();
 static void close(){if(active!=null)active.finish();}
 public static void listener(NotificationListenerService s){
  service=s;
  main.post(()->{if(active!=null&&!active.qs&&!active.searching)active.refresh();});
 }
 public static void bind(View bar){
  top=new java.lang.ref.WeakReference<>(bar);if(registered)return;
  Context c=bar.getContext();
  try{
   IntentFilter f=new IntentFilter(Intent.ACTION_SCREEN_OFF);
   f.addAction(Intent.ACTION_CLOSE_SYSTEM_DIALOGS);
   f.addAction(Intent.ACTION_SCREEN_ON);
   c.registerReceiver(new BroadcastReceiver(){
    public void onReceive(Context ctx,Intent intent){
     close();
     if(!Intent.ACTION_SCREEN_OFF.equals(intent.getAction()))return;
     KeyguardManager k=ctx.getSystemService(KeyguardManager.class);
     if(k.isDeviceSecure()||Settings.Secure.getInt(ctx.getContentResolver(),"user_setup_complete",0)==0)return;
     try{
      Intent cover=new Intent().setClassName("local.r2os.kit","local.r2os.kit.Cover").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS|Intent.FLAG_ACTIVITY_NO_ANIMATION);
      ctx.startActivity(cover);android.util.Log.i(TAG,"screen off -> Cover");
     }catch(RuntimeException e){android.util.Log.w(TAG,"cover",e);}
    }
   },f,Context.RECEIVER_NOT_EXPORTED);
   registered=true;
   android.util.Log.i(TAG,"status bar attached");
  }catch(Exception e){android.util.Log.w(TAG,"initialization",e);}
 }
 public static boolean pull(View bar,MotionEvent ev){
  try{
   Context c=bar.getContext();int action=ev.getActionMasked();
   if(action==0){
    shown=false;tracking=false;
    if(c.getSystemService(KeyguardManager.class).isKeyguardLocked()||Settings.Secure.getInt(c.getContentResolver(),"user_setup_complete",0)==0)return false;
    firstX=ev.getRawX();firstY=ev.getRawY();tracking=true;
   }
   if(!tracking)return false;
   if(shown&&active!=null&&active.following)active.follow(ev);
   if(action==1||action==3)tracking=false;
   if(!shown&&action==2&&ev.getRawY()-firstY>ViewConfiguration.get(c).getScaledTouchSlop()*2){
    shown=true;
    if(active==null){
     Panel opened=new Panel(c,firstX>bar.getWidth()*.68f);
     opened.following=true;opened.follow(ev);
    }
   }
   return true;
  }catch(Throwable e){android.util.Log.e(TAG,"pull",e);tracking=false;return false;}
 }
 public static class Grid extends FrameLayout{
  Panel host;
  public Grid(Panel ctx){super(ctx);host=ctx;}
  public void setExpanded(boolean b){setActivated(b);}
  public void setListening(boolean b){setEnabled(b);}
  protected void onMeasure(int w,int h){
   super.onMeasure(w,MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(h),MeasureSpec.EXACTLY));
  }
  public boolean dispatchTouchEvent(MotionEvent ev){return host.gesture(ev)||super.dispatchTouchEvent(ev);}
  public boolean dispatchKeyEvent(KeyEvent ev){
   if(ev.getKeyCode()==KeyEvent.KEYCODE_BACK){if(ev.getAction()==1)host.finish();return true;}
   return super.dispatchKeyEvent(ev);
  }
 }
 Panel(Context ctx,boolean right){
  super(ctx,android.R.style.Theme_Material_Light_NoActionBar);
  qs=right;wm=ctx.getSystemService(WindowManager.class);
  window=new SmartisanQSContainer(this,null);root=new Grid(this);
  root.setId(0xa317);root.setBackgroundColor(Color.TRANSPARENT);
  window.addView(root,-1,-1);window.onFinishInflate();window.setListening(true);
  root.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(r!=or||b!=ob)refresh();});
  WindowManager.LayoutParams p=new WindowManager.LayoutParams(-1,-1,2017,WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,PixelFormat.TRANSLUCENT);
  p.setTitle("SmartisanQSContainer");p.setFitInsetsTypes(WindowInsets.Type.navigationBars());p.setFitInsetsIgnoringVisibility(true);
  p.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
  p.gravity=Gravity.TOP|Gravity.START;
  wm.addView(window,p);active=this;
  window.post(()->{if(active==this&&window.findOnBackInvokedDispatcher()!=null)window.findOnBackInvokedDispatcher().registerOnBackInvokedCallback(0,this::finish);});
  window.setTranslationY(-getResources().getDisplayMetrics().heightPixels*.78f);
  window.post(()->{if(!following&&active==this)settle(true);});
  android.util.Log.i(TAG,"SmartisanQSContainer shown qs="+right+" listener="+(service!=null));
 }
 void refresh(){try{render();}catch(RuntimeException e){android.util.Log.e(TAG,"render",e);finish();}}
 public void startActivity(Intent i){finish();super.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}
 void finish(){
  if(active!=this)return;active=null;main.removeCallbacks(fallback);window.animate().cancel();
  try{window.setListening(false);wm.removeViewImmediate(window);}catch(Exception e){android.util.Log.w(TAG,"close",e);}
 }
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
  try(InputStream in=getAssets().open("r2/"+name+".png")){
   Drawable d=Drawable.createFromStream(in,name);if(d!=null&&d.getConstantState()!=null)cache.put(name,d.getConstantState());return d;
  }catch(Exception e){return null;}
 }
 void go(String action){
  try{startActivity(new Intent(action));}catch(Exception e){startActivity(new Intent(Settings.ACTION_SETTINGS));}
 }
 void render(){
  if(root==null||root.getWidth()==0)return;

  root.removeAllViews();
  int inset=window.getRootWindowInsets()==null?y(122):window.getRootWindowInsets().getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top;
  int cap=Math.min(inset>0?inset:(top.get()!=null?top.get().getHeight():y(122)),y(132));
  root.setBackground(new InsetDrawable(new ColorDrawable(0xffc8c8c8),0,cap,0,0));root.setPadding(0,0,0,0);
  if(cap>0){View veil=new View(this);veil.setBackgroundColor(0x08000000);root.addView(veil,-1,cap);}
  header();
  text("",1,0,0,301,1080,2).setBackgroundColor(0x14000000);
  if(qs)switches();else notices();
  View footer=text("",1,0,0,2163,1080,177);footer.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xffc4c4c4,0xffe6e6e6}));
  for(int i=0;i<2;i++){
   boolean right=i==1;
   String art=right?"smartisan_widgets_btn":"smartisan_notifications_btn";
   LinearLayout group=new LinearLayout(this);group.setGravity(17);
   group.setBackground(states(art+"_normal.9",art+"_pressed.9",qs==right));
   ImageView icon=new ImageView(this);icon.setDuplicateParentStateEnabled(true);icon.setImageDrawable(states(art+"_icon_normal",art+"_icon_pressed",qs==right));
   group.addView(icon,x(42),x(42));
   TextView title=new TextView(this);title.setText(right?"开关":"通知");title.setTextColor(qs==right?0xff474747:0xff777777);title.setTextSize(0,x(34));title.setPadding(x(12),0,0,0);
   group.addView(title);group.setOnClickListener(v->switchTo(right));put(group,34+i*506,2183,506,94);
  }
  ImageView grip=new ImageView(this);grip.setImageDrawable(asset("noti_pull_down_handle"));put(grip,483,2284,114,48);
 }
 Drawable states(String normal,String pressed,boolean selected){
  StateListDrawable d=new StateListDrawable();
  d.addState(new int[]{android.R.attr.state_pressed},asset(pressed));
  d.addState(new int[]{},asset(selected?pressed:normal));
  return d;
 }
 void notices(){
  ScrollView scroll=new ScrollView(this);resultList=scroll;LinearLayout list=new LinearLayout(this);list.setOrientation(1);scroll.addView(list);put(scroll,33,321,1014,1826);
  StatusBarNotification[] all=null;try{if(service!=null)all=service.getActiveNotifications();}catch(Exception ignored){}
  if(all==null||all.length==0){if(searching)return;
   TextView empty=text(all==null?"开启通知使用权":"暂无通知",36,ink,60,450,960,150);
   if(all==null)empty.setOnClickListener(v->go(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));return;
  }
  for(StatusBarNotification item:all){if(!item.getUser().equals(android.os.Process.myUserHandle()))continue;
   Notification n=item.getNotification();if((n.flags&Notification.FLAG_GROUP_SUMMARY)!=0||(n.flags&Notification.FLAG_LOCAL_ONLY)!=0&&n.extras.isEmpty())continue;
   if(!filter.isEmpty()&&!(item.getPackageName()+" "+n.extras.getCharSequence(Notification.EXTRA_TITLE,"")+" "+n.extras.getCharSequence(Notification.EXTRA_TEXT,"")).toLowerCase(Locale.ROOT).contains(filter))continue;
   LinearLayout row=new LinearLayout(this);row.setGravity(16);row.setBackground(box(Color.WHITE,0,22));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,y(150));lp.bottomMargin=y(15);list.addView(row,lp);
   ImageView im=new ImageView(this);try{im.setImageDrawable(n.getSmallIcon().loadDrawable(this));im.setColorFilter(blue);}catch(Exception ignored){}
   im.setBackground(box(0xfffdfdfd,0xffededed,50));im.setPadding(x(22),x(22),x(22),x(22));
   LinearLayout.LayoutParams iconLp=new LinearLayout.LayoutParams(x(92),x(92));iconLp.setMargins(x(28),0,x(28),0);row.addView(im,iconLp);
   LinearLayout lines=new LinearLayout(this);lines.setOrientation(1);row.addView(lines,new LinearLayout.LayoutParams(0,-2,1));
   for(String key:new String[]{Notification.EXTRA_TITLE,Notification.EXTRA_TEXT}){
    TextView tv=new TextView(this);tv.setSingleLine(true);tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
    tv.setText(n.extras.getCharSequence(key,key.equals(Notification.EXTRA_TITLE)?item.getPackageName():""));tv.setTextSize(0,x(key.equals(Notification.EXTRA_TITLE)?32:30));tv.setPadding(0,y(2),x(26),y(2));tv.setTextColor(key.equals(Notification.EXTRA_TITLE)?ink:0xff949494);lines.addView(tv);
   }
   row.setOnClickListener(v->{try{if(n.contentIntent!=null){finish();n.contentIntent.send();}else startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,item.getPackageName()));}catch(Exception e){go("android.settings.NOTIFICATION_SETTINGS");}});
   if(item.isClearable()){
    row.setOnLongClickListener(v->{startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,item.getPackageName()));return true;});
    row.setOnTouchListener(new View.OnTouchListener(){
     float start,sy;boolean dragging;
     public boolean onTouch(View v,MotionEvent e){
      float dx=e.getRawX()-start;
      switch(e.getActionMasked()){
       case 0:start=e.getRawX();sy=e.getRawY();dragging=false;return false;
       case 2:
        if(!dragging&&Math.abs(dx)>x(35)&&Math.abs(dx)>2*Math.abs(e.getRawY()-sy)){dragging=true;v.cancelLongPress();v.getParent().requestDisallowInterceptTouchEvent(true);swiping=true;}
        if(!dragging)return false;
        v.setTranslationX(dx);v.setAlpha(Math.max(.2f,1-Math.abs(dx)/v.getWidth()));return true;
       case 1:case 3:
        if(!dragging)return false;
        v.setPressed(false);dragging=false;swiping=false;
        if(e.getActionMasked()==1&&Math.abs(dx)>v.getWidth()*.38f){
         v.animate().translationX(Math.copySign(root.getWidth(),dx)).alpha(0).setDuration(160).withEndAction(()->{
          try{if(service!=null)service.cancelNotification(item.getKey());}catch(Exception ignored){}
          main.postDelayed(()->{if(active==Panel.this&&!qs&&!searching)refresh();},180);
         }).start();
        }else v.animate().translationX(0).alpha(1).setDuration(165).start();
        return true;
      }return false;
     }
    });
   }
  }
  if(list.getChildCount()==0){TextView no=new TextView(this);no.setText(filter.isEmpty()?"暂无通知":"未找到匹配的通知");no.setGravity(17);no.setTextColor(ink);list.addView(no,-1,y(220));}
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
   case 19:if(Policy.locked!=null)return !Policy.locked;return read("accelerometer_rotation")==1;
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
   View bg=text("",1,0,l-6,t-7,254,300);bg.setBackground(states("qs_toggle_"+flag+"_bg.9","qs_toggle_"+flag+"_bg_pressed.9",false));bg.setContentDescription(names[i]+(on?"，已开启":"，已关闭"));
   ImageView im=new ImageView(this);im.setImageDrawable(asset("smartisan_qs_"+ids[i]+"_"+flag));put(im,l+85,t+72,72,72);
   text(i==2&&Boolean.TRUE.equals(Policy.restricted)?"移动数据 · 节流":names[i],30,on?blue:ink,l,t+153,242,69);bg.setOnClickListener(v->toggle(k));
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
   public void onProgressChanged(SeekBar s,int n,boolean user){if(user){WindowManager.LayoutParams p=(WindowManager.LayoutParams)window.getLayoutParams();p.screenBrightness=Math.max(.05f,n/255f);wm.updateViewLayout(window,p);}}
   public void onStartTrackingTouch(SeekBar s){}
   public void onStopTrackingTouch(SeekBar s){if(Settings.System.canWrite(Panel.this))Settings.System.putInt(getContentResolver(),"screen_brightness",Math.max(12,s.getProgress()));else go(Settings.ACTION_DISPLAY_SETTINGS);}
  });
 }
 boolean swiping,following,closing;
 final Runnable fallback=()->{if(following)settle(true);};
 float downX,downY;
 void follow(MotionEvent ev){
  main.removeCallbacks(fallback);
  int height=getResources().getDisplayMetrics().heightPixels;
  float dist=ev.getRawY()-firstY;
  if(ev.getActionMasked()==MotionEvent.ACTION_MOVE){
   window.animate().cancel();window.setTranslationY(Math.min(0,dist-height));
   main.postDelayed(fallback,460);
  }else settle(ev.getActionMasked()==MotionEvent.ACTION_CANCEL||dist>height*.14f);
 }
 void settle(boolean open){
  following=false;main.removeCallbacks(fallback);
  if(active!=this||closing)return;
  closing=!open;
  int h=Math.max(1,getResources().getDisplayMetrics().heightPixels);
  float target=open?0:-h;
  window.animate().cancel();
  window.animate().translationY(target).setDuration(120+(long)(135*Math.abs(target-window.getTranslationY())/h))
   .setInterpolator(new android.view.animation.PathInterpolator(.2f,0f,.15f,1f))
   .withEndAction(()->{if(!open)finish();}).start();
 }
 public boolean gesture(MotionEvent e){
  int a=e.getActionMasked();
  if(closing)return true;
  if(a==0){downX=e.getRawX();downY=e.getRawY();swiping=false;}
  if(swiping)return false;
  float dx=e.getRawX()-downX,dy=e.getRawY()-downY;
  if(downY>y(2000)&&Math.abs(dy)>y(32)&&Math.abs(dy)>Math.abs(dx)){
   if(a==2){window.setTranslationY(Math.min(0,dy));return true;}
   if(a==1||a==3){settle(a==3||dy> -y(260));return true;}
  }
  if(a==1&&window.getTranslationY()<0){settle(true);return true;}
  if(a==1&&Math.abs(dx)>x(260)&&Math.abs(dx)>Math.abs(dy)*2&&downY<y(1830)){switchTo(dx<0);return true;}
  return false;
 }
}
