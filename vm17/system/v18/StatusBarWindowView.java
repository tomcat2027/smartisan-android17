// Compile-only declaration. Runtime implementation assembled by window.py.
package r2.oem.statusbar.phone;
public class StatusBarWindowView extends android.widget.FrameLayout {
 public StatusBarWindowView(android.content.Context c,android.util.AttributeSet a){super(c,a);}
 public native boolean fitSystemWindows(android.graphics.Rect insets);
}
