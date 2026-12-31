package com.fateh.neonorbit;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.adivery.sdk.Adivery;
import com.adivery.sdk.AdiveryListener;

import androidx.annotation.NonNull;

public class MainActivity extends Activity {
    private WebView webView;

    // Adivery app key (from publisher panel). Placement ID is added once a rewarded placement exists.
    private static final String APP_KEY = "db550428-c40c-415e-b60f-d5a8976c85aa";
    private static final String REWARDED_PLACEMENT = "9bb5ad8e-ce27-4915-a35b-2275c22402db";

    private void eval(String js) {
        if (webView != null) runOnUiThread(() -> webView.evaluateJavascript(js, null));
    }

    public class AdsBridge {
        @JavascriptInterface
        public void showRewarded() {
            if (REWARDED_PLACEMENT == null || REWARDED_PLACEMENT.isEmpty()) {
                eval("window.__onAdNotReady && window.__onAdNotReady()");
                return;
            }
            runOnUiThread(() -> {
                if (Adivery.isLoaded(REWARDED_PLACEMENT)) {
                    Adivery.showAd(REWARDED_PLACEMENT);
                } else {
                    Adivery.prepareRewardedAd(MainActivity.this, REWARDED_PLACEMENT);
                    eval("window.__onAdNotReady && window.__onAdNotReady()");
                }
            });
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Configure Adivery once.
        try { Adivery.configure(getApplication(), APP_KEY); } catch (Throwable ignored) {}

        webView = new WebView(this);
        webView.setWebViewClient(new WebViewClient());
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setMediaPlaybackRequiresUserGesture(false);
        webView.addJavascriptInterface(new AdsBridge(), "AndroidAds");
        webView.loadUrl("file:///android_asset/index.html");
        setContentView(webView);

        if (!REWARDED_PLACEMENT.isEmpty()) {
            AdiveryListener listener = new AdiveryListener() {
                @Override public void onRewardedAdClosed(@NonNull String placementId, boolean isRewarded) {
                    eval("window.__onAdReward && window.__onAdReward(" + isRewarded + ")");
                }
                @Override public void onRewardedAdLoaded(@NonNull String placementId) {}
            };
            Adivery.addPlacementListener(REWARDED_PLACEMENT, listener);
            try { Adivery.prepareRewardedAd(this, REWARDED_PLACEMENT); } catch (Throwable ignored) {}
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
