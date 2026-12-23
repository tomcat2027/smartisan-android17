// Compile-only declarations. The implementation is assembled into classes5.
package r2.oem.statusbar;
import android.service.notification.StatusBarNotification;
public class ExpandableNotificationRow extends android.widget.LinearLayout{
 public ExpandableNotificationRow(android.content.Context c){super(c);}
 public StatusBarNotification mStatusBarNotification;
 public boolean mIsSummaryWithChildren,mChildrenExpanded;
 public java.util.List<ExpandableNotificationRow> children;
 public native boolean isClearable();
 public native boolean isSummaryWithChildren();
 public native boolean areChildrenExpanded();
}
