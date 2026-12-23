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
import java.time.*;
import java.util.*;
public class Calendar extends Base {
    LocalDate day = LocalDate.now();
    int mode = 2;
    ArrayList<String> keys;
    protected void onSaveInstanceState(Bundle b) {
        super.onSaveInstanceState(b);
        b.putString("day", day.toString());
        b.putInt("mode", mode);
    }
    protected void onRestoreInstanceState(Bundle b) {
        super.onRestoreInstanceState(b);
        day = LocalDate.parse(b.getString("day"));
        mode = b.getInt("mode");
        show();
    }
    String time(String key) {
        return key.length() > 15 ? key.substring(11, 16) : "09:00";
    }
    void show() {
        clear(white);
        headerSpace();
        keys = new ArrayList<>(db.getAll().keySet());
        Collections.sort(keys);
        HashSet<String> dates = new HashSet<>();
        for (String key : keys) dates.add(key.substring(0, 10));
        LinearLayout h = add(root, row(), 48);
        h.getLayoutParams().height = dp(46);
        cell(h, icon("setting_btn_normal", "日历设置", this::preferences), 48);
        cell(h, btn("‹", () -> move(-1)), 42);
        TextView month = cell(h,
            btn(day.getYear() + "年" + day.getMonthValue() + "月",
                ()
                    -> new DatePickerDialog(this,
                        (v, y, m, d)
                            -> {
                            day = LocalDate.of(y, m + 1, d);
                            show();
                        },
                        day.getYear(), day.getMonthValue() - 1, day.getDayOfMonth())
                        .show()),
            0);
        month.setTextColor(ink);
        month.setTextSize(18);
        month.setTypeface(null, 1);
        cell(h, btn("›", () -> move(1)), 42);
        cell(h, icon("icon_menu_normal", "全部日程", this::agenda), 48);
        LinearLayout week = add(root, row(), 30);
        for (char c : "日一二三四五六".toCharArray()) cell(week, txt("周" + c, 13, ink), 0);
        int firstDay = dbSettings().getBoolean("monday", false) ? 1 : 0;
        for (int i = 0; i < 7; i++)
            ((TextView) week.getChildAt(i))
                .setText("周"
                    + "日一二三四五六".charAt((i + firstDay) % 7));
        LocalDate start = day.withDayOfMonth(1);
        start = start.minusDays((start.getDayOfWeek().getValue() - firstDay) % 7);
        LinearLayout grid = add(root, col(), 0);
        ((LinearLayout.LayoutParams) grid.getLayoutParams()).weight = compact() ? 5 : 1.22f;
        if (mode == 0) {
            week.setVisibility(View.GONE);
            grid.setVisibility(View.GONE);
        }
        if (mode == 1) {
            start = day.minusDays((day.getDayOfWeek().getValue() - firstDay) % 7);
            grid.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(58)));
        }
        int weeks = mode == 2
            ? (int) ((day.withDayOfMonth(day.lengthOfMonth()).toEpochDay() - start.toEpochDay()) / 7
                  + 1)
            : 1;
        if (mode == 2 && !compact() && getResources().getConfiguration().screenHeightDp >= 610)
            grid.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(weeks * 53.45f)));
        for (int i = 0; i < weeks; i++) {
            LinearLayout r = add(grid, row(), 0);
            for (int j = 0; j < 7; j++) {
                LocalDate d = start.plusDays(i * 7 + j);
                String lunar;
                android.icu.util.ChineseCalendar cal = new android.icu.util.ChineseCalendar();
                cal.setTimeInMillis(
                    d.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
                int a = cal.get(5);
                lunar = a == 1 ? "正二三四五六七八九十冬腊".charAt(cal.get(2)) + "月"
                    : a == 10  ? "初十"
                    : a == 20  ? "二十"
                    : a == 30  ? "三十"
                               : "初十廿".substring(a / 10, a / 10 + 1)
                        + "一二三四五六七八九".charAt(a % 10 - 1);
                LinearLayout item = cell(r, col(), 0);
                item.setGravity(17);
                int color = d.equals(day)            ? white
                    : d.equals(LocalDate.now())      ? blue
                    : d.getMonth() != day.getMonth() ? 0xffbbbbbb
                                                     : ink;
                if (d.equals(day))
                    item.setBackground(bg(blue, 6));
                add(item, txt("" + d.getDayOfMonth(), 17, color), -2);
                if (!compact() && dbSettings().getBoolean("lunar", true))
                    add(item, txt(lunar + (dates.contains(d.toString()) ? " •" : ""), 11, color), -2);
                tap(item, () -> {
                    day = d;
                    show();
                });
            }
        }

        LinearLayout l = list();
        ((ScrollView) l.getParent()).setBackgroundColor(0xfff6f6f6);
        LocalDate first = mode == 1 ? start : day;
        LocalDate last = mode == 1 ? start.plusDays(6) : day;
        int count = 0;
        for (String key : keys) {
            String date = key.substring(0, 10);
            if (date.compareTo(first.toString()) < 0 || date.compareTo(last.toString()) > 0)
                continue;
            line(l,
                (mode == 1 ? date.substring(5) + "    " : "") + time(key) + "    "
                    + db.getString(key, ""),
                null, () -> options(key));
            count++;
        }
        if (count == 0) {
            if (!compact())
                add(l, tap(img("noevent_icon"), () -> edit(null)), 82);
            add(l, tap(txt("暂无日程", 16, faint), () -> edit(null)), 48);
        }
        LinearLayout nav = add(root, row(), 50);
        nav.setBackgroundColor(0xfffafafa);
        cell(nav, tap(txt("＋", 22, ink), () -> edit(null)), 48).setContentDescription("新建日程");
        cell(nav, new View(this), 0);
        for (int i = 0; i < 3; i++) {
            int n = i;
            TextView t = cell(
                nav, tap(txt(new String[] {"日", "周", "月"}[i], 15, mode == i ? white : ink), () -> {
                    mode = n;
                    show();
                }), 52);
            t.setBackground(bg(mode == i ? 0xff858585 : 0xffeeeeee, 5));
            ((LinearLayout.LayoutParams) t.getLayoutParams()).setMargins(0, dp(9), 0, dp(9));
        }
        cell(nav, new View(this), 0);
        cell(nav, icon("icon_today_normal", "今天", () -> {
            day = LocalDate.now();
            show();
        }), 48);
    }
    SharedPreferences dbSettings() {
        return getSharedPreferences("calendarSettings", 0);
    }
    void preferences() {
        String[] keys = {"monday", "lunar"};
        boolean[] choices = {
            dbSettings().getBoolean("monday", false), dbSettings().getBoolean("lunar", true)};
        new AlertDialog.Builder(this)
            .setTitle("日历设置")
            .setMultiChoiceItems(
                new String[] {"周一作为每周第一天", "显示农历"}, choices, (d, i, v) -> choices[i] = v)
            .setPositiveButton("完成",
                (d, i) -> {
                    SharedPreferences.Editor e = dbSettings().edit();
                    for (int j = 0; j < 2; j++) e.putBoolean(keys[j], choices[j]);
                    e.apply();
                    show();
                })
            .setNegativeButton("取消", null)
            .show();
    }
    void move(int n) {
        day = mode == 2 ? day.plusMonths(n) : day.plusDays(mode == 1 ? n * 7 : n);
        show();
    }
    void agenda() {
        String[] rows = new String[keys.size()];
        for (int i = 0; i < keys.size(); i++) {
            String k = keys.get(i);
            rows[i] = k.substring(0, 10) + "  " + time(k) + "  " + db.getString(k, "");
        }
        new AlertDialog.Builder(this)
            .setTitle(rows.length == 0 ? "暂无日程" : "全部日程")
            .setItems(rows,
                (d, i) -> {
                    String k = keys.get(i);
                    day = LocalDate.parse(k.substring(0, 10));
                    show();
                    options(k);
                })
            .setPositiveButton("新建", (d, i) -> edit(null))
            .show();
    }
    void options(String k) {
        String text = db.getString(k, "");
        new AlertDialog.Builder(this)
            .setTitle(text)
            .setItems(new String[] {"编辑", "导出到系统日历", "分享", "删除"},
                (d, i) -> {
                    if (i == 0)
                        edit(k);
                    if (i == 1) {
                        long begin = LocalDate.parse(k.substring(0, 10))
                                         .atTime(LocalTime.parse(time(k)))
                                         .atZone(ZoneId.systemDefault())
                                         .toInstant()
                                         .toEpochMilli();
                        open(new Intent(
                            Intent.ACTION_INSERT, android.provider.CalendarContract.Events.CONTENT_URI)
                                .putExtra("beginTime", begin)
                                .putExtra("endTime", begin + 3600000)
                                .putExtra("title", text));
                    }
                    if (i == 2)
                        share(k.substring(0, 10) + " " + time(k) + " " + text);
                    if (i == 3)
                        new AlertDialog.Builder(this)
                            .setMessage("删除日程？")
                            .setPositiveButton("删除",
                                (x, y) -> {
                                    db.edit().remove(k).apply();
                                    show();
                                })
                            .setNegativeButton("取消", null)
                            .show();
                })
            .show();
    }
    void edit(String key) {
        LinearLayout form = col();
        pad(form, 16, 8);
        EditText title = add(form, input("日程标题"), 56);
        if (key != null)
            title.setText(db.getString(key, ""));
        LocalDate[] when = {key == null ? day : LocalDate.parse(key.substring(0, 10))};
        TextView date = add(form, txt(when[0].toString(), 17, blue), 48);
        tap(date, () -> new DatePickerDialog(this, (v, y, m, d) -> {
            when[0] = LocalDate.of(y, m + 1, d);
            date.setText(when[0].toString());
        }, when[0].getYear(), when[0].getMonthValue() - 1, when[0].getDayOfMonth()).show());
        TextView clock = add(form, txt(key == null ? "09:00" : time(key), 18, blue), 48);
        tap(clock, () -> {
            LocalTime t = LocalTime.parse(clock.getText());
            new TimePickerDialog(this,
                (v, h, m)
                    -> clock.setText(LocalTime.of(h, m).toString()),
                t.getHour(), t.getMinute(), true)
                .show();
        });
        AlertDialog d = new AlertDialog.Builder(this)
                            .setTitle(key == null ? "新建日程" : "编辑日程")
                            .setView(form)
                            .setNegativeButton("取消", null)
                            .setPositiveButton("保存", null)
                            .show();
        d.getButton(-1).setOnClickListener(v -> {
            String value = title.getText().toString().trim();
            if (value.isEmpty()) {
                title.setError("请输入标题");
                return;
            }
            SharedPreferences.Editor e = db.edit();
            if (key != null)
                e.remove(key);
            day = when[0];
            e.putString(day + " " + clock.getText() + " " + System.currentTimeMillis(), value).apply();
            d.dismiss();
            show();
        });
    }
}
