package r2.oem;
import android.service.notification.StatusBarNotification;
import android.service.notification.NotificationListenerService.RankingMap;
public class Events {
 public static native void posted(r2.Flow f,StatusBarNotification n,RankingMap m);
 public static native void removed(r2.Flow f,String key,RankingMap m);
 public static native void ranked(r2.Flow f,RankingMap m);
}
