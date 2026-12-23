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
import org.json.*;
public class Weather extends Base {
    String[][] cities = {{"北京", "39.90", "116.41"}, {"上海", "31.23", "121.47"},
        {"广州", "23.13", "113.26"}, {"深圳", "22.54", "114.06"}, {"杭州", "30.27", "120.15"},
        {"成都", "30.57", "104.07"}, {"重庆", "29.56", "106.55"}, {"武汉", "30.59", "114.31"},
        {"南京", "32.06", "118.80"}, {"西安", "34.34", "108.94"}, {"天津", "39.08", "117.20"},
        {"苏州", "31.30", "120.59"}};
    int request;
    String kind(int code) {
        return code == 0                                           ? "sunny"
            : code < 3                                             ? "cloud"
            : code <= 48                                           ? "overcast"
            : code >= 71 && code <= 77 || code == 85 || code == 86 ? "snow"
                                                                   : "rain";
    }
    String weather(int c) {
        switch (kind(c)) {
            case "sunny":
                return "晴";
            case "cloud":
                return "多云";
            case "snow":
                return "雪";
            case "rain":
                return c >= 95 ? "雷雨" : "雨";
            default:
                return c < 45 ? "阴" : "雾";
        }
    }
    void units(boolean f) {
        db.edit().putBoolean("F", f).apply();
        show();
    }
    long temperature(double c) {
        return Math.round(db.getBoolean("F", false) ? c * 1.8 + 32 : c);
    }
    void listCities() {
        ArrayList<String> names = new ArrayList<>();
        for (String[] city : cities) names.add(city[0]);
        if (db.contains("custom"))
            names.add(db.getString("custom", ""));
        new AlertDialog.Builder(this)
            .setTitle("城市列表")
            .setItems(names.toArray(new String[0]),
                (d, i) -> {
                    request++;
                    db.edit().putInt("city", i >= cities.length ? -1 : i).apply();
                    show();
                })
            .show();
    }
    void search(String q) {
        if (q.isEmpty())
            return;
        int seq = ++request;
        toast("正在搜索城市");
        new Thread(() -> {
            try {
                java.net.URLConnection conn =
                    new java.net
                        .URL("https://geocoding-api.open-meteo.com/v1/search?language=zh&count=10&name="
                            + Uri.encode(q))
                        .openConnection();
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(20000);
                try (Scanner s = new Scanner(conn.getInputStream(), "UTF-8")) {
                    JSONArray results =
                        new JSONObject(s.useDelimiter("\\A").next()).optJSONArray("results");
                    if (results == null || results.length() == 0) {
                        runOnUiThread(() -> toast("没有匹配的城市"));
                        return;
                    }
                    String[] labels = new String[results.length()];
                    for (int i = 0; i < labels.length; i++) {
                        JSONObject r = results.getJSONObject(i);
                        labels[i] = r.optString("name") + "　" + r.optString("admin1") + " "
                            + r.optString("country");
                    }
                    runOnUiThread(() -> {
                        if (seq == request && !isDestroyed() && !isFinishing())
                            new AlertDialog.Builder(this)
                                .setItems(labels,
                                    (d, i) -> {
                                        JSONObject choice = results.optJSONObject(i);
                                        String[] city = {choice.optString("name"),
                                            choice.optString("latitude"),
                                            choice.optString("longitude")};
                                        db.edit()
                                            .putInt("city", -1)
                                            .putString("custom", city[0])
                                            .putString("lat", city[1])
                                            .putString("lon", city[2])
                                            .apply();
                                        show();
                                        fetch(city);
                                    })
                                .show();
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> toast("城市查询失败，请检查网络"));
            }
        }).start();
    }
    void show() {
        clear(0xfff4f4f4);
        int index = db.getInt("city", 0);
        String[] city = index < 0 ? new String[] {db.getString("custom", "北京"),
                                        db.getString("lat", "39.90"), db.getString("lon", "116.41")}
                                  : cities[index];
        boolean fahrenheit = db.getBoolean("F", false);
        if (!compact())
            add(root, new View(this), 73);
        LinearLayout tools = add(root, row(), compact() ? 48 : 56);
        pad(tools, 9, 0);
        ImageView celsius = cell(tools,
            icon("celsuis_" + (fahrenheit ? "unfocus" : "focus") + "_sunny", "摄氏度",
                () -> units(false)),
            28);
        pad(celsius, 0, 0);
        FrameLayout unit = cell(tools, new FrameLayout(this), 68);
        unit.setBackground(art("frame_sunny"));
        ImageView thumb = new ImageView(this);
        thumb.setBackground(bg(white, 13));
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
            dp(25), dp(25), Gravity.CENTER_VERTICAL | (fahrenheit ? Gravity.RIGHT : Gravity.LEFT));
        params.setMargins(dp(9), 0, dp(9), 0);
        unit.addView(thumb, params);
        unit.setContentDescription(fahrenheit ? "切换到摄氏度" : "切换到华氏度");
        tap(unit, () -> units(!fahrenheit));
        ImageView f = cell(tools,
            icon("fahrenheit_" + (fahrenheit ? "focus" : "unfocus") + "_sunny", "华氏度",
                () -> units(true)),
            28);
        pad(f, 0, 0);
        cell(tools, tap(txt(city[0], 16, ink), this::listCities), 0);
        ImageView refresh =
            cell(tools, icon("button_refresh_icon_sunny", "刷新", () -> fetch(city)), 46);
        refresh.setBackground(art("button_refresh_sunny_normal"));
        pad(refresh, 0, 0);
        pad(cell(tools,
                icon("button_add_sunny_normal", "添加城市", () -> ask("搜索城市", "", this::search)),
                46),
            0, 0);
        pad(cell(tools, icon("button_list_sunny_normal", "城市列表", this::listCities), 46), 0, 0);
        LinearLayout l = list();
        l.setPadding(dp(11), dp(7.64f), dp(11), dp(7));
        LinearLayout card = group(l);
        pad(card, 14, 24);
        card.setBackground(art("bg_weather_info_sunny"));
        String name = city[0] + "@" + city[1] + "," + city[2];
        try {
            JSONObject json = new JSONObject(
                           db.getString(name, index < 0 ? "" : db.getString(city[0], ""))),
                       now = json.getJSONObject("current"), days = json.getJSONObject("daily");
            int code = now.getInt("weather_code");
            card.setBackground(art("bg_weather_info_" + kind(code)));
            add(card, txt(temperature(now.getDouble("temperature_2m")) + "°", 76, white), 116);
            add(card,
                txt(weather(code) + "   湿度 " + now.getInt("relative_humidity_2m") + "%", 18, white),
                42);
            add(card,
                txt(now.getString("time").replace("T", " ") + "  "
                        + json.optString("timezone_abbreviation"),
                    13, white),
                32);
            LinearLayout g = group(l);
            g.setBackground(art("bg_forecast_sunny.9"));
            pad(g, 0, 4);
            for (int i = 0; i < 7; i++) {
                int c = days.getJSONArray("weather_code").getInt(i);
                String k = kind(c);
                LinearLayout r = add(g, row(), 54);
                cell(r,
                    txt(i == 0 ? "当日" : days.getJSONArray("time").getString(i).substring(5), 15, ink),
                    0);
                cell(r,
                    img("little_icon_"
                        + (k.equals("rain")         ? "lightrain"
                                : k.equals("snow")  ? "lightsnow"
                                : k.equals("sunny") ? "sunny"
                                                    : "cloudy")),
                    32);
                cell(r, txt(weather(c), 14, ink), 0);
                cell(r,
                    txt(temperature(days.getJSONArray("temperature_2m_min").getDouble(i)) + "°  /  "
                            + temperature(days.getJSONArray("temperature_2m_max").getDouble(i)) + "°",
                        15, ink),
                    112);
            }
        } catch (Exception e) {
            add(card, txt("—°", 68, white), 124);
            add(card, btn("获取" + city[0] + "天气", () -> fetch(city)), 54)
                .setBackground(bg(white, 8));
        }
        add(l,
            btn("天气数据来自 Open-Meteo",
                () -> open(new Intent(Intent.ACTION_VIEW, Uri.parse("https://open-meteo.com/")))),
            48);
    }
    void fetch(String[] city) {
        int seq = ++request;
        toast("正在更新天气");
        new Thread(() -> {
            try {
                java.net.URLConnection c =
                    new java.net
                        .URL("https://api.open-meteo.com/v1/forecast?latitude=" + city[1]
                            + "&longitude=" + city[2]
                            + ("&current=temperature_2m,relative_humidity_2m,weather_code&daily="
                                + "weather_code,temperature_2m_max,temperature_2m_min&timezone=auto"
                                + ""))
                        .openConnection();
                c.setConnectTimeout(20000);
                c.setReadTimeout(30000);
                try (Scanner s = new Scanner(c.getInputStream(), "UTF-8")) {
                    String data = s.useDelimiter("\\A").next();
                    new JSONObject(data).getJSONObject("current");
                    runOnUiThread(() -> {
                        if (seq == request && !isDestroyed()) {
                            db.edit().putString(city[0] + "@" + city[1] + "," + city[2], data).apply();
                            show();
                        }
                    });
                }
            } catch (Exception e) {
                android.util.Log.w("R2Weather", "forecast", e);
                runOnUiThread(() -> {
                    if (seq == request)
                        toast("更新失败，请检查网络");
                });
            }
        }).start();
    }
}
