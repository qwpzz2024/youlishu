package com.qwpzz2024.youlishu;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.MimeTypeMap;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 有理数 · Android WebView 壳
 * 默认加载内嵌的离线 index.html；离线内容随 APK 自带，主站仍在线更新。
 * 课件 PDF 这种 WebView 不方便直接打开的内容，会交给系统浏览器打开在线版。
 *
 * 网页里的 <input type="file"> 通过系统文件选择器（ACTION_GET_CONTENT / SAF）选择图片或文件：
 * 只按次授权所选 URI 的读取权限，不申请外部存储或相机权限，也不会强制打开相机。
 */
public class MainActivity extends Activity {

    private static final String HOME_URL = "https://qwpzz2024.github.io/youlishu/";
    private static final String LOCAL_INDEX = "file:///android_asset/www/index.html";
    private static final int REQUEST_FILE_CHOOSER = 1001;

    private WebView web;
    /** 正在等待系统文件选择器结果的 WebView 回调；同一时间只保留一个。 */
    private ValueCallback<Uri[]> fileChooserCallback;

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
        // 系统文件选择器返回的是 content:// URI（SAF 临时读授权）。
        // WebView 必须允许 content URL 才能读取用户选中的图片并交给网页。
        s.setAllowContentAccess(true);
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

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> filePathCallback,
                                             FileChooserParams fileChooserParams) {
                return openFileChooser(filePathCallback, fileChooserParams);
            }
        });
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

    /**
     * 网页 <input type="file"> 被点击时由 WebView 调用：打开系统文件选择器。
     * 使用 ACTION_GET_CONTENT + CATEGORY_OPENABLE，系统选择器会按次授予所选 URI 的读取权限，
     * 因此从 Android 7 到最新版本都不需要 READ/WRITE_EXTERNAL_STORAGE 或 CAMERA 权限。
     */
    private boolean openFileChooser(ValueCallback<Uri[]> callback,
                                    WebChromeClient.FileChooserParams params) {
        if (callback == null) return false;

        // 上一次选择还没返回时又被触发：先以“取消”结束旧回调，避免网页端一直等结果。
        if (fileChooserCallback != null) {
            fileChooserCallback.onReceiveValue(null);
        }
        fileChooserCallback = callback;

        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        applyAcceptTypes(intent, params);
        if (params != null
                && params.getMode() == WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE) {
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        }

        try {
            startActivityForResult(intent, REQUEST_FILE_CHOOSER);
            return true;
        } catch (ActivityNotFoundException | SecurityException e) {
            fileChooserCallback = null;
            callback.onReceiveValue(null);
            Toast.makeText(this, "没有可用的文件选择器", Toast.LENGTH_SHORT).show();
            return true;
        }
    }

    /**
     * 把网页 accept 属性转换成系统选择器的 MIME 过滤：
     * - 未指定 accept 或是任意类型通配 → 任意文件（使用星号斜杠星号通配）
     * - 单个类型（本站头像输入框是 image/*）→ setType 为该类型
     * - 多个类型 → 任意类型 + EXTRA_MIME_TYPES
     * - .jpg 等扩展名通过 MimeTypeMap 换成 MIME。
     */
    private static void applyAcceptTypes(Intent intent, WebChromeClient.FileChooserParams params) {
        String[] acceptTypes = params == null ? null : params.getAcceptTypes();
        List<String> mimes = new ArrayList<>();

        if (acceptTypes != null) {
            for (String rawValue : acceptTypes) {
                if (rawValue == null) continue;
                for (String rawToken : rawValue.split(",")) {
                    String token = rawToken.trim().toLowerCase(Locale.ROOT);
                    if (token.isEmpty()) continue;

                    String mime = null;
                    if (token.startsWith(".")) {
                        mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(token.substring(1));
                    } else if (token.contains("/")) {
                        mime = token;
                    }
                    if (mime != null && !mimes.contains(mime)) mimes.add(mime);
                }
            }
        }

        if (mimes.isEmpty() || mimes.contains("*/*")) {
            intent.setType("*/*");
        } else if (mimes.size() == 1) {
            intent.setType(mimes.get(0));
        } else {
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, mimes.toArray(new String[0]));
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQUEST_FILE_CHOOSER) {
            ValueCallback<Uri[]> callback = fileChooserCallback;
            fileChooserCallback = null;

            if (callback != null) {
                callback.onReceiveValue(collectChooserResult(resultCode, data));
            }
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    /**
     * 用户取消或返回键 → null（WebView 会触发网页 input 的取消流程）。
     * 单选取 data.getData()，多选取 data.getClipData() 里的全部 URI。
     */
    private static Uri[] collectChooserResult(int resultCode, Intent data) {
        if (resultCode != RESULT_OK || data == null) return null;

        ClipData clip = data.getClipData();
        if (clip != null) {
            List<Uri> uris = new ArrayList<>();
            for (int i = 0; i < clip.getItemCount(); i++) {
                Uri uri = clip.getItemAt(i).getUri();
                if (uri != null) uris.add(uri);
            }
            if (!uris.isEmpty()) return uris.toArray(new Uri[0]);
        }

        Uri uri = data.getData();
        return uri == null ? null : new Uri[] { uri };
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
        // 页面销毁时如果还有未返回的选择器回调，以取消结束，避免 WebView / JS 回调泄漏。
        if (fileChooserCallback != null) {
            fileChooserCallback.onReceiveValue(null);
            fileChooserCallback = null;
        }
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
