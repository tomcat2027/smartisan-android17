package r2;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.AlarmClock;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
public class Clock extends Base {
    int tab = 1;
    long elapsed, start;
    String[] tabs = {"世界时钟", "闹钟", "秒表", "计时器"};
    Runnable tick;
    void show() {
        if (tick != null)
            root.removeCallbacks(tick);
        clear(white);
        if (tab != 1)
            backAction(() -> {
                tab = 1;
                show();
            });
        bar(tabs[tab], tab == 1 ? "＋" : "", tab == 1 ? this::alarm : null);
        LinearLayout box = add(root, col(), 0);
        box.setGravity(17);
        if (tab == 1) {
            add(box, tap(new Face(), this::alarm), 0);
            add(box, btn("查看系统闹钟", () -> open(new Intent(AlarmClock.ACTION_SHOW_ALARMS))), 56);
            add(box, new View(this), 0).setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 0.30f));
        } else if (tab == 0) {
            for (String z : new String[] {"Asia/Shanghai", "Asia/Tokyo", "Europe/London",
                     "America/New_York", "Europe/Paris", "Australia/Sydney"}) {
                java.time.ZonedDateTime d = java.time.ZonedDateTime.now(java.time.ZoneId.of(z));
                TextClock c = new TextClock(this);
                c.setTimeZone(z);
                c.setFormat24Hour("HH:mm:ss");
                c.setFormat12Hour("hh:mm:ss a");
                c.setTextSize(24);
                LinearLayout r = add(box, row(), 0);
                pad(r, 20, 0);
                cell(r,
                    txt(d.getZone().getDisplayName(java.time.format.TextStyle.FULL, Locale.CHINA), 16,
                        ink),
                    0);
                cell(r, c, 160);
            }
        } else if (tab == 2) {
            TextView t = add(box, txt("", 48, ink), 130);
            tick = new Runnable() {
                public void run() {
                    long n = elapsed + (start == 0 ? 0 : SystemClock.elapsedRealtime() - start);
                    t.setText(String.format(
                        Locale.ROOT, "%02d:%02d.%02d", n / 60000, n / 1000 % 60, n / 10 % 100));
                    if (start != 0)
                        root.postDelayed(this, 32);
                }
            };
            tick.run();
            LinearLayout actions = add(box, row(), 68);
            cell(actions, tap(img("button_stopwatch_reset"), () -> {
                elapsed = 0;
                start = 0;
                show();
            }), 90);
            cell(actions, tap(img("button_stopwatch_" + (start == 0 ? "play" : "stop")), () -> {
                if (start == 0)
                    start = SystemClock.elapsedRealtime();
                else {
                    elapsed += SystemClock.elapsedRealtime() - start;
                    start = 0;
                }
                show();
            }), 90);
        } else {
            NumberPicker p = add(box, new NumberPicker(this), 196);
            p.setMinValue(1);
            p.setMaxValue(180);
            p.setValue(5);
            add(box,
                btn("开始计时（分钟）",
                    ()
                        -> open(new Intent(AlarmClock.ACTION_SET_TIMER)
                                .putExtra(AlarmClock.EXTRA_LENGTH, p.getValue() * 60))),
                56);
        }
        LinearLayout nav = add(root, row(), 54);
        for (int i = 0; i < 4; i++) {
            int n = i;
            LinearLayout item = cell(nav, col(), 0);
            item.setGravity(17);
            if (i == 1)
                add(item, img("headup_icon_clock"), 24).setAlpha(i == tab ? 1f : .45f);
            else
                add(item,
                    img(new String[] {"worldclock", "", "stopwatch", "timer"}[i]
                        + (i == tab ? "_on" : "_off")),
                    24);
            add(item, txt(tabs[i], 10, i == tab ? ink : faint), 18);
            tap(item, () -> {
                tab = n;
                show();
            });
        }
    }
    void alarm() {
        new TimePickerDialog(this,
            (p, h, m)
                -> open(new Intent(AlarmClock.ACTION_SET_ALARM)
                        .putExtra(AlarmClock.EXTRA_HOUR, h)
                        .putExtra(AlarmClock.EXTRA_MINUTES, m)),
            7, 30, true)
            .show();
    }
    protected void onDestroy() {
        if (tick != null)
            root.removeCallbacks(tick);
        super.onDestroy();
    }
    class Face extends View {
        Drawable ears = art("clock_ear_ring"), rim = art("blank_clock"), face = art("blank_circle");
        Paint p = new Paint(3);
        Face() {
            super(Clock.this);
        }
        void layer(Canvas c, Drawable d, int l, int t, int r, int b) {
            d.setBounds(l, t, r, b);
            d.draw(c);
        }
        void hand(Canvas c, float deg, float length, float width, int color) {
            c.save();
            c.rotate(deg);
            p.setColor(color);
            p.setStrokeWidth(width);
            p.setStrokeCap(Paint.Cap.ROUND);
            c.drawLine(0, 12, 0, -length, p);
            c.restore();
        }
        protected void onDraw(Canvas c) {
            c.translate(getWidth() / 2, getHeight() / 2);
            float s = Math.min(getWidth() * .72f, getHeight() * .86f) / 762;
            c.scale(s, s);
            layer(c, ears, -365, -382, 365, -99);
            layer(c, rim, -381, -397, 381, 398);
            layer(c, face, -381, -397, 381, 398);
            p.setColor(white);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(48);
            c.drawText("12", 0, -225, p);
            c.drawText("3", 250, 15, p);
            java.time.LocalTime t = java.time.LocalTime.now();
            hand(c, 30 * t.getHour() + t.getMinute() * .5f, 165, 36, white);
            hand(c, 6 * t.getMinute(), 208, 28, white);
            hand(c, t.getSecond() * 6, 260, 4, 0xffdb463d);
            c.drawCircle(0, 0, 21, p);
            p.setColor(white);
            c.drawCircle(0, 0, 16, p);
            postInvalidateDelayed(500);
        }
    }
}
