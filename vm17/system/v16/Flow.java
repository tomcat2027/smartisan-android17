package r2;
import android.app.KeyguardManager;
import android.content.Context;
import android.os.*;
import android.provider.Settings;
import android.service.notification.*;
import android.service.notification.NotificationListenerService.RankingMap;
import android.util.Log;
import android.view.View;
import java.util.*;
import r2.oem.Events;

public final class Flow {
 static final String TAG="R2Flow";
 static final Handler main=new Handler(Looper.getMainLooper());
 final Tray.Groups groups;
 final Panel owner;
 private boolean pending;
 Flow(Panel p,StatusBarNotification[] input){
  owner=p;
  groups=new Tray.Groups(input,p.openGroups);
  Log.i(TAG,"snapshot entries="+groups.entries.size());
 }
 static boolean shade=true,quick=true;
 static boolean enabled(boolean settings){return shade&&(!settings||quick);}
 public static void disabled(int id,int flags,int flags2){
  if(id!=0)return;
  shade=(flags&0x10000)==0&&(flags2&4)==0;
  quick=(flags2&1)==0;
  Log.i(TAG,"disable callback shade="+shade+" quick="+quick);
  if(Panel.active!=null&&!enabled(Panel.active.qs))Panel.close();
 }
 public static void window(int id,int state){
  Log.i(TAG,"status window display="+id+" state="+state);
 }
 public static boolean command(int code){
  try{
   Panel p=Panel.active;
   if(code==4){if(p!=null){Panel.close();Log.i(TAG,"collapse");}return false;}
   if(!enabled(code==5))return false;
   View v=Panel.top.get();
   if(v==null||!v.isAttachedToWindow()||v.getDisplay().getDisplayId()!=0||!BarState.attach(v))return false;
   Context c=v.getContext();
   if(!c.getSystemService(PowerManager.class).isInteractive()||c.getSystemService(KeyguardManager.class).isKeyguardLocked()||
     Settings.Secure.getInt(c.getContentResolver(),"user_setup_complete",0)==0)return false;
   if(p==null)new Panel(c,code==5);else p.switchTo(code==5);
   Log.i(TAG,"expand "+code);
   return true;
  }catch(RuntimeException|LinkageError e){Log.w(TAG,"command fallback",e);return false;}
 }
 public Tray.Entry get(String key){return groups.entries.get(key);}
 public void addNotification(StatusBarNotification n,RankingMap m){
  Tray.Entry e=new Tray.Entry(n);groups.entries.put(e.key,e);groups.manager.onEntryAdded(e);changed("add",m);
 }
 public void updateNotification(StatusBarNotification n,RankingMap m){
  Tray.Entry e=get(n.getKey());
  StatusBarNotification old=e.notification;e.notification=n;
  groups.manager.onEntryUpdated(e,old);changed("update",m);
 }
 public void removeNotification(String key,RankingMap m){
  Tray.Entry e=groups.entries.remove(key);
  if(e!=null){groups.manager.onEntryRemoved(e);changed("remove",m);}
 }
 public void updateNotificationRanking(RankingMap m){changed("rank",m);}
 void changed(String kind,RankingMap map){
  if(map!=null){
   LinkedHashMap<String,Tray.Entry> next=new LinkedHashMap<>();
   for(String key:map.getOrderedKeys()){Tray.Entry e=get(key);if(e!=null)next.put(key,e);}
   next.putAll(groups.entries);groups.entries.clear();groups.entries.putAll(next);
  }
  Log.i(TAG,kind+" entries="+groups.entries.size());
  if(pending)return;
  pending=true;
  main.postDelayed(()->{
   pending=false;
   if(owner.flow!=this||Panel.active!=owner||owner.qs)return;
   try{owner.redraw();}catch(RuntimeException|LinkageError e){recover(owner,e);}
  },48);
 }
 static void recover(Panel p,Throwable e){
  Log.w(TAG,"event fallback",e);p.flow=null;p.refresh();
 }
 static void send(NotificationListenerService service,StatusBarNotification n,RankingMap map,int kind){
  if(n!=null&&!android.os.Process.myUserHandle().equals(n.getUser()))return;
  main.post(()->{
   Panel p=Panel.active;
   if(p==null||Panel.service!=service)return;
   Flow f=p.flow;
   if(f==null){if(!p.qs&&kind!=2)p.refresh();return;}
   try{
    if(kind==2)Events.ranked(f,map);
    else if(n!=null){if(kind==0)Events.posted(f,n,map);else Events.removed(f,n.getKey(),map);}
   }catch(RuntimeException|LinkageError e){recover(p,e);}
  });
 }
 public static void post(NotificationListenerService s,StatusBarNotification n,RankingMap m){send(s,n,m,0);}
 public static void remove(NotificationListenerService s,StatusBarNotification n,RankingMap m){send(s,n,m,1);}
 public static void rank(NotificationListenerService s,RankingMap m){send(s,null,m,2);}
}
