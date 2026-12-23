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
import java.math.*;
import java.util.*;
public class Calculator extends Base {
    String value = "0", op = "";
    BigDecimal acc = BigDecimal.ZERO, mem = acc;
    boolean fresh = true;
    LinearLayout screen;
    void show() {
        clear(0xffdfdddc);
        padBody();
        draw();
    }
    protected void onSaveInstanceState(Bundle b) {
        super.onSaveInstanceState(b);
        b.putString("value", value);
        b.putString("op", op);
        b.putString("acc", acc.toString());
        b.putString("mem", mem.toString());
        b.putBoolean("fresh", fresh);
    }
    protected void onRestoreInstanceState(Bundle b) {
        super.onRestoreInstanceState(b);
        value = b.getString("value");
        op = b.getString("op");
        acc = new BigDecimal(b.getString("acc"));
        mem = new BigDecimal(b.getString("mem"));
        fresh = b.getBoolean("fresh");
        draw();
    }
    void padBody() {
        LinearLayout body = add(root, compact() ? row() : col(), 0);
        if (compact())
            pad(body, 6, 5);
        else
            body.setPadding(dp(5.82f), dp(52.36f), dp(5.82f), dp(4));
        screen = compact() ? cell(body, row(), 0) : add(body, row(), 0);
        screen.setBackground(art("typebox"));
        screen.setGravity(Gravity.BOTTOM | Gravity.RIGHT);
        pad(screen, 12, 24);
        if (!compact()) {
            ((LinearLayout.LayoutParams) screen.getLayoutParams()).setMargins(dp(7.27f), 0, dp(7.27f), 0);
            add(body, new View(this), 36).getLayoutParams().height = dp(36.36f);
        }
        LinearLayout keys = compact() ? cell(body, col(), 0) : add(body, col(), 0);
        ((LinearLayout.LayoutParams) keys.getLayoutParams()).weight = compact() ? 1.45f : 2.405f;
        for (String s : new String[] {
                 "mc madd mminus mr", "ac addminus div multiply", "d7 d8 d9 minus", "d4 d5 d6 add"}) {
            LinearLayout l = add(keys, row(), 0);
            for (String n : s.split(" ")) key(l, n, 1);
        }
        LinearLayout bottom = add(keys, row(), 0);
        ((LinearLayout.LayoutParams) bottom.getLayoutParams()).weight = 2;
        LinearLayout left = cell(bottom, col(), 0);
        ((LinearLayout.LayoutParams) left.getLayoutParams()).weight = 3;
        LinearLayout a = add(left, row(), 0), b = add(left, row(), 0);
        for (String n : new String[] {"d1", "d2", "d3"}) key(a, n, 1);
        key(b, "d0", 2);
        key(b, "dot", 1);
        key(bottom, "amount", 1);
        tap(screen, () -> {
            getSystemService(ClipboardManager.class)
                .setPrimaryClip(ClipData.newPlainText("计算结果", value));
            toast("已复制");
        });
    }
    void key(LinearLayout l, String n, int weight) {
        String c = n.equals("amount")        ? "red"
            : n.equals("d0")                 ? "white_zero"
            : n.matches("d[0-9]|dot")        ? "white"
            : n.matches("mc|madd|mminus|mr") ? "black"
                                             : "gray";
        ImageView v = cell(l, img(n), 0);
        v.setContentDescription(n);
        LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) v.getLayoutParams();
        p.weight = weight;
        if (compact())
            p.setMargins(2, 2, 2, 2);
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[] {android.R.attr.state_pressed}, art("btn_" + c + "_p"));
        s.addState(new int[0], art("btn_" + c + "_n"));
        v.setBackground(s);
        pad(v, 0, 0);
        v.setOnClickListener(x -> press(n));
    }
    void draw() {
        screen.removeAllViews();
        screen.setContentDescription(value);
        if (value.length() > 11 || value.contains("E") || value.equals("错误")) {
            cell(screen, txt(value, 28, ink), 0);
            return;
        }
        int w = Math.min(34,
            ((int) (getResources().getDisplayMetrics().widthPixels
                 / getResources().getDisplayMetrics().density)
                - 60)
                / Math.max(10, value.length()));
        if (compact())
            w = Math.max(7,
                (int) (getResources().getConfiguration().screenWidthDp * .4f - 42)
                    / Math.max(10, value.length()));
        for (int i = value.length(); i < 10; i++) {
            ImageView ghost = img("pic_bg");
            ghost.setAlpha(.13f);
            screen.addView(ghost, new LinearLayout.LayoutParams(dp(w), dp(w * 1.27f)));
        }
        for (char c : value.toCharArray()) {
            View v = c == '-' ? txt("−", 28, ink) : img(c == '.' ? "point" : "pic" + c);
            int h = c == '.' ? 5 : (int) (w * 1.27);
            screen.addView(v, new LinearLayout.LayoutParams(dp(c == '.' ? 6 : w), dp(h)));
        }
    }
    void press(String n) {
        if (n.equals("ac") || value.equals("错误")) {
            acc = BigDecimal.ZERO;
            op = "";
            value = "0";
            fresh = true;
            if (n.equals("ac")) {
                draw();
                return;
            }
        }
        try {
            BigDecimal x = new BigDecimal(value);
            if (n.matches("d[0-9]|dot")) {
                if (fresh)
                    value = "0";
                fresh = false;
                if (n.equals("dot")) {
                    if (!value.contains("."))
                        value += ".";
                } else if (value.length() < 12)
                    value = (value.equals("0") ? "" : value) + n.substring(1);
            } else
                switch (n) {
                    case "addminus":
                        value = x.negate().toPlainString();
                        fresh = false;
                        break;
                    case "mc":
                        mem = BigDecimal.ZERO;
                        break;
                    case "madd":
                        mem = mem.add(x);
                        fresh = true;
                        break;
                    case "mminus":
                        mem = mem.subtract(x);
                        fresh = true;
                        break;
                    case "mr":
                        value = mem.toString();
                        fresh = false;
                        break;
                    default:
                        if (!fresh || op.isEmpty() || n.equals("amount")) {
                            switch (op) {
                                case "add":
                                    acc = acc.add(x);
                                    break;
                                case "minus":
                                    acc = acc.subtract(x);
                                    break;
                                case "multiply":
                                    acc = acc.multiply(x, MathContext.DECIMAL64);
                                    break;
                                case "div":
                                    acc = acc.divide(x, MathContext.DECIMAL64);
                                    break;
                                default:
                                    acc = x;
                            }
                            acc = acc.stripTrailingZeros();
                            value = Math.abs(acc.scale()) > 16 ? acc.toString() : acc.toPlainString();
                        }
                        op = n.equals("amount") ? "" : n;
                        fresh = true;
                }
        } catch (ArithmeticException e) {
            value = "错误";
        }
        draw();
    }
}
