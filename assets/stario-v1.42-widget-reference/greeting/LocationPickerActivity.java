package com.stario.launcher.maps;

import android.R;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.ConsoleMessage;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;
import com.google.android.material.transition.platform.MaterialFadeThrough;
import com.stario.launcher.C1486R;
import com.stario.launcher.Globals;
import java.util.Objects;

/* loaded from: classes.dex */
public class LocationPickerActivity extends AppCompatActivity {
    public static final String FINISHED_EXECUTION = "com.stario.launcher.FINISHED_EXECUTION";
    WebView webView;
    String mapsUrl = "https://www.openstreetmap.org/";
    WebViewClient webViewClient = new WebViewClient() { // from class: com.stario.launcher.maps.LocationPickerActivity.1
        @Override // android.webkit.WebViewClient
        public void onPageStarted(WebView webView, String str, Bitmap bitmap) {
            if (!str.startsWith(LocationPickerActivity.this.mapsUrl)) {
                webView.stopLoading();
                webView.goBack();
            } else {
                super.onPageStarted(webView, str, bitmap);
            }
        }

        @Override // android.webkit.WebViewClient
        public void onPageFinished(WebView webView, String str) {
            super.onPageFinished(webView, str);
            LocationPickerActivity.this.webView.evaluateJavascript("for(var initialTarget=document.body,finalTarget=null;finalTarget!=initialTarget&&!initialTarget.classList.contains('leaflet-tile-pane');)for(var children=(finalTarget=initialTarget).children,index=0;index<children.length;){let i=children[index];'content'==i.id||'map'==i.id||i.classList.contains('leaflet-tile-pane')||i.classList.contains('leaflet-map-pane')?('content'==i.id&&(i.style.top=0),index++,initialTarget=i):finalTarget.removeChild(i)}console.log('com.stario.launcher.FINISHED_EXECUTION')", null);
        }
    };
    WebChromeClient chrome = new WebChromeClient() { // from class: com.stario.launcher.maps.LocationPickerActivity.2
        @Override // android.webkit.WebChromeClient
        public boolean onConsoleMessage(ConsoleMessage consoleMessage) {
            if (consoleMessage.message().contains(LocationPickerActivity.FINISHED_EXECUTION)) {
                View findViewById = LocationPickerActivity.this.findViewById(C1486R.id.container);
                findViewById.setVisibility(0);
                findViewById.animate().alpha(1.0f).setDuration(500L);
            }
            return super.onConsoleMessage(consoleMessage);
        }
    };

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        SharedPreferences sharedPreferences = getSharedPreferences("AppSettings", 0);
        setTheme(((Integer[]) Objects.requireNonNull(Globals.themes.get(sharedPreferences.getString("theme", Globals.THEME_RED))))[((getResources().getConfiguration().uiMode & 48) == 32 || sharedPreferences.getBoolean("forceDark", false)) ? (char) 2 : (char) 3].intValue());
        getWindow().requestFeature(13);
        getWindow().setAllowEnterTransitionOverlap(true);
        getWindow().setAllowReturnTransitionOverlap(true);
        super.onCreate(bundle);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(C1486R.layout.location_picker);
        WebView webView = (WebView) findViewById(C1486R.id.webView);
        this.webView = webView;
        webView.setWebChromeClient(this.chrome);
        this.webView.setWebViewClient(this.webViewClient);
        WebSettings settings = this.webView.getSettings();
        settings.setCacheMode(2);
        settings.setDatabaseEnabled(true);
        settings.setGeolocationDatabasePath(getFilesDir().getPath());
        settings.setJavaScriptEnabled(true);
        settings.setGeolocationEnabled(true);
        settings.setUserAgentString("Mozilla/5.0 (Linux; Android 6.0.1; Nexus 5X Build/MMB29P) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/W.X.Y.Z Mobile Safari/537.36 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)");
        settings.setUseWideViewPort(true);
        findViewById(C1486R.id.button).setOnClickListener(new View.OnClickListener() { // from class: com.stario.launcher.maps.LocationPickerActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LocationPickerActivity.this.m160xc8869184(view);
            }
        });
        if (sharedPreferences.contains("latCoord") && sharedPreferences.contains("lonCoord")) {
            this.mapsUrl += "#map=16/" + sharedPreferences.getString("latCoord", "0") + "/" + sharedPreferences.getString("lonCoord", "0");
        } else {
            this.mapsUrl += "#map=3/31.88/13.71";
        }
        this.webView.loadUrl(this.mapsUrl);
        findViewById(C1486R.id.copyright).setOnClickListener(new View.OnClickListener() { // from class: com.stario.launcher.maps.LocationPickerActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LocationPickerActivity.this.m161xc8102b85(view);
            }
        });
        getWindow().getDecorView().setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: com.stario.launcher.maps.LocationPickerActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnApplyWindowInsetsListener
            public final WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                return LocationPickerActivity.this.m162xc799c586(view, windowInsets);
            }
        });
    }

    /* renamed from: lambda$onCreate$0$com-stario-launcher-maps-LocationPickerActivity */
    /* synthetic */ void m160xc8869184(View view) {
        chooseLocation();
    }

    /* renamed from: lambda$onCreate$1$com-stario-launcher-maps-LocationPickerActivity */
    /* synthetic */ void m161xc8102b85(View view) {
        startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://www.openstreetmap.org/copyright")));
    }

    /* renamed from: lambda$onCreate$2$com-stario-launcher-maps-LocationPickerActivity */
    /* synthetic */ WindowInsets m162xc799c586(View view, WindowInsets windowInsets) {
        findViewById(C1486R.id.content).setPadding(0, 0, 0, Globals.bottomInset.get());
        return windowInsets;
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        MaterialFadeThrough materialFadeThrough = new MaterialFadeThrough();
        materialFadeThrough.excludeTarget(R.id.statusBarBackground, true);
        materialFadeThrough.excludeTarget(R.id.navigationBarBackground, true);
        materialFadeThrough.setDuration(300L);
        materialFadeThrough.setInterpolator(new FastOutSlowInInterpolator());
        getWindow().setEnterTransition(materialFadeThrough);
        getWindow().setReenterTransition(materialFadeThrough);
        getWindow().setReturnTransition(materialFadeThrough);
        getWindow().setExitTransition(materialFadeThrough);
        super.onResume();
    }

    public void chooseLocation() {
        try {
            String[] split = this.webView.getUrl().split("/");
            sendResult(Double.valueOf(Double.parseDouble(split[split.length - 2])), Double.valueOf(Double.parseDouble(split[split.length - 1])));
        } catch (Exception unused) {
            sendResult(null, null);
        }
    }

    private void sendResult(Double d, Double d2) {
        Intent intent = getIntent();
        intent.putExtra("lat", d);
        intent.putExtra("lon", d2);
        if (d == null || d2 == null) {
            setResult(0, intent);
        } else {
            setResult(-1, intent);
        }
        onBackPressed();
    }
}
