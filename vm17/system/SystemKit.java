package local.r2os.kit;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.service.dreams.DreamService;
import android.service.quicksettings.*;
import android.view.*;
import java.io.*;
import java.util.*;
public final class SystemKit extends Activity{
 static InputStream lockSource(Context c)throws IOException{
  String src="android.resource://com.smartisanos.wallpapers/drawable/three_horse";
  try(android.database.Cursor rows=c.getContentResolver().query(android.net.Uri.parse("content://com.smartisanos.wallpaperprovider/wallpapers"),new String[]{"wallpaper_uri","wallpaper_type"},null,null,null)){
   if(rows!=null){
    boolean matched=false;
    while(rows.moveToNext())if(src.equals(rows.getString(0)))matched=true;
    android.util.Log.i("R2Walls","original database rows="+rows.getCount()+" three_horse="+matched);
    if(matched){
     InputStream in=c.getContentResolver().openInputStream(android.net.Uri.parse(src));
     if(in!=null){android.util.Log.i("R2Walls","decoded source "+src);return in;}
    }
   }
  }catch(Exception e){android.util.Log.w("R2Walls","provider fallback",e);}
  return c.getAssets().open("lock.jpg");
 }
 public void onCreate(Bundle b){
  super.onCreate(b);
  new Thread(()->{
   try(InputStream s=lockSource(this)){
    try(android.database.Cursor rows=getContentResolver().query(android.net.Uri.parse("content://com.smartisanos.expandservice.userconfig/config"),null,null,null,null)){
      android.util.Log.i("R2Ext","user config rows="+rows.getCount());
    }catch(Exception e){android.util.Log.e("R2Ext","config",e);}
    today(this);
    Bitmap art=BitmapFactory.decodeStream(s);
    Rect area=getSystemService(WindowManager.class).getMaximumWindowMetrics().getBounds();
    int w=Math.min(area.width(),area.height()),h=Math.max(area.width(),area.height());
    Bitmap fit=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
    Canvas cv=new Canvas(fit);
    int y=h-Math.round((float)art.getHeight()*w/art.getWidth());
    Paint brush=new Paint(Paint.FILTER_BITMAP_FLAG);
    BitmapShader texture=new BitmapShader(art,Shader.TileMode.CLAMP,Shader.TileMode.MIRROR);
    Matrix m=new Matrix();
    float scale=Math.max((float)w/art.getWidth(),(float)h/art.getHeight());
    m.setScale(scale,scale);
    m.postTranslate((w-art.getWidth()*scale)*.5f,0);
    texture.setLocalMatrix(m);
    brush.setShader(texture);
    cv.drawRect(0,0,w,h,brush);
    int id=WallpaperManager.getInstance(this).setBitmap(fit,null,false,WallpaperManager.FLAG_LOCK);
    android.util.Log.i("R2Wallpaper","lock wallpaper id "+id);
   }catch(Exception e){android.util.Log.e("R2Wallpaper","wallpaper",e);}
   runOnUiThread(this::finish);
  }).start();
 }
 public static class Calc extends TileService{
  protected String target(){return "com.smartisanos.calculator/.Calculator";}
  public void onClick(){
   Intent i=new Intent().setComponent(ComponentName.unflattenFromString(target())).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
   startActivityAndCollapse(PendingIntent.getActivity(this,0,i,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
  }
 }
 static Bitmap today(Context c){
  try{
   Bundle out=c.getContentResolver().call(android.net.Uri.parse("content://com.smartisanos.expandservice.launcher"),"get_calendar_icon",null,null);
   Bitmap icon=out.getParcelable("icon",Bitmap.class);
   android.util.Log.i("R2Ext","original calendar bitmap "+icon.getWidth()+" x "+icon.getHeight());
   return icon;
  }catch(Exception e){android.util.Log.e("R2Ext","calendar",e);return null;}
 }
 public static class Today extends Calc{
  protected String target(){return "com.r2smart.calendar/com.android.calendar.AllInOneActivity";}
  public void onStartListening(){
   super.onStartListening();
   Tile t=getQsTile();
   if(t==null)return;
   t.setSubtitle(android.text.format.DateFormat.format("M月d日",System.currentTimeMillis()));
   Bitmap icon=today(this);if(icon!=null)t.setIcon(Icon.createWithBitmap(icon));t.updateTile();
  }
 }
 public static class Recorder extends Calc{
  protected String target(){return "com.smartisanos.recorder/.activity.RecorderRecordActivity";}
 }
 public static class Clock extends DreamService {
  public void onAttachedToWindow(){
   super.onAttachedToWindow();setInteractive(false);setFullscreen(true);setScreenBright(false);
   setContentView(new Drum(this));
  }
 }
 static class Drum extends View {
  final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  final Bitmap[][] digits=new Bitmap[2][10]; final Drawable[] back=new Drawable[3];
  final Bitmap colon;
  long lastChange;String prev,now;
  Bitmap load(String n){
   try(InputStream s=getContext().getAssets().open("clock_02_"+n+".png")){return BitmapFactory.decodeStream(s);}
   catch(IOException e){throw new IllegalStateException(e);}
  }
  Drum(Context c){
   super(c);colon=load("cut_colon");
   for(int i=0;i<10;i++){digits[0][i]=load("left_"+i);digits[1][i]=load("right_"+i);}
   for(int i=0;i<3;i++){
    Bitmap b=load("cut_bg"+(i==0?"":Integer.toString(i+1))+".9");
    byte[] chunk=b.getNinePatchChunk();
    back[i]=NinePatch.isNinePatchChunk(chunk)?new NinePatchDrawable(getResources(),b,chunk,new Rect(),"clock"):new BitmapDrawable(getResources(),b);
   }
  }
  void bg(Canvas c,int index,int x,int y,int w,int h){back[index].setBounds(x,y,x+w,y+h);back[index].draw(c);}
  void digit(Canvas c,int i,String t,int x,float y){c.drawBitmap(digits[i%2][t.charAt(i)-48],null,new RectF(x,y,x+390,y+936),paint);}
  protected void onDraw(Canvas c){
   Calendar dt=Calendar.getInstance();
   String t=String.format(Locale.ROOT,"%02d%02d",dt.get(11),dt.get(12));
   if(!t.equals(now)){prev=now;now=t;lastChange=SystemClock.uptimeMillis();setContentDescription(t.substring(0,2)+":"+t.substring(2));}
   float a=Math.min(1f,(SystemClock.uptimeMillis()-lastChange)/460f);
   float shift=936*(1-(float)Math.pow(1-a,3));
   c.drawColor(0xff0d0e10);c.save();c.translate(getWidth()/2f,getHeight()/2f);
   float scale=Math.min(getWidth()/2070f,getHeight()/1080f);c.scale(scale,scale);
   bg(c,0,-1035,-540,2070,1080);bg(c,1,-1010,-489,2020,978);
   bg(c,2,-924,-468,924,936);bg(c,2,0,-468,924,936);
   c.drawBitmap(colon,null,new Rect(-87,-468,87,468),paint);
   for(int i=0;i<4;i++){int x=new int[]{-867,-477,87,477}[i];c.save();c.clipRect(x,-468,x+390,468);
    if(prev!=null&&a<1&&prev.charAt(i)!=now.charAt(i)){digit(c,i,prev,x,-468-shift);digit(c,i,now,x,468-shift);}
    else digit(c,i,now,x,-468);c.restore();}
   c.restore();
   if(getHeight()>getWidth()){
    paint.setColor(0xffdedede);paint.setTextAlign(Paint.Align.CENTER);paint.setTextSize(getWidth()*.049f);
    c.drawText(new java.text.SimpleDateFormat("M月d日  EEEE",Locale.CHINA).format(dt.getTime()),getWidth()/2f,getHeight()*.31f,paint);
    int battery=getContext().getSystemService(BatteryManager.class).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
    paint.setTextSize(getWidth()*.037f);paint.setColor(0xffaaaeb4);
    if(battery>=0)c.drawText("电量  "+battery+"%",getWidth()/2f,getHeight()*.71f,paint);
   }
   if(a<1)postInvalidateOnAnimation();else postInvalidateDelayed(60000-System.currentTimeMillis()%60000);
  }
 }
}
