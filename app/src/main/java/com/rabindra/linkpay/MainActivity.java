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
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private static final String TARGET_URL = "http://urlspay.com/8bgX";
    private static final Random RANDOM = new Random();

    private static class DeviceProfile {
        final String ua;
        final int cores;
        final int memGb;
        final String gpuVendor;
        final String gpuRenderer;

        DeviceProfile(String ua, int cores, int memGb, String gpuVendor, String gpuRenderer) {
            this.ua = ua;
            this.cores = cores;
            this.memGb = memGb;
            this.gpuVendor = gpuVendor;
            this.gpuRenderer = gpuRenderer;
        }
    }

    private static final DeviceProfile[] DEVICE_PROFILES = new DeviceProfile[]{
            // Google Pixel (1-8)
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "ARM", "Mali-G715"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G715"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; Pixel 8a) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G715"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 15; Pixel 9) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.6834.122 Mobile Safari/537.36", 8, 12, "ARM", "Mali-G715"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 15; Pixel 9 Pro XL) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.6834.122 Mobile Safari/537.36", 8, 16, "ARM", "Mali-G715"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; Pixel 7 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 12, "ARM", "Mali-G710 MC10"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G710 MC10"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 13; Pixel 6a) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.6668.100 Mobile Safari/537.36", 8, 6, "ARM", "Mali-G78 MP20"),
            // Samsung Galaxy (9-28)
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-S928B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 750"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-S926B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "Samsung", "Samsung Xclipse 940"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-S921B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "Samsung", "Samsung Xclipse 940"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-S918B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 740"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-S911B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 740"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 13; SM-G998B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 12, "ARM", "Mali-G78 MP14"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-S711B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "Samsung", "Samsung Xclipse 920"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-A556B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "Samsung", "Samsung Xclipse 530"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-A546E) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G68 MP5"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-A356E) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G68 MP5"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-A346E) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G68 MC4"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-A256E) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 6, "ARM", "Mali-G68 MP4"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-A156E) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 6, "ARM", "Mali-G57 MC2"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-A155F) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 6, "ARM", "Mali-G57 MC2"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-M556B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 644"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-M346B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 6, "ARM", "Mali-G68 MP4"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 13; SM-M146B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.6668.100 Mobile Safari/537.36", 8, 6, "ARM", "Mali-G68 MP2"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-E546B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G68 MP5"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-F946B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 740"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; SM-F731B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 740"),
            // OnePlus (29-38)
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2581) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 16, "Qualcomm", "Adreno (TM) 750"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2609) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 740"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2449) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 16, "Qualcomm", "Adreno (TM) 740"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; NE2215) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 730"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2663) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.6834.88 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 735"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2491) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 642L"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2585) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 710"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 13; CPH2467) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.6668.100 Mobile Safari/537.36", 8, 6, "Qualcomm", "Adreno (TM) 619"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; LE2125) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 660"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2447) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 730"),
            // Xiaomi / Redmi / POCO (39-56)
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 23127PN0CG) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 750"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 13; 2211133G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 740"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 23090RA98G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G615 MC6"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 2311DRK48I) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "ARM", "Mali-G615 MC6"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 24069PC21G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.6834.88 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 735"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 23049PCD8I) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 725"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 2312DRA50G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 710"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 2312FPCA6G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G610 MC6"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 23076RN4BI) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 6, "Qualcomm", "Adreno (TM) 613"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 13; 2201116PI) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.6668.100 Mobile Safari/537.36", 8, 6, "Qualcomm", "Adreno (TM) 619"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 23117RA68G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G57 MC2"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 2310FPCA4G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G57 MC2"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 24040RN64Y) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 6, "ARM", "Mali-G52 MC2"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 23021RAA2Y) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 6, "Qualcomm", "Adreno (TM) 610"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 2407FPN8EG) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.6834.88 Mobile Safari/537.36", 8, 12, "ARM", "Mali-G615 MC6"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 23113RKC6G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 740"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 13; 22101320G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.6668.100 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 642L"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; 2306EPN60G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 12, "ARM", "Mali-G610 MC6"),
            // Vivo / iQOO (57-68)
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; V2319) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 740"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; V2330) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 16, "ARM", "Immortalis-G720 MC12"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; V2327) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 720"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; V2314) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 619"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; I2219) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 644"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; V2250) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G610 MC6"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; I2301) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 750"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; I2304) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G610 MC6"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; I2306) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.6834.88 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 710"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; V2352) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 710"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 13; V2244) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.6668.100 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G57 MC2"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; V2324) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 12, "ARM", "Mali-G610 MC6"),
            // Realme (69-78)
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; RMX3840) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 735"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; RMX3851) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 735"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; RMX3800) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 740"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; RMX3867) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 710"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; RMX3870) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G68 MC4"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; RMX3771) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G68 MC4"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; RMX3997) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 710"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 13; RMX3741) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.6668.100 Mobile Safari/537.36", 8, 6, "ARM", "Mali-G57"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; RMX3890) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 6, "ARM", "Mali-G57 MC2"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; RMX3930) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 6, "ARM", "Mali-G57 MC2"),
            // OPPO (79-85)
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2613) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 732"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2603) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 12, "ARM", "Mali-G615 MC6"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2607) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G615 MC6"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 13; CPH2493) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.6668.100 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 642L"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2591) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G68 MC4"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2569) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G57 MC2"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; CPH2531) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G57 MC2"),
            // Nothing / Motorola / Asus / Sony / Honor / Transsion (86-100)
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; A065) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 730"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; A142) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G610 MC4"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; A063) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 642L"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; motorola edge 50 pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 720"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; motorola edge 50 fusion) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "Qualcomm", "Adreno (TM) 710"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; motorola edge 40 neo) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G610 MC3"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; moto g84 5G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 619"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; moto g64 5G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "Imagination Technologies", "PowerVR BXM-8-256"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; moto g54 5G) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 8, "Imagination Technologies", "PowerVR BXM-8-256"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; ASUS_AI2401) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 16, "Qualcomm", "Adreno (TM) 750"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; XQ-DQ72) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.102 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 740"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; BVL-N49) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36", 8, 12, "Qualcomm", "Adreno (TM) 750"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; Infinix X6850) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.6723.86 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G57 MC2"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 14; Infinix X6871) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.86 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G610 MC6"),
            new DeviceProfile("Mozilla/5.0 (Linux; Android 13; TECNO CK7n) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.6668.100 Mobile Safari/537.36", 8, 8, "ARM", "Mali-G57 MC2")
    };

    private final java.util.List<Integer> recentProfileIndices = new java.util.ArrayList<>();
    private volatile DeviceProfile activeProfile = DEVICE_PROFILES[0];
    private volatile String currentSpoofJs = "";

    private void rotateDeviceProfile() {
        int nextIdx = RANDOM.nextInt(DEVICE_PROFILES.length);
        for (int tries = 0; tries < 25 && recentProfileIndices.contains(nextIdx); tries++) {
            nextIdx = RANDOM.nextInt(DEVICE_PROFILES.length);
        }
        recentProfileIndices.add(nextIdx);
        while (recentProfileIndices.size() > 12) {
            recentProfileIndices.remove(0);
        }
        DeviceProfile p = DEVICE_PROFILES[nextIdx];
        activeProfile = p;
        int canvasXor = 1 + RANDOM.nextInt(250);
        int canvasCh = RANDOM.nextInt(3);
        double audioDelta = (1 + RANDOM.nextInt(95)) * 1e-7;
        int touchPts = RANDOM.nextBoolean() ? 5 : 10;
        String safeVendor = p.gpuVendor.replace("'", "");
        String safeRenderer = p.gpuRenderer.replace("'", "");

        currentSpoofJs =
                "(function(){" +
                "try{" +
                "if(window.__fp_applied)return;" +
                "window.__fp_applied=true;" +
                "Object.defineProperty(navigator,'webdriver',{get:function(){return false;},configurable:true});" +
                "Object.defineProperty(navigator,'hardwareConcurrency',{get:function(){return " + p.cores + ";},configurable:true});" +
                "Object.defineProperty(navigator,'deviceMemory',{get:function(){return " + p.memGb + ";},configurable:true});" +
                "Object.defineProperty(navigator,'maxTouchPoints',{get:function(){return " + touchPts + ";},configurable:true});" +
                "if(!window.chrome){" +
                "window.chrome={" +
                "runtime:{id:undefined,connect:function(){},sendMessage:function(){},onMessage:{addListener:function(){}}}," +
                "loadTimes:function(){return{requestTime:0,startLoadTime:0,commitLoadTime:0,finishDocumentLoadTime:0,finishLoadTime:0,firstPaintTime:0,navigationType:'Other',wasFetchedViaSpdy:false,wasNpnNegotiated:false,npnNegotiatedProtocol:'',wasAlternateProtocolAvailable:false,connectionInfo:'http/1.1'};}," +
                "csi:function(){return{startE:Date.now(),onloadT:Date.now(),pageT:0,tran:15};}," +
                "app:{isInstalled:false,getDetails:function(){},getIsInstalled:function(){},installState:function(){},runningState:function(){return 'cannot_run';}},tabs:{}" +
                "};}" +
                "try{Object.defineProperty(navigator,'plugins',{get:function(){var a=[{name:'Chrome PDF Plugin',filename:'internal-pdf-viewer',description:'Portable Document Format'},{name:'Chrome PDF Viewer',filename:'mhjfbmdgcfjbbpaeojofohoefgiehjai',description:''}];a.refresh=function(){};return a;},configurable:true});}catch(e){}" +
                "try{Object.defineProperty(navigator,'languages',{get:function(){return['en-IN','en-US','en'];},configurable:true});}catch(e){}" +
                "try{" +
                "var _gp1=WebGLRenderingContext.prototype.getParameter;" +
                "WebGLRenderingContext.prototype.getParameter=function(param){if(param===0x9245)return '" + safeVendor + "';if(param===0x9246)return '" + safeRenderer + "';return _gp1.apply(this,arguments);};" +
                "if(window.WebGL2RenderingContext){var _gp2=WebGL2RenderingContext.prototype.getParameter;WebGL2RenderingContext.prototype.getParameter=function(param){if(param===0x9245)return '" + safeVendor + "';if(param===0x9246)return '" + safeRenderer + "';return _gp2.apply(this,arguments);};}" +
                "}catch(e){}" +
                "try{" +
                "var _td=HTMLCanvasElement.prototype.toDataURL;" +
                "HTMLCanvasElement.prototype.toDataURL=function(){try{var c=this.getContext('2d');if(c&&this.width>0&&this.height>0){var d=c.getImageData(0,0,Math.min(8,this.width),Math.min(8,this.height));if(d&&d.data.length>4){d.data[" + canvasCh + "]=(d.data[" + canvasCh + "]^" + canvasXor + ");c.putImageData(d,0,0);}}}catch(e){}return _td.apply(this,arguments);};" +
                "}catch(e){}" +
                "try{" +
                "if(window.AudioBuffer&&AudioBuffer.prototype.getChannelData){var _acd=AudioBuffer.prototype.getChannelData;AudioBuffer.prototype.getChannelData=function(){var r=_acd.apply(this,arguments);try{if(r&&r.length>0&&!r.__fp){r.__fp=true;r[0]=r[0]+" + audioDelta + ";}}catch(e){}return r;};}" +
                "}catch(e){}" +
                "}catch(ex){}" +
                "})();";
    }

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
    private volatile String lastLocalIp = "";
    private final java.util.List<String> recentIps = new java.util.ArrayList<>();
    private volatile int connectionErrorStreak = 0;
    private volatile int serverErrorStreak = 0;
    private volatile boolean rootDenied = false;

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
        rotateDeviceProfile();
        settings.setUserAgentString(activeProfile.ua);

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
                if (isKnownRogueAdUrl(url)) {
                    return;
                }
                if (checkAndHandleDestination(url)) {
                    return;
                }
                if (!currentSpoofJs.isEmpty()) {
                    view.evaluateJavascript(currentSpoofJs, null);
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                progressBar.setVisibility(View.GONE);
                if (url == null || "about:blank".equals(url) || mainFrameError || isRotating || isResetting) {
                    return;
                }
                if (!currentSpoofJs.isEmpty()) {
                    view.evaluateJavascript(currentSpoofJs, null);
                }
                if (isKnownRogueAdUrl(url)) {
                    return;
                }
                if (checkAndHandleDestination(url)) {
                    return;
                }
                serverErrorStreak = 0;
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
                    String failingUrl = request.getUrl() != null ? request.getUrl().toString() : "";
                    if (checkAndHandleDestination(failingUrl)) {
                        return;
                    }
                    mainFrameError = true;
                    handleConnectionError();
                }
            }

            @Override
            public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse errorResponse) {
                super.onReceivedHttpError(view, request, errorResponse);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && request != null && request.isForMainFrame() && errorResponse != null) {
                    String errUrl = request.getUrl() != null ? request.getUrl().toString() : "";
                    if (checkAndHandleDestination(errUrl)) {
                        return;
                    }
                    int code = errorResponse.getStatusCode();
                    if ((code >= 520 && code <= 526) || code == 502 || code == 503 || code == 504) {
                        serverErrorStreak++;
                        android.util.Log.w("LinkPayRot", "http_error=" + code + " streak=" + serverErrorStreak + " url=" + errUrl);
                        if (serverErrorStreak >= 3) {
                            serverErrorStreak = 0;
                            triggerResetCycle();
                            return;
                        }
                        tvStatus.setTextColor(Color.parseColor("#FFA500"));
                        tvStatus.setText("HTTP " + code + ", reloading...");
                        mainHandler.postDelayed(() -> {
                            if (!isRotating && !isResetting && !isDestinationTriggering && webView != null) {
                                webView.reload();
                            }
                        }, 2000);
                    }
                }
            }
        });

        btnInternet.setOnClickListener(v -> startInternetReset());
        btnReload.setOnClickListener(v -> refreshIpAndLoad(true, true));

        checkRootAccess();

        tvStatus.setTextColor(Color.parseColor("#00E676"));
        tvStatus.setText("Loading...");
        refreshIpAndLoad(true, true);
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

    private boolean checkAndHandleDestination(String url) {
        if (url == null) return false;
        String lower = url.toLowerCase(Locale.ROOT);
        if (lower.contains("mediafire.com")) {
            android.util.Log.i("LinkPayRot", "destination_detected url=" + url);
            triggerDestinationCycle();
            return true;
        }
        return false;
    }

    private boolean handleUrl(String url) {
        if (url == null) return true;
        String lower = url.toLowerCase(Locale.ROOT);
        if (checkAndHandleDestination(url)) {
            return true;
        }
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
        connectionErrorStreak++;
        android.util.Log.w("LinkPayRot", "connection_error streak=" + connectionErrorStreak);

        if (connectionErrorStreak >= 2) {
            isHandlingError = false;
            connectionErrorStreak = 0;
            triggerResetCycle();
            return;
        }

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
                if (!isRotating && !isResetting && !isDestinationTriggering && webView != null) {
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
        android.util.Log.w("LinkPayRot", "search_gate_detected -> rotating IP");

        mainHandler.post(() -> {
            tvStatus.setTextColor(Color.parseColor("#FFA500"));
            tvStatus.setText("Search Gate! Rotating IP...");
            Toast.makeText(MainActivity.this, "Search Gate Detected! Rotating IP...", Toast.LENGTH_SHORT).show();
            mainHandler.postDelayed(() -> {
                isAutoReloading = false;
                triggerResetCycle();
            }, 800);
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
        connectionErrorStreak = 0;
        serverErrorStreak = 0;
        disarmWatchdog();

        mainHandler.post(() -> {
            try {
                if (webView != null) {
                    webView.stopLoading();
                    webView.loadUrl("about:blank");
                }
            } catch (Exception ignored) {}
            tvStatus.setTextColor(Color.parseColor("#00E676"));
            tvStatus.setText("Destination Reached! Rotating IP...");
            Toast.makeText(MainActivity.this, "Destination Reached! Rotating IP...", Toast.LENGTH_SHORT).show();
            mainHandler.postDelayed(() -> {
                isDestinationTriggering = false;
                wipeSession();
                startInternetReset();
            }, 1200);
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

    private boolean isValidIpv4(String ip) {
        if (ip == null) return false;
        String[] parts = ip.trim().split("\\.");
        if (parts.length != 4) return false;
        try {
            for (String part : parts) {
                if (part.isEmpty() || part.length() > 3) return false;
                int v = Integer.parseInt(part);
                if (v < 0 || v > 255) return false;
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private String getCellularLocalIp() {
        try {
            Enumeration<NetworkInterface> ifaces = NetworkInterface.getNetworkInterfaces();
            if (ifaces == null) return "";
            for (NetworkInterface nif : Collections.list(ifaces)) {
                if (!nif.isUp() || nif.isLoopback()) continue;
                String name = nif.getName().toLowerCase(Locale.ROOT);
                if (name.startsWith("v4-")) continue;
                if (!(name.startsWith("ccmni") || name.startsWith("rmnet"))) continue;
                for (InetAddress addr : Collections.list(nif.getInetAddresses())) {
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        String host = addr.getHostAddress();
                        if (isValidIpv4(host) && !host.startsWith("192.0.0.")) return host;
                    }
                }
            }
        } catch (Exception ignored) {}
        return "";
    }

    // Hotspot-safe cellular RAT cycle with svc data fallback (never touches Airplane Mode)
    private boolean runInternetCycleRoot(int dwellMs, boolean randomizeAndroidId, boolean alsoToggleData) {
        StringBuilder script = new StringBuilder();
        script.append("SUB=$(dumpsys isub 2>/dev/null | sed -n 's/.*defaultDataSubId=\\([0-9]*\\).*/\\1/p' | head -n 1)\n");
        script.append("LINE=$(dumpsys isub 2>/dev/null | grep \"id=${SUB:-1} \" | head -n 1)\n");
        script.append("SLOT=$(echo \"$LINE\" | sed -n 's/.*simSlotIndex=\\([0-9]*\\).*/\\1/p')\n");
        script.append("MASK=$(echo \"$LINE\" | sed -n 's/.*user=\\([0-9]*\\).*/\\1/p')\n");
        script.append("[ -z \"$SLOT\" ] && SLOT=0\n");
        script.append("ORIG_BIN=\"\"\n");
        script.append("if [ -n \"$MASK\" ] && [ \"$MASK\" -ge 65536 ] 2>/dev/null; then\n");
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
        if (alsoToggleData) {
            script.append("svc data disable >/dev/null 2>&1\n");
        }
        script.append("if cmd phone set-allowed-network-types-for-users -s \"$SLOT\" 00001011101111111111 >/dev/null 2>&1; then\n");
        script.append("  sleep ").append(dwellSec).append("\n");
        script.append("  cmd phone set-allowed-network-types-for-users -s \"$SLOT\" \"$ORIG_BIN\" >/dev/null 2>&1\n");
        if (alsoToggleData) {
            script.append("  svc data enable >/dev/null 2>&1\n");
        }
        script.append("else\n");
        script.append("  svc data disable >/dev/null 2>&1\n");
        script.append("  sleep ").append(dwellSec).append("\n");
        script.append("  svc data enable >/dev/null 2>&1\n");
        script.append("fi\n");
        boolean ok = runRootCommand(script.toString());
        android.util.Log.i("LinkPayRot", "cycle_root ok=" + ok + " dwell=" + dwellMs + " aid=" + randomizeAndroidId + " data=" + alsoToggleData);
        return ok;
    }

    private void recordRecentIp(String ip) {
        if (!isValidIpv4(ip)) return;
        synchronized (recentIps) {
            recentIps.remove(ip);
            recentIps.add(ip);
            while (recentIps.size() > 6) {
                recentIps.remove(0);
            }
        }
    }

    private boolean isRecentIp(String ip) {
        synchronized (recentIps) {
            return recentIps.contains(ip);
        }
    }

    private void startInternetReset() {
        if (isRotating) return;
        isRotating = true;
        isDestinationTriggering = false;
        isAutoReloading = false;
        isResetting = false;
        isHandlingError = false;
        connectionErrorStreak = 0;
        serverErrorStreak = 0;
        disarmWatchdog();

        final String prevPub = isValidIpv4(previousIp) ? previousIp : (isValidIpv4(currentIp) ? currentIp : "");
        final String prevLoc = !lastLocalIp.isEmpty() ? lastLocalIp : getCellularLocalIp();
        recordRecentIp(prevPub);
        android.util.Log.i("LinkPayRot", "reset_start prevPub=" + prevPub + " prevLoc=" + prevLoc);

        mainHandler.post(() -> {
            try {
                if (webView != null) {
                    webView.stopLoading();
                    webView.loadUrl("about:blank");
                }
            } catch (Exception ignored) {}
            setButtonsEnabled(false);
            progressBar.setVisibility(View.VISIBLE);
            tvStatus.setTextColor(Color.parseColor("#FFA500"));
            tvStatus.setText("Rotating IP (Hotspot Safe)...");
        });

        new Thread(() -> {
            boolean rootOk = runInternetCycleRoot(2400, true, false);
            rootDenied = !rootOk;
            mainHandler.post(() -> tvStatus.setText(rootOk ? "Reconnecting 4G..." : "Root Denied! Check KernelSU"));

            for (int i = 0; i < 45; i++) {
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                if (isInternetAvailable()) break;
            }
            try { Thread.sleep(900); } catch (InterruptedException ignored) {}

            String newLoc = getCellularLocalIp();
            String newIp = fetchPublicIp();
            if (!isValidIpv4(newIp)) {
                try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
                newIp = fetchPublicIp();
            }
            android.util.Log.i("LinkPayRot", "attempt=0 loc=" + newLoc + " pub=" + newIp);

            int[] retryDwells = new int[]{2800, 3400, 4000, 4600};
            for (int ipRetry = 1; ipRetry <= retryDwells.length; ipRetry++) {
                boolean pubValid = isValidIpv4(newIp);
                boolean pubFresh = pubValid && (prevPub.isEmpty() || !newIp.equals(prevPub))
                        && (ipRetry >= 4 || !isRecentIp(newIp));
                boolean locUnchanged = !prevLoc.isEmpty() && !newLoc.isEmpty() && newLoc.equals(prevLoc);
                if (pubFresh && !locUnchanged) {
                    break;
                }
                final int retryNum = ipRetry;
                final String reason = !pubValid ? "IP Check Retry" : (newIp.equals(prevPub) ? "Same IP! Retrying" : "Recent IP! Retrying");
                android.util.Log.w("LinkPayRot", "retry=" + retryNum + " reason=" + reason + " loc=" + newLoc + " pub=" + newIp);
                mainHandler.post(() -> tvStatus.setText(reason + " (" + retryNum + "/" + retryDwells.length + ")..."));
                boolean rOk = runInternetCycleRoot(retryDwells[ipRetry - 1], false, true);
                if (!rOk) rootDenied = true;
                for (int i = 0; i < 45; i++) {
                    try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                    if (isInternetAvailable()) break;
                }
                try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
                newLoc = getCellularLocalIp();
                newIp = fetchPublicIp();
                android.util.Log.i("LinkPayRot", "attempt=" + retryNum + " loc=" + newLoc + " pub=" + newIp);
            }

            if (isValidIpv4(newIp)) {
                previousIp = newIp;
                recordRecentIp(newIp);
            }
            if (!newLoc.isEmpty()) {
                lastLocalIp = newLoc;
            }
            final String finalIp = newIp;
            final boolean isRootBad = rootDenied;
            mainHandler.post(() -> {
                currentIp = finalIp;
                tvIp.setText("IP: " + finalIp);
                Toast.makeText(MainActivity.this, isRootBad ? "Root Error! Check KernelSU" : ("New IP: " + finalIp), Toast.LENGTH_SHORT).show();
                isRotating = false;
                setButtonsEnabled(true);
                refreshIpAndLoad(true, false);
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
            os.close();
            BufferedReader out = new BufferedReader(new InputStreamReader(p.getInputStream()));
            BufferedReader err = new BufferedReader(new InputStreamReader(p.getErrorStream()));
            StringBuilder errBuf = new StringBuilder();
            String line;
            while ((line = out.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    android.util.Log.i("LinkPayRot", "su_out=" + line);
                }
            }
            while ((line = err.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    errBuf.append(line).append(' ');
                }
            }
            int rc = p.waitFor();
            if (rc != 0 || errBuf.length() > 0) {
                android.util.Log.w("LinkPayRot", "su rc=" + rc + " err=" + errBuf);
            }
            return rc == 0;
        } catch (Exception e) {
            android.util.Log.e("LinkPayRot", "su_ex=" + e.getMessage());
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

    private void refreshIpAndLoad(boolean reloadWeb, boolean fetchIp) {
        wipeSession();
        armWatchdog();

        try {
            rotateDeviceProfile();
            if (webView != null) {
                webView.getSettings().setUserAgentString(activeProfile.ua);
            }
        } catch (Exception ignored) {}

        if (reloadWeb && webView != null) {
            progressBar.setVisibility(View.VISIBLE);
            tvStatus.setTextColor(Color.parseColor("#00E676"));
            tvStatus.setText("Loading...");
            webView.loadUrl(TARGET_URL);
        }

        if (fetchIp) {
            new Thread(() -> {
                String loc = getCellularLocalIp();
                String ip = fetchPublicIp();
                mainHandler.post(() -> {
                    if (!loc.isEmpty()) lastLocalIp = loc;
                    currentIp = ip;
                    if (isValidIpv4(ip)) {
                        previousIp = ip;
                        recordRecentIp(ip);
                    }
                    tvIp.setText("IP: " + currentIp);
                });
            }).start();
        }
    }

    private String fetchPublicIp() {
        String[] endpoints = new String[]{
                "http://api.ipify.org",
                "https://api.ipify.org",
                "http://icanhazip.com",
                "https://icanhazip.com",
                "http://ifconfig.me/ip",
                "https://checkip.amazonaws.com"
        };
        for (String ep : endpoints) {
            try {
                URL url = new URL(ep);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(3500);
                conn.setReadTimeout(3500);
                if (conn.getResponseCode() == 200) {
                    BufferedReader r = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String ip = r.readLine();
                    r.close();
                    if (ip != null && isValidIpv4(ip.trim())) {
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
