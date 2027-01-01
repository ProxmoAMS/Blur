package com.ams.blurremover;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private WebView web;
    private EditText address;
    private Button blurButton;
    private boolean blurEnabled = false;

    private final String script =
        "(function(){"
      + "let s=document.getElementById('brm-style');"
      + "if(!s){s=document.createElement('style');s.id='brm-style';document.documentElement.appendChild(s);}"
      + "s.textContent='*{filter:none!important;backdrop-filter:none!important;-webkit-backdrop-filter:none!important}';"
      + "})();";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(12,12,16));
        getWindow().setNavigationBarColor(Color.BLACK);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(12,12,16));

        TextView title = new TextView(this);
        title.setText("BLUR REMOVER MOBILE");
        title.setTextColor(Color.WHITE);
        title.setTextSize(18);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setPadding(16,8,16,8);
        root.addView(title,new LinearLayout.LayoutParams(-1,52));

        LinearLayout bar = new LinearLayout(this);
        bar.setPadding(8,4,8,8);
        address = new EditText(this);
        address.setSingleLine(true);
        address.setTextColor(Color.WHITE);
        address.setHintTextColor(Color.LTGRAY);
        address.setHint("Adres strony lub wyszukiwanie");
        address.setImeOptions(EditorInfo.IME_ACTION_GO);
        address.setBackgroundColor(Color.rgb(38,38,48));
        bar.addView(address,new LinearLayout.LayoutParams(0,50,1));
        Button go = button("IDŹ");
        bar.addView(go);
        go.setOnClickListener(v -> loadAddress());
        address.setOnEditorActionListener((v,a,e)->{if(a==EditorInfo.IME_ACTION_GO){loadAddress();return true;}return false;});
        root.addView(bar);

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        Button back=button("‹"), forward=button("›"), reload=button("⟳");
        blurButton=button("CSS BLUR: OFF");
        controls.addView(back); controls.addView(forward); controls.addView(reload); controls.addView(blurButton);
        root.addView(controls);

        web = new WebView(this);
        WebSettings ws=web.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setLoadsImagesAutomatically(true);
        web.setWebViewClient(new WebViewClient(){
            @Override public void onPageFinished(WebView view,String url){address.setText(url);if(blurEnabled)applyBlur();}
        });
        web.setWebChromeClient(new WebChromeClient());
        root.addView(web,new LinearLayout.LayoutParams(-1,0,1));

        back.setOnClickListener(v->{if(web.canGoBack())web.goBack();});
        forward.setOnClickListener(v->{if(web.canGoForward())web.goForward();});
        reload.setOnClickListener(v->web.reload());
        blurButton.setOnClickListener(v->{blurEnabled=!blurEnabled;blurButton.setText(blurEnabled?"CSS BLUR: ON":"CSS BLUR: OFF");if(blurEnabled)applyBlur();else web.reload();});
        setContentView(root);
        web.loadUrl("https://www.google.com");
    }

    private Button button(String text){
        Button b=new Button(this);b.setText(text);b.setTextColor(Color.WHITE);b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(48,48,60)));return b;
    }
    private void loadAddress(){
        String value=address.getText().toString().trim();if(value.isEmpty())return;
        if(!value.matches("^[a-zA-Z][a-zA-Z0-9+.-]*://.*")){
            value=(value.contains(".")&&!value.contains(" "))?"https://"+value:"https://www.google.com/search?q="+android.net.Uri.encode(value);
        }
        web.loadUrl(value);
    }
    private void applyBlur(){web.evaluateJavascript(script,null);}
    @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else super.onBackPressed();}
    @Override protected void onDestroy(){if(web!=null){web.stopLoading();web.destroy();}super.onDestroy();}
}
