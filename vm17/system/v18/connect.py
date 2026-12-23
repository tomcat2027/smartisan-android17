from pathlib import Path
v=Path('v18')
def patch(file,a,b):
    p=v/(file+'.java')
    s=p.read_text()
    assert s.count(a)==1,a
    p.write_text(s.replace(a,b))
patch('PhoneStatusBar',' public native Object attach(android.view.View window);',''' public native StatusBarWindowView open(android.content.Context context,android.view.Display display,android.util.DisplayMetrics metrics,android.os.PowerManager power);
 public native StatusBarWindowView getStatusBarWindow();
 public native float getDisplayDensity();
 public native void updateDisplaySize();
 public native void release();''')
s=(v/'BarState.java').read_text()
patch('BarState',s[s.index(' private java.lang.ref.WeakReference'):s.index(' private static int lastState;')],''' static synchronized boolean attach(View v){
  BarState b=displays.get(0);
  return b!=null&&b.phone!=null&&v.isAttachedToWindow()&&v.getDisplay().getDisplayId()==0;
 }
 static synchronized PhoneStatusBar controller(View v){
  if(v==null||!attach(v))throw new IllegalStateException("display not attached");
  return displays.get(0).phone;
 }
''')
patch('Panel','  bar.post(()->BarState.attach(bar));','')
patch('Panel',' final SmartisanQSContainer window;',''' final FrameLayout window;
 final SmartisanQSContainer container;
 Runnable release=()->{};
 FrameLayout createWindow(){
  r2.oem.statusbar.phone.PhoneStatusBar phone=BarState.controller(top.get());
  android.util.DisplayMetrics metrics=new android.util.DisplayMetrics();
  try{
   r2.oem.statusbar.phone.StatusBarWindowView decor=phone.open(this,top.get().getDisplay(),metrics,getSystemService(PowerManager.class));
   if(decor==null||phone.getStatusBarWindow()!=decor||phone.getDisplayDensity()<=0)
    throw new IllegalStateException("OEM root unavailable");
   decor.setFitsSystemWindows(true);
   decor.setOnApplyWindowInsetsListener((view,insets)->{
    android.graphics.Insets sides=insets.getInsetsIgnoringVisibility(WindowInsets.Type.displayCutout());
    decor.fitSystemWindows(new Rect(sides.left,0,sides.right,0));
    return insets;
   });
   decor.addOnLayoutChangeListener((view,l,t,r,b,ol,ot,or,ob)->{
    if(r-l!=or-ol||b-t!=ob-ot){
     phone.updateDisplaySize();
     Log.i("R2Tree","layout="+(r-l)+"x"+(b-t)+" display="+metrics.widthPixels+"x"+metrics.heightPixels+" density="+phone.getDisplayDensity());
    }
   });
   decor.addView(container);
   release=()->{
    if(phone.getStatusBarWindow()==decor){
     phone.release();
     Log.i("R2Tree","released="+(phone.getStatusBarWindow()==null));
    }
   };
   return decor;
  }catch(RuntimeException|LinkageError ex){
   phone.release();
   throw ex;
  }
 }'''.replace('Log.i(', 'android.util.Log.i('))
patch('Panel','window=new SmartisanQSContainer(this,null);','container=new SmartisanQSContainer(this,null);')
patch('Panel','window.addView(root,-1,-1);window.onFinishInflate();window.setListening(true);','''container.addView(root,-1,-1);container.onFinishInflate();container.setListening(true);
  FrameLayout decor;
  try{decor=createWindow();}
  catch(RuntimeException|LinkageError ex){android.util.Log.e("R2Tree","compat fallback",ex);decor=container;}
  window=decor;''')
patch('Panel','wm.addView(window,p);active=this;','''try{wm.addView(window,p);}catch(RuntimeException|LinkageError e){release.run();container.setListening(false);throw e;}
  active=this;
  window.post(()->{
   if(active==this&&root.isAttachedToWindow()&&root.getParent()==container&&container.getParent()==window)
    android.util.Log.i("R2Tree","attached "+window.getClass().getName()+" > "+container.getClass().getSimpleName()+" > Grid qs="+qs+" params="+container.getLayoutParams().getClass().getName());
  });''')
patch('Panel','try{window.setListening(false);wm.removeViewImmediate(window);}catch(Exception e){android.util.Log.w(TAG,"close",e);}', '''try{container.setListening(false);}finally{
   try{wm.removeViewImmediate(window);}catch(Exception e){android.util.Log.w(TAG,"close",e);}
   finally{release.run();}
  }''')
