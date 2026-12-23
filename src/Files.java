package r2;
import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.DocumentsContract;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
public class Files extends Base {
    String[] icons = {"image", "music", "video", "document", "install", "compress"};
    String[] types = {"image/*", "audio/*", "video/*", "application/pdf",
        "application/vnd.android.package-archive", "application/zip"};
    String[] labels = {"图片", "音乐", "视频", "文档", "安装包", "压缩包"};
    ArrayDeque<Uri> stack = new ArrayDeque<>();
    void show() {
        clear(white);
        stack.clear();
        version++;
        headerSpace();
        LinearLayout head = bar("文件管理", "", null);
        if (!compact())
            head.getLayoutParams().height = dp(45.45f);
        ScrollView sc = add(root, new ScrollView(this), 0);
        sc.setBackgroundColor(0xfff3f3f3);
        LinearLayout l = col();
        sc.addView(l);
        StatFs st = new StatFs(getFilesDir().getPath());
        category(l, "全部文件", "phone",
            String.format(Locale.CHINA, "可用 %.1f GB / %.1f GB", st.getAvailableBytes() / 1e9,
                st.getTotalBytes() / 1e9),
            this::choose);
        TextView label = add(l, txt("分类浏览", 13, faint), 28);
        label.getLayoutParams().height = dp(27.27f);
        label.setGravity(19);
        pad(label, 12, 0);
        category(l, "最近使用", "recent", "", () -> pick("*/*"));
        category(l, "下载", "download", "",
            ()
                -> launch(new Intent(Intent.ACTION_OPEN_DOCUMENT)
                              .setType("*/*")
                              .addCategory(Intent.CATEGORY_OPENABLE)
                              .putExtra(DocumentsContract.EXTRA_INITIAL_URI,
                                  Uri.parse("content://com.android.externalstorage.documents/document/"
                                            + "primary%3ADownload")),
                    1));
        for (int i = 0; i < 6; i++) {
            int n = i;
            category(l, i == 4 ? "安装文件" : labels[i], icons[i], "", () -> pick(types[n]));
        }
        LinearLayout g = l;
        for (UriPermission p : getContentResolver().getPersistedUriPermissions()) {
            Uri u = p.getUri();
            line(g, DocumentsContract.getTreeDocumentId(u), "icon_type_recent",
                ()
                    -> folder(DocumentsContract.buildDocumentUriUsingTree(
                        u, DocumentsContract.getTreeDocumentId(u))));
        }
        if (Build.VERSION.SDK_INT >= 33 && !registered) {
            registered = true;
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0, this::up);
        }
    }
    void category(LinearLayout parent, String label, String image, String extra, Runnable action) {
        LinearLayout row = add(parent, row(), 54);
        row.getLayoutParams().height = dp(53.45f);
        row.setBackgroundColor(white);
        row.setPadding(dp(8.36f), 0, dp(12), 0);
        cell(row, img(image.equals("phone") ? "icon_phone" : "icon_type_" + image), 38);
        cell(row, new View(this), 9);
        cell(row, txt(label, 16, ink), 0).setGravity(19);
        if (!extra.isEmpty())
            cell(row, txt(extra, 11, faint), 148);
        cell(row, txt("›", 19, faint), 14);
        tap(row, action);
        add(parent, new View(this), 1).setBackgroundColor(0xffeeeeee);
    }
    boolean registered;
    void up() {
        if (stack.isEmpty()) {
            finish();
            return;
        }
        stack.pop();
        if (stack.isEmpty())
            show();
        else
            folder(stack.pop());
    }
    void choose() {
        launch(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), 2);
    }
    void pick(String type) {
        Intent i =
            new Intent(Intent.ACTION_OPEN_DOCUMENT).setType(type).addCategory(Intent.CATEGORY_OPENABLE);
        if (type.equals("application/pdf"))
            i.setType("*/*").putExtra(Intent.EXTRA_MIME_TYPES,
                new String[] {type, "text/*", "application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                    "application/vnd.ms-excel", "application/vnd.ms-powerpoint"});
        launch(i, 1);
    }
    void launch(Intent i, int c) {
        try {
            startActivityForResult(i, c);
        } catch (Exception e) {
            toast("文件选择器不可用");
        }
    }
    void view(Uri u) {
        open(new Intent(Intent.ACTION_VIEW)
                .setDataAndType(u, getContentResolver().getType(u))
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
    }
    protected void onActivityResult(int c, int r, Intent d) {
        if (r != RESULT_OK || d == null || d.getData() == null)
            return;
        Uri u = d.getData();
        if (c == 1) {
            view(u);
            return;
        }
        try {
            getContentResolver().takePersistableUriPermission(u, d.getFlags() & 3);
        } catch (Exception e) {
            toast("仅本次可访问");
        }
        folder(DocumentsContract.buildDocumentUriUsingTree(u, DocumentsContract.getTreeDocumentId(u)));
    }
    int version;
    void folder(Uri dir) {
        stack.push(dir);
        clear(paper);
        String path = DocumentsContract.getDocumentId(dir);
        LinearLayout h =
            bar(path.substring(path.lastIndexOf('/') + 1), "新建", () -> ask("新建文件夹", "", name -> {
                if (name.isEmpty())
                    return;
                try {
                    DocumentsContract.createDocument(
                        getContentResolver(), dir, DocumentsContract.Document.MIME_TYPE_DIR, name);
                    folder(stack.pop());
                } catch (Exception e) {
                    toast("无法创建文件夹");
                }
            }));
        TextView b = (TextView) h.getChildAt(0);
        b.setText("返回");
        tap(b, this::up);
        LinearLayout l = list();
        int seq = ++version;
        new Thread(() -> {
            Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(dir, path);
            ArrayList<String[]> rows = new ArrayList<>();
            try (Cursor c = getContentResolver().query(children,
                     new String[] {"document_id", "_display_name", "mime_type"}, null, null, null)) {
                while (c.moveToNext())
                    rows.add(new String[] {c.getString(0), c.getString(1), c.getString(2)});
            } catch (Exception e) {
                runOnUiThread(() -> toast("无法读取，请重新选择目录"));
                return;
            }
            rows.sort((a, b1) -> a[1].compareToIgnoreCase(b1[1]));
            runOnUiThread(() -> {
                if (seq != version || isDestroyed())
                    return;
                if (rows.isEmpty())
                    add(l, txt("空文件夹", 16, faint), 100);
                else
                    page(l, rows, 0, dir);
            });
        }).start();
    }
    void operations(Uri dir, Uri u, String name, boolean folder) {
        String[] opts = folder ? new String[] {"重命名", "删除"}
                               : new String[] {"重命名", "删除", "分享", "复制到当前文件夹"};
        new AlertDialog.Builder(this)
            .setTitle(name)
            .setItems(opts,
                (d, i) -> {
                    if (i == 2) {
                        open(Intent.createChooser(new Intent(Intent.ACTION_SEND)
                                                      .setType(getContentResolver().getType(u))
                                                      .putExtra(Intent.EXTRA_STREAM, u)
                                                      .addFlags(1),
                            "分享文件"));
                        return;
                    }
                    if (i == 1)
                        new AlertDialog.Builder(this)
                            .setMessage(folder ? "永久删除文件夹及其内容？" : "永久删除 " + name + "？")
                            .setNegativeButton("取消", null)
                            .setPositiveButton("删除", (x, y) -> change(dir, u, 1, ""))
                            .show();
                    else
                        ask(i == 0 ? "重命名" : "副本文件名", i == 0 ? name : "副本_" + name, s -> {
                            if (!s.isEmpty() && !s.equals(name))
                                change(dir, u, i, s);
                        });
                })
            .show();
    }
    void change(Uri dir, Uri u, int op, String name) {
        int seq = version;
        new Thread(() -> {
            ContentResolver r = getContentResolver();
            Uri copy = null;
            try {
                if (op == 0) {
                    if (DocumentsContract.renameDocument(r, u, name) == null)
                        throw new IOException();
                } else if (op == 1) {
                    if (!DocumentsContract.deleteDocument(r, u))
                        throw new IOException();
                } else {
                    copy = DocumentsContract.createDocument(r, dir, r.getType(u), name);
                    if (copy == null || copy.equals(u)) {
                        copy = null;
                        throw new IOException();
                    }
                    try (InputStream src = r.openInputStream(u);
                        OutputStream dest = r.openOutputStream(copy)) {
                        byte[] b = new byte[65536];
                        int count;
                        while ((count = src.read(b)) != -1) dest.write(b, 0, count);
                    }
                }
                runOnUiThread(() -> {
                    if (seq == version && !isDestroyed() && dir.equals(stack.peek()))
                        folder(stack.pop());
                });
            } catch (Exception e) {
                if (copy != null)
                    try {
                        DocumentsContract.deleteDocument(r, copy);
                    } catch (Exception ignored) {
                    }
                runOnUiThread(() -> toast("操作失败，请检查目录授权和存储空间"));
            }
        }).start();
    }
    void page(LinearLayout l, ArrayList<String[]> rows, int start, Uri dir) {
        LinearLayout g = group(l);
        int end = Math.min(rows.size(), start + 60);
        for (int i = start; i < end; i++) {
            String[] row = rows.get(i);
            Uri u = DocumentsContract.buildDocumentUriUsingTree(dir, row[0]);
            boolean folder = DocumentsContract.Document.MIME_TYPE_DIR.equals(row[2]);
            LinearLayout item =
                line(g, row[1], folder ? "icon_type_download" : "icon_type_document", () -> {
                    if (folder)
                        folder(u);
                    else
                        view(u);
                });
            item.setOnLongClickListener(v -> {
                operations(dir, u, row[1], folder);
                return true;
            });
        }
        if (end < rows.size())
            add(l, btn("加载更多", () -> {
                l.removeViewAt(l.getChildCount() - 1);
                page(l, rows, end, dir);
            }), 56);
    }
}
