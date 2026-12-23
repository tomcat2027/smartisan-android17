from pathlib import Path
s=Path('v8/Panel.java').read_text()
s=s.replace('root.setBackgroundColor(0xffc8c8c8);','root.setBackgroundColor(Color.TRANSPARENT);')
s=s.replace('  text("",1,0,0,0,1080,122).setBackgroundColor(Color.BLACK);','''  int inset=window.getRootWindowInsets()==null?y(122):window.getRootWindowInsets().getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top;
  int cap=Math.min(inset>0?inset:(top.get()!=null?top.get().getHeight():y(122)),y(132));
  root.setBackground(new InsetDrawable(new ColorDrawable(0xffc8c8c8),0,cap,0,0));root.setPadding(0,0,0,0);
  if(cap>0){View veil=new View(this);veil.setBackgroundColor(0x08000000);root.addView(veil,-1,cap);}''')
s=s.replace('   ImageView btn=new ImageView(this);','''   AlarmManager.AlarmClockInfo alarm=FactorySignals.next;
   if(alarm!=null){
    ImageView bell=new ImageView(this);bell.setImageDrawable(asset("stat_sys_alarm"));bell.setColorFilter(ink);put(bell,688,198,42,42);
    TextView upcoming=text(android.text.format.DateFormat.getTimeFormat(this).format(new Date(alarm.getTriggerTime())),32,ink,735,180,186,76);
    upcoming.setOnClickListener(v->{try{finish();alarm.getShowIntent().send();}catch(Exception ignored){}});
   }
   ImageView btn=new ImageView(this);''')
a=s.index('  for(int i=0;i<2;i++){',s.index('View footer='))
b=s.index(' void notices()',a)
s=s[:a]+'''  for(int i=0;i<2;i++){
   boolean right=i==1;
   String art=right?"smartisan_widgets_btn":"smartisan_notifications_btn";
   LinearLayout group=new LinearLayout(this);group.setGravity(17);
   group.setBackground(states(art+"_normal.9",art+"_pressed.9",qs==right));
   ImageView icon=new ImageView(this);icon.setDuplicateParentStateEnabled(true);icon.setImageDrawable(states(art+"_icon_normal",art+"_icon_pressed",qs==right));
   group.addView(icon,x(42),x(42));
   TextView title=new TextView(this);title.setText(right?"开关":"通知");title.setTextColor(qs==right?0xff474747:0xff777777);title.setTextSize(0,x(34));title.setPadding(x(12),0,0,0);
   group.addView(title);group.setOnClickListener(v->switchTo(right));put(group,34+i*506,2183,506,94);
  }
  ImageView grip=new ImageView(this);grip.setImageDrawable(asset("noti_pull_down_handle"));put(grip,483,2284,114,48);
 }
 Drawable states(String normal,String pressed,boolean selected){
  StateListDrawable d=new StateListDrawable();
  d.addState(new int[]{android.R.attr.state_pressed},asset(pressed));
  d.addState(new int[]{},asset(selected?pressed:normal));
  return d;
 }
'''+s[b:]
s=s.replace('bg.setBackground(asset("qs_toggle_"+flag+"_bg.9"));','bg.setBackground(states("qs_toggle_"+flag+"_bg.9","qs_toggle_"+flag+"_bg_pressed.9",false));bg.setContentDescription(names[i]+(on?"，已开启":"，已关闭"));')
s=s.replace('row.setGravity(16);','row.setGravity(16);').replace('if(item.isClearable())row.setOnLongClickListener(v->{if(service!=null)service.cancelNotification(item.getKey());return true;});','''if(item.isClearable()){
    row.setOnLongClickListener(v->{startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,item.getPackageName()));return true;});
    row.setOnTouchListener(new View.OnTouchListener(){
     float start,sy;boolean dragging;
     public boolean onTouch(View v,MotionEvent e){
      float dx=e.getRawX()-start;
      switch(e.getActionMasked()){
       case 0:start=e.getRawX();sy=e.getRawY();dragging=false;return false;
       case 2:
        if(!dragging&&Math.abs(dx)>x(35)&&Math.abs(dx)>2*Math.abs(e.getRawY()-sy)){dragging=true;v.cancelLongPress();v.getParent().requestDisallowInterceptTouchEvent(true);swiping=true;}
        if(!dragging)return false;
        v.setTranslationX(dx);v.setAlpha(Math.max(.2f,1-Math.abs(dx)/v.getWidth()));return true;
       case 1:case 3:
        if(!dragging)return false;
        v.setPressed(false);dragging=false;swiping=false;
        if(e.getActionMasked()==1&&Math.abs(dx)>v.getWidth()*.38f){
         v.animate().translationX(Math.copySign(root.getWidth(),dx)).alpha(0).setDuration(160).withEndAction(()->{
          try{if(service!=null)service.cancelNotification(item.getKey());}catch(Exception ignored){}
          main.postDelayed(()->{if(active==Panel.this&&!qs&&!searching)refresh();},180);
         }).start();
        }else v.animate().translationX(0).alpha(1).setDuration(165).start();
        return true;
      }return false;
     }
    });
   }''')
