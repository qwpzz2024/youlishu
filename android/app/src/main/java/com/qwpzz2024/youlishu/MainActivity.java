package com.qwpzz2024.youlishu;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

/**
 * 有理数 · Android WebView 壳
 * 默认加载内嵌的离线 index.html；离线内容随 APK 自带，主站仍在线更新。
 * 课件 PDF 这种 WebView 不方便直接打开的内容，会交给系统浏览器打开在线版。
 */
public class MainActivity extends Activity {

    private static final String HOME_URL = "https://qwpzz2024.github.io/youlishu/";
    private static final String LOCAL_INDEX = "file:///android_asset/www/index.html";

    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Window window = getWindow();
        window.setStatusBarColor(getColor(R.color.brandNavy));
        window.setNavigationBarColor(getColor(R.color.cardBg));

        web = new WebView(this);
        web.setBackgroundColor(getColor(R.color.appBg));

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(false);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setSupportMultipleWindows(false);

        // 网页更新器在下载/校验期间可通过这个桥保持屏幕常亮，结束后释放。
        web.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void setKeepScreenOn(final boolean on) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (web != null) web.setKeepScreenOn(on);
                    }
                });
            }
        }, "YoulishuNative");

        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleUrl(request.getUrl());
            }

            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrl(Uri.parse(url));
            }
        });

        setContentView(web);

        if (savedInstanceState == null || web.restoreState(savedInstanceState) == null) {
            web.loadUrl(LOCAL_INDEX);
        }
    }

    private boolean handleUrl(Uri uri) {
        String scheme = uri.getScheme() == null ? "" : uri.getScheme();

        if (scheme.equals("file")) {
            String path = uri.getPath() == null ? "" : uri.getPath();
            String lower = path.toLowerCase();

            if (lower.endsWith(".pdf")) {
                String enc = uri.getEncodedPath();
                if (enc == null) enc = path;
                int k = enc.indexOf("/www/");
                String rel = k >= 0 ? enc.substring(k + 5) : enc;
                openExternal(Uri.parse(HOME_URL + rel));
                return true;
            }

            if (path.contains("/www/")) return false;   // 内嵌离线页面，继续留在 WebView
            openExternal(uri);
            return true;
        }

        if (scheme.equals("http") || scheme.equals("https")) {
            String host = uri.getHost() == null ? "" : uri.getHost();
            if (host.equals("qwpzz2024.github.io")) return false;
            openExternal(uri);
            return true;
        }

        return false;
    }

    private void openExternal(Uri uri) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, uri);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "没有能打开这个链接的应用", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (web != null) web.saveState(outState);
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) {
            web.goBack();
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
