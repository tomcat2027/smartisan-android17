package r2;
import android.content.*;
import android.util.Log;
import java.lang.reflect.Proxy;
import android.content.pm.PackageManager;
import java.lang.reflect.Method;

public final class PlatformServices {
 static final String TAG="R2Services";
 static volatile Method brightnessReader;
 static Class<?> util(String name)throws Exception{return Class.forName("com.android.systemui.util."+name);}
 private interface Job{void run()throws Exception;}
 static void attempt(String name,Job job){
  try{job.run();}catch(Exception|LinkageError e){Log.w(TAG,name+" unavailable",e);}
 }
 public static void start(Context c){
  attempt("features",()->{
   Class<?> f=util("FeatureOnOffUtil");f.getMethod("initSmartisanOSFeatures",Context.class).invoke(null,c);
   StringBuilder s=new StringBuilder("R2 FeatureOnOffUtil");
   for(String key:new String[]{"DOMESTIC","CMCC","CT","CU","US_REGION","CDMABKU"})s.append(" ").append(key).append("=").append(f.getField(key).getBoolean(null));
   Log.i(TAG,s.toString());
  });
  attempt("telephony",()->{
   Class<?> t=util("TelephoneUtil");
   Log.i(TAG,"MultiSimAdapter phones="+t.getMethod("getPhoneCount").invoke(null)+" multi="+t.getMethod("isMultiSimEnabled").invoke(null));
  });
  attempt("device",()->{
   Class<?> type=Class.forName("smartisanos.util.DeviceType");
   Object isDelta=type.getMethod("is",type).invoke(null,type.getField("DELTA").get(null));
   Log.i(TAG,"DeviceType DELTA="+isDelta);
  });
  attempt("icon",()->{
   Object icon=Class.forName("r2.nativeui.Icons").getMethod("system",Context.class,int.class,CharSequence.class)
    .invoke(null,c,android.R.drawable.ic_dialog_info,"R2");
   Class<?> type=icon.getClass();
   if(!"SystemIcon".equals(type.getField("type").get(icon).toString())||type.getField("icon").get(icon)==null)throw new IllegalStateException();
   Log.i(TAG,"StatusBarIcon SystemIcon construction PASS");
  });
  attempt("brightness",()->{
   Method m=util("BrightnessUtil").getMethod("getBrightness",Context.class,int.class);
   int value=(Integer)m.invoke(null,c,-1);
   brightnessReader=m;
   Log.i(TAG,"BrightnessUtil float setting converted="+value);
  });
  // The offline app uses credential-encrypted app storage.
  attempt("deferred parser",()->{
   Context app=c.getApplicationContext();
   android.os.UserManager user=app.getSystemService(android.os.UserManager.class);
   if(user.isUserUnlocked()){bindParser(app);return;}
   BroadcastReceiver ready=new BroadcastReceiver(){
    boolean done;
    public void onReceive(Context context,Intent intent){
     if(done||!user.isUserUnlocked())return;
     done=true;app.unregisterReceiver(this);bindParser(app);
    }
   };
   app.registerReceiver(ready,new IntentFilter(Intent.ACTION_USER_UNLOCKED),Context.RECEIVER_NOT_EXPORTED);
   ready.onReceive(app,null);
  });
 }
 private static void bindParser(Context c){
  attempt("sms client",()->{
   String pkg="local.r2os.parser13";
   PackageManager pm=c.getPackageManager();
   Intent i=new Intent("local.r2os.parser13.BIND").setPackage(pkg);
   android.content.pm.ResolveInfo info=pm.resolveService(i,0);
   if(info==null||info.serviceInfo==null||!"android.permission.STATUS_BAR_SERVICE".equals(info.serviceInfo.permission)
       ||!"com.smartisanos.smsparser.SmsParseService".equals(info.serviceInfo.name)
       ||!pm.hasSigningCertificate(pkg,SmsCertificate.sha256(),PackageManager.CERT_INPUT_SHA256)){
    Log.i(TAG,"offline parser not available resolved="+(info!=null)+" signed="+pm.hasSigningCertificate(pkg,SmsCertificate.sha256(),PackageManager.CERT_INPUT_SHA256));return;
   }
   Class<?> proxy=Class.forName("smartisanos.app.smsparser.SmsParserProxy");
   Object client=proxy.getMethod("getInstance").invoke(null);
   Class<?> cb=Class.forName(proxy.getName()+"$BindCallback");
   Object callback=Proxy.newProxyInstance(cb.getClassLoader(),new Class<?>[]{cb},(o,m,args)->{
    switch(m.getName()){
     case "onConnected":Log.i(TAG,"SMS parser Binder connected");break;
     case "onDisconnected":Log.w(TAG,"SMS parser Binder disconnected");break;
     case "equals":return o==args[0];
     case "hashCode":return System.identityHashCode(o);
     case "toString":return "R2ParserConnection";
    }
    return null;
   });
   Object bound=proxy.getMethod("bind",Context.class,cb).invoke(client,c,callback);
   Log.i(TAG,"offline SMS bind request="+bound);
  });
 }
 static int brightness(Context c,int fallback){
  Method m=brightnessReader;
  if(m!=null)try{
   int x=(Integer)m.invoke(null,c,fallback);
   if(x>=0&&x<=255)return x;
  }catch(Exception ignored){}
  return fallback;
 }
}
