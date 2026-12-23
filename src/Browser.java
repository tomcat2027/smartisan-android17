package r2;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import java.util.*;
public class Browser extends Base {
    WebView web;
    FrameLayout container;
    EditText url;
    ProgressBar progress;
    TextView counter;
    ArrayList<WebView> tabs = new ArrayList<>();
    SharedPreferences history;
    void show() {
        clear(paper);
        history = getSharedPreferences("history", 0);
        LinearLayout r = add(root, row(), 54);
        pad(r, 8, 4);
        url = cell(r, input("搜索或输入网址"), 0);
        url.setSingleLine();
        url.setBackground(bg(white, 20));
        url.setTextSize(15);
        pad(url, 14, 0);
        url.setSelectAllOnFocus(true);
        url.setImeOptions(2);
        url.setOnEditorActionListener((v, i, e) -> {
            go();
            return true;
        });
        cell(r, btn("前往", this::go), 52);
        progress = add(root, new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal), 2);
        container = add(root, new FrameLayout(this), 0);
        LinearLayout nav = add(root, row(), 52);
        nav.setBackground(art("bottom_bar.9"));
        control(nav, "previous_page_icon", "后退", () -> {
            if (web.canGoBack())
                web.goBack();
        });
        control(nav, "next_page_icon", "前进", () -> {
            if (web.canGoForward())
                web.goForward();
        });
        control(nav, "go_home_btn", "主页", this::home);
        FrameLayout tabsButton = cell(nav, new FrameLayout(this), 0);
        counter = txt("1", 14, ink);
        tabsButton.addView(counter, new FrameLayout.LayoutParams(dp(26), dp(26), 17));
        tap(tabsButton, this::tabList);
        counter.setContentDescription("标签页");
        android.graphics.drawable.GradientDrawable border = bg(Color.TRANSPARENT, 4);
        border.setStroke(dp(1), ink);
        counter.setBackground(border);
        counter.setTextSize(14);
        control(nav, "btn_menu", "菜单", this::menu);
        create();
    }
    void control(LinearLayout nav, String file, String label, Runnable action) {
        ImageView v = cell(nav, icon(file, label, () -> {
            if (web != null)
                action.run();
        }), 0);
        v.setColorFilter(ink);
        pad(v, 10, 14);
    }
    void create() {
        WebView v;
        try {
            v = new WebView(this);
        } catch (RuntimeException | LinkageError e) {
            toast("系统 WebView 不可用");
            return;
        }
        WebSettings s = v.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        v.setWebChromeClient(new WebChromeClient() {
            public void onProgressChanged(WebView page, int p) {
                if (page == web) {
                    progress.setProgress(p);
                    progress.setVisibility(p >= 100 ? View.INVISIBLE : View.VISIBLE);
                }
            }
        });
        v.setWebViewClient(new WebViewClient() {
            public boolean shouldOverrideUrlLoading(WebView page, WebResourceRequest req) {
                return !"https".equalsIgnoreCase(req.getUrl().getScheme());
            }
            public void onPageStarted(WebView page, String u, Bitmap b) {
                if (page == web)
                    url.setText(https(u) ? u : "");
            }
            public void onPageFinished(WebView page, String u) {
                if (https(u))
                    history.edit().putLong(u, System.currentTimeMillis()).apply();
                if (page == web)
                    refresh();
            }
        });
        v.setDownloadListener((u, ua, cd, type, length) -> {
            if (!https(u))
                return;
            String name = URLUtil.guessFileName(u, cd, type);
            new AlertDialog.Builder(this)
                .setTitle("下载文件")
                .setMessage(name)
                .setNegativeButton("取消", null)
                .setPositiveButton("下载",
                    (d, i) -> {
                        try {
                            getSystemService(DownloadManager.class)
                                .enqueue(new DownloadManager.Request(Uri.parse(u))
                                        .setTitle(name)
                                        .setDestinationInExternalPublicDir(
                                            Environment.DIRECTORY_DOWNLOADS, name)
                                        .setNotificationVisibility(DownloadManager.Request
                                                .VISIBILITY_VISIBLE_NOTIFY_COMPLETED));
                            toast("已提交下载");
                        } catch (Exception e) {
                            toast("无法下载此文件");
                        }
                    })
                .show();
        });
        tabs.add(v);
        select(v);
        home();
    }
    boolean https(String u) {
        return u != null && u.startsWith("https://") && Uri.parse(u).getHost() != null;
    }
    void refresh() {
        if (web == null)
            return;
        url.setText(https(web.getUrl()) ? web.getUrl() : "");
        counter.setText(String.valueOf(tabs.size()));
        backAction(web.canGoBack() ? () -> web.goBack() : tabs.size() > 1 ? this::closeTab : null);
    }
    void select(WebView v) {
        if (web != null)
            web.onPause();
        container.removeAllViews();
        web = v;
        container.addView(v);
        v.onResume();
        refresh();
    }
    void closeTab() {
        if (web == null)
            return;
        WebView old = web;
        int pos = tabs.indexOf(old);
        tabs.remove(old);
        container.removeAllViews();
        web = null;
        old.destroy();
        if (tabs.isEmpty())
            create();
        else
            select(tabs.get(Math.min(pos, tabs.size() - 1)));
    }
    void tabList() {
        String[] titles = new String[tabs.size()];
        for (int i = 0; i < titles.length; i++) {
            WebView v = tabs.get(i);
            titles[i] = (v == web ? "●  " : "") + Objects.toString(v.getTitle(), "主页");
        }
        new AlertDialog.Builder(this)
            .setTitle("标签页")
            .setItems(titles, (d, i) -> select(tabs.get(i)))
            .setPositiveButton("新建标签页", (d, i) -> create())
            .setNeutralButton("关闭当前页", (d, i) -> closeTab())
            .show();
    }
    void menu() {
        String u = web.getUrl();
        boolean saved = https(u) && db.contains(u);
        String[] options = {"刷新", saved ? "取消收藏" : "收藏网页", "我的收藏", "浏览历史", "分享链接",
            "页内查找", "下载管理", "清除浏览记录"};
        new AlertDialog.Builder(this)
            .setItems(options,
                (d, i) -> {
                    switch (i) {
                        case 0:
                            web.reload();
                            break;
                        case 1:
                            if (!https(u)) {
                                toast("请先打开网页");
                                return;
                            }
                            if (saved)
                                db.edit().remove(u).apply();
                            else
                                db.edit().putString(u, Objects.toString(web.getTitle(), u)).apply();
                            toast(saved ? "已取消收藏" : "已收藏");
                            break;
                        case 2:
                        case 3:
                            library(i == 3);
                            break;
                        case 4:
                            if (https(u))
                                share(u);
                            else
                                toast("请先打开网页");
                            break;
                        case 5:
                            web.showFindDialog("", true);
                            break;
                        case 6:
                            open(new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS));
                            break;
                        case 7:
                            new AlertDialog.Builder(this)
                                .setMessage("清除本机浏览历史？")
                                .setNegativeButton("取消", null)
                                .setPositiveButton("清除",
                                    (x, n) -> {
                                        history.edit().clear().apply();
                                        for (WebView page : tabs) page.clearHistory();
                                        refresh();
                                    })
                                .show();
                    }
                })
            .show();
    }
    void library(boolean hist) {
        ArrayList<String> keys = new ArrayList<>((hist ? history : db).getAll().keySet());
        if (hist)
            keys.sort((a, b) -> Long.compare(history.getLong(b, 0), history.getLong(a, 0)));
        String[] items = new String[keys.size()];
        for (int i = 0; i < items.length; i++) {
            String u = keys.get(i);
            items[i] = hist ? date(history.getLong(u, 0)) + "\n" + u : db.getString(u, u);
        }
        new AlertDialog.Builder(this)
            .setTitle(keys.isEmpty() ? "暂无记录"
                    : hist           ? "浏览历史"
                                     : "我的收藏")
            .setItems(items, (d, i) -> web.loadUrl(keys.get(i)))
            .show();
    }
    void home() {
        String html = "<meta name=viewport "
            + "content='width=device-width'><title>主页</"
            + "title><style>body{background:#f1f1f1;color:#555;margin:16px;font:16px "
            + "sans-serif}a{background:white;padding:18px;display:block;border-bottom:1px solid "
            + "#eee;border-radius:8px;color:#444;text-decoration:none;overflow-wrap:anywhere}</"
            + "style><h3>常用网站</h3><a href='https://www.baidu.com/'>百度</a><a "
            + "href='https://cn.bing.com/'>必应</a><h3>我的收藏</h3>";
        for (String u : db.getAll().keySet())
            if (https(u))
                html += "<a href=\"" + android.text.TextUtils.htmlEncode(u) + "\">"
                    + android.text.TextUtils.htmlEncode(db.getString(u, u)) + "</a>";
        web.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
    }
    void go() {
        String s = url.getText().toString().trim();
        if (s.isEmpty())
            return;
        if (s.contains("://") && !s.matches("(?i)^https?://.*")) {
            toast("仅支持 HTTPS 网页");
            return;
        }
        s = s.replaceFirst("(?i)^https?://", "https://");
        if (!https(s))
            s = s.contains(".") && !s.contains(" ") ? "https://" + s.replaceFirst("^http://", "")
                                                    : "https://www.baidu.com/s?wd=" + Uri.encode(s);
        if (!https(s)) {
            toast("网址无效");
            return;
        }
        if (web == null)
            open(new Intent(Intent.ACTION_VIEW, Uri.parse(s)));
        else
            web.loadUrl(s);
        url.clearFocus();
        getSystemService(android.view.inputmethod.InputMethodManager.class)
            .hideSoftInputFromWindow(url.getWindowToken(), 0);
    }
    protected void onSaveInstanceState(Bundle b) {
        super.onSaveInstanceState(b);
        ArrayList<String> urls = new ArrayList<>();
        for (WebView v : tabs) urls.add(v.getUrl());
        b.putStringArrayList("pages", urls);
        b.putInt("active", tabs.indexOf(web));
    }
    protected void onRestoreInstanceState(Bundle b) {
        super.onRestoreInstanceState(b);
        ArrayList<String> pages = b.getStringArrayList("pages");
        if (pages == null || web == null || pages.isEmpty())
            return;
        for (int i = 0; i < pages.size(); i++) {
            if (i > 0)
                create();
            if (https(pages.get(i)))
                web.loadUrl(pages.get(i));
        }
        select(tabs.get(Math.min(b.getInt("active"), tabs.size() - 1)));
    }
    protected void onDestroy() {
        container.removeAllViews();
        for (WebView v : tabs) v.destroy();
        tabs.clear();
        web = null;
        super.onDestroy();
    }
}
