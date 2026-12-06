package com.mohsinai.hub;

import androidx.fragment.app.FragmentActivity;
import android.os.Bundle;
import android.net.Uri;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.text.InputType;
import android.text.TextUtils;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.Toast;
import android.app.AlertDialog;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.browser.customtabs.CustomTabsCallback;
import androidx.browser.customtabs.CustomTabsClient;
import androidx.browser.customtabs.CustomTabsServiceConnection;
import androidx.browser.customtabs.CustomTabsSession;
import androidx.browser.trusted.TrustedWebActivityIntentBuilder;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.concurrent.Executor;

public class MainActivity extends FragmentActivity {
    private static final String APP_URL = "https://mozumderadnan786-netizen.github.io/-Mohsin-AI-Hub/";
    private static final String CHROME_PACKAGE = "com.android.chrome";
    private static final String PREFS = "mohsin_secure_access";
    private static final String PIN_HASH = "pin_hash";
    private static final String PIN_SALT = "pin_salt";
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
        if (state == null) requestAppPin();
    }

    private SharedPreferences prefs() {
        return getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    private void requestAppPin() {
        if (prefs().getString(PIN_HASH, null) == null) {
            showPinDialog("নতুন ৬ সংখ্যার PIN তৈরি করুন", pin -> {
                showPinDialog("আবার PIN লিখে নিশ্চিত করুন", confirm -> {
                    if (!pin.equals(confirm)) {
                        Toast.makeText(this, "দুটি PIN মেলেনি। আবার তৈরি করুন।", Toast.LENGTH_LONG).show();
                        requestAppPin();
                        return;
                    }
                    savePin(pin);
                    Toast.makeText(this, "PIN তৈরি হয়েছে। এখন Fingerprint দিন।", Toast.LENGTH_SHORT).show();
                    authenticateWithFingerprint();
                });
            });
        } else {
            showPinDialog("Mohsin AI Hub খুলতে ৬ সংখ্যার PIN দিন", pin -> {
                if (verifyPin(pin)) authenticateWithFingerprint();
                else {
                    Toast.makeText(this, "PIN সঠিক নয়। আবার চেষ্টা করুন।", Toast.LENGTH_SHORT).show();
                    requestAppPin();
                }
            });
        }
    }

    private interface PinCallback { void onPin(String pin); }

    private void showPinDialog(String title, PinCallback callback) {
        EditText field = new EditText(this);
        field.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        field.setHint("৬ সংখ্যার PIN");
        field.setSingleLine(true);
        field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(6)});
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(field)
                .setCancelable(false)
                .setPositiveButton("চালিয়ে যান", null)
                .setNegativeButton("বন্ধ করুন", (d, w) -> finish())
                .create();
        dialog.setOnShowListener(v -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String pin = field.getText().toString();
            if (pin.length() != 6) {
                field.setError("ঠিক ৬টি সংখ্যা দিন");
                return;
            }
            dialog.dismiss();
            callback.onPin(pin);
        }));
        dialog.show();
    }

    private void savePin(String pin) {
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            String saltHex = toHex(salt);
            prefs().edit().putString(PIN_SALT, saltHex).putString(PIN_HASH, hashPin(pin, saltHex)).apply();
        } catch (Exception e) {
            Toast.makeText(this, "PIN সংরক্ষণ করা যায়নি।", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private boolean verifyPin(String pin) {
        String salt = prefs().getString(PIN_SALT, "");
        String expected = prefs().getString(PIN_HASH, "");
        if (TextUtils.isEmpty(salt) || TextUtils.isEmpty(expected)) return false;
        try {
            return MessageDigest.isEqual(expected.getBytes("UTF-8"), hashPin(pin, salt).getBytes("UTF-8"));
        } catch (Exception e) { return false; }
    }

    private String hashPin(String pin, String salt) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return toHex(digest.digest((salt + ":" + pin).getBytes("UTF-8")));
    }

    private String toHex(byte[] bytes) {
        StringBuilder out = new StringBuilder();
        for (byte b : bytes) out.append(String.format("%02x", b & 0xff));
        return out.toString();
    }

    private void authenticateWithFingerprint() {
        BiometricManager manager = BiometricManager.from(this);
        int availability = manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK);
        if (availability != BiometricManager.BIOMETRIC_SUCCESS) {
            Toast.makeText(this, "Fingerprint/ফোনের biometric চালু করে আবার চেষ্টা করুন।", Toast.LENGTH_LONG).show();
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
                Toast.makeText(MainActivity.this, "Fingerprint যাচাই হয়নি: " + errString, Toast.LENGTH_SHORT).show();
                finish();
            }
            @Override public void onAuthenticationFailed() {
                Toast.makeText(MainActivity.this, "Fingerprint মেলেনি। আবার চেষ্টা করুন।", Toast.LENGTH_SHORT).show();
            }
        });
        BiometricPrompt.PromptInfo info = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Mohsin AI Hub")
                .setSubtitle("Fingerprint দিয়ে পরিচয় নিশ্চিত করুন")
                .setNegativeButtonText("বন্ধ করুন")
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK)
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
