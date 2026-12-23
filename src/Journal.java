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

abstract class Journal extends Base {
    EditText active;
    boolean notes, writer, step;
    SharedPreferences flags;
    void tip(LinearLayout list, String title, String detail, Runnable action) {
        LinearLayout card = add(list, col(), -2);
        card.setBackground(art("list_item_bg.9"));
        card.setPadding(dp(16.36f), dp(10.55f), dp(17), dp(5));
        card.setMinimumHeight(dp(121.82f));
        TextView heading = add(card, txt("Tip: " + title, 16, ink), 28);
        heading.setTextSize(15);
        heading.setGravity(19);
        heading.setTypeface(null, 1);
        TextView body = add(card, txt(detail, 14, 0xff786b58), -2);
        body.setMinLines(4);
        body.setGravity(51);
        body.setLineSpacing(dp(1), 1);
        tap(card, action);
    }
    void markdown(String s) {
        ScrollView wrap = new ScrollView(this);
        LinearLayout content = col();
        wrap.addView(content);
        pad(content, 20, 10);
        StringBuilder html = new StringBuilder();
        for (String raw : s.split("\n", -1)) {
            String line = android.text.TextUtils.htmlEncode(raw);
            if (line.startsWith("### "))
                line = "<h3>" + line.substring(4) + "</h3>";
            else if (line.startsWith("## "))
                line = "<h2>" + line.substring(3) + "</h2>";
            else if (line.startsWith("# "))
                line = "<h1>" + line.substring(2) + "</h1>";
            else if (line.startsWith("- "))
                line = "• " + line.substring(2);
            html.append(line.replaceAll("[*][*]([^*]+)[*][*]", "<b>$1</b>")
                            .replaceAll("`([^`]+)`", "<tt>$1</tt>"))
                .append("<br>");
        }
        TextView text = add(content, txt("", 16, ink), -2);
        text.setGravity(51);
        text.setTextIsSelectable(true);
        text.setLineSpacing(dp(5), 1);
        text.setText(
            android.text.Html.fromHtml(html.toString(), android.text.Html.FROM_HTML_MODE_COMPACT));
        new AlertDialog.Builder(this)
            .setTitle("排版预览")
            .setView(wrap)
            .setPositiveButton("返回编辑", null)
            .show();
    }
    String name, entry;
    void show() {
        flags = getSharedPreferences("favorites", 0);
        String id = getPackageName().substring(9);
        notes = id.equals("notes");
        writer = id.equals("writer");
        step = id.equals("step");

        name = notes ? "全部便签" : writer ? "全部文稿" : "一步";
        if (getIntent().getAction() != null && getIntent().getAction().equals(Intent.ACTION_SEND)) {
            CharSequence s = getIntent().getCharSequenceExtra(Intent.EXTRA_TEXT);
            setIntent(new Intent());
            if (s != null) {
                edit(null, s.toString());
                return;
            }
        }
        home("");
    }
    void back() {
        if (active == null) {
            finish();
            return;
        }
        save(active);
        home("");
    }
    public void onBackPressed() {
        back();
    }
    protected void onSaveInstanceState(Bundle b) {
        super.onSaveInstanceState(b);
        if (active != null) {
            b.putString("key", entry);
            b.putString("text", active.getText().toString());
        }
    }
    protected void onRestoreInstanceState(Bundle b) {
        super.onRestoreInstanceState(b);
        if (b.containsKey("key"))
            edit(b.getString("key"), b.getString("text"));
    }
    void home(String q) {
        entry = null;
        active = null;
        clear(notes ? 0xff4b382c : writer ? 0xfff4ebd8 : paper);
        if (!step)
            headerSpace();
        LinearLayout h = bar(name, "＋", () -> edit(null, ""));
        if (!step) {
            h.getLayoutParams().height = dp(46);
            ImageView create = icon("title_bar_button_new_n", "新建", () -> edit(null, ""));
            if (writer) {
                create.setColorFilter(ink);
                h.setBackgroundColor(0xfff4ebd8);
            }
            replaceButton(h, 2, create);
        }
        if (notes) {
            h.setBackground(art("title_bar_background"));
            for (int i = 0; i < 2; i++) ((TextView) h.getChildAt(i)).setTextColor(white);
        }
        TextView search = (TextView) h.getChildAt(0);
        search.setText(q.isEmpty() ? "搜索" : "全部");
        tap(search, () -> {
            if (q.isEmpty())
                ask("搜索", "", this::home);
            else
                home("");
        });
        if (notes && q.isEmpty()) {
            h.removeViewAt(0);
            ImageView settings = img("title_bar_button_setting_n");
            pad(settings, 14, 9);
            h.addView(tap(settings,
                          ()
                              -> new AlertDialog.Builder(this)
                                  .setItems(new String[] {"搜索便签", "新建便签"},
                                      (d, i) -> {
                                          if (i == 0)
                                              ask("搜索", "", this::home);
                                          else
                                              edit(null, "");
                                      })
                                  .show()),
                0, new LinearLayout.LayoutParams(dp(48), -1));
        }
        LinearLayout list = list();
        ScrollView scroll = (ScrollView) list.getParent();
        if (notes) {
            scroll.setBackground(art("note_background"));
            pad(list, 0, 0);
            h.setElevation(dp(5));
        }
        if (step)
            stepMenu(list);
        if (writer) {
            h.setElevation(0);
            pad(list, 0, 0);
            scroll.setBackgroundColor(0xfff4ebd8);
            search.setText("");
            ImageView tools = icon("title_bar_button_setting_n", "文稿选项", this::importText);
            tools.setColorFilter(ink);
            replaceButton(h, 0, tools);
            EditText filter = add(list, input("搜索全部文稿"), 35);
            filter.setSingleLine();
            filter.setText(q);
            filter.setBackground(art("search_bar_edit_bg_mobile.9"));
            LinearLayout.LayoutParams searchLayout =
                (LinearLayout.LayoutParams) filter.getLayoutParams();
            searchLayout.setMargins(dp(10), dp(3), dp(10), 0);
            filter.setTextSize(14);
            pad(filter, 6, 0);
            Drawable glass = art("search_bar_left_icon");
            glass.setBounds(0, 0, dp(22), dp(22));
            filter.setCompoundDrawables(glass, null, null, null);
            filter.setCompoundDrawablePadding(dp(4));
            filter.setImeOptions(3);
            filter.setOnEditorActionListener((v, i, e) -> {
                home(filter.getText().toString().trim());
                return true;
            });
            add(list, new View(this), 5);
            if (!q.isEmpty())
                backAction(() -> home(""));
        }
        int prior = list.getChildCount();
        ArrayList<String> keys = new ArrayList<>(db.getAll().keySet());
        keys.sort((a, b) -> {
            int f = Boolean.compare(flags.getBoolean(b, false), flags.getBoolean(a, false));
            return f == 0 ? b.compareTo(a) : f;
        });
        if (writer && keys.isEmpty() && q.isEmpty()) {
            tip(list, "基本操作介绍",
                "轻点右上角的撰写按钮创建文稿。完成后自动保存在本机，长按列表中的文稿可以置顶、分享或创"
                    + "建副本。",
                () -> edit(null, ""));
            tip(list, "将文章输入文稿",
                "可从系统分享菜单将文字发送到写作，或从本机导入纯文本和 Markdown 文件。",
                this::importText);
            tip(list, "查找与整理",
                "在搜索框里输入关键词并按搜索键。长按一篇文稿可以将它置顶，方便继续写作。",
                () -> ask("查找文稿", "", this::home));
            tip(list, "Markdown 功能介绍",
                "支持标题、粗体、列表和行内代码。轻点进入编辑器，选择预览查看排版。",
                () -> edit(null, "# 标题\n\n**重点**\n\n- 第一项\n- 第二项"));
        }
        for (String key : keys) {
            String s = db.getString(key, "");
            if (!s.contains(q))
                continue;
            LinearLayout item = step ? group(list) : add(list, col(), -2);
            if (!step)
                item.setBackground(art("list_item_bg.9"));
            pad(item, step ? 16 : 23, 12);
            TextView t = add(item, txt((flags.getBoolean(key, false) ? "★  " : "") + s, 17, ink), -2);
            t.setGravity(19);
            t.setMaxLines(2);
            add(item,
                txt(date(Long.parseLong(key)) + (writer ? "    " + s.length() + " 字" : ""), 12, faint),
                30)
                .setGravity(19);
            tap(item, () -> edit(key, s));
            if (!step)
                item.setOnLongClickListener(v -> {
                    boolean pinned = flags.getBoolean(key, false);
                    new AlertDialog.Builder(this)
                        .setItems(new String[] {pinned ? "取消置顶" : "置顶", "分享", "创建副本"},
                            (d, i) -> {
                                if (i == 0) {
                                    flags.edit().putBoolean(key, !pinned).apply();
                                    home(q);
                                }
                                if (i == 1)
                                    share(s);
                                if (i == 2)
                                    edit(null, s);
                            })
                        .show();
                    return true;
                });
            if (step)
                item.setOnLongClickListener(v
                    -> v.startDragAndDrop(ClipData.newPlainText("一步", s),
                        new View.DragShadowBuilder(v), null, View.DRAG_FLAG_GLOBAL));
        }
        if (!step && list.getChildCount() == prior) {
            if (notes && !compact()) {
                scroll.setFillViewport(true);
                list.setGravity(Gravity.CENTER);
            } else
                add(list, new View(this), 24);
            ImageView i = add(list, img("note_empty"), notes ? 160 : 120);
            i.setAlpha(notes ? 1f : .65f);
            add(list, txt(q.isEmpty() ? (writer ? "新建文章" : "新建便签") : "无匹配结果", 16, ink),
                52);
            tap(i, () -> edit(null, ""));
        }
    }
    void importText() {
        new AlertDialog.Builder(this)
            .setTitle("文稿选项")
            .setItems(new String[] {"导入纯文本或 Markdown", "新建文稿", "查找文稿"},
                (d, i) -> {
                    if (i == 1) {
                        edit(null, "");
                        return;
                    }
                    if (i == 2) {
                        ask("查找文稿", "", this::home);
                        return;
                    }
                    try {
                        startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT)
                                                   .addCategory(Intent.CATEGORY_OPENABLE)
                                                   .setType("text/*"),
                            21);
                    } catch (Exception e) {
                        toast("文件选择器不可用");
                    }
                })
            .show();
    }
    void stepMenu(LinearLayout list) {}
    void paste() {
        ClipData a = getSystemService(ClipboardManager.class).getPrimaryClip();
        if (a != null && a.getItemCount() > 0 && a.getItemAt(0).getText() != null)
            edit(null, a.getItemAt(0).getText().toString());
        else
            toast("未找到文字");
    }
    void tools() {
        String[] ops = {"粘贴剪贴板文字", "打开文件", "发送短信", "拨号"};
        new AlertDialog.Builder(this)
            .setItems(ops,
                (d, i) -> {
                    if (i == 0)
                        paste();
                    else if (i == 1)
                        open(new Intent(Intent.ACTION_GET_CONTENT).setType("*/*"));
                    else if (i == 2)
                        open(new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")));
                    else
                        open(new Intent(Intent.ACTION_DIAL));
                })
            .show();
    }
    void edit(String key, String s) {
        clear(white);
        backAction(this::back);
        entry = key == null ? String.valueOf(System.currentTimeMillis()) : key;
        EditText e = input(step ? "输入待分享文字" : "正文");
        active = e;
        e.setFilters(
            new android.text.InputFilter[] {new android.text.InputFilter.LengthFilter(150000)});
        e.setText(s);
        e.setGravity(51);
        e.setLineSpacing(dp(6), 1.1f);
        pad(e, 20, 16);
        LinearLayout h = bar(name, "完成", () -> {
            save(e);
            getSystemService(android.view.inputmethod.InputMethodManager.class)
                .hideSoftInputFromWindow(e.getWindowToken(), 0);
            home("");
        });
        TextView left = (TextView) h.getChildAt(0);
        left.setText("取消");
        tap(left, () -> home(""));
        add(root, e, 0);
        if (notes)
            e.setBackground(art("note_background"));
        LinearLayout row = add(root, row(), 52);
        cell(row, btn("分享", () -> share(e.getText().toString())), 0);
        TextView count = cell(row, txt(s.length() + " 字", 14, faint), 0);
        e.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                count.setText(s.length() + " 字");
            }
            public void afterTextChanged(android.text.Editable s) {}
        });
        if (writer)
            cell(row, btn("预览", () -> markdown(e.getText().toString())), 0);
        if (writer)
            cell(row, btn("导出", () -> {
                if (e.getText().toString().trim().isEmpty()) {
                    toast("文稿为空");
                    return;
                }
                save(e);
                try {
                    startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT)
                                               .setType("text/plain")
                                               .putExtra(Intent.EXTRA_TITLE, "文章.txt"),
                        20);
                } catch (Exception x) {
                    toast("无法选择文件");
                }
            }), 0);
        cell(row,
            btn("删除",
                ()
                    -> new AlertDialog.Builder(this)
                        .setMessage("确认删除？")
                        .setNegativeButton("取消", null)
                        .setPositiveButton("删除",
                            (d, i) -> {
                                db.edit().remove(entry).apply();
                                flags.edit().remove(entry).apply();
                                home("");
                            })
                        .show()),
            0);
        e.requestFocus();
    }
    void save(EditText e) {
        String s = e.getText().toString();
        if (!s.trim().isEmpty())
            db.edit().putString(entry, s).apply();
    }
    protected void onActivityResult(int c, int r, Intent data) {
        if (r != RESULT_OK || data == null || data.getData() == null)
            return;
        if (c == 21 && writer) {
            new Thread(() -> {
                try (Reader reader = new InputStreamReader(
                         getContentResolver().openInputStream(data.getData()), "UTF-8")) {
                    char[] buffer = new char[4096];
                    StringBuilder content = new StringBuilder();
                    int n;
                    while ((n = reader.read(buffer)) != -1) {
                        content.append(buffer, 0, n);
                        if (content.length() > 150000) {
                            runOnUiThread(() -> toast("文章超过 15 万字"));
                            return;
                        }
                    }
                    runOnUiThread(() -> {
                        if (!isDestroyed())
                            edit(null, content.toString());
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> toast("无法读取文件"));
                }
            }).start();
        }
        if (c == 20 && entry != null) {
            try (OutputStream o = getContentResolver().openOutputStream(data.getData())) {
                o.write(db.getString(entry, "").getBytes("UTF-8"));
                toast("已导出");
            } catch (Exception e) {
                toast("导出失败");
            }
        }
    }
}