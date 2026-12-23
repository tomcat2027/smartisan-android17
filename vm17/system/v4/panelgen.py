from pathlib import Path
s=Path('Center.java').read_text()
s=s[s.index(' int x(int a)'):]
s=s.replace('  page=new WeakReference<>(this);','').replace('Center.this','Panel.this')
s=s.replace('public boolean dispatchTouchEvent','public boolean gesture').replace('return super.dispatchTouchEvent(e);','return false;')
s=s.replace('WindowManager.LayoutParams p=getWindow().getAttributes();','WindowManager.LayoutParams p=(WindowManager.LayoutParams)window.getLayoutParams();').replace('getWindow().setAttributes(p);','wm.updateViewLayout(window,p);')
s=s.replace('n.contentIntent.send();','{finish();n.contentIntent.send();}').replace('for(StatusBarNotification item:all){','for(StatusBarNotification item:all){if(!item.getUser().equals(android.os.Process.myUserHandle()))continue;').replace('item.getUserId()','item.getUser().getIdentifier()')
s=s.replace('getAssets().open(name','getAssets().open("r2/"+name')
Path('v4/Panel.java').write_text(Path('v4/Panel.head').read_text()+s)
