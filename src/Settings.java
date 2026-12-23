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

public class Settings extends Base {
    String[][] data = {{"飞行模式", "airplane", "AIRPLANE_MODE_SETTINGS"},
        {"无线网络", "wifi", "WIFI_SETTINGS"}, {"蜂窝移动数据", "sim", "DATA_ROAMING_SETTINGS"},
        {"定位服务", "gps", "LOCATION_SOURCE_SETTINGS"}, {"蓝牙", "bluetooth", "BLUETOOTH_SETTINGS"},
        {"更多无线和网络设置", "network", "WIRELESS_SETTINGS"}, {}, {"一步", "onestep", "step"},
        {"无障碍", "accessibility", "ACCESSIBILITY_SETTINGS"},
        {"通知管理", "notification", "ALL_APPS_NOTIFICATION_SETTINGS"}, {},
        {"主题、壁纸、图标", "wallpaper", "WALLPAPER_SETTINGS"},
        {"屏幕和字体", "display", "DISPLAY_SETTINGS"}, {"声音和振动", "sound", "SOUND_SETTINGS"},
        {"语言和输入法", "keyboard", "INPUT_METHOD_SETTINGS"}, {},
        {"应用管理", "appmanage", "MANAGE_APPLICATIONS_SETTINGS"},
        {"安全", "safe", "SECURITY_SETTINGS"}, {"关于本机", "about", "DEVICE_INFO_SETTINGS"}};
    void show() {
        render("");
    }
    protected void onRestart() {
        super.onRestart();
        show();
    }
    void render(String query) {
        clear(paper);
        if (!query.isEmpty())
            backAction(this::show);
        bar("设置", query.isEmpty() ? "搜索" : "全部", () -> {
            if (query.isEmpty())
                ask("搜索设置", "", this::render);
            else
                show();
        });
        LinearLayout l = list(), g = group(l);
        for (String[] d : data) {
            if (d.length == 0) {
                if (query.isEmpty())
                    g = group(l);
                continue;
            }
            if (!d[0].contains(query))
                continue;
            LinearLayout setting = line(g, d[0], "setting_item_icon_" + d[1], () -> {
                if (d[2].equals("step"))
                    open(new Intent().setClassName("local.r2.step", "r2.Step"));
                else if (d[1].equals("wallpaper"))
                    open(new Intent(Intent.ACTION_SET_WALLPAPER));
                else
                    open(new Intent("android.settings." + d[2]));
            });
            String key = d[1];
            String status = "";
            try {
                switch (key) {
                    case "wifi":
                        status =
                            android.provider.Settings.Global.getInt(getContentResolver(), "wifi_on", 0)
                                == 1
                            ? "已开启"
                            : "已关闭";
                        break;
                    case "airplane":
                        status = android.provider.Settings.Global.getInt(
                                     getContentResolver(), "airplane_mode_on", 0)
                                == 1
                            ? "已开启"
                            : "已关闭";
                        break;
                    case "gps":
                        status =
                            getSystemService(android.location.LocationManager.class).isLocationEnabled()
                            ? "已开启"
                            : "已关闭";
                        break;
                    case "about":
                        status = "Android " + Build.VERSION.RELEASE;
                        break;
                }
            } catch (Exception ignored) {
            }
            if (!status.isEmpty())
                setting.addView(txt(status, 13, faint), setting.getChildCount() - 1,
                    new LinearLayout.LayoutParams(dp(84), -1));
        }
    }
}
