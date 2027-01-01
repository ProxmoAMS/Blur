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
    private Button cleanerButton;
    private boolean blurEnabled = false;
    private boolean cleanerEnabled = false;

    private final String blurScript =
        "(function(){"
      + "let s=document.getElementById('brm-blur-style');"
      + "if(!s){s=document.createElement('style');s.id='brm-blur-style';document.documentElement.appendChild(s);}"
      + "s.textContent='*{filter:none!important;backdrop-filter:none!important;-webkit-backdrop-filter:none!important}';"
      + "})();";

    private final String cleanerScript =
        "(function(){"
      + "if(window.__brmCleaner){return;}"
      + "window.__brmCleaner={};"
      + "const blocked=/captcha|recaptcha|hcaptcha|login|log-in|sign.?in|auth|checkout|payment|paywall|age.?verif|two.?factor|2fa/i;"
      + "const meta=e=>[(e.id||''),(e.className&&typeof e.className==='string'?e.className:''),(e.getAttribute('role')||''),(e.getAttribute('aria-label')||'')].join(' ');"
      + "const scan=()=>{"
      + "const vw=Math.max(document.documentElement.clientWidth,window.innerWidth||0),vh=Math.max(document.documentElement.clientHeight,window.innerHeight||0);"
      + "document.querySelectorAll('body *').forEach(e=>{"
      + "if(e.tagName==='HTML'||e.tagName==='BODY'||e.tagName==='IFRAME'||e.closest('[data-brm-cleaned]'))return;"
      + "if(blocked.test(meta(e)))return;"
      + "const cs=getComputedStyle(e),p=cs.position;"
      + "if(p!=='fixed'&&p!=='sticky')return;"
      + "const r=e.getBoundingClientRect(),area=Math.max(0,r.width)*Math.max(0,r.height),screen=vw*vh;"
      + "if(!r.width||!r.height||area>screen*.42)return;"
      + "const nearEdge=r.top<vh*.22||r.bottom>vh*.78||r.left<vw*.08||r.right>vw*.92;"
      + "const centered=r.width>vw*.35&&r.height>vh*.12&&r.top>vh*.12&&r.bottom<vh*.9;"
      + "const dialog=e.getAttribute('role')==='dialog'||e.getAttribute('aria-modal')==='true';"
      + "if((nearEdge&&area<screen*.30)||(centered&&dialog)){"
      + "e.setAttribute('data-brm-cleaned','1');e.style.setProperty('display','none','important');"
      + "}"
      + "});};"
      + "window.__brmCleaner.scan=scan;scan();"
      + "window.__brmCleaner.observer=new MutationObserver(()=>{if(!window.__brmCleaner.pending){window.__brmCleaner.pending=true;requestAnimationFrame(()=>{window.__brmCleaner.pending=false;scan();});}});"
      + "window.__brmCleaner.observer.observe(document.documentElement,{childList:true,subtree:true,attributes:true,attributeFilter:['class','style','role','aria-label']});"
      + "})();";

    private final String stopCleanerScript =
        "(function(){"
      + "if(window.__brmCleaner&&window.__brmCleaner.observer)window.__brmCleaner.observer.disconnect();"
      + "document.querySelectorAll('[data-brm-cleaned]').forEach(e=>{e.style.removeProperty('display');e.removeAttribute('data-brm-cleaned');});"
      + "delete window.__brmCleaner;"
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
        controls.setPadding(4,0,4,4);
        Button back=button("‹"), forward=button("›"), reload=button("⟳");
        blurButton=button("BLUR OFF");
        cleanerButton=button("CLEAN OFF");
        controls.addView(back,new LinearLayout.LayoutParams(0,-2,1));
        controls.addView(forward,new LinearLayout.LayoutParams(0,-2,1));
        controls.addView(reload,new LinearLayout.LayoutParams(0,-2,1));
        controls.addView(blurButton,new LinearLayout.LayoutParams(0,-2,1.3f));
        controls.addView(cleanerButton,new LinearLayout.LayoutParams(0,-2,1.3f));
        root.addView(controls);

        web = new WebView(this);
        WebSettings ws=web.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setLoadsImagesAutomatically(true);
        web.setWebViewClient(new WebViewClient(){
            @Override public void onPageFinished(WebView view,String url){
                address.setText(url);
                if(blurEnabled)applyBlur();
                if(cleanerEnabled)applyCleaner();
            }
        });
        web.setWebChromeClient(new WebChromeClient());
        root.addView(web,new LinearLayout.LayoutParams(-1,0,1));

        back.setOnClickListener(v->{if(web.canGoBack())web.goBack();});
        forward.setOnClickListener(v->{if(web.canGoForward())web.goForward();});
        reload.setOnClickListener(v->web.reload());
        blurButton.setOnClickListener(v->{
            blurEnabled=!blurEnabled;
            blurButton.setText(blurEnabled?"BLUR ON":"BLUR OFF");
            if(blurEnabled)applyBlur();else web.evaluateJavascript("document.getElementById('brm-blur-style')?.remove();",null);
        });
        cleanerButton.setOnClickListener(v->{
            cleanerEnabled=!cleanerEnabled;
            cleanerButton.setText(cleanerEnabled?"CLEAN ON":"CLEAN OFF");
            if(cleanerEnabled)applyCleaner();else web.evaluateJavascript(stopCleanerScript,null);
        });
        setContentView(root);
        web.loadUrl("https://www.google.com");
    }

    private Button button(String text){
        Button b=new Button(this);b.setText(text);b.setTextColor(Color.WHITE);b.setTextSize(11);b.setAllCaps(false);
        b.setMinWidth(0);b.setPadding(2,4,2,4);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(48,48,60)));return b;
    }
    private void loadAddress(){
        String value=address.getText().toString().trim();if(value.isEmpty())return;
        if(!value.matches("^[a-zA-Z][a-zA-Z0-9+.-]*://.*")){
            value=(value.contains(".")&&!value.contains(" "))?"https://"+value:"https://www.google.com/search?q="+android.net.Uri.encode(value);
        }
        web.loadUrl(value);
    }
    private void applyBlur(){web.evaluateJavascript(blurScript,null);}
    private void applyCleaner(){web.evaluateJavascript(cleanerScript,null);}
    @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else super.onBackPressed();}
    @Override protected void onDestroy(){if(web!=null){web.stopLoading();web.destroy();}super.onDestroy();}
}