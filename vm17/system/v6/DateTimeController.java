package com.android.systemui.statusbar.policy;
public abstract class DateTimeController {
 public interface IDateTimeControllerCallback {}
 public static native DateTimeController getInstance(android.content.Context c);
 public abstract void addCallBack(IDateTimeControllerCallback cb);
 public abstract void removeCallBack(IDateTimeControllerCallback cb);
 public abstract void requestUpdate();
}
