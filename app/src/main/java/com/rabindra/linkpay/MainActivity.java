package com.rabindra.linkpay;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.JsPromptResult;
import android.webkit.JsResult;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.webkit.WebSettingsCompat;
import androidx.webkit.WebViewFeature;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final String TARGET_URL = "http://urlspay.com/8bgX";
    private static final Random RANDOM = new Random();

    private static final String[] MOBILE_USER_AGENTS = new String[]{
            "Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36",
            "Mozilla/5.0 (Linux; Android 14; SM-S928B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36",
            "Mozilla/5.0 (Linux; Android 14; CPH2581) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36",
            "Mozilla/5.0 (Linux; Android 14; 23090RA98G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36",
            "Mozilla/5.0 (Linux; Android 14; SM-A556B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36",
            "Mozilla/5.0 (Linux; Android 14; V2319) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36",
            "Mozilla/5.0 (Linux; Android 14; RMX3840) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36",
            "Mozilla/5.0 (Linux; Android 14; motorola edge 50 pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36"
    };

    private WebView webView;
    private Button btnInternet;
    private Button btnReload;
    private TextView tvStatus;
    private TextView tvIp;
    private ProgressBar progressBar;
    private PowerManager.WakeLock wakeLock;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private String bypassScript = "";
    private volatile boolean isRotating = false;
    private volatile boolean isDestinationTriggering = false;
    private volatile boolean isAutoReloading = false;
    private volatile boolean isResetting = false;
    private volatile boolean isHandlingError = false;
    private volatile boolean mainFrameError = false;
    private String currentIp = "...";
    private volatile String previousIp = "";

    private final Runnable watchdogRunnable = () -> {
        if (!isRotating && !isDestinationTriggering && !isResetting) {
            mainHandler.post(() -> {
                tvStatus.setTextColor(Color.parseColor("#FFA500"));
                tvStatus.setText("Watchdog: timeout! Rotating IP...");
                triggerResetCycle();
            });
        }
    };

    private void armWatchdog() {
        mainHandler.removeCallbacks(watchdogRunnable);
        mainHandler.postDelayed(watchdogRunnable, 120000);
    }

    private void disarmWatchdog() {
        mainHandler.removeCallbacks(watchdogRunnable);
    }

    public class WebAppInterface {
        @JavascriptInterface
        public void onStatusUpdate(String status) {
            runOnUiThread(() -> {
                if (!isRotating && !isDestinationTriggering && !isResetting && status != null) {
                    tvStatus.setTextColor(Color.parseColor("#00E676"));
                    tvStatus.setText(status);
                    armWatchdog();
                }
            });
        }

        @JavascriptInterface
        public void onDestinationDetected(String url) {
            runOnUiThread(() -> triggerDestinationCycle());
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnInternet = findViewById(R.id.btn_internet);
        btnReload = findViewById(R.id.btn_reload);
        tvStatus = findViewById(R.id.tv_status);
        tvIp = findViewById(R.id.tv_ip);
        progressBar = findViewById(R.id.progress_bar);
        webView = findViewById(R.id.webview);

        bypassScript = loadAssetText("bypass.js");
        webView.setBackgroundColor(Color.WHITE);

        try {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "LinkPay:WakeLock");
                wakeLock.acquire();
            }
        } catch (Exception ignored) {}

        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        cookieManager.setAcceptThirdPartyCookies(webView, true);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccess(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setSupportMultipleWindows(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        settings.setUserAgentString(MOBILE_USER_AGENTS[RANDOM.nextInt(MOBILE_USER_AGENTS.length)]);

        if (WebViewFeature.isFeatureSupported(WebViewFeature.REQUESTED_WITH_HEADER_ALLOW_LIST)) {
            WebSettingsCompat.setRequestedWithHeaderOriginAllowList(settings, Collections.emptySet());
        }

        webView.addJavascriptInterface(new WebAppInterface(), "AndroidBridge");

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setVisibility(newProgress < 100 ? View.VISIBLE : View.GONE);
            }

            @Override
            public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
                result.confirm();
                return true;
            }

            @Override
            public boolean onJsConfirm(WebView view, String url, String message, JsResult result) {
                result.confirm();
                return true;
            }

            @Override
            public boolean onJsPrompt(WebView view, String url, String message, String defaultValue, JsPromptResult result) {
                result.confirm();
                return true;
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @SuppressLint("WebViewClientOnReceivedSslError")
            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                handler.proceed();
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleUrl(request != null && request.getUrl() != null ? request.getUrl().toString() : null);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrl(url);
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                mainFrameError = false;
                if (url != null && !"about:blank".equals(url)) {
                    String lower = url.toLowerCase(Locale.ROOT);
                    if (lower.contains("google.com/search") || lower.contains("google.co.in/search") || lower.contains("koekke.net")) {
                        triggerSearchGateReload();
                        return;
                    }
                    if (lower.contains("mediafire.com")) {
                        triggerDestinationCycle();
                    }
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                progressBar.setVisibility(View.GONE);
                if (url == null || "about:blank".equals(url) || mainFrameError || isRotating || isResetting) {
                    return;
                }
                if (isKnownRogueAdUrl(url)) {
                    return;
                }
                if (url.toLowerCase(Locale.ROOT).contains("mediafire.com")) {
                    triggerDestinationCycle();
                    return;
                }
                tvStatus.setTextColor(Color.parseColor("#00E676"));
                tvStatus.setText("Running");
                if (!bypassScript.isEmpty()) {
                    view.evaluateJavascript(bypassScript, null);
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request != null && request.isForMainFrame()) {
                    mainFrameError = true;
                    handleConnectionError();
                }
            }

            @Override
            public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse errorResponse) {
                super.onReceivedHttpError(view, request, errorResponse);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && request != null && request.isForMainFrame() && errorResponse != null) {
                    int code = errorResponse.getStatusCode();
                    if ((code >= 520 && code <= 526) || code == 502 || code == 503 || code == 504) {
                        tvStatus.setTextColor(Color.parseColor("#FFA500"));
                        tvStatus.setText("HTTP " + code + ", reloading...");
                        mainHandler.postDelayed(() -> {
                            if (!isRotating && !isResetting && webView != null) {
                                webView.reload();
                            }
                        }, 2000);
                    }
                }
            }
        });

        btnInternet.setOnClickListener(v -> startInternetReset());
        btnReload.setOnClickListener(v -> refreshIpAndLoad(true));

        checkRootAccess();

        tvStatus.setTextColor(Color.parseColor("#00E676"));
        tvStatus.setText("Loading...");
        refreshIpAndLoad(true);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (webView != null) {
            webView.resumeTimers();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (webView != null) {
            webView.resumeTimers();
        }
    }

    @Override
    protected void onDestroy() {
        disarmWatchdog();
        try {
            if (wakeLock != null && wakeLock.isHeld()) {
                wakeLock.release();
            }
        } catch (Exception ignored) {}
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            moveTaskToBack(true);
        }
    }

    private boolean isKnownRogueAdUrl(String url) {
        if (url == null) return false;
        String lower = url.toLowerCase(Locale.ROOT);
        return lower.contains("omg10.com") || lower.contains("popads")
                || lower.contains("adsterra") || lower.contains("monetag");
    }

    private boolean handleUrl(String url) {
        if (url == null) return true;
        String lower = url.toLowerCase(Locale.ROOT);
        if (lower.contains("google.com/search") || lower.contains("google.co.in/search") || lower.contains("koekke.net")) {
            triggerSearchGateReload();
            return true;
        }
        if (isKnownRogueAdUrl(url)) {
            return true;
        }
        return !(lower.startsWith("http://") || lower.startsWith("https://"));
    }

    private void handleConnectionError() {
        if (isHandlingError || isRotating || isResetting || isDestinationTriggering) return;
        isHandlingError = true;

        mainHandler.post(() -> {
            tvStatus.setTextColor(Color.parseColor("#FFA500"));
            tvStatus.setText("Waiting for 4G Data...");
        });

        new Thread(() -> {
            for (int i = 0; i < 40; i++) {
                try { Thread.sleep(700); } catch (InterruptedException ignored) {}
                if (isInternetAvailable()) break;
            }
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            mainHandler.post(() -> {
                isHandlingError = false;
                if (!isRotating && !isResetting && webView != null) {
                    tvStatus.setTextColor(Color.parseColor("#00E676"));
                    tvStatus.setText("Reloading...");
                    webView.loadUrl(TARGET_URL);
                }
            });
        }).start();
    }

    private synchronized void triggerSearchGateReload() {
        if (isRotating || isAutoReloading || isResetting || isDestinationTriggering) return;
        isAutoReloading = true;

        mainHandler.post(() -> {
            tvStatus.setTextColor(Color.parseColor("#FFA500"));
            tvStatus.setText("Search Gate! Auto Refreshing...");
            Toast.makeText(MainActivity.this, "Search Gate Detected! Refreshing...", Toast.LENGTH_SHORT).show();
            refreshIpAndLoad(true);
            mainHandler.postDelayed(() -> isAutoReloading = false, 3000);
        });
    }

    private synchronized void triggerResetCycle() {
        if (isRotating || isDestinationTriggering || isResetting) return;
        isResetting = true;
        disarmWatchdog();

        mainHandler.post(() -> {
            try {
                if (webView != null) {
                    webView.stopLoading();
                    webView.loadUrl("about:blank");
                }
            } catch (Exception ignored) {}
            wipeSession();
            tvStatus.setTextColor(Color.parseColor("#FF5252"));
            tvStatus.setText("Resetting & Rotating IP...");
            mainHandler.postDelayed(() -> {
                isResetting = false;
                startInternetReset();
            }, 1500);
        });
    }

    private synchronized void triggerDestinationCycle() {
        if (isRotating || isDestinationTriggering || isResetting) return;
        isDestinationTriggering = true;
        disarmWatchdog();

        mainHandler.post(() -> {
            tvStatus.setTextColor(Color.parseColor("#00E676"));
            tvStatus.setText("Destination Reached! Rotating IP...");
            Toast.makeText(MainActivity.this, "Destination Reached! Rotating IP...", Toast.LENGTH_SHORT).show();
            mainHandler.postDelayed(() -> {
                isDestinationTriggering = false;
                wipeSession();
                startInternetReset();
            }, 2000);
        });
    }

    private void checkRootAccess() {
        new Thread(() -> {
            try {
                Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", "echo root_ok"});
                BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
                String line = r.readLine();
                p.waitFor();
                if ("root_ok".equals(line)) {
                    runRootCommand("dumpsys deviceidle whitelist +" + getPackageName());
                    mainHandler.post(() -> {
                        if (!isRotating) {
                            tvStatus.setTextColor(Color.parseColor("#00E676"));
                            tvStatus.setText("Root Ready");
                        }
                    });
                }
            } catch (Exception ignored) {}
        }).start();
    }

    private boolean isInternetAvailable() {
        String[] testUrls = new String[]{
                "http://connectivitycheck.gstatic.com/generate_204",
                "http://clients3.google.com/generate_204",
                "https://api.ipify.org"
        };
        for (String testUrl : testUrls) {
            try {
                URL url = new URL(testUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(1500);
                conn.setReadTimeout(1500);
                conn.setInstanceFollowRedirects(false);
                int code = conn.getResponseCode();
                if (code == 200 || code == 204) return true;
            } catch (Exception ignored) {}
        }
        return false;
    }

    // Hotspot-safe cellular RAT cycle with svc data fallback (never touches Airplane Mode)
    private void runInternetCycleRoot(int dwellMs, boolean randomizeAndroidId) {
        StringBuilder script = new StringBuilder();
        script.append("SUB=$(dumpsys isub 2>/dev/null | sed -n 's/.*defaultDataSubId=\\([0-9]*\\).*/\\1/p' | head -n 1)\n");
        script.append("LINE=$(dumpsys isub 2>/dev/null | grep \"id=${SUB:-1} \" | head -n 1)\n");
        script.append("SLOT=$(echo \"$LINE\" | sed -n 's/.*simSlotIndex=\\([0-9]*\\).*/\\1/p')\n");
        script.append("MASK=$(echo \"$LINE\" | sed -n 's/.*user=\\([0-9]*\\).*/\\1/p')\n");
        script.append("[ -z \"$SLOT\" ] && SLOT=0\n");
        script.append("ORIG_BIN=\"\"\n");
        script.append("if [ -n \"$MASK\" ] && [ \"$MASK\" -gt 0 ] 2>/dev/null; then\n");
        script.append("  V=$MASK\n");
        script.append("  while [ \"$V\" -gt 0 ]; do\n");
        script.append("    ORIG_BIN=\"$((V & 1))$ORIG_BIN\"\n");
        script.append("    V=$((V >> 1))\n");
        script.append("  done\n");
        script.append("  while [ \"${#ORIG_BIN}\" -lt 20 ]; do ORIG_BIN=\"0$ORIG_BIN\"; done\n");
        script.append("else\n");
        script.append("  ORIG_BIN=\"11000001000000000000\"\n");
        script.append("fi\n");
        script.append("[ \"$ORIG_BIN\" = \"00001011101111111111\" ] && ORIG_BIN=\"11000001000000000000\"\n");
        if (randomizeAndroidId) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 16; i++) {
                sb.append(Integer.toHexString(RANDOM.nextInt(16)));
            }
            String newAid = sb.toString();
            script.append("settings put secure android_id ").append(newAid).append("; ")
                    .append("content call --uri content://settings/secure --method PUT_secure --arg android_id --extra value:s:")
                    .append(newAid).append("; ")
                    .append("rm -f /data/data/com.google.android.gms/shared_prefs/adid_settings.xml\n");
        }
        String dwellSec = String.format(Locale.US, "%.1f", dwellMs / 1000.0);
        script.append("if cmd phone set-allowed-network-types-for-users -s \"$SLOT\" 00001011101111111111 >/dev/null 2>&1; then\n");
        script.append("  sleep ").append(dwellSec).append("\n");
        script.append("  cmd phone set-allowed-network-types-for-users -s \"$SLOT\" \"$ORIG_BIN\" >/dev/null 2>&1\n");
        script.append("else\n");
        script.append("  svc data disable >/dev/null 2>&1\n");
        script.append("  sleep ").append(dwellSec).append("\n");
        script.append("  svc data enable >/dev/null 2>&1\n");
        script.append("fi\n");
        runRootCommand(script.toString());
    }

    private void startInternetReset() {
        if (isRotating) return;
        isRotating = true;
        isDestinationTriggering = false;
        isAutoReloading = false;
        isResetting = false;
        isHandlingError = false;
        disarmWatchdog();

        mainHandler.post(() -> {
            setButtonsEnabled(false);
            progressBar.setVisibility(View.VISIBLE);
            tvStatus.setTextColor(Color.parseColor("#FFA500"));
            tvStatus.setText("Rotating IP (Hotspot Safe)...");
        });

        new Thread(() -> {
            runInternetCycleRoot(1800, true);
            mainHandler.post(() -> tvStatus.setText("Reconnecting 4G..."));

            boolean connected = false;
            for (int i = 0; i < 45; i++) {
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                if (isInternetAvailable()) {
                    connected = true;
                    break;
                }
            }
            if (!connected) {
                mainHandler.post(() -> tvStatus.setText("Awaiting 4G..."));
                try { Thread.sleep(2500); } catch (InterruptedException ignored) {}
            } else {
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            }

            String newIp = fetchPublicIp();
            for (int ipRetry = 1; ipRetry <= 2; ipRetry++) {
                if (previousIp.isEmpty() || previousIp.equals("...") || previousIp.equals("Connected") || !newIp.equals(previousIp)) {
                    break;
                }
                final int retryNum = ipRetry;
                mainHandler.post(() -> tvStatus.setText("Same IP! Retrying (" + retryNum + "/2)..."));
                runInternetCycleRoot(2400, false);
                for (int i = 0; i < 40; i++) {
                    try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                    if (isInternetAvailable()) break;
                }
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                newIp = fetchPublicIp();
            }

            previousIp = newIp;
            final String finalIp = newIp;
            mainHandler.post(() -> {
                currentIp = finalIp;
                tvIp.setText("IP: " + finalIp);
                Toast.makeText(MainActivity.this, "New IP: " + finalIp, Toast.LENGTH_SHORT).show();
                isRotating = false;
                setButtonsEnabled(true);
                refreshIpAndLoad(true);
            });
        }).start();
    }

    private void setButtonsEnabled(boolean enabled) {
        if (btnInternet != null) btnInternet.setEnabled(enabled);
        if (btnReload != null) btnReload.setEnabled(enabled);
    }

    private boolean runRootCommand(String command) {
        try {
            Process p = Runtime.getRuntime().exec("su");
            DataOutputStream os = new DataOutputStream(p.getOutputStream());
            os.writeBytes(command + "\n");
            os.writeBytes("exit\n");
            os.flush();
            return p.waitFor() == 0;
        } catch (Exception ignored) {
            return false;
        }
    }

    private void wipeSession() {
        try {
            CookieManager.getInstance().removeAllCookies(null);
            CookieManager.getInstance().flush();
            WebStorage.getInstance().deleteAllData();
            if (webView != null) {
                webView.clearCache(true);
                webView.clearHistory();
                webView.clearFormData();
            }
        } catch (Exception ignored) {}
    }

    private void refreshIpAndLoad(boolean reloadWeb) {
        wipeSession();
        armWatchdog();

        try {
            String nextUa = MOBILE_USER_AGENTS[RANDOM.nextInt(MOBILE_USER_AGENTS.length)];
            if (webView != null) {
                webView.getSettings().setUserAgentString(nextUa);
            }
        } catch (Exception ignored) {}

        if (reloadWeb && webView != null) {
            progressBar.setVisibility(View.VISIBLE);
            tvStatus.setTextColor(Color.parseColor("#00E676"));
            tvStatus.setText("Loading...");
            webView.loadUrl(TARGET_URL);
        }

        new Thread(() -> {
            String ip = fetchPublicIp();
            mainHandler.post(() -> {
                currentIp = ip;
                if (!"Connected".equals(ip) && !"...".equals(ip)) {
                    previousIp = ip;
                }
                tvIp.setText("IP: " + currentIp);
            });
        }).start();
    }

    private String fetchPublicIp() {
        String[] endpoints = new String[]{
                "https://api.ipify.org",
                "https://icanhazip.com",
                "https://checkip.amazonaws.com"
        };
        for (String ep : endpoints) {
            try {
                URL url = new URL(ep);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(2500);
                conn.setReadTimeout(2500);
                if (conn.getResponseCode() == 200) {
                    BufferedReader r = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String ip = r.readLine();
                    r.close();
                    if (ip != null && !ip.trim().isEmpty()) {
                        return ip.trim();
                    }
                }
            } catch (Exception ignored) {}
        }
        return "Connected";
    }

    private String loadAssetText(String name) {
        StringBuilder sb = new StringBuilder();
        try (InputStream is = getAssets().open(name);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
        } catch (IOException e) {
            return "";
        }
        return sb.toString();
    }
}
