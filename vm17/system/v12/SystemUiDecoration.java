// Compile-only declarations. The actual Parcelable and creator are from R2 framework.jar.
package com.android.internal.statusbar;
import android.os.*;
public class SystemUiDecoration {
 public int mIconAndTextColor,mNotificationNumberColor;
 public static int COLOR_PICKER_CHANGE;
 public SystemUiDecoration(String pkg,int text,int number,int top,int bottom,int mode){}
 public native SystemUiDecoration clone();
 public native boolean equals(SystemUiDecoration other);
 public native void writeToParcel(Parcel out,int flags);
 public static Parcelable.Creator<SystemUiDecoration> CREATOR;
}
