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

public class Phone extends Base {
    EditText number;
    void show() {
        clear(0xfff6f6f6);
        headerSpace();
        number = add(root, input("输入号码"), 46);
        number.setId(123);
        number.setSingleLine();
        number.setTextSize(21);
        number.setBackgroundColor(0xfff7f7f7);
        pad(number, 10, 0);
        number.setHintTextColor(0xffcccccc);
        number.setGravity(17);
        number.setInputType(3);
        number.setShowSoftInputOnFocus(false);
        LinearLayout area = add(root, col(), 0);
        if (compact())
            area.setVisibility(View.GONE);
        area.setGravity(17);
        BitmapDrawable tile = (BitmapDrawable) art("dial_background_texture");
        tile.setTileModeXY(Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
        area.setBackgroundColor(0xfff3f3f3);
        tile.setAlpha(40);
        area.setForeground(tile);
        add(area, img("emptyview_calllog_image"), 56);
        add(area, txt("联系人和通话记录", 17, faint), 48);
        add(area, tap(txt("轻点打开系统电话", 13, faint), () -> open(new Intent(Intent.ACTION_DIAL))),
            25);
        LinearLayout grid = add(root, col(), 0);
        if (!compact())
            grid.setLayoutParams(new LinearLayout.LayoutParams(
                -1, dp(Math.min(261.8f, getResources().getConfiguration().screenHeightDp * .38f))));
        String[] keys = {
            "✶", "1", "2", "3", "#", "4", "5", "6", "+", "7", "8", "9", "▦", "call", "0", "delete"};
        for (int i = 0; i < 4; i++) {
            LinearLayout r = add(grid, row(), 0);
            r.setBackgroundColor(paper);
            for (int j = 0; j < 4; j++) {
                String k = keys[i * 4 + j];
                LinearLayout v = cell(r, col(), 0);
                v.setGravity(17);
                v.setBackgroundColor(white);
                ((LinearLayout.LayoutParams) v.getLayoutParams()).setMargins(1, 1, 0, 0);
                String artName = k.equals("✶") ? "asterisk"
                    : k.equals("#")            ? "poundsign"
                    : k.equals("+")            ? "publicnumber"
                                               : k;
                if (k.equals("▦"))
                    add(v, img("keypad_icon"), 26).setContentDescription("键盘");
                else {
                    ImageView b = add(v, img("dial_btn_" + artName + "_normal"), 0);
                    b.setScaleType(ImageView.ScaleType.FIT_XY);
                    b.setContentDescription(k);
                }
                if (k.equals("delete"))
                    v.setOnLongClickListener(x -> {
                        number.setText("");
                        return true;
                    });
                if (k.equals("0"))
                    v.setOnLongClickListener(x -> {
                        insert("+");
                        return true;
                    });
                tap(v, () -> {
                    String n = number.getText().toString();
                    if (k.equals("call"))
                        open(new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", n, null)));
                    else if (k.equals("delete")) {
                        int a = Math.max(0, number.getSelectionStart()),
                            b = Math.max(0, number.getSelectionEnd());
                        number.getText().delete(
                            a == b ? Math.max(0, a - 1) : Math.min(a, b), Math.max(a, b));
                    } else if (k.equals("▦")) {
                        number.setShowSoftInputOnFocus(true);
                        number.requestFocus();
                        getSystemService(android.view.inputmethod.InputMethodManager.class)
                            .showSoftInput(number, 0);
                    } else if (k.equals("+"))
                        open(new Intent(Intent.ACTION_INSERT,
                            android.provider.ContactsContract.Contacts.CONTENT_URI)
                                .putExtra("phone", n));
                    else
                        insert(k.equals("✶") ? "*" : k);
                });
            }
        }
        LinearLayout nav = add(root, row(), 48);
        nav.setBackgroundColor(white);
        nav(nav, "recent_icon", "通话记录",
            () -> open(new Intent(Intent.ACTION_VIEW, android.provider.CallLog.Calls.CONTENT_URI)));
        nav(nav, "contact_icon", "联系人",
            ()
                -> open(new Intent(
                    Intent.ACTION_VIEW, android.provider.ContactsContract.Contacts.CONTENT_URI)));
        nav(nav, "keypad_icon", "拨号", () -> number.requestFocus());
        nav(nav, "favorite_icon", "短信",
            ()
                -> open(new Intent(
                    Intent.ACTION_SENDTO, Uri.fromParts("smsto", number.getText().toString(), null))));
    }
    void insert(String value) {
        int a = Math.max(0, number.getSelectionStart()), b = Math.max(0, number.getSelectionEnd());
        number.getText().replace(Math.min(a, b), Math.max(a, b), value);
    }
    void nav(LinearLayout container, String icon, String title, Runnable action) {
        LinearLayout item = cell(container, col(), 0);
        item.setGravity(17);
        ImageView image = add(item, img(icon), 22);
        image.setColorFilter(title.equals("拨号") ? ink : 0xffcccccc);
        add(item, txt(title, 10, title.equals("拨号") ? ink : faint), 18);
        tap(item, action);
    }
}
