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

public class Step extends Journal {
    static View edge;
    boolean pending;
    @Override
    void stepMenu(LinearLayout list) {
        LinearLayout g = group(list);
        LinearLayout toggle = line(g, "一步", null, null);
        Switch sw = cell(toggle, new Switch(this), 58);
        sw.setChecked(edge != null && edge.isAttachedToWindow());
        sw.setOnCheckedChangeListener((v, on) -> {
            if (on && !android.provider.Settings.canDrawOverlays(this)) {
                pending = true;
                open(new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
            } else
                change(on);
        });
        add(list, txt("开启后可从屏幕右侧打开一步。分屏时，长按文字卡片拖到支持的应用中。", 13, faint),
            64);
        LinearLayout menu = group(list);
        line(menu, "边栏小工具", "icon_add_tool_normal", this::tools);
        line(menu, "添加文本快捷方式", "icon_add_contact_normal", () -> edit(null, ""));
        line(menu, "分享文字", "contact_icon_mail", () -> ask("分享文字", "", this::share));
        line(menu, "复制剪贴板文字到一步", "tool_icon_pin", this::paste);
        if (db.getAll().isEmpty()) {
            LinearLayout guide = group(list);
            line(guide, "拖放文字", null, null);
            add(guide, img("setting_shortcut_onestep.9"), 155);
        }
        root.setOnDragListener((v, e) -> {
            if (e.getAction() == DragEvent.ACTION_DRAG_STARTED)
                return e.getClipDescription().hasMimeType("text/plain");
            if (e.getAction() == DragEvent.ACTION_DROP) {
                CharSequence s = e.getClipData().getItemAt(0).getText();
                if (s != null)
                    edit(null, s.toString());
            }
            return true;
        });
    }
    void change(boolean enabled) {
        Context app = getApplicationContext();
        WindowManager wm = app.getSystemService(WindowManager.class);
        if (edge != null && edge.isAttachedToWindow())
            wm.removeView(edge);
        edge = null;
        if (enabled) {
            ImageView handle = new ImageView(app);
            handle.setImageDrawable(art("sidebar_drag_in_right"));
            handle.setBackground(bg(0xcb29384c, 12));
            pad(handle, 4, 5);
            handle.setContentDescription("打开一步");
            WindowManager.LayoutParams p = new WindowManager.LayoutParams(dp(32), dp(52),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
            p.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
            handle.setOnClickListener(v
                -> app.startActivity(new Intent(app, Step.class)
                        .addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)));
            handle.setOnLongClickListener(v -> {
                wm.removeView(v);
                edge = null;
                return true;
            });
            try {
                wm.addView(handle, p);
                edge = handle;
                toast("长按边栏可关闭");
            } catch (Exception e) {
                toast("无法开启悬浮窗");
            }
        }
        home("");
    }
    protected void onResume() {
        super.onResume();
        if (pending) {
            pending = false;
            change(android.provider.Settings.canDrawOverlays(this));
        } else if (entry == null)
            home("");
    }
}
