package com.mohsinai.hub;

import androidx.fragment.app.FragmentActivity;
import android.os.Bundle;
import android.net.Uri;
import android.content.ComponentName;
import android.content.Intent;
import android.view.WindowManager;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.browser.customtabs.CustomTabsCallback;
import androidx.browser.customtabs.CustomTabsClient;
import androidx.browser.customtabs.CustomTabsServiceConnection;
import androidx.browser.customtabs.CustomTabsSession;
import androidx.browser.trusted.TrustedWebActivityIntentBuilder;
import java.util.concurrent.Executor;

public class MainActivity extends FragmentActivity {
    private static final String APP_URL = "https://mozumderadnan786-netizen.github.io/-Mohsin-AI-Hub/";
    private static final String CHROME_PACKAGE = "com.android.chrome";
    private CustomTabsClient tabsClient;
    private CustomTabsSession tabsSession;
    private boolean launched = false;
    private boolean authenticated = false;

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
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        authenticateWithFingerprint();
    }

    private void authenticateWithFingerprint() {
        BiometricManager manager = BiometricManager.from(this);
        int availability = manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG);
        if (availability != BiometricManager.BIOMETRIC_SUCCESS) {
            Toast.makeText(this, "ফোনে শক্তিশালী biometric authentication (যেমন Fingerprint) চালু করে আবার চেষ্টা করুন।", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        Executor executor = ContextCompat.getMainExecutor(this);
        BiometricPrompt prompt = new BiometricPrompt(this, executor, new BiometricPrompt.AuthenticationCallback() {
            @Override public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                authenticated = true;
                bindAndLaunch();
            }
            @Override public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                Toast.makeText(MainActivity.this, "Biometric যাচাই হয়নি: " + errString, Toast.LENGTH_SHORT).show();
                finish();
            }
            @Override public void onAuthenticationFailed() {
                Toast.makeText(MainActivity.this, "Biometric মেলেনি। আবার চেষ্টা করুন।", Toast.LENGTH_SHORT).show();
            }
        });
        BiometricPrompt.PromptInfo info = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Mohsin AI Hub")
                .setSubtitle("ফোনের শক্তিশালী biometric দিয়ে পরিচয় নিশ্চিত করুন")
                .setNegativeButtonText("বন্ধ করুন")
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                .build();
        prompt.authenticate(info);
    }

    private void bindAndLaunch() {
        if (!authenticated || isFinishing()) return;
        boolean bound = CustomTabsClient.bindCustomTabsService(this, CHROME_PACKAGE, connection);
        if (!bound) openBrowserFallback();
    }

    private void launchTrustedActivity() {
        if (!authenticated || launched || tabsSession == null || isFinishing()) return;
        launched = true;
        new TrustedWebActivityIntentBuilder(Uri.parse(APP_URL)).build(tabsSession).launchTrustedWebActivity(this);
    }

    private void openBrowserFallback() {
        if (!authenticated || launched || isFinishing()) return;
        launched = true;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(APP_URL));
            intent.setPackage(CHROME_PACKAGE);
            startActivity(intent);
        } catch (Exception e) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(APP_URL)));
        }
        finish();
    }

    @Override protected void onDestroy() {
        try { unbindService(connection); } catch (Exception ignored) {}
        super.onDestroy();
    }
}