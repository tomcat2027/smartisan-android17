// Compile-only declaration. The OEM implementation is in classes5.dex.
package r2.oem.statusbar.phone;
public final class PhoneStatusBar {
 public PhoneStatusBar(r2.BarState b,int display){}
 public native void topAppWindowChanged(int display,boolean full,boolean immersive);
 public native boolean state(int state);
}
