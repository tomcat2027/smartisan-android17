package r2;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
public class Recorder extends Base {
    MediaRecorder rec;
    MediaPlayer player;
    File file;
    long start, paused, at;
    TextView time;
    Wave wave;
    ImageView button, flag, stopKey;
    void show() {
        clear(0xffeeeeee);
        headerSpace();
        LinearLayout h = bar("录音机", "", null);
        h.setBackgroundColor(0xfff5f5f5);
        h.getLayoutParams().height = dp(46);
        replaceButton(h, 0,
            icon("setting_btn_normal", "设置",
                ()
                    -> open(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS",
                        Uri.parse("package:" + getPackageName())))));
        replaceButton(h, 2, icon("list_btn_normal", "录音列表", this::history));
        LinearLayout wrap = add(root, col(), 0);
        wrap.setPadding(dp(11), compact() ? 0 : dp(21), dp(11), 0);
        LinearLayout panel = add(wrap, col(), 0);
        panel.setBackground(art("main_page_bg"));
        pad(panel, 0, 0);
        if (!compact()) {
            LinearLayout info = add(panel, row(), 54);
            info.setPadding(dp(17), dp(6), dp(17), 0);
            cell(info,
                txt("Rec_" + String.format(Locale.ROOT, "%03d", getFilesDir().list().length + 1), 15,
                    ink),
                0)
                .setGravity(19);
            cell(info, txt("AAC   44.1 kHz", 12, faint), 0).setGravity(21);
        }
        wave = add(panel, new Wave(), 0);
        time = add(panel, txt("00:00.00", 42, ink), compact() ? 46 : 90);
        time.setTypeface(Typeface.create("sans-serif-thin", 0));
        LinearLayout r = add(root, row(), compact() ? 78 : 107);
        cell(r, new View(this), 0);
        flag = cell(r, tap(img("mark_flag_button_disabled"), this::mark), 76);
        flag.setContentDescription("标记");
        button = cell(r, tap(img("record_button"), this::record), 122);
        button.setContentDescription("录音");
        stopKey = cell(r, tap(img("stop_button_disabled"), () -> stop(true)), 76);
        stopKey.setContentDescription("停止");
        cell(r, new View(this), 0);
    }
    void mark() {
        if (rec == null) {
            toast("录音时可添加标记");
            return;
        }
        String key = file.getName();
        String stamp = time.getText().toString();
        db.edit().putString(key, db.getString(key, "") + "  " + stamp).apply();
        toast("标记 " + stamp);
    }
    void record() {
        if (checkSelfPermission("android.permission.RECORD_AUDIO") != 0) {
            requestPermissions(new String[] {"android.permission.RECORD_AUDIO"}, 1);
            return;
        }
        try {
            if (rec == null) {
                releasePlayer();
                file = new File(getFilesDir(), System.currentTimeMillis() + ".m4a");
                rec = new MediaRecorder();
                rec.setAudioSource(1);
                rec.setOutputFormat(2);
                rec.setAudioEncoder(3);
                rec.setAudioSamplingRate(44100);
                rec.setAudioEncodingBitRate(128000);
                rec.setOutputFile(file);
                rec.prepare();
                rec.start();
                flag.setImageDrawable(art("mark_flag_button"));
                stopKey.setImageDrawable(art("stop_button"));
                start = SystemClock.elapsedRealtime();
                paused = at = 0;
                wave.invalidate();
            } else if (at == 0) {
                rec.pause();
                at = SystemClock.elapsedRealtime();
            } else {
                rec.resume();
                paused += SystemClock.elapsedRealtime() - at;
                at = 0;
                wave.invalidate();
            }
            button.setContentDescription(at == 0 ? "暂停" : "继续");
            button.setImageDrawable(art(at == 0 ? "pause_button" : "record_button"));
        } catch (Exception e) {
            stop(true);
            toast("无法使用麦克风");
        }
    }
    public void onRequestPermissionsResult(int c, String[] p, int[] result) {
        super.onRequestPermissionsResult(c, p, result);
        if (result.length > 0 && result[0] == 0)
            record
        ();
        else toast("需要麦克风权限才能录音");
    }
    void stop(boolean update) {
        if (rec == null)
            return;
        try {
            rec.stop();
            toast("录音已保存");
        } catch (Exception e) {
            file.delete();
            toast("录音太短或录制失败");
        }
        rec.release();
        rec = null;
        if (update)
            show();
    }
    void releasePlayer() {
        if (player != null) {
            player.release();
            player = null;
        }
    }
    protected void onStop() {
        stop(true);
        releasePlayer();
        super.onStop();
    }
    void history() {
        if (rec != null) {
            toast("请先停止录音");
            return;
        }
        File[] fs = getFilesDir().listFiles((f, n) -> n.endsWith(".m4a"));
        Arrays.sort(fs, Collections.reverseOrder());
        String[] names = new String[fs.length];
        for (int i = 0; i < fs.length; i++)
            names[i] = date(fs[i].lastModified()) + "   " + fs[i].length() / 1024 + " KB";
        new AlertDialog.Builder(this)
            .setTitle(fs.length == 0 ? "暂无录音" : "录音列表")
            .setItems(names,
                (d, i) -> {
                    releasePlayer();
                    player = MediaPlayer.create(this, Uri.fromFile(fs[i]));
                    if (player == null) {
                        toast("无法播放");
                        return;
                    }
                    player.start();
                    new AlertDialog.Builder(this)
                        .setTitle(names[i])
                        .setMessage("标记" + db.getString(fs[i].getName(), "  无"))
                        .setPositiveButton("停止播放", null)
                        .setNegativeButton("删除",
                            (a, b)
                                -> new AlertDialog.Builder(this)
                                    .setMessage("删除这条录音？")
                                    .setPositiveButton("删除",
                                        (x, y) -> {
                                            fs[i].delete();
                                            db.edit().remove(fs[i].getName()).apply();
                                            show();
                                        })
                                    .setNegativeButton("取消", null)
                                    .show())
                        .setOnDismissListener(x -> releasePlayer())
                        .show();
                })
            .show();
    }
    class Wave extends View {
        Paint p = new Paint(3);
        float[] samples = new float[100];
        long slot = -1;
        Wave() {
            super(Recorder.this);
        }
        protected void onDraw(Canvas c) {
            int w = getWidth(), h = getHeight();
            int top = compact() ? 0 : Math.min(h / 3, dp(69.45f)), mid = (top + h) / 2;
            p.setStrokeWidth(1);
            p.setColor(0x20000000);
            for (int y : new int[] {top, mid, h - 1}) c.drawLine(0, y, w, y, p);
            long elapsed =
                rec == null ? 0 : (at == 0 ? SystemClock.elapsedRealtime() : at) - start - paused;
            if (top >= dp(14)) {
                p.setColor(0xff878787);
                p.setTextSize(dp(10));
                float unit = w / 8f;
                for (long i = Math.max(0, elapsed / 1000 - 4); i <= elapsed / 1000 + 4; i++) {
                    float x = w / 2f + (i - elapsed / 1000f) * unit;
                    c.drawText(
                        String.format(Locale.ROOT, "%02d:%02d:%02d", i / 3600, i / 60 % 60, i % 60),
                        x + dp(3), top - dp(6), p);
                    c.drawLine(x, top - dp(4), x, top, p);
                }
            }
            p.setColor(0xfff52718);
            p.setStrokeWidth(dp(1));
            c.drawLine(w / 2 + .5f, top, w / 2 + .5f, h - 1, p);
            if (rec == null)
                return;
            if (at == 0) {
                long n = elapsed;
                time.setText(String.format(
                    Locale.ROOT, "%02d:%02d.%02d", n / 60000, n / 1000 % 60, n / 10 % 100));
                long current = n / 40;
                if (current > slot) {
                    int shift = (int) Math.min(current - slot, samples.length);
                    System.arraycopy(samples, shift, samples, 0, samples.length - shift);
                    Arrays.fill(samples, samples.length - shift, samples.length, 0f);
                    slot = current;
                }
                samples[99] = Math.max(samples[99], rec.getMaxAmplitude() / 32768f);
            }
            p.setColor(ink);
            for (int i = 0; i < samples.length; i++) {
                float x = i * w / 200f;
                float amplitude = samples[i] * (h - top) / 2;
                c.drawLine(x, mid - amplitude, x, mid + amplitude, p);
            }
            if (at == 0)
                postInvalidateDelayed(40);
        }
    }
}