s=s.replace('if(!tracking)return false;','''if(!tracking)return false;
   if(shown&&active!=null&&active.following)active.follow(ev);''')
s=s.replace('if(active==null)new Panel(c,firstX>bar.getWidth()*.68f);','''if(active==null){
     Panel opened=new Panel(c,firstX>bar.getWidth()*.68f);
     opened.following=true;opened.follow(ev);
    }''')
s=s.replace('window.animate().translationY(0).setInterpolator(new android.view.animation.DecelerateInterpolator(1.55f)).setDuration(235).start();','window.post(()->{if(!following&&active==this)settle(true);});')
s=s[:s.index(' float downX,downY;')]+''' boolean swiping,following,closing;
 final Runnable fallback=()->{if(following)settle(true);};
 float downX,downY;
 void follow(MotionEvent ev){
  main.removeCallbacks(fallback);
  int height=getResources().getDisplayMetrics().heightPixels;
  float dist=ev.getRawY()-firstY;
  if(ev.getActionMasked()==MotionEvent.ACTION_MOVE){
   window.animate().cancel();window.setTranslationY(Math.min(0,dist-height));
   main.postDelayed(fallback,460);
  }else settle(ev.getActionMasked()==MotionEvent.ACTION_CANCEL||dist>height*.14f);
 }
 void settle(boolean open){
  following=false;main.removeCallbacks(fallback);
  if(active!=this||closing)return;
  closing=!open;
  int h=Math.max(1,getResources().getDisplayMetrics().heightPixels);
  float target=open?0:-h;
  window.animate().cancel();
  window.animate().translationY(target).setDuration(120+(long)(135*Math.abs(target-window.getTranslationY())/h))
   .setInterpolator(new android.view.animation.PathInterpolator(.2f,0f,.15f,1f))
   .withEndAction(()->{if(!open)finish();}).start();
 }
 public boolean gesture(MotionEvent e){
  int a=e.getActionMasked();
  if(closing)return true;
  if(a==0){downX=e.getRawX();downY=e.getRawY();swiping=false;}
  if(swiping)return false;
  float dx=e.getRawX()-downX,dy=e.getRawY()-downY;
  if(downY>y(2000)&&Math.abs(dy)>y(32)&&Math.abs(dy)>Math.abs(dx)){
   if(a==2){window.setTranslationY(Math.min(0,dy));return true;}
   if(a==1||a==3){settle(a==3||dy> -y(260));return true;}
  }
  if(a==1&&window.getTranslationY()<0){settle(true);return true;}
  if(a==1&&Math.abs(dx)>x(260)&&Math.abs(dx)>Math.abs(dy)*2&&downY<y(1830)){switchTo(dx<0);return true;}
  return false;
 }
}
'''
s=s.replace('if(active!=this)return;active=null;', 'if(active!=this)return;active=null;main.removeCallbacks(fallback);window.animate().cancel();')
Path('v9/Panel.java').write_text(s)
