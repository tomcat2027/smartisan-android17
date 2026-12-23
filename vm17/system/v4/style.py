from pathlib import Path
p=Path('v4/Panel.java')
s=p.read_text()
s=s.replace('boolean qs;','''boolean qs,searching;
 String filter="";
 ScrollView resultList;
 void switchTo(boolean page){
  if(page==qs&&!searching)return;
  searching=false;filter="";qs=page;refresh();
  for(int i=0;i<root.getChildCount();i++){
   View v=root.getChildAt(i);
   int top=((FrameLayout.LayoutParams)v.getLayoutParams()).topMargin;
   if(top>y(305)&&top<y(2150)){
    v.setTranslationX(x(page?62:-62));v.setAlpha(.3f);
    v.animate().translationX(0).alpha(1f).setDuration(175).start();
   }
  }
 }
 void search(){
  searching=!searching;filter="";refresh();
 }
 void header(){
  if(!searching){
   TextClock time=new TextClock(this);time.setFormat12Hour("h:mm");time.setFormat24Hour("H:mm");time.setTypeface(Typeface.create("sans-serif-light",0));time.setTextSize(0,x(100));time.setTextColor(ink);time.setGravity(19);put(time,54,133,286,163);
   TextClock half=new TextClock(this);half.setFormat12Hour("a");half.setFormat24Hour("a");half.setTextSize(0,x(30));half.setTextColor(ink);half.setGravity(19);put(half,340,167,100,54);
   TextClock day=new TextClock(this);day.setFormat12Hour("EEE   MM.dd");day.setFormat24Hour("EEE   MM.dd");day.setTextSize(0,x(28));day.setTextColor(ink);day.setGravity(19);put(day,340,209,246,50);
   ImageView btn=new ImageView(this);btn.setContentDescription(qs?"设置":"搜索通知");
   StateListDrawable icons=new StateListDrawable();
   icons.addState(new int[]{android.R.attr.state_pressed},asset(qs?"noti_setting_btn_bg_pressed":"statusbar_expand_header_search_pressed"));
   icons.addState(new int[]{},asset(qs?"noti_setting_btn_bg_normal":"statusbar_expand_header_search_btn"));
   btn.setImageDrawable(icons);
   if(!qs){btn.setColorFilter(ink);btn.setPadding(0,y(20),0,y(20));}
   put(btn,945,143,142,140);
   btn.setOnClickListener(v->{if(qs)go(Settings.ACTION_SETTINGS);else search();});
  }else{
   EditText entry=new EditText(this);entry.setHint("搜索通知");entry.setTextColor(ink);entry.setSingleLine(true);
   entry.setTextSize(0,x(38));entry.setPadding(x(36),0,x(36),0);entry.setBackground(box(0xffefefef,0x16000000,20));
   entry.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING|android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
   put(entry,35,159,857,105);
   text("取消",36,blue,900,145,158,132).setOnClickListener(v->search());
   entry.addTextChangedListener(new android.text.TextWatcher(){
    public void beforeTextChanged(CharSequence a,int b,int c,int d){}
    public void onTextChanged(CharSequence a,int b,int c,int d){}
    public void afterTextChanged(android.text.Editable a){filter=a.toString().toLowerCase(Locale.ROOT);if(resultList!=null)root.removeView(resultList);notices();}
   });
   entry.post(()->{if(active==this&&entry.isAttachedToWindow()){entry.requestFocus();getSystemService(android.view.inputmethod.InputMethodManager.class).showSoftInput(entry,0);}});
  }
 }''')
a=s.index('  TextClock time=',s.index(' void render()'))
b=s.index('  text("",1,0,0,301',a)
s=s[:a]+'  header();\n'+s[b:]
s=s.replace('if(active!=null&&!active.qs)','if(active!=null&&!active.qs&&!active.searching)').replace('qs=right;render();','switchTo(right);').replace('qs=dx<0;render();','switchTo(dx<0);')
s=s.replace('ScrollView scroll=new ScrollView(this);','ScrollView scroll=new ScrollView(this);resultList=scroll;')
s=s.replace('if(all==null||all.length==0){','if(all==null||all.length==0){if(searching)return;')
s=s.replace('   LinearLayout row=', '''   if(!filter.isEmpty()&&!(item.getPackageName()+" "+n.extras.getCharSequence(Notification.EXTRA_TITLE,"")+" "+n.extras.getCharSequence(Notification.EXTRA_TEXT,"")).toLowerCase(Locale.ROOT).contains(filter))continue;
   LinearLayout row=''')
s=s.replace('im.setPadding(x(42),x(42),x(42),x(42));row.addView(im,x(150),x(150));','''im.setBackground(box(0xfffdfdfd,0xffededed,50));im.setPadding(x(22),x(22),x(22),x(22));
   LinearLayout.LayoutParams iconLp=new LinearLayout.LayoutParams(x(92),x(92));iconLp.setMargins(x(28),0,x(28),0);row.addView(im,iconLp);''')
s=s.replace('tv.setTextSize(0,x(31));','tv.setTextSize(0,x(key.equals(Notification.EXTRA_TITLE)?32:30));tv.setPadding(0,y(2),x(26),y(2));')
s=s.replace('  }\n }\n String[] names=', '''  }
  if(list.getChildCount()==0){TextView no=new TextView(this);no.setText(filter.isEmpty()?"暂无通知":"未找到匹配的通知");no.setGravity(17);no.setTextColor(ink);list.addView(no,-1,y(220));}
 }
 String[] names=''')
s=s.replace('String[] names="飞行模式 无线网络 蜂窝移动数据','String[] names="飞行模式 无线网络 蜂窝移动数据')
s=s.replace('window.setTranslationY(-getResources().getDisplayMetrics().heightPixels*.52f);','window.setTranslationY(-getResources().getDisplayMetrics().heightPixels*.78f);')
s=s.replace('window.animate().translationY(0).setDuration(210)', 'window.animate().translationY(0).setInterpolator(new android.view.animation.DecelerateInterpolator(1.55f)).setDuration(235)')
s=s.replace('if(dy< -y(260)&&downY>y(2000)){finish();return true;}', '''if(dy< -y(260)&&downY>y(2000)){window.animate().translationY(-window.getHeight()).setDuration(190).withEndAction(this::finish).start();return true;}''')
p.write_text(s)
