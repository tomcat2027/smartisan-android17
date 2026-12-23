package r2;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.text.*;
import android.text.style.*;
import java.io.*;
import java.util.*;
public final class Visual {
 private static final Bitmap[] images=new Bitmap[20];
 private static final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
 private static boolean reported;
 public static boolean key(View key,Canvas canvas,int label){
  if(label<0||label>9||key.getWidth()==0||key.getHeight()==0)return false;
  try{
   if(images[0]==null){
    Bitmap[] src=new Bitmap[20];
    for(int n=0;n<src.length;n++){
     try(InputStream s=key.getContext().getAssets().open("r2/sm_keyboard_"+(n%10)+(n>=10?"_highlight":"")+".9.png")){
      src[n]=BitmapFactory.decodeStream(s);if(src[n]==null)return false;
     }
    }
    System.arraycopy(src,0,images,0,20);
   }
   if(!reported){android.util.Log.i("R2Visual","NumPadKey drawing factory artwork (20 states)");reported=true;}
   Bitmap art=images[label+(key.isPressed()?10:0)];
   float w=key.getWidth(),h=key.getHeight();
   float scale=Math.min(w/246f,h/198f);
   float dx=art.getWidth()*scale*.5f,dy=art.getHeight()*scale*.5f;
   paint.setAlpha(key.isEnabled()?255:105);
   canvas.drawBitmap(art,null,new RectF(w/2-dx,h/2-dy,w/2+dx,h/2+dy),paint);
   return true;
  }catch(Exception e){return false;}
 }
 public static CharSequence time(TextView v,CharSequence original){
  if(original==null||original.length()==0||android.text.format.DateFormat.is24HourFormat(v.getContext()))return original;
  if(!original.toString().matches("[0-9]{1,2}:[0-9]{2}"))return original;
  SpannableStringBuilder s=new SpannableStringBuilder(original);
  s.append(Calendar.getInstance().get(Calendar.AM_PM)==0?" AM":" PM");
  s.setSpan(new RelativeSizeSpan(.84f),original.length(),s.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
  return s;
 }
}
