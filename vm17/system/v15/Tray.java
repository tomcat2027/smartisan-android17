package r2;
import android.app.Notification;
import android.service.notification.StatusBarNotification;
import android.util.Log;
import java.util.*;
import r2.oem.statusbar.phone.*;
public final class Tray {
 static final String TAG="R2Tray";
 private static int logs,previous=-1;
 public static void timeout(int requested,int actual){
  if(logs++<50)Log.i(TAG,"auto requested="+requested+" effective="+actual);
 }
 public static void regions(int total,int dark){
  int key=total*256+dark;
  if(key!=previous&&logs++<50)Log.i(TAG,"regions="+total+" dark="+dark);
  previous=key;
 }
 public static final class Entry {
  public String key;
  public StatusBarNotification notification;
  public final Row row=new Row(this);
  public Entry(StatusBarNotification n){notification=n;key=n.getKey();}
 }
 public static final class Row {
  final Entry entry;
  final List<Row> children=new ArrayList<>();
  boolean expanded;
  Row(Entry e){entry=e;}
  public boolean areChildrenExpanded(){return expanded;}
  public Entry getEntry(){return entry;}
  public StatusBarNotification getStatusBarNotification(){return entry.notification;}
  public List<Row> getNotificationChildren(){return children;}
  public boolean isSummaryWithChildren(){return !children.isEmpty();}
  public boolean isSmtCustomType(){return entry.notification.getNotification().contentView!=null;}
 }
 static boolean summary(StatusBarNotification n){return (n.getNotification().flags&Notification.FLAG_GROUP_SUMMARY)!=0;}
 public static final class Groups implements NotificationGroupManager.OnGroupChangeListener {
  final NotificationGroupManager manager=NotificationGroupManager_Factory.create().get();
  final LinkedHashMap<String,Entry> entries=new LinkedHashMap<>();
  final Map<String,Row> grouped=new HashMap<>();
  final Set<String> expanded;
  int changes;
  public void onGroupsChanged(){changes++;}
  public void onGroupCreatedFromChildren(NotificationGroupManager.NotificationGroup g){changes++;}
  public void onGroupExpansionChanged(Row row,boolean value){
   row.expanded=value;
   if(value)expanded.add(row.entry.key);else expanded.remove(row.entry.key);
  }
  Groups(StatusBarNotification[] input,Set<String> open){
   expanded=open;
   manager.setOnGroupChangeListener(this);
   for(StatusBarNotification n:input){
    if(!android.os.Process.myUserHandle().equals(n.getUser()))continue;
    Entry e=new Entry(n);e.row.expanded=open.contains(e.key);
    entries.put(e.key,e);manager.onEntryAdded(e);
   }
   for(Entry e:entries.values()){
    if(summary(e.notification)||!manager.isChildInGroupWithSummary(e.notification))continue;
    Row r=manager.getGroupSummary(e.notification);
    if(r!=null&&summary(r.entry.notification)&&manager.isSummaryOfGroup(r.entry.notification)&&!manager.isSummaryOfSuppressedGroup(r.entry.notification)){
     grouped.put(e.key,r);grouped.put(r.entry.key,r);r.children.add(e.row);
    }
   }
   open.retainAll(entries.keySet());
  }
  StatusBarNotification[] visible(){
   List<StatusBarNotification> output=new ArrayList<>();
   Set<Row> seen=new HashSet<>();
   for(Entry e:entries.values()){
    Row r=grouped.get(e.key);
    if(r==null){if(!summary(e.notification))output.add(e.notification);continue;}
    if(!seen.add(r))continue;
    output.add(r.entry.notification);
    if(r.expanded)for(Row c:r.children)output.add(c.entry.notification);
   }
   Log.i(TAG,"group snapshot groups="+seen.size()+" rows="+output.size());
   return output.toArray(new StatusBarNotification[0]);
  }
  boolean toggle(StatusBarNotification n){return manager.toggleGroupExpansion(n);}
 }
}
