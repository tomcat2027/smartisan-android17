// Compile-only descriptors. Runtime definitions come from R2 classes5.
package r2.oem.statusbar.phone;
import android.service.notification.StatusBarNotification;
import r2.Tray;
public class NotificationGroupManager {
 public static class NotificationGroup {}
 public interface OnGroupChangeListener{
  void onGroupCreatedFromChildren(NotificationGroup g);
  void onGroupsChanged();
  void onGroupExpansionChanged(Tray.Row r,boolean expanded);
 }
 public native void setOnGroupChangeListener(OnGroupChangeListener l);
 public native void onEntryAdded(Tray.Entry e);
 public native void onEntryRemoved(Tray.Entry e);
 public native void onEntryUpdated(Tray.Entry e,StatusBarNotification old);
 public native boolean isChildInGroupWithSummary(StatusBarNotification s);
 public native boolean isSummaryOfGroup(StatusBarNotification s);
 public native boolean isSummaryOfSuppressedGroup(StatusBarNotification s);
 public native Tray.Row getGroupSummary(StatusBarNotification s);
 public native boolean toggleGroupExpansion(StatusBarNotification s);
 public native void setStatusBarState(int state);
}
