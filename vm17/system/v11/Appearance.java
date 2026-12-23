package r2;
import android.graphics.*;
import android.graphics.drawable.*;
import android.util.Log;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.Locale;

public final class Appearance {
 static Bitmap asset(View v,String file) throws IOException {
  try(InputStream s=v.getContext().getAssets().open("r2/"+file+".png")){
   Bitmap b=BitmapFactory.decodeStream(s);
   if(b==null)throw new IOException(file);
   return b;
  }
 }
 static class PatternArt extends Drawable {
  final Bitmap bmp;
  final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  final RectF dest=new RectF();
  final View view;
  PatternArt(View v,Bitmap b){view=v;bmp=b;}
  public void draw(Canvas c){
   Rect r=getBounds();
   float left=r.left+view.getPaddingLeft(),top=r.top+view.getPaddingTop();
   float w=r.right-view.getPaddingRight()-left,h=r.bottom-view.getPaddingBottom()-top;
   // Source centres 249,540,831. Match the OS hit grid without reading touches.
   float dx=w/873,dy=h/873;
   dest.set(left+w/2-540*dx,top+h/2-540*dy,left+w/2+540*dx,top+h/2+540*dy);
   int save=c.save();
   c.clipRect(r);c.drawBitmap(bmp,null,dest,paint);c.restoreToCount(save);
  }
  public void setAlpha(int a){paint.setAlpha(a);}
  public void setColorFilter(ColorFilter f){paint.setColorFilter(f);}
  public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 }
 public static void pattern(View v){
  try{
   v.setBackground(new PatternArt(v,asset(v,"keyguard_lock_pattern_view_background")));
   v.post(()->{int[] xy=new int[2];v.getLocationOnScreen(xy);
    Log.i("R2AuthArt","pattern grid "+(xy[0]+v.getPaddingLeft())+" "+(xy[1]+v.getPaddingTop())+" "+(v.getWidth()-v.getPaddingLeft()-v.getPaddingRight())+" "+(v.getHeight()-v.getPaddingTop()-v.getPaddingBottom()));});
  }catch(Exception e){Log.w("R2AuthArt","pattern fallback",e);}
 }
 public static void password(TextView v){
  try{
   Bitmap b=asset(v,"password_input_text_bg.9");
   byte[] chunk=b.getNinePatchChunk();
   if(chunk==null||!NinePatch.isNinePatchChunk(chunk))throw new IOException("nine-patch");
   int l=v.getPaddingLeft(),t=v.getPaddingTop(),r=v.getPaddingRight(),bot=v.getPaddingBottom();
   v.setBackgroundTintList(null);
   v.setBackground(new NinePatchDrawable(v.getResources(),b,chunk,new Rect(),"password_input_text_bg"));
   int inset=Math.round(v.getResources().getDisplayMetrics().density*12);
   v.setPadding(Math.max(l,inset),t,Math.max(r,inset),bot);
   Log.i("R2AuthArt","password nine-patch attached");
  }catch(Exception e){Log.w("R2AuthArt","password fallback",e);}
 }
 // Decorate the real biometric view only. Native foreground, errors and results remain intact.
 public static void sensors(View root,Object fingerprint,Object face){
  if(fingerprint==null&&face==null)return;
  final boolean faceOnly=face!=null&&fingerprint==null;
  root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
   Drawable previous,decoration;View icon;
   public void onViewAttachedToWindow(View host){
    host.post(()->{
     if(!host.isAttachedToWindow())return;
     icon=host.findViewById(0x7f0a014c);
     if(icon==null)return;
     try{
      previous=icon.getBackground();
      if(faceOnly){
       AnimationDrawable anim=new AnimationDrawable();
       for(int i=0;i<91;i+=5){
        Bitmap b=asset(host,String.format(Locale.ROOT,"face_loop_%02d",i));
        anim.addFrame(new BitmapDrawable(host.getResources(),b),165);
       }
       decoration=anim;
      }else decoration=new BitmapDrawable(host.getResources(),asset(host,"fingerprint_icon"));
      decoration.setAlpha(132);
      icon.setBackground(decoration);
      if(decoration instanceof Animatable)((Animatable)decoration).start();
      Log.i("R2AuthArt",faceOnly?"face sensor art attached":"fingerprint art attached");
     }catch(Exception e){Log.w("R2AuthArt","biometric fallback",e);}
    });
   }
   public void onViewDetachedFromWindow(View v){
    if(decoration instanceof Animatable)((Animatable)decoration).stop();
    if(icon!=null&&icon.getBackground()==decoration)icon.setBackground(previous);
    icon=null;decoration=null;previous=null;
   }
  });
 }
}
