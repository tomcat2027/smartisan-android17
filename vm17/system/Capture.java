package port;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.media.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.Locale;

public class Capture {
 static final ExecutorService worker=Executors.newSingleThreadExecutor();
 static final AtomicBoolean shot=new AtomicBoolean(),busy=new AtomicBoolean();
 static final Handler ui=new Handler(Looper.getMainLooper());
 static volatile boolean recording,video;
 static volatile long start;
 static Context app;
 static java.lang.ref.WeakReference<TextView> clock=new java.lang.ref.WeakReference<>(null);
 static MediaRecorder recorder;
 static Surface target;
 static Uri uri;
 static ParcelFileDescriptor fd;
 static int frames;
 static Uri create(boolean movie)throws Exception{
  ContentValues v=new ContentValues();
  v.put("_display_name","R2_"+System.currentTimeMillis()+(movie?".mp4":".jpg"));
  v.put("mime_type",movie?"video/mp4":"image/jpeg");
  v.put("relative_path","DCIM/Camera");v.put("is_pending",1);
  Uri u=app.getContentResolver().insert(movie?MediaStore.Video.Media.EXTERNAL_CONTENT_URI:MediaStore.Images.Media.EXTERNAL_CONTENT_URI,v);
  if(u==null)throw new IOException("insert");
  return u;
 }
 static void publish(Uri u,boolean ok){
  if(u==null)return;
  if(ok){
   ContentValues v=new ContentValues();v.put("is_pending",0);
   app.getContentResolver().update(u,v,null,null);
   android.util.Log.i("R2Capture","saved "+u+" frames="+frames);
   say("已保存至相册");
  }else app.getContentResolver().delete(u,null,null);
 }
 static void say(String msg){ui.post(()->Toast.makeText(app,msg,Toast.LENGTH_SHORT).show());}
 static void fail(Exception e){android.util.Log.e("R2Capture","capture",e);say("保存失败");}
 public static void attach(View v){
  if(!(v.getContext() instanceof Activity))return;
  Activity a=(Activity)v.getContext();app=a.getApplicationContext();
  FrameLayout root=(FrameLayout)a.findViewById(android.R.id.content);
  if(root.findViewWithTag("R2Mode")!=null)return;
  int h=root.getHeight(),w=root.getWidth();
  LinearLayout row=new LinearLayout(a); row.setTag("R2Mode");row.setGravity(Gravity.CENTER);row.setBackgroundColor(Color.BLACK);row.setClickable(true);
  FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,h*85/1000);lp.topMargin=h*900/1000;root.addView(row,lp);
  TextView p=new TextView(a),m=new TextView(a),t=new TextView(a);
  for(TextView b:new TextView[]{m,p}){row.addView(b,w/5,-1);b.setGravity(Gravity.CENTER);b.setTextSize(13);}
  p.setText("拍照");m.setText("录像");
  Runnable style=()->{p.setTextColor(video?0xffa4a4a4:0xffffd448);m.setTextColor(video?0xffffd448:0xffa4a4a4);t.setText(video?"●  00:00":"");};
  p.setOnClickListener(b->{if(!recording){video=false;style.run();}});
  m.setOnClickListener(b->{video=true;style.run();});
  t.setBackgroundColor(0x99000000);t.setTextColor(0xffff4444);t.setTextSize(16);t.setGravity(Gravity.CENTER);
  FrameLayout.LayoutParams tp=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL);tp.topMargin=h/6;root.addView(t,tp);clock=new java.lang.ref.WeakReference<>(t);style.run();
 }
 public static void click(Activity a){
  app=a.getApplicationContext();
  if(!video){shot.set(true);return;}
  if(recording){stop();return;}
  start=SystemClock.elapsedRealtime();recording=true;
  say("开始录像");
 }
 public static void stop(){
  shot.set(false);
  if(!recording)return;
  recording=false;
  worker.execute(()->finish(true));
  TextView t=clock.get();if(t!=null)t.setText("●  00:00");
 }
 static void finish(boolean save){
  boolean ok=false;
  try{if(recorder!=null&&frames>0){recorder.stop();ok=save;}}catch(Exception e){fail(e);}
  if(target!=null)target.release();target=null;
  if(recorder!=null)recorder.release();recorder=null;
  if(fd!=null)try{fd.close();}catch(Exception ignored){}fd=null;
  publish(uri,ok);uri=null;frames=0;
 }
 static void encode(Bitmap frame)throws Exception{
  if(recorder==null){
   uri=create(true);fd=app.getContentResolver().openFileDescriptor(uri,"rw");
   recorder=new MediaRecorder(app);recorder.setAudioSource(MediaRecorder.AudioSource.MIC);recorder.setVideoSource(MediaRecorder.VideoSource.SURFACE);
   recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
   recorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264);
   recorder.setAudioEncodingBitRate(128000);recorder.setAudioSamplingRate(48000);recorder.setAudioChannels(1);recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
   recorder.setVideoSize(frame.getWidth(),frame.getHeight());recorder.setVideoFrameRate(15);
   recorder.setVideoEncodingBitRate(2400000);recorder.setOutputFile(fd.getFileDescriptor());
   recorder.prepare();target=recorder.getSurface();recorder.start();
  }
  Canvas c=target.lockHardwareCanvas();try{c.drawBitmap(frame,0,0,null);}finally{target.unlockCanvasAndPost(c);}
  frames++;
  long s=(SystemClock.elapsedRealtime()-start)/1000;
  ui.post(()->{TextView t=clock.get();if(recording&&t!=null)t.setText(String.format(Locale.US,"■  %02d:%02d",s/60,s%60));});
 }
 static void frame(Bitmap b,boolean photo){
  if(photo)worker.execute(()->{
   Uri image=null;
   try{image=create(false);
    try(OutputStream out=app.getContentResolver().openOutputStream(image)){if(!b.compress(Bitmap.CompressFormat.JPEG,95,out))throw new IOException("jpeg");}
    publish(image,true);
   }catch(Exception e){publish(image,false);fail(e);}
  });
  if(recording&&!photo&&busy.compareAndSet(false,true))worker.execute(()->{
   try{if(recording)encode(b);}catch(Exception e){recording=false;finish(false);fail(e);}finally{busy.set(false);}
  });
 }
}
