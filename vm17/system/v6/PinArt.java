package r2;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import android.graphics.drawable.*;
import java.io.*;
public final class PinArt{
 static Bitmap dot;
 static boolean shown;
 static final Paint p=new Paint(Paint.FILTER_BITMAP_FLAG|Paint.ANTI_ALIAS_FLAG);
 static Bitmap art(View v,String name)throws IOException{
  try(InputStream s=v.getContext().getAssets().open("r2/"+name+".png")){return BitmapFactory.decodeStream(s);}
 }
 static void decorate(View v){
  if(!(v instanceof ImageButton)||((ImageButton)v).getDrawable() instanceof KeyStates)return;
  ImageButton key=(ImageButton)v;
  try{
   KeyStates d=new KeyStates();
   d.addState(new int[]{android.R.attr.state_pressed},new BitmapDrawable(v.getResources(),art(v,"sm_keyboard_delete_highlight.9")));
   d.addState(new int[0],new BitmapDrawable(v.getResources(),art(v,"sm_keyboard_delete.9")));
   key.setImageTintList(null);key.setPadding(0,0,0,0);key.setScaleType(ImageView.ScaleType.FIT_CENTER);key.setImageDrawable(d);
  }catch(Exception ignored){}
 }
 static class KeyStates extends StateListDrawable {}
 public static boolean dots(ViewGroup view,Canvas canvas){
  if(view.getWidth()<400||view.getWidth()>view.getResources().getDisplayMetrics().heightPixels)return false;
  try{
   if(dot==null)dot=art(view,"easy_password_dot_full");
   if(dot==null)return false;
   if(!shown){shown=true;android.util.Log.i("R2PinArt","factory indicator attached");}
   for(int i=0;i<view.getChildCount();i++){
    View v=view.getChildAt(i);
    if(v.getVisibility()!=View.VISIBLE)continue;
    float x=v.getX()+v.getWidth()/2f,y=v.getY()+v.getHeight()/2f;
    float r=Math.min(22.5f,v.getWidth()*.5f);
    p.setAlpha(Math.round(v.getAlpha()*255));
    canvas.drawBitmap(dot,null,new RectF(x-r,y-r,x+r,y+r),p);
   }
   return true;
  }catch(Exception e){return false;}
 }
}
