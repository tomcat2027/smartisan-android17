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

public class Manager extends Base {
    void show() {
        clear(0xff498fe2);
        headerSpace();
        LinearLayout bar = bar("手机管理", "", null);
        bar.getLayoutParams().height = dp(46);
        bar.setBackground(art("title_bar_bg_blue_securitycenter"));
        ((TextView) bar.getChildAt(1)).setTextColor(white);
        LinearLayout b = add(root, col(), 0);
        b.setBackgroundColor(paper);
        FrameLayout dial = add(b, new FrameLayout(this),
            compact() ? 0 : Math.min(310, getResources().getConfiguration().screenHeightDp / 2 - 50));
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) dial.getLayoutParams();
        lp.setMargins(dp(12), dp(12), dp(12), 0);
        pad(dial, 14, 20);
        dial.setBackground(bg(white, 10));
        ImageView grille = img("scanning_grille");
        dial.addView(grille, new FrameLayout.LayoutParams(dp(222), dp(222), 17));
        StatFs stat = new StatFs(getFilesDir().getPath());
        LinearLayout values = col();
        values.setGravity(17);
        dial.addView(values);
        TextView value = add(values,
            txt(Math.round(100.0 * stat.getAvailableBytes() / stat.getTotalBytes()) + "%", 35, blue),
            -2);
        value.setTypeface(Typeface.create("sans-serif-light", 0));
        add(values, txt("可用空间", 12, ink), -2);
        ActivityManager.MemoryInfo m = new ActivityManager.MemoryInfo();
        getSystemService(ActivityManager.class).getMemoryInfo(m);
        add(b,
            txt(String.format(Locale.CHINA, "可用存储 %.1f GB     可用内存 %.1f GB",
                    stat.getAvailableBytes() / 1e9, m.availMem / 1e9),
                14, ink),
            48);
        tap(dial, () -> {
            android.os.BatteryManager battery = getSystemService(android.os.BatteryManager.class);
            int cap = battery.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY);
            new AlertDialog.Builder(this)
                .setTitle("手机状态")
                .setMessage(String.format(Locale.CHINA,
                    "存储空间  %.1f / %.1f GB 可用\n运行内存  %.1f / %.1f GB 可用\n电池电量  %s",
                    stat.getAvailableBytes() / 1e9, stat.getTotalBytes() / 1e9, m.availMem / 1e9,
                    m.totalMem / 1e9, cap >= 0 ? cap + "%" : "未知"))
                .setPositiveButton("刷新", (d, i) -> show())
                .setNegativeButton("关闭", null)
                .show();
        });
        String[] labels = {"存储空间", "应用管理", "电池管理", "流量管理", "免打扰", "安全设置"};
        String[] icons = {"storage", "permission", "battery", "mobile", "not_disturn", "advanced"};
        String[] ops = {"INTERNAL_STORAGE_SETTINGS", "MANAGE_APPLICATIONS_SETTINGS",
            "BATTERY_SAVER_SETTINGS", "DATA_USAGE_SETTINGS", "ZEN_MODE_SETTINGS", "SECURITY_SETTINGS"};
        LinearLayout area = add(b, col(), 0);
        area.setBackground(bg(white, 10));
        ((LinearLayout.LayoutParams) area.getLayoutParams()).setMargins(dp(12), 0, dp(12), dp(12));
        if (compact())
            dial.setVisibility(View.GONE);
        for (int i = 0; i < 6; i += 3) {
            LinearLayout r = add(area, row(), 0);
            if (i > 0)
                r.setBackgroundColor(0x04000000);
            for (int j = i; j < i + 3; j++) {
                int n = j;
                LinearLayout v = cell(r, col(), 0);
                v.setGravity(17);
                add(v, img("security_icon_" + icons[j]), 48);
                add(v, txt(labels[j], 14, ink), 32);
                tap(v, () -> {
                    try {
                        startActivity(new Intent("android.settings." + ops[n])
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                    } catch (ActivityNotFoundException | SecurityException e) {
                        open(new Intent("android.settings.SETTINGS"));
                        toast("此系统未提供独立入口，已打开设置");
                    }
                });
            }
        }
    }
    protected void onResume() {
        super.onResume();
        show();
    }
}
