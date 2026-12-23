package r2;
import android.content.Context;
import android.content.res.*;
import android.os.*;
import android.util.DisplayMetrics;
import java.lang.reflect.*;
import java.util.Optional;

// Isolated constructor probe only. Never invoke start() or register a second status bar.
public final class OemTest {
 public static void main(String[] args){
  try{run();System.exit(0);}catch(Throwable t){t.printStackTrace();System.exit(1);}
 }
 private static Context system;
 public static boolean onlyCoreApps(){
  if(system==null)throw new IllegalStateException("system context not ready");
  return !system.getSystemService(UserManager.class).isUserUnlocked();
 }
 static Object make(String name,Object... args)throws Exception{
  for(Constructor<?> c:Class.forName(name).getConstructors()){
   if(c.getParameterCount()!=args.length)continue;
   int i=0;
   while(i<args.length&&c.getParameterTypes()[i].isInstance(args[i]))i++;
   if(i==args.length)return c.newInstance(args);
  }
  throw new NoSuchMethodException(name);
 }
 static void bind(Object[] p,Class<?>[] types,int slot,String impl,Object... args){
  try{
   Class<?> type=types[slot-1];
   p[slot-1]=type.cast(make(impl==null?type.getName():impl,args));
  }catch(Exception|LinkageError e){
   Throwable cause=e;
   if(cause instanceof InvocationTargetException)cause=cause.getCause();
   System.out.println("BLOCK "+slot+" "+cause);
  }
 }
 static Field field(Class<?> type,String name)throws Exception{
  Field f=type.getDeclaredField(name);f.setAccessible(true);return f;
 }
 static int count(android.view.View view,int depth){
  if(depth<2 || view.getClass().getName().endsWith("NotificationStackScrollLayout") || view.getClass().getName().endsWith("NotificationPanelView"))
   System.out.println("NODE "+depth+" "+view.getClass().getName());
  int n=1;
  if(view instanceof android.view.ViewGroup){
   android.view.ViewGroup group=(android.view.ViewGroup)view;
   for(int i=0;i<group.getChildCount();i++)n+=count(group.getChildAt(i),depth+1);
  }
  return n;
 }
 static void run()throws Exception{
  Looper.prepareMainLooper();
  // Standalone app_process has neither zygote font preload nor app shared memory.
  Class<?> memory=Class.forName("com.android.internal.os.ApplicationSharedMemory");
  memory.getMethod("setInstance",memory).invoke(null,memory.getMethod("create").invoke(null));
  Class<?> type=Class.forName("com.android.systemui.statusbar.phone.PhoneStatusBar",false,OemTest.class.getClassLoader());
  Constructor<?> ctor=null;
  for(Constructor<?> c:type.getConstructors())if(c.getParameterCount()==23)ctor=c;
  if(ctor==null)throw new AssertionError("missing OEM constructor");
  System.out.println("PASS original 23-argument signature");
  Class<?> at=Class.forName("android.app.ActivityThread");
  Object thread=at.getMethod("systemMain").invoke(null);
  Context ctx=(Context)at.getMethod("getSystemContext").invoke(thread);
  ctx=ctx.createPackageContext("com.android.shell",0);
  system=ctx;
  // Standalone shell processes can read fonts.xml but not font_fallback.xml.
  Class<?> fonts=Class.forName("android.graphics.fonts.SystemFonts");
  Class<?> config=Class.forName("android.text.FontConfig");
  Object spec=fonts.getMethod("getSystemPreinstalledFontConfigFromLegacyXml").invoke(null);
  Object families=fonts.getMethod("buildSystemFallback",config).invoke(null,spec);
  Object map=fonts.getMethod("buildSystemTypefaces",config,java.util.Map.class).invoke(null,spec,families);
  android.graphics.Typeface.class.getMethod("setSystemFontMap",java.util.Map.class).invoke(null,map);
  AssetManager assets=AssetManager.class.getConstructor().newInstance();
  String path=System.getenv("OEM_APK");
  int cookie=(Integer)AssetManager.class.getMethod("addAssetPath",String.class).invoke(assets,path);
  if(cookie==0)throw new IllegalStateException("cannot open resources");
  Resources sys=ctx.getResources();
  Resources res=new Resources(assets,sys.getDisplayMetrics(),sys.getConfiguration());
  ctx=new android.view.ContextThemeWrapper(ctx,android.R.style.Theme_Material){
   @Override public Resources getResources(){return res;}
   @Override public AssetManager getAssets(){return assets;}
   @Override public ClassLoader getClassLoader(){return OemTest.class.getClassLoader();}
   @Override public Object getSystemService(String name){
    if("autofill".equals(name))return null;
    return super.getSystemService(name);
   }
   @Override public Context getApplicationContext(){return this;}
  };
  System.out.println("PASS resource "+res.getResourceName(0x7f050038));
  Object[] params=new Object[23];
  params[0]=ctx;
  DisplayMetrics dm=new DisplayMetrics();
  dm.setTo(ctx.getResources().getDisplayMetrics());
  params[4]=dm;
  params[14]=ctx.getSystemService(PowerManager.class);
  params[17]=Optional.empty();
  params[19]=Optional.empty();
  params[21]=new Handler(Looper.getMainLooper());
  Class<?>[] types=ctor.getParameterTypes();
  bind(params,types,8,"com.android.systemui.statusbar.StatusBarStateControllerImpl",make("com.android.internal.logging.UiEventLoggerImpl"));
  bind(params,types,9,null);
  bind(params,types,13,"com.android.systemui.statusbar.phone.ConfigurationControllerImpl",ctx);
  try{
   String ui="com.android.systemui.";
   Object dump=make(ui+"dump.DumpManager");
   Object tracker=make(ui+"log.LogcatEchoTrackerProd");
   Class<?> log=Class.forName(ui+"log.LogBuffer");
   Object buffer=log.getConstructor(String.class,int.class,int.class,Class.forName(ui+"log.LogcatEchoTracker")).newInstance("R2Broadcast",64,8,tracker);
   Object logger=make(ui+"broadcast.logging.BroadcastDispatcherLogger",buffer);
   bind(params,types,4,null,ctx,Looper.getMainLooper(),(java.util.concurrent.Executor)task->((Handler)params[21]).post(task),dump,logger);
   if(params[3]!=null){
    bind(params,types,7,ui+"statusbar.policy.BatteryControllerImpl",ctx,params[14],params[3],params[21],params[21]);
    bind(params,types,10,ui+"statusbar.policy.DeviceProvisionedControllerImpl",ctx,params[21],params[3]);
   }
  }catch(Exception|LinkageError e){System.out.println("BLOCK broadcast "+e);}
  try{
   Object starter=make("com.android.systemui.ActivityStarterDelegate",Optional.empty());
   bind(params,types,6,null,ctx,params[21],starter);
  }catch(Exception|LinkageError e){System.out.println("BLOCK starter "+e);}
  bind(params,types,17,null,ctx);
  Object binder=Class.forName("android.os.ServiceManager").getMethod("getService",String.class).invoke(null,"window");
  Object wm=Class.forName("android.view.IWindowManager$Stub").getMethod("asInterface",IBinder.class).invoke(null,binder);
  bind(params,types,3,null,ctx,params[21],wm);
  String ui="com.android.systemui.";
  Object dep=make(ui+"Dependency");
  java.util.Map registry=(java.util.Map)field(dep.getClass(),"mDependencies").get(dep);
  registry.put(Class.forName(ui+"plugins.statusbar.StatusBarStateController"),params[7]);
  for(int i=0;i<params.length;i++)if(params[i]!=null)registry.put(types[i],params[i]);
  field(dep.getClass(),"sDependency").set(null,dep);
  try{
   Class<?> root=Class.forName(ui+"dagger.DaggerSystemUIRootComponent");
   Object builder=root.getMethod("builder").invoke(null);
   Class<?> holder=Class.forName(ui+"SystemUIFactory$ContextHolder");
   Constructor<?> init=holder.getDeclaredConstructor(Context.class);init.setAccessible(true);
   builder.getClass().getMethod("contextHolder",holder).invoke(builder,init.newInstance(ctx));
   Object graph=builder.getClass().getMethod("build").invoke(builder);
   params[18]=types[18].cast(field(root,"statusBarComponentBuilderProvider").get(graph));
   Object provider=field(root,"assistManagerProvider").get(graph);
   params[11]=types[11].cast(Class.forName("dagger.internal.DoubleCheck").getMethod("lazy",types[18]).invoke(null,provider));
   System.out.println("PASS original Dagger root");
  }catch(Exception|LinkageError e){System.out.println("BLOCK Dagger "+e);e.printStackTrace();}
  if(params[16]!=null){
   bind(params,types,11,null,ctx,params[21],params[16]);
   bind(params,types,21,"com.android.systemui.statusbar.phone.DarkIconDispatcherImpl",ctx,params[16]);
  }
  if(params[20]!=null){
   try{
    Object nav=make(ui+"statusbar.phone.NavigationModeController",ctx,params[9],params[12],(java.util.concurrent.Executor)task->((Handler)params[21]).post(task));
    bind(params,types,2,null,ctx,params[20],params[6],nav);
   }catch(Exception|LinkageError e){System.out.println("BLOCK navigation "+e);e.printStackTrace();}
  }
  for(int slot:new int[]{14,16,23})bind(params,types,slot,null,ctx);
  for(int i=0;i<params.length;i++)System.out.println("SLOT "+(i+1)+" "+types[i].getSimpleName()+" "+(params[i]==null?"unbound":params[i].getClass().getName()));
  for(int i=0;i<params.length;i++)if(!types[i].isInstance(params[i]))throw new AssertionError("missing "+(i+1));
  Object bar=ctor.newInstance(params);
  System.out.println("PASS constructed "+bar.getClass().getName());
  int count=0;
  for(Object value:params)if(value!=null)count++;
  System.out.println("NON_NULL "+count+"/23 including 2 empty optionals; no start()");
  int[] slots={5,8,15,9,4,13};
  int index=0;
  for(String name:new String[]{"mDisplayMetrics","mStatusBarStateController","mPowerManager","mGroupManager","mBroadcastDispatcher","mConfigurationController"}){
   Field field;
   try{field=type.getDeclaredField(name);}catch(NoSuchFieldException e){field=type.getSuperclass().getDeclaredField(name);}
   field.setAccessible(true);
   Object value=field.get(bar);
   if(value!=params[slots[index++]-1])throw new AssertionError(name);
   System.out.println("PASS retained "+name);
  }
  for(String view:new String[]{"phone.StatusBarWindowView","BackDropView","ScrimView","AlphaOptimizedView"}){
   try{
    Class<?> c=Class.forName("com.android.systemui.statusbar."+view);
    Object child=c.getConstructor(Context.class,android.util.AttributeSet.class).newInstance(ctx,null);
    System.out.println("VIEW "+child.getClass().getSimpleName());
   }catch(LinkageError|Exception e){
    Throwable cause=e instanceof InvocationTargetException?e.getCause():e;
    System.out.println("VIEW_BLOCK "+view+" "+cause);
    cause.printStackTrace();
   }
  }
  Method inflate=type.getDeclaredMethod("inflateStatusBarWindow",Context.class);
  inflate.setAccessible(true);
  try{
   inflate.invoke(bar,ctx);
   android.view.ViewGroup group=(android.view.ViewGroup)type.getMethod("getStatusBarWindow").invoke(bar);
   System.out.println("TREE "+group.getClass().getName()+" children="+group.getChildCount());
   System.out.println("NODES "+count(group,0));
   Object builder=types[18].getMethod("get").invoke(params[18]);
   Class<?> api=Class.forName(ui+"statusbar.phone.dagger.StatusBarComponent$Builder");
   api.getMethod("statusBarWindowView",group.getClass()).invoke(builder,group);
   Object component=api.getMethod("build").invoke(builder);
   System.out.println("COMPONENT "+component.getClass().getName());
   int exact=android.view.View.MeasureSpec.EXACTLY;
   group.measure(android.view.View.MeasureSpec.makeMeasureSpec(1080,exact),android.view.View.MeasureSpec.makeMeasureSpec(2340,exact));
   group.layout(0,0,1080,2340);
   System.out.println("LAYOUT "+group.getWidth()+"x"+group.getHeight());
  }catch(InvocationTargetException e){
   Throwable cause=e;
   while(cause.getCause()!=null)cause=cause.getCause();
   System.out.println("TREE_BLOCK "+cause);
   throw e;
  }
 }
}
