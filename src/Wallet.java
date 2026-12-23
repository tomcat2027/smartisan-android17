package r2;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import com.google.zxing.*;
import com.google.zxing.common.BitMatrix;
import java.io.*;
import java.util.*;
import org.json.*;

public class Wallet extends Base {
    String current;
    void show() {
        clear(0xff171717);
        headerSpace();
        current = null;
        LinearLayout title = bar("卡包", "＋", () -> edit(null, "", ""));
        title.getLayoutParams().height = dp(46);
        title.setBackground(new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM, new int[] {0xff303030, 0xff171717}));
        title.setElevation(dp(5));
        for (int i = 0; i < 3; i++) ((TextView) title.getChildAt(i)).setTextColor(white);
        replaceButton(title, 2, icon("icon_add_normal", "添加会员卡", () -> edit(null, "", "")));
        replaceButton(title, 0, new View(this));
        LinearLayout l = list();
        ArrayList<String> keys = new ArrayList<>(db.getAll().keySet());
        keys.sort(Collections.reverseOrder());
        for (String key : keys) {
            try {
                JSONArray data = new JSONArray(db.getString(key, ""));
                String name = data.getString(0), number = data.getString(1);
                LinearLayout card = group(l);
                pad(card, 22, 20);
                GradientDrawable gradient = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    new int[] {new int[] {0xff487faa, 0xffb27d56,
                                   0xff427b70}[Math.floorMod(key.hashCode(), 3)],
                        0xff283344});
                gradient.setCornerRadius(dp(14));
                card.setBackground(gradient);
                add(card, txt(name, 21, white), 42).setGravity(19);
                add(card, txt("会员卡", 13, 0xbbffffff), 32).setGravity(19);
                add(card,
                    txt("••••   " + number.substring(Math.max(0, number.length() - 4)), 18, white), 48)
                    .setGravity(21);
                tap(card, () -> details(key, name, number, false));
            } catch (JSONException ignored) {
            }
        }
        if (keys.isEmpty()) {
            ((ScrollView) l.getParent()).setFillViewport(true);
            l.setGravity(Gravity.CENTER);
            ImageView empty = add(l, img("icon_empty_holo"), 135);
            empty.setColorFilter(0xff888888, PorterDuff.Mode.SRC_IN);
            tap(empty, () -> edit(null, "", ""));
            add(l, tap(txt("暂无卡片", 17, 0xffcccccc), () -> edit(null, "", "")), 56);
            add(l, txt("点击右上角的 “＋” 即可添加卡片", 13, faint), 30);
        }
    }
    void edit(String id, String name, String number) {
        LinearLayout form = col();
        pad(form, 20, 10);
        EditText n = add(form, input("会员卡名称"), 56), v = add(form, input("卡号或条码内容"), 56);
        n.setSingleLine();
        v.setSingleLine();
        n.setText(name);
        v.setText(number);
        add(form, txt("仅用于普通会员卡，请勿填写银行卡、密码或支付码。", 13, faint), 60);
        AlertDialog dialog = new AlertDialog.Builder(this)
                                 .setTitle("会员卡")
                                 .setView(form)
                                 .setNegativeButton("取消", null)
                                 .setPositiveButton("保存", null)
                                 .show();
        dialog.getButton(-1).setOnClickListener(a -> {
            String text = n.getText().toString().trim(), value = v.getText().toString().trim();
            if (text.isEmpty() || value.isEmpty() || value.length() > 128) {
                toast("请填写名称和不超过 128 字的卡号");
                return;
            }
            String key = id == null ? String.valueOf(System.currentTimeMillis()) : id;
            db.edit().putString(key, new JSONArray().put(text).put(value).toString()).apply();
            dialog.dismiss();
            show();
        });
    }
    void details(String id, String name, String code, boolean qr) {
        current = id;
        clear(white);
        backAction(this::show);
        LinearLayout h = bar(name, "编辑", () -> edit(id, name, code));
        TextView back = (TextView) h.getChildAt(0);
        back.setText("返回");
        tap(back, this::show);
        LinearLayout l = list();
        boolean useQr = qr || !code.matches("[ -~]{1,80}");
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            BitMatrix m = new MultiFormatWriter().encode(code,
                useQr ? BarcodeFormat.QR_CODE : BarcodeFormat.CODE_128, 1000, useQr ? 1000 : 320,
                hints);
            int w = m.getWidth(), height = m.getHeight();
            int[] pixels = new int[w * height];
            for (int y = 0; y < height; y++)
                for (int x = 0; x < w; x++) pixels[y * w + x] = m.get(x, y) ? Color.BLACK : Color.WHITE;
            ImageView image = add(l, new ImageView(this), useQr ? 300 : 184);
            image.setImageBitmap(Bitmap.createBitmap(pixels, w, height, Bitmap.Config.ARGB_8888));
        } catch (Exception e) {
            toast("无法生成会员码");
        }
        add(l, txt(code, 19, ink), -2);
        if (code.matches("[ -~]{1,80}"))
            add(l, btn(useQr ? "显示条形码" : "显示二维码", () -> details(id, name, code, !useQr)), 64);
        add(l,
            btn("删除会员卡",
                ()
                    -> new AlertDialog.Builder(this)
                        .setMessage("确认删除这张卡？")
                        .setNegativeButton("取消", null)
                        .setPositiveButton("删除",
                            (d, i) -> {
                                db.edit().remove(id).apply();
                                show();
                            })
                        .show()),
            52);
    }
}
