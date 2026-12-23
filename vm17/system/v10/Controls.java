package r2;
import android.app.Dialog;
import android.content.Context;
import android.media.AudioManager;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.util.Log;
import java.io.*;
import java.util.*;
import java.lang.ref.WeakReference;
public final class Controls {
 static Drawable art(Context c,String s)throws IOException {
  try(InputStream in=c.getAssets().open("r2/"+s+".png")){
   Drawable d=Drawable.createFromStream(in,s);
   if(d==null)throw new IOException(s);
   return d;
  }
 }
 static Drawable pair(Context c,String normal,String pressed)throws IOException{
  StateListDrawable states=new StateListDrawable();
  states.addState(new int[]{android.R.attr.state_pressed},art(c,pressed));
  states.addState(new int[]{},art(c,normal));return states;
 }
 static void items(View v,List<View> out){
  if(v.getClass().getName().endsWith("GlobalActionsItem"))out.add(v);
  else if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)items(g.getChildAt(i),out);}
 }
 static CharSequence label(View v){
  if(v instanceof TextView)return ((TextView)v).getText();
  if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){CharSequence s=label(g.getChildAt(i));if(s!=null&&s.length()>0)return s;}}
  return null;
 }
 static int dp(Context c,float n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 public static void power(Dialog d){
  View decor=d.getWindow().getDecorView();
  decor.postDelayed(()->{
   try{
    if(!d.isShowing()||!(decor instanceof FrameLayout)||decor.getWidth()>decor.getHeight())return;
    View original=decor.findViewById(0x7f0a0386);
    if(original==null||!original.isShown())return;
    List<View> actions=new ArrayList<>();items(original,actions);
    Log.i("R2Controls","power items "+actions.size());
    if(actions.size()!=3)return;
    Context c=d.getContext();
    LinearLayout menu=new LinearLayout(c);menu.setOrientation(1);menu.setBackgroundColor(0xfff5f5f5);
    menu.setPadding(0,0,0,dp(c,24)+decor.getRootWindowInsets().getInsets(WindowInsets.Type.navigationBars()).bottom);
    TextView header=new TextView(c);header.setText("电源选项");header.setGravity(17);header.setTextSize(17);header.setTextColor(0xff444444);
    header.setBackground(art(c,"menu_dialog_title_bar_bg.9"));menu.addView(header,-1,dp(c,49));
    for(View a:actions){
     CharSequence text=label(a);if(text==null||!a.hasOnClickListeners())return;
     String base="menu_dialog_button_"+(text.toString().contains("紧急")?"red":"gray");
     Button b=new Button(c);b.setText(text);b.setTextSize(18);b.setTextColor(base.endsWith("red")?-1:0xff373737);
     b.setStateListAnimator(null);b.setBackground(pair(c,base+"_normal.9",base+"_pressed.9"));b.setPadding(0,0,0,0);
     b.setEnabled(a.isEnabled());b.setOnClickListener(v->{if(a.isEnabled()&&d.isShowing())a.performClick();});
     if(a.isLongClickable())b.setOnLongClickListener(v->a.isEnabled()&&d.isShowing()&&a.performLongClick());
     LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(c,59));lp.setMargins(dp(c,24),dp(c,16),dp(c,24),0);menu.addView(b,lp);
    }
    ((FrameLayout)decor).addView(menu,new FrameLayout.LayoutParams(-1,-2,80));
    original.setVisibility(View.INVISIBLE);
    menu.setTranslationY(dp(c,330));menu.setAlpha(0);menu.animate().alpha(1).translationY(0).setDuration(450).start();
    Log.i("R2Controls","power sheet");
   }catch(Exception e){Log.w("R2Controls","power fallback",e);}
  },110);
 }
 static volatile int active=3;
 static volatile WeakReference<View> slider=new WeakReference<>(null);
 public static void stream(int stream,int flags){
  if((flags&1)!=0)active=stream;
  View v=slider.get();if(v!=null)v.postInvalidateOnAnimation();
 }
 public static void volume(Dialog d){
  View decor=d.getWindow().getDecorView();
  decor.postDelayed(()->{
   try{
    View v=decor.findViewById(0x7f0a09bc);
    if(v==null||!d.isShowing()||v.getHeight()<=v.getWidth()){Log.i("R2Controls","no vertical slider");return;}
    slider=new WeakReference<>(v);
    if(!(v.getForeground() instanceof Track)){
     v.setForeground(new Track(v));

    }
    v.invalidate();
    Log.i("R2Controls","volume "+v.getWidth()+"x"+v.getHeight()+" stream="+active);
   }catch(Exception e){Log.w("R2Controls","volume fallback",e);}
  },160);
 }
 static class Track extends Drawable{
  final AudioManager audio;
  final Drawable empty,fill;
  final Drawable[] icons=new Drawable[6];
  Track(View v)throws IOException{
   Context c=v.getContext();audio=c.getSystemService(AudioManager.class);
   String base="ic_smartisan_volume_panel_";
   empty=art(c,base+"close_white_bg.9");fill=art(c,base+"open_blue_bg.9");
   icons[0]=art(c,base+"call_open");icons[2]=art(c,base+"ring_High");icons[3]=art(c,base+"media_open");icons[4]=art(c,base+"alarm_open");icons[5]=icons[2];
  }
  public void draw(Canvas canvas){
   int s=active;Rect r=getBounds();
   if(s<0||s>=icons.length||icons[s]==null||r.height()<r.width()*2)return;
   try{
    int min=audio.getStreamMinVolume(s),max=audio.getStreamMaxVolume(s),level=audio.getStreamVolume(s);
    if(max<=min)return;
    int y=r.bottom-Math.round(r.height()*(level-min)/(float)(max-min));
    canvas.drawColor(0xfffafafa);empty.setBounds(r);empty.draw(canvas);
    if(level>min){fill.setBounds(r.left,Math.min(y,r.bottom-r.width()),r.right,r.bottom);canvas.save();canvas.clipRect(r.left,y,r.right,r.bottom);fill.draw(canvas);canvas.restore();}
    Drawable icon=icons[s];int a=r.width()*3/10;
    icon.setBounds(r.centerX()-a,r.bottom-3*a,r.centerX()+a,r.bottom-a);
    icon.setTint(y<r.bottom-2*a?0xff215a9e:0xff636873);icon.draw(canvas);
   }catch(RuntimeException ignored){}
  }
  public int getOpacity(){return PixelFormat.TRANSLUCENT;}
  public void setAlpha(int a){}
  public void setColorFilter(ColorFilter f){}
 }
}
