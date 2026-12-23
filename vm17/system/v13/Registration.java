// Compile only. The actual implementation in classes5 is assembled from R2.
package r2.nativeui;
import r2.BarState;
public class Registration {
 public static native void dispatch(BarState bar,Object result);
 public static native void topAppWindowChanged(BarState bar,int id,boolean full,boolean immersive);
}
