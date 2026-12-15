package io.github.oyste.emoji;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** Let Slack handle workspace selection, authentication, permissions and the upload itself. */
public final class EmojiActivity extends Activity {
    private static final int IMAGE = 31;
    private static final String EMOJI = "https://slack.com/customize/emoji";
    private ValueCallback<Uri[]> pending;
    private WebView web;
    private TextView status;

    @Override protected void onCreate(Bundle state) {
        setTheme(android.R.style.Theme_Material_Light_NoActionBar);
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF4A154B);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
        LinearLayout bar = new LinearLayout(this);
        root.addView(bar);
        action(bar, "Close", v -> finish());
        action(bar, "Add emoji", v -> web.loadUrl(emojiUrl()));
        action(bar, "Browser", v -> openBrowser());
        status = new TextView(this);
        status.setTextColor(Color.WHITE);
        status.setPadding(24, 0, 24, 16);
        status.setText("Sign in to Slack, then choose Add Emoji.");
        root.addView(status);

        web = new WebView(this);
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        // Request Slack's desktop layout, preserving the installed Chromium version.
        settings.setUserAgentString(settings.getUserAgentString()
                .replaceFirst("\\(Linux;[^)]*\\)", "(X11; Linux x86_64)")
                .replace(" Mobile", "").replace(" Version/4.0", ""));

        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (!request.isForMainFrame() || isSlack(request.getUrl())) return false;
                status.setText("For external sign-in or SSO, use Browser and select Desktop site.");
                return true;
            }

            @Override public void onPageFinished(WebView view, String url) {
                Uri page = Uri.parse(url);
                if (isSlack(page)) {
                    status.setText(page.getHost() + "  ·  " + ("/customize/emoji".equals(page.getPath())
                            ? "Choose Add Emoji. Pinch to zoom."
                            : "After sign-in, tap Add emoji above."));
                }
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                                        FileChooserParams params) {
                if (pending != null || view.getUrl() == null || !isSlack(Uri.parse(view.getUrl()))) {
                    callback.onReceiveValue(null);
                    return true;
                }
                pending = callback;
                Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT)
                        .addCategory(Intent.CATEGORY_OPENABLE).setType("image/*");
                try {
                    startActivityForResult(pick, IMAGE);
                } catch (ActivityNotFoundException e) {
                    complete(null);
                    status.setText("No file picker available. Try Browser.");
                }
                return true;
            }
        });
        web.loadUrl(EMOJI);
    }

    private void action(LinearLayout bar, String text, View.OnClickListener listener) {
        Button button = new Button(this, null, android.R.attr.borderlessButtonStyle);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setText(text);
        button.setOnClickListener(listener);
        bar.addView(button, new LinearLayout.LayoutParams(0, -2, 1));
    }

    private static boolean isSlack(Uri url) {
        String host = url.getHost();
        return "https".equals(url.getScheme()) && host != null
                && (host.equals("slack.com") || host.endsWith(".slack.com"));
    }

    private String emojiUrl() {
        if (web.getUrl() == null) return EMOJI;
        Uri current = Uri.parse(web.getUrl());
        if (!isSlack(current) || "app.slack.com".equals(current.getHost())) return EMOJI;
        return "https://" + current.getHost() + "/customize/emoji";
    }

    private void openBrowser() {
        try {
            Intent intent = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_BROWSER);
            intent.setAction(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(emojiUrl()));
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "No browser available", Toast.LENGTH_SHORT).show();
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == IMAGE) {
            Uri uri = result == RESULT_OK && data != null ? data.getData() : null;
            complete(uri != null && "content".equals(uri.getScheme()) ? new Uri[]{uri} : null);
        }
    }

    private void complete(Uri[] result) {
        ValueCallback<Uri[]> callback = pending;
        pending = null;
        if (callback != null) callback.onReceiveValue(result);
    }

    @Override public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else finish();
    }

    @Override protected void onDestroy() {
        complete(null);
        web.destroy();
        super.onDestroy();
    }
}
