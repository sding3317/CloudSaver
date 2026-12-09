package io.github.sding3317.cloudsavertv;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.net.Uri;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.ViewGroup;
import android.webkit.*;
import android.widget.*;
import org.json.JSONObject;
import org.json.JSONTokener;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class MainActivity extends Activity {
    private WebView web;
    private TextView status;
    private String server="", origin="", script="";
    private boolean ready=false;
    private static final String PREF="cloudsaver_tv";
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(19,28,43));
        getWindow().setNavigationBarColor(Color.rgb(19,28,43));
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Color.rgb(19,28,43));
        LinearLayout bar=new LinearLayout(this);
        bar.setPadding(dp(12),dp(4),dp(12),dp(4));
        status=new TextView(this); status.setTextColor(Color.WHITE);status.setTextSize(18);
        status.setText("CloudSaver TV");
        bar.addView(status,new LinearLayout.LayoutParams(0,dp(48),1));
        Button reload=new Button(this);reload.setText("刷新");
        reload.setOnClickListener(v->{if(!server.isEmpty())web.reload();else settings();});bar.addView(reload);
        Button config=new Button(this);config.setText("服务设置");
        config.setOnClickListener(v->settings());bar.addView(config);
        root.addView(bar);
        web=new WebView(this);
        web.setFocusable(true);web.setFocusableInTouchMode(true);web.setBackgroundColor(Color.rgb(19,28,43));
        root.addView(web,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,0,1));
        setContentView(root);
        WebSettings w=web.getSettings();
        w.setJavaScriptEnabled(true);w.setDomStorageEnabled(true);
        w.setAllowFileAccess(false);w.setAllowContentAccess(false);
        w.setJavaScriptCanOpenWindowsAutomatically(false);w.setSupportMultipleWindows(false);
        w.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        w.setUseWideViewPort(true);w.setLoadWithOverviewMode(true);
        w.setTextZoom(110);
        if(android.os.Build.VERSION.SDK_INT>=26)w.setSafeBrowsingEnabled(true);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
        try(InputStream in=getAssets().open("tv.js");ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);
            script=new String(out.toByteArray(),StandardCharsets.UTF_8);
        }catch(Exception e){message("遥控适配文件读取失败");}
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest req){
                if(!req.isForMainFrame())return false;
                return block(req.getUrl().toString());
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view,String url){return block(url);}
            @Override public void onPageStarted(WebView v,String url,android.graphics.Bitmap icon){ready=false;status.setText("CloudSaver TV · 加载中");}
            @Override public void onPageFinished(WebView v,String url){
                if(sameOrigin(url)){v.evaluateJavascript(script,null);ready=true;status.setText("CloudSaver TV · 方向键 / OK / 菜单设置");v.requestFocus();}
            }
            @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError error){
                if(r.isForMainFrame()){ready=false;status.setText("连接失败，请检查服务地址和网络");}
            }
        });
        server=getSharedPreferences(PREF,MODE_PRIVATE).getString("server","");
        if(!server.isEmpty())open(server);else settings();
    }
    private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
    private void message(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private static boolean privateIp(String host){
        if(host==null)return false;
        if(host.equals("localhost"))return true;
        String[] a=host.split("\\.");
        if(a.length!=4)return false;
        try{
            int[] p=new int[4];for(int i=0;i<4;i++){p[i]=Integer.parseInt(a[i]);if(p[i]<0||p[i]>255)return false;}
            return p[0]==10||p[0]==127||(p[0]==192&&p[1]==168)||(p[0]==172&&p[1]>=16&&p[1]<=31);
        }catch(Exception e){return false;}
    }
    private static String getOrigin(String s)throws Exception{
        URI u=new URI(s);
        String scheme=u.getScheme()==null?"":u.getScheme().toLowerCase(Locale.ROOT);
        String host=u.getHost();if(host==null||u.getUserInfo()!=null||(!scheme.equals("https")&&!scheme.equals("http")))throw new Exception();
        if(scheme.equals("http")&&!privateIp(host))throw new Exception();
        int port=u.getPort();if(port>65535||port==0)throw new Exception();
        if((scheme.equals("https")&&port==443)||(scheme.equals("http")&&port==80))port=-1;
        return scheme+"://"+host.toLowerCase(Locale.ROOT)+(port==-1?"":":"+port);
    }
    private boolean sameOrigin(String url){try{return !origin.isEmpty()&&origin.equals(getOrigin(url));}catch(Exception e){return false;}}
    private boolean block(String url){if(sameOrigin(url))return false;message("已阻止跳转到非配置服务器");return true;}
    private void open(String s){
        try{
            String next=getOrigin(s);
            if(!origin.isEmpty()&&!next.equals(origin)){
                web.stopLoading();web.clearHistory();
            }
            server=s;origin=next;ready=false;
            getSharedPreferences(PREF,MODE_PRIVATE).edit().putString("server",server).apply();
            web.loadUrl(server);web.requestFocus();
        }catch(Exception e){message("请输入 HTTPS 地址，或可信局域网 IPv4 的 HTTP 地址");settings();}
    }
    private void settings(){
        EditText e=new EditText(this);e.setSingleLine(true);e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);
        e.setHint("http://192.168.1.100:8008");e.setText(server);
        new AlertDialog.Builder(this).setTitle("CloudSaver 服务地址")
            .setMessage("输入自己部署的 CloudSaver 地址。局域网 HTTP 不加密，外网请使用 HTTPS。不要在不可信服务中输入网盘凭据。")
            .setView(e).setNegativeButton("取消",null).setPositiveButton("连接",(d,w)->open(e.getText().toString().trim()))
            .setNeutralButton("清除登录数据",(d,w)->{
                CookieManager.getInstance().removeAllCookies(null);CookieManager.getInstance().flush();
                WebStorage.getInstance().deleteAllData();web.clearCache(true);web.clearHistory();
                message("已清除本机网页登录数据");if(!server.isEmpty())web.reload();
            }).show();
    }
    private void activate(){
        web.evaluateJavascript("JSON.stringify(window.__cloudSaverTV?window.__cloudSaverTV.activate():{})",result->{
            try{
                Object parsed=new JSONTokener(result).nextValue();
                if(!(parsed instanceof String))return;
                JSONObject info=new JSONObject((String)parsed);
                if(!"text".equals(info.optString("kind")))return;
                EditText input=new EditText(this);input.setSingleLine(true);
                input.setInputType(InputType.TYPE_CLASS_TEXT|(info.optBoolean("password")?InputType.TYPE_TEXT_VARIATION_PASSWORD:0));
                input.setText(info.optString("value"));input.setSelection(input.length());
                AlertDialog dialog=new AlertDialog.Builder(this).setTitle(info.optString("placeholder","输入内容")).setView(input)
                    .setNegativeButton("取消",null).setPositiveButton("确定",(d,w)->{
                        web.evaluateJavascript("window.__cloudSaverTV&&window.__cloudSaverTV.setText("+JSONObject.quote(input.getText().toString())+")",null);
                    }).create();
                dialog.setOnShowListener(d->{input.requestFocus();dialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);});
                dialog.show();
            }catch(Exception ignored){message("无法读取当前控件");}
        });
    }
    @Override public boolean dispatchKeyEvent(KeyEvent e){
        int key=e.getKeyCode();
        if(key==KeyEvent.KEYCODE_MENU){if(e.getAction()==KeyEvent.ACTION_DOWN&&e.getRepeatCount()==0)settings();return true;}
        if(ready&&web.hasFocus()){
            String dir=key==KeyEvent.KEYCODE_DPAD_LEFT?"left":key==KeyEvent.KEYCODE_DPAD_RIGHT?"right":key==KeyEvent.KEYCODE_DPAD_UP?"up":key==KeyEvent.KEYCODE_DPAD_DOWN?"down":null;
            if(dir!=null){if(e.getAction()==KeyEvent.ACTION_DOWN)web.evaluateJavascript("window.__cloudSaverTV&&window.__cloudSaverTV.move('"+dir+"')",null);return true;}
            if(key==KeyEvent.KEYCODE_DPAD_CENTER||key==KeyEvent.KEYCODE_ENTER||key==KeyEvent.KEYCODE_NUMPAD_ENTER){
                if(e.getAction()==KeyEvent.ACTION_DOWN&&e.getRepeatCount()==0)activate();return true;
            }
        }
        return super.dispatchKeyEvent(e);
    }
    @Override public void onBackPressed(){
        if(ready)web.evaluateJavascript("window.__cloudSaverTV&&window.__cloudSaverTV.back()",r->{if(!"true".equals(r))backOrSettings();});
        else backOrSettings();
    }
    private void backOrSettings(){
        if(web.canGoBack()){WebBackForwardList h=web.copyBackForwardList();int i=h.getCurrentIndex();if(i>0&&sameOrigin(h.getItemAtIndex(i-1).getUrl())){web.goBack();return;}}
        new AlertDialog.Builder(this).setTitle("CloudSaver TV").setItems(new String[]{"服务设置","刷新页面","退出"},(d,i)->{if(i==0)settings();else if(i==1)web.reload();else finish();}).setNegativeButton("取消",null).show();
    }
    @Override protected void onDestroy(){web.stopLoading();web.destroy();super.onDestroy();}
}
