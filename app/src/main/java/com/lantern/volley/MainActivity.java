package com.lantern.volley;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import com.google.android.gms.ads.*;
import com.google.android.gms.ads.rewarded.*;

public class MainActivity extends Activity {
  // AdMob rewarded unit IDs
  private static final String[] UNITS = {
    "ca-app-pub-6285393958984840/2074688780",  // normal reward
    "ca-app-pub-6285393958984840/7275365377"   // big reward (150 diamonds)
  };
  private WebView web;
  private final RewardedAd[] ads = new RewardedAd[2];
  private boolean earned;

  @Override protected void onCreate(Bundle state) {
    super.onCreate(state);
    web = new WebView(this);
    web.getSettings().setJavaScriptEnabled(true);
    web.getSettings().setDomStorageEnabled(true);
    web.addJavascriptInterface(this, "App");
    web.loadUrl("file:///android_asset/index.html");
    setContentView(web);
    MobileAds.initialize(this);
    load(0);
    load(1);
  }
  private void load(int i) {
    RewardedAd.load(this, UNITS[i], new AdRequest.Builder().build(), new RewardedAdLoadCallback() {
      @Override public void onAdLoaded(RewardedAd a) { ads[i] = a; }
      @Override public void onAdFailedToLoad(LoadAdError e) { ads[i] = null; }
    });
  }
  private void js(String code) { web.evaluateJavascript(code, null); }
  private void done(int i, String code) { ads[i] = null; js(code); load(i); }

  @JavascriptInterface public void showAd(boolean big) {
    runOnUiThread(() -> {
      int i = big ? 1 : 0;
      RewardedAd ad = ads[i];
      if (ad == null) { js("adFail()"); load(i); return; }
      earned = false;
      ad.setFullScreenContentCallback(new FullScreenContentCallback() {
        @Override public void onAdDismissedFullScreenContent() { done(i, earned ? "reward()" : "adFail()"); }
        @Override public void onAdFailedToShowFullScreenContent(AdError e) { done(i, "adFail()"); }
      });
      ad.show(this, item -> earned = true);
    });
  }
  @JavascriptInterface public void quit() { runOnUiThread(this::finish); }
  @Override protected void onPause() { super.onPause(); js("mute(1)"); }
  @Override protected void onResume() { super.onResume(); js("window.mute&&mute(0)"); }
  @Override public void onBackPressed() { js("back()"); }
}
