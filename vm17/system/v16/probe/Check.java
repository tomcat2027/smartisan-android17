package local.r2os.stream16;
import android.app.*;
import android.content.*;
public class Check extends BroadcastReceiver{
 public void onReceive(Context c,Intent i){
  NotificationManager m=c.getSystemService(NotificationManager.class);
  m.createNotificationChannel(new NotificationChannel("local","离线测试",NotificationManager.IMPORTANCE_LOW));
  int step=i.getIntExtra("step",0);
  if(step==4){m.cancel(2);return;}
  if(step==5){m.cancelAll();return;}
  String[] title={"R2OS 事件测试","第一条通知","第二条通知","第一条通知已更新"};
  int id=step==3?1:step;
  Notification n=new Notification.Builder(c,"local").setGroup("stream").setGroupSummary(step==0)
    .setContentTitle(title[step]).setContentText(step==3?"通知编号保持不变":"本地测试 · 无需联网")
    .setSmallIcon(android.R.drawable.ic_dialog_info).setOnlyAlertOnce(true).build();
  m.notify(id,n);
 }
}
