package r2;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import org.json.*;

public class Sms extends Base {
    String current;
    EditText number, body;
    String[] read(String key) {
        try {
            JSONArray data = new JSONArray(db.getString(key, "[]"));
            return new String[] {data.optString(0), data.optString(1)};
        } catch (JSONException e) {
            return new String[] {"", ""};
        }
    }
    void show() {
        current = null;
        number = body = null;
        if (db.contains("body"))
            db.edit()
                .putString("0",
                    new JSONArray()
                        .put(db.getString("number", ""))
                        .put(db.getString("body", ""))
                        .toString())
                .remove("body")
                .remove("number")
                .apply();
        clear(white);
        headerSpace();
        LinearLayout h = bar("短信", "", null);
        h.getLayoutParams().height = dp(46);
        replaceButton(h, 0, btn("收件箱", this::inbox));
        ImageView create = icon("quickbar_new_nor", "新建短信", () -> compose(null));
        create.setColorFilter(ink);
        pad(create, 17, 17);
        replaceButton(h, 2, create);
        if (db.getAll().isEmpty()) {
            LinearLayout l = add(root, col(), 0);
            l.setGravity(17);
            add(l, tap(img("message_empty"), () -> compose(null)), 140);
            add(l, txt("短信为空", 18, 0xffa9a9a9), 42);
            add(l, txt("点击右上角按钮新建短信", 13, faint), 26);
            return;
        }
        LinearLayout l = list();
        ArrayList<String> keys = new ArrayList<>(db.getAll().keySet());
        Collections.sort(keys, Collections.reverseOrder());
        add(l, txt("本地草稿", 14, faint), 36).setGravity(19);
        LinearLayout g = group(l);
        for (String key : keys) {
            String[] a = read(key);
            LinearLayout v = line(
                g, (a[0].isEmpty() ? "未填写收件人" : a[0]) + "\n" + a[1], null, () -> compose(key));
            v.setOnLongClickListener(x -> {
                remove(key);
                return true;
            });
        }
    }
    void remove(String key) {
        new AlertDialog.Builder(this)
            .setMessage("删除这条草稿？")
            .setNegativeButton("取消", null)
            .setPositiveButton("删除",
                (d, i) -> {
                    db.edit().remove(key).apply();
                    show();
                })
            .show();
    }
    void inbox() {
        String p = android.provider.Telephony.Sms.getDefaultSmsPackage(this);
        if (p != null) {
            Intent launch = getPackageManager().getLaunchIntentForPackage(p);
            if (launch != null) {
                open(launch);
                return;
            }
        }
        open(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MESSAGING));
    }
    void save() {
        if (current == null)
            return;
        String to = number.getText().toString().trim(), text = body.getText().toString();
        if (to.isEmpty() && text.isEmpty()) {
            db.edit().remove(current).apply();
            return;
        }
        db.edit().putString(current, new JSONArray().put(to).put(text).toString()).apply();
    }
    protected void onPause() {
        save();
        super.onPause();
    }
    public void onBackPressed() {
        if (current == null)
            finish();
        else {
            save();
            show();
        }
    }
    protected void onSaveInstanceState(Bundle b) {
        super.onSaveInstanceState(b);
        save();
        b.putString("draft", current);
    }
    protected void onRestoreInstanceState(Bundle b) {
        super.onRestoreInstanceState(b);
        if (b.getString("draft") != null)
            compose(b.getString("draft"));
    }
    void compose(String key) {
        current = key == null ? String.valueOf(System.currentTimeMillis()) : key;
        clear(paper);
        backAction(() -> {
            save();
            show();
        });
        LinearLayout h = bar("新短信", "完成", () -> {
            save();
            show();
        });
        h.getLayoutParams().height = dp(46);
        replaceButton(h, 0, btn("删除", () -> remove(current)));
        String[] data = read(current);
        number = add(root, input("收件人号码"), 56);
        number.setInputType(3);
        number.setText(data[0]);
        body = add(root, input("输入短信"), 0);
        body.setGravity(51);
        LinearLayout nav = add(root, row(), 56);
        TextView count = cell(nav, txt("", 12, faint), 72);
        body.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int n) {}
            public void afterTextChanged(android.text.Editable s) {
                int[] info = android.telephony.SmsMessage.calculateLength(s, false);
                count.setText(info[2] + " / " + info[0] + " 条");
            }
        });
        body.setText(data[1]);
        cell(nav, btn("分享", () -> share(body.getText().toString())), 54);
        cell(nav, btn("交给系统短信确认发送", () -> {
            String to = number.getText().toString().trim(), text = body.getText().toString();
            if (to.isEmpty()) {
                number.setError("请填写收件人");
                return;
            }
            if (text.isEmpty()) {
                body.setError("请输入短信");
                return;
            }
            save();
            open(new Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", to, null))
                    .putExtra("sms_body", text));
        }), 0);
    }
}
