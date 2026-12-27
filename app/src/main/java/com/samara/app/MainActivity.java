package com.samara.app;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

public class MainActivity extends Activity {

    private InterstitialAd interstitialAd;

    // Test IDs (آمنين للتجربة — بدّلهم وقت النسخة النهائية)
    private static final String TEST_BANNER_ID = "ca-app-pub-3940256099942544/6300978111";
    private static final String TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        Button showAdBtn = new Button(this);
        showAdBtn.setText("SAMARA - إعلان تجريبي");
        layout.addView(showAdBtn);

        AdView adView = new AdView(this);
        adView.setAdUnitId(TEST_BANNER_ID);
        adView.setAdSize(AdSize.BANNER);
        layout.addView(adView);

        setContentView(layout);

        MobileAds.initialize(this, status -> {});
        adView.loadAd(new AdRequest.Builder().build());
        loadInterstitial();

        showAdBtn.setOnClickListener(v -> {
            if (interstitialAd != null) {
                interstitialAd.show(this);
                interstitialAd = null;
                loadInterstitial();
            }
        });
    }

    private void loadInterstitial() {
        InterstitialAd.load(
            this,
            TEST_INTERSTITIAL_ID,
            new AdRequest.Builder().build(),
            new InterstitialAdLoadCallback() {
                @Override
                public void onAdLoaded(@NonNull InterstitialAd ad) {
                    interstitialAd = ad;
                }
            }
        );
    }
}
