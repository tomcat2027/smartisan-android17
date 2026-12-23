package r2;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;

public abstract class Base extends Activity {
    LinearLayout root;
    boolean compact() {
        return getResources().getConfiguration().screenHeightDp < 480;
    }
    void backAction(Runnable action) {
        if (Build.VERSION.SDK_INT >= 33) {
            if (previous != null)
                getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                    (android.window.OnBackInvokedCallback) previous);
            previous = null;
            if (action != null) {
                android.window.OnBackInvokedCallback callback = action::run;
                previous = callback;
                getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0, callback);
            }
        }
    }
    Object previous;
    SharedPreferences db;
    int ink = 0xff474747, faint = 0xff999999, blue = 0xff436da8, paper = 0xffeeeeee, white = -1;
    int dp(float n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        db = getSharedPreferences("data", 0);
        getWindow().setDecorFitsSystemWindows(false);
        getWindow().setStatusBarColor(0);
        getWindow().setNavigationBarColor(0);
        root = col();
        root.setOnApplyWindowInsetsListener((v, w) -> {
            Insets i = w.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()
                | WindowInsets.Type.ime());
            int extra = Math.max(0, (v.getWidth() - i.left - i.right - dp(720)) / 2);
            if (getPackageName().matches("local[.]r2[.](camera|browser|gallery)"))
                extra = 0;
            v.setPadding(i.left + extra, i.top, i.right + extra, i.bottom);
            return w;
        });
        setContentView(root);
        show();
    }
    abstract void show();
    void clear(int c) {
        backAction(null);
        root.removeAllViews();
        root.setBackgroundColor(c);
        int flags = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
        getWindow().getInsetsController().setSystemBarsAppearance(
            Color.red(c) > 165 ? flags : 0, flags);
    }
    LinearLayout col() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(1);
        return l;
    }
    LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setGravity(17);
        return l;
    }
    <T extends View> T add(LinearLayout l, T v, int height) {
        l.addView(v,
            new LinearLayout.LayoutParams(-1, height > 0 ? dp(height) : height, height == 0 ? 1 : 0));
        return v;
    }
    <T extends View> T cell(LinearLayout l, T v, int width) {
        l.addView(v, new LinearLayout.LayoutParams(dp(width), -1, width == 0 ? 1 : 0));
        return v;
    }
    void pad(View v, int x, int y) {
        v.setPadding(dp(x), dp(y), dp(x), dp(y));
    }
    TextView txt(String s, int size, int c) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(c);
        t.setGravity(17);
        return t;
    }
    <T extends View> T tap(T v, Runnable f) {
        v.setOnClickListener(a -> f.run());
        v.setForeground(new RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x20404040), null, new ColorDrawable(-1)));
        return v;
    }
    TextView btn(String s, Runnable f) {
        return tap(txt(s, 16, blue), f);
    }
    GradientDrawable bg(int color, int r) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(r));
        return g;
    }
    Drawable art(String n) {
        try (InputStream s = getAssets().open(n)) {
            return Drawable.createFromStream(s, n);
        } catch (Exception e) {
            throw new IllegalArgumentException(n, e);
        }
    }
    ImageView img(String n) {
        ImageView i = new ImageView(this);
        i.setImageDrawable(art(n));
        i.setScaleType(ImageView.ScaleType.FIT_CENTER);
        return i;
    }
    ImageView icon(String file, String label, Runnable action) {
        ImageView b = img(file);
        b.setContentDescription(label);
        pad(b, 6, 6);
        return tap(b, action);
    }
    void replaceButton(LinearLayout bar, int index, View view) {
        bar.removeViewAt(index);
        bar.addView(view, index, new LinearLayout.LayoutParams(dp(48), -1));
    }
    void headerSpace() {
        if (!compact())
            add(root, new View(this), 18);
    }
    LinearLayout bar(String title, String right, Runnable f) {
        LinearLayout l = add(root, row(), compact() ? 48 : 56);
        l.setBackgroundColor(white);
        l.setElevation(dp(1));
        cell(l, txt("", 16, ink), 68);
        TextView t = cell(l, txt(title, 18, ink), 0);
        t.setTypeface(null, 1);
        cell(l, f == null ? txt("", 14, ink) : btn(right, f), 68);
        return l;
    }
    LinearLayout list() {
        ScrollView scroll = add(root, new ScrollView(this), 0);
        LinearLayout l = col();
        scroll.addView(l);
        pad(l, 12, 12);
        return l;
    }
    LinearLayout group(LinearLayout l) {
        LinearLayout g = add(l, col(), -2);
        g.setBackground(bg(white, 10));
        g.setElevation(dp(1));
        add(l, new View(this), 14);
        return g;
    }
    LinearLayout line(LinearLayout l, String name, String icon, Runnable f) {
        LinearLayout a = add(l, row(), 56);
        pad(a, 14, 0);
        if (icon != null) {
            cell(a, img(icon), 28);
            cell(a, new View(this), 14);
        }
        TextView t = cell(a, txt(name, 16, ink), 0);
        t.setGravity(19);
        t.setMaxLines(2);
        if (f != null) {
            cell(a, txt("›", 22, 0xffbbbbbb), 20);
            tap(a, f);
        }
        View b = add(l, new View(this), 1);
        b.setBackgroundColor(0x0c000000);
        return a;
    }
    EditText input(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextColor(ink);
        e.setHintTextColor(0xffaaaaaa);
        e.setTextSize(17);
        e.setBackground(bg(white, 8));
        pad(e, 14, 10);
        return e;
    }
    void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
    void open(Intent i) {
        try {
            startActivity(i);
        } catch (Exception e) {
            toast("设备没有可用的处理应用");
        }
    }
    void share(String s) {
        open(Intent.createChooser(
            new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, s),
            "分享至"));
    }
    void ask(String title, String old, java.util.function.Consumer<String> ok) {
        EditText e = input(title);
        e.setText(old);
        new AlertDialog.Builder(this)
            .setTitle(title)
            .setView(e)
            .setPositiveButton("确定", (d, i) -> ok.accept(e.getText().toString().trim()))
            .setNegativeButton("取消", null)
            .show();
    }
    String date(long n) {
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA).format(new Date(n));
    }
}
