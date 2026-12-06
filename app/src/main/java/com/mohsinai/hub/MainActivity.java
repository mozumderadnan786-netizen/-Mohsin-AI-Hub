package com.mohsinai.hub;

import android.app.Activity;
import android.os.Bundle;
import android.net.Uri;
import android.content.ComponentName;
import android.content.Intent;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebResourceRequest;
import android.webkit.ValueCallback;
import androidx.browser.customtabs.CustomTabsCallback;
import androidx.browser.customtabs.CustomTabsClient;
import androidx.browser.customtabs.CustomTabsServiceConnection;
import androidx.browser.customtabs.CustomTabsSession;
import androidx.browser.trusted.TrustedWebActivityIntentBuilder;

public class MainActivity extends Activity {
    private static final String APP_URL = "https://mozumderadnan786-netizen.github.io/-Mohsin-AI-Hub/";
    private static final String CHROME_PACKAGE = "com.android.chrome";
    private CustomTabsClient tabsClient;
    private CustomTabsSession tabsSession;
    private boolean launched = false;

    private final CustomTabsServiceConnection connection = new CustomTabsServiceConnection() {
        @Override public void onCustomTabsServiceConnected(ComponentName name, CustomTabsClient client) {
            tabsClient = client;
            tabsClient.warmup(0L);
            tabsSession = tabsClient.newSession(new CustomTabsCallback());
            launchTrustedActivity();
        }
        @Override public void onServiceDisconnected(ComponentName name) { tabsClient = null; tabsSession = null; }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state == null) {
            boolean bound = CustomTabsClient.bindCustomTabsService(this, CHROME_PACKAGE, connection);
            if (!bound) openBrowserFallback();
        }
    }

    private void launchTrustedActivity() {
        if (launched || tabsSession == null || isFinishing()) return;
        launched = true;
        new TrustedWebActivityIntentBuilder(Uri.parse(APP_URL))
            .build(tabsSession)
            .launchTrustedWebActivity(this);
    }

    private void openBrowserFallback() {
        if (launched || isFinishing()) return;
        launched = true;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(APP_URL));
            intent.setPackage(CHROME_PACKAGE);
            startActivity(intent);
        } catch (Exception e) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(APP_URL));
            startActivity(intent);
        }
        finish();
    }

    @Override protected void onDestroy() {
        try { unbindService(connection); } catch (Exception ignored) {}
        super.onDestroy();
    }
}
