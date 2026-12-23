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

public class Gallery extends Base {
    java.util.concurrent.ExecutorService loader = java.util.concurrent.Executors.newFixedThreadPool(2);
    int tab;
    String folder;
    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("album", folder);
        out.putInt("tab", tab);
    }
    @Override
    protected void onRestoreInstanceState(Bundle state) {
        super.onRestoreInstanceState(state);
        folder = state.getString("album");
        tab = state.getInt("tab");
        show();
    }
    void albums() {
        folder = null;
        show();
    }

    boolean video(Uri u) {
        try {
            return Objects.toString(getContentResolver().getType(u), "").startsWith("video/");
        } catch (Exception e) {
            return false;
        }
    }
    void nav() {
        LinearLayout nav = add(root, row(), 54);
        for (int i = 0; i < 3; i++) {
            int n = i;
            LinearLayout item = cell(nav, col(), 0);
            item.setGravity(17);
            String file = new String[] {"camera_roll_", "all_photos_", "galleries_"}[i]
                + (tab == i ? "actived" : "inactived");
            add(item, img(file), 27).setColorFilter(tab == i ? ink : 0xffbbbbbb);
            add(item, txt(new String[] {"照片", "视频", "全部相册"}[i], 11, tab == i ? ink : faint),
                20);
            tap(item, () -> {
                folder = null;
                tab = n;
                show();
            });
        }
    }
    int generation;
    Set<Uri> imported = new HashSet<>();
    void addMedia() {
        new AlertDialog.Builder(this)
            .setTitle("添加到相册")
            .setItems(new String[] {"选择照片或视频", "浏览系统已授权的媒体", "仅显示手动添加的内容"},
                (d, i) -> {
                    if (i == 0) {
                        select();
                        return;
                    }
                    if (i == 2) {
                        db.edit().putBoolean("sync", false).apply();
                        show();
                        return;
                    }
                    db.edit().putBoolean("sync", true).apply();
                    String[] permissions = Build.VERSION.SDK_INT >= 34
                        ? new String[] {"android.permission.READ_MEDIA_IMAGES",
                              "android.permission.READ_MEDIA_VIDEO",
                              "android.permission.READ_MEDIA_VISUAL_USER_SELECTED"}
                        : Build.VERSION.SDK_INT >= 33
                        ? new String[] {"android.permission.READ_MEDIA_IMAGES",
                              "android.permission.READ_MEDIA_VIDEO"}
                        : new String[] {"android.permission.READ_EXTERNAL_STORAGE"};
                    requestPermissions(permissions, 7);
                })
            .show();
    }
    public void onRequestPermissionsResult(int c, String[] p, int[] result) {
        super.onRequestPermissionsResult(c, p, result);
        if (c == 7) {
            boolean allowed = false;
            for (int r : result)
                if (r == 0)
                    allowed = true;
            if (!allowed) {
                db.edit().putBoolean("sync", false).apply();
                toast("可通过文件选择器手动添加");
            }
            show();
        }
    }
    void show() {
        clear(white);
        int seq = ++generation;
        int filter = tab;
        boolean sync = db.getBoolean("sync", false);
        headerSpace();
        LinearLayout header = bar(new String[] {"照片", "视频", "全部相册"}[tab], "＋", this::addMedia);
        header.getLayoutParams().height = dp(46);
        replaceButton(header, 0,
            btn("相机",
                () -> open(new Intent(android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))));
        if (folder != null) {
            backAction(this::albums);
            replaceButton(header, 0, btn("返回", this::albums));
        }
        loader.execute(() -> {
            LinkedHashMap<String, ArrayList<Uri>> groups = new LinkedHashMap<>();
            Map<String, String> labels = new HashMap<>();
            LinkedHashSet<Uri> photos = new LinkedHashSet<>();
            ArrayList<UriPermission> entries =
                new ArrayList<>(getContentResolver().getPersistedUriPermissions());
            entries.sort((a, b) -> Long.compare(b.getPersistedTime(), a.getPersistedTime()));
            for (UriPermission entry : entries) {
                Uri u = entry.getUri();
                if (filter == 2 || video(u) == (filter == 1))
                    photos.add(u);
            }
            Set<Uri> manual = new HashSet<>(photos);
            if (filter == 2 && !manual.isEmpty()) {
                groups.put("manual", new ArrayList<>(photos));
                labels.put("manual", "手动添加");
            }
            if (sync) {
                Uri collection = android.provider.MediaStore.Files.getContentUri("external");
                String where = filter == 2 ? "media_type IN (1,3)"
                    : filter == 0          ? "media_type=1"
                                           : "media_type=3";
                try (android.database.Cursor c = getContentResolver().query(collection,
                         new String[] {"_id", "media_type", "bucket_id", "bucket_display_name"}, where,
                         null, "date_added DESC")) {
                    while (c != null && c.moveToNext()) {
                        Uri base = c.getInt(1) == 1
                            ? android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                            : android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                        Uri media = ContentUris.withAppendedId(base, c.getLong(0));
                        photos.add(media);
                        if (filter == 2) {
                            String id = "folder:" + c.getString(2);
                            labels.put(id, Objects.toString(c.getString(3), "其他"));
                            groups.computeIfAbsent(id, x -> new ArrayList<>()).add(media);
                        }
                    }
                } catch (Exception e) {
                    runOnUiThread(() -> toast("无法读取系统相册，请重新授权"));
                }
            }
            runOnUiThread(() -> {
                if (!isDestroyed() && generation == seq) {
                    imported = manual;
                    if (filter == 2 && !groups.isEmpty() && folder == null) {
                        LinearLayout list = list();
                        for (String id : groups.keySet()) {
                            ArrayList<Uri> contents = groups.get(id);
                            LinearLayout row = add(list, row(), 82);
                            ImageView cover = cell(row, new ImageView(this), 70);
                            cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            pad(cover, 0, 6);
                            Uri uri = contents.get(0);
                            cover.setTag(uri);
                            load(cover, uri, 256);
                            TextView label = cell(row, txt(labels.get(id), 16, ink), 0);
                            label.setGravity(19);
                            pad(label, 14, 0);
                            cell(row, txt(contents.size() + "  ›", 15, faint), 64);
                            tap(row, () -> {
                                folder = id;
                                show();
                            });
                            add(list, new View(this), 1).setBackgroundColor(paper);
                        }
                        nav();
                    } else if (folder != null) {
                        if (!groups.containsKey(folder)) {
                            albums();
                            return;
                        }
                        TextView title = (TextView) header.getChildAt(1);
                        title.setSingleLine();
                        title.setText(labels.get(folder));
                        render(groups.get(folder));
                    } else
                        render(new ArrayList<>(photos));
                }
            });
        });
    }
    void render(ArrayList<Uri> images) {
        if (images.isEmpty()) {
            LinearLayout empty = add(root, col(), 0);
            empty.setGravity(17);
            add(empty,
                tap(img(new String[] {"camera_roll_empty", "video_empty", "galleries_empty"}[tab]),
                    this::select),
                126)
                .setColorFilter(0xff363636);
            add(empty,
                txt(new String[] {"相机相册为空", "没有视频", "所有相册为空"}[tab], 18, 0xffaaaaaa),
                42);
            add(empty, tap(txt("点击右上角添加照片或视频", 14, faint), this::select), 40);
            nav();
            return;
        }
        GridView grid = add(root, new GridView(this), 0);
        int columns = Math.max(3, getResources().getConfiguration().screenWidthDp / 128);
        grid.setNumColumns(columns);
        grid.setHorizontalSpacing(dp(2));
        grid.setVerticalSpacing(dp(2));
        grid.setAdapter(new BaseAdapter() {
            public int getCount() {
                return images.size();
            }
            public Object getItem(int i) {
                return images.get(i);
            }
            public long getItemId(int i) {
                return i;
            }
            public View getView(int i, View v, ViewGroup parent) {
                ImageView tile = v == null ? new ImageView(Gallery.this) : (ImageView) v;
                tile.setLayoutParams(
                    new AbsListView.LayoutParams(-1, Math.max(dp(96), grid.getWidth() / columns)));
                tile.setScaleType(ImageView.ScaleType.CENTER_CROP);
                tile.setBackgroundColor(paper);
                tile.setImageDrawable(null);
                Uri uri = images.get(i);
                tile.setTag(uri);
                load(tile, uri, 420);
                return tile;
            }
        });
        nav();
        grid.setOnItemClickListener((a, v, i, id) -> preview(images.get(i)));
    }
    void load(ImageView v, Uri u, int size) {
        loader.execute(() -> {
            try {
                Bitmap b =
                    getContentResolver().loadThumbnail(u, new android.util.Size(size, size), null);
                runOnUiThread(() -> {
                    if (u.equals(v.getTag()))
                        v.setImageBitmap(b);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (u.equals(v.getTag()))
                        v.setImageResource(android.R.drawable.ic_dialog_alert);
                });
            }
        });
    }
    void preview(Uri u) {
        clear(Color.BLACK);
        backAction(this::show);
        ImageView v = add(root, new ImageView(this), 0);
        v.setTag(u);
        boolean movie = video(u);
        String type = movie ? "video/*" : "image/*";
        load(v, u, 1920);
        if (movie)
            add(root, btn("播放视频", () -> play(u)), 52).setBackgroundColor(white);
        else
            v.setOnLongClickListener(a -> {
                v.setRotation((v.getRotation() + 90) % 360);
                return true;
            });
        tap(v, this::show);
        LinearLayout r = add(root, row(), 56);
        r.setBackgroundColor(white);
        cell(r, btn("返回", this::show), 0);
        cell(r,
            btn("原图", () -> open(new Intent(Intent.ACTION_VIEW).setDataAndType(u, type).addFlags(1))),
            0);
        cell(r,
            btn("分享",
                ()
                    -> open(Intent.createChooser(new Intent(Intent.ACTION_SEND)
                                                     .setType(type)
                                                     .putExtra(Intent.EXTRA_STREAM, u)
                                                     .addFlags(1),
                        "分享照片"))),
            0);
        if (imported.contains(u))
            cell(r, btn("移出相册", () -> {
                try {
                    getContentResolver().releasePersistableUriPermission(u, 1);
                } catch (Exception e) {
                    toast("请重新授权");
                }
                show();
            }), 0);
    }
    void play(Uri u) {
        clear(Color.BLACK);
        backAction(() -> preview(u));
        VideoView vv = add(root, new VideoView(this), 0);
        MediaController controls = new MediaController(this);
        vv.setMediaController(controls);
        controls.setAnchorView(vv);
        vv.setVideoURI(u);
        vv.setOnErrorListener((v, a, b) -> {
            toast("此视频无法播放");
            preview(u);
            return true;
        });
        vv.start();
        add(root, btn("返回相册", () -> {
            vv.stopPlayback();
            show();
        }), 52).setBackgroundColor(white);
    }
    void select() {
        try {
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT)
                                       .addCategory(Intent.CATEGORY_OPENABLE)
                                       .setType(tab == 0  ? "image/*"
                                               : tab == 1 ? "video/*"
                                                          : "*/*")
                                       .putExtra(Intent.EXTRA_MIME_TYPES,
                                           tab == 0       ? new String[] {"image/*"}
                                               : tab == 1 ? new String[] {"video/*"}
                                                          : new String[] {"image/*", "video/*"})
                                       .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true),
                1);
        } catch (Exception e) {
            toast("无法选择照片");
        }
    }
    protected void onActivityResult(int c, int r, Intent data) {
        if (r != RESULT_OK || data == null)
            return;
        try {
            ClipData clip = data.getClipData();
            if (clip == null)
                getContentResolver().takePersistableUriPermission(data.getData(), 1);
            else
                for (int i = 0; i < clip.getItemCount(); i++)
                    getContentResolver().takePersistableUriPermission(clip.getItemAt(i).getUri(), 1);
        } catch (Exception e) {
            toast("无法保留照片访问权限");
        }
        show();
    }
    protected void onDestroy() {
        loader.shutdownNow();
        super.onDestroy();
    }
}
