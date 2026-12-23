package smartisanos.util;
public class UIHandler {
 public static native android.os.Handler getHandler();
 public static native boolean post(Runnable r);
 public static native boolean postDelayed(Runnable r,long delay);
 public static native void removeCallbacks(Runnable r);
}
