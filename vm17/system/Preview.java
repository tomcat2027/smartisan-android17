package port;
import android.graphics.*;
import android.media.Image;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.nio.ByteBuffer;
import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicBoolean;
public class Preview {
 static volatile WeakReference<ImageView> output=new WeakReference<>(null);
 static final AtomicBoolean pending=new AtomicBoolean();
 static long last;
 static int count;
 public static void bind(SurfaceView surface){
  surface.post(()->{
   Capture.attach(surface);
   if(!(surface.getParent() instanceof ViewGroup))return;
   ViewGroup group=(ViewGroup)surface.getParent();
   ImageView v=output.get();
   if(v!=null&&v.getParent()==group)return;
   ImageView view=new ImageView(surface.getContext());
   view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
   view.setScaleType(ImageView.ScaleType.CENTER_CROP);
   group.addView(view,group.indexOfChild(surface)+1,new ViewGroup.LayoutParams(surface.getWidth(),surface.getHeight()));
   Runnable layout=()->{
    ViewGroup.LayoutParams p=view.getLayoutParams();
    if(p.width!=surface.getWidth()||p.height!=surface.getHeight()){
      p.width=surface.getWidth();p.height=surface.getHeight();view.setLayoutParams(p);
    }
    view.setX(surface.getX());view.setY(surface.getY());
   };
   surface.addOnLayoutChangeListener((a,b,c,d,e,f,g,h,i)->layout.run());
   layout.run();
   output=new WeakReference<>(view);
   android.util.Log.i("R2Preview","bound "+surface.getWidth()+" x "+surface.getHeight());
  });
 }
 static int clamp(int n){return Math.max(0,Math.min(255,n));}
 public static void frame(Image image){
  if(image==null)return;
  try{
   ImageView v=output.get();
   long time=SystemClock.elapsedRealtime();
   if(v==null||time-last<65||!pending.compareAndSet(false,true))return;
   last=time;
   try{
    int w=image.getWidth(),h=image.getHeight();
    Image.Plane[] planes=image.getPlanes();
    if(planes.length<3)throw new IllegalStateException("format "+image.getFormat());
    boolean photo=Capture.shot.getAndSet(false); int step=w>720&&!photo?2:1, width=w/step,height=h/step;
    int[] pix=new int[width*height];
    ByteBuffer y=planes[0].getBuffer(),u=planes[1].getBuffer(),z=planes[2].getBuffer();
    int ys=planes[0].getRowStride(),us=planes[1].getRowStride(),vs=planes[2].getRowStride();
    int yp=planes[0].getPixelStride(),up=planes[1].getPixelStride(),vp=planes[2].getPixelStride();
    for(int row=0;row<height;row++)for(int col=0;col<width;col++){
     int r=row*step,c=col*step;
     int l=298*((y.get(r*ys+c*yp)&255)-16)+128;
     int a=(u.get((r/2)*us+(c/2)*up)&255)-128,b=(z.get((r/2)*vs+(c/2)*vp)&255)-128;
     pix[col*height+height-1-row]=Color.rgb(clamp((l+409*b)>>8),clamp((l-100*a-208*b)>>8),clamp((l+516*a)>>8));
    }
    Bitmap imageOut=Bitmap.createBitmap(pix,height,width,Bitmap.Config.ARGB_8888);
    Capture.frame(imageOut,photo);
    if(++count%30==1)android.util.Log.i("R2Preview","frame "+count+" "+w+"x"+h+" sensor_ns="+image.getTimestamp());
    new Handler(Looper.getMainLooper()).post(()->{if(v.isAttachedToWindow()&&output.get()==v)v.setImageBitmap(imageOut);pending.set(false);});
   }catch(RuntimeException e){pending.set(false);android.util.Log.w("R2Preview","frame",e);}
  }finally{image.close();}
 }
}
