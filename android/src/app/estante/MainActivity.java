package app.estante;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.ValueCallback;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;

public class MainActivity extends Activity {

    private static final String ORIGIN = "https://estante.local/";
    private static final int REQ_EPUB = 41;
    private WebView web;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("estante", Context.MODE_PRIVATE);

        // pinta a janela com o último tema para não piscar creme no modo OLED
        String bg = prefs.getString("bg", "#FFF6EC");
        boolean light = prefs.getBoolean("light", true);
        getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor(bg)));

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor(bg));
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.setVerticalScrollBarEnabled(false);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setSupportZoom(false);
        s.setTextZoom(100);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest req) {
                Uri uri = req.getUrl();
                if (uri == null || !"estante.local".equals(uri.getHost())) return null;
                String path = uri.getPath();
                if (path == null || path.equals("/")) path = "/index.html";
                String name = path.substring(1);
                if (name.contains("..")) return null;
                try {
                    InputStream is = getAssets().open(name);
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Cache-Control", "no-store");
                    return new WebResourceResponse(mimeOf(name), "utf-8", 200, "OK", headers, is);
                } catch (IOException e) {
                    return null;
                }
            }
        });

        web.addJavascriptInterface(new Bridge(), "Android");
        setContentView(web);
        web.loadUrl(ORIGIN + "index.html");
        applyBars(bg, light, false);
    }

    private static String mimeOf(String name) {
        if (name.endsWith(".css")) return "text/css";
        if (name.endsWith(".js")) return "application/javascript";
        if (name.endsWith(".woff2")) return "font/woff2";
        if (name.endsWith(".png")) return "image/png";
        if (name.endsWith(".svg")) return "image/svg+xml";
        return "text/html";
    }

    private void applyBars(final String hex, final boolean light, final boolean persist) {
        final int color = Color.parseColor(hex);
        runOnUiThread(new Runnable() {
            @Override public void run() {
                if (persist) prefs.edit().putString("bg", hex).putBoolean("light", light).apply();
                getWindow().setStatusBarColor(color);
                getWindow().setNavigationBarColor(color);
                View decor = getWindow().getDecorView();
                int flags = decor.getSystemUiVisibility();
                int lightBits = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                flags = light ? (flags | lightBits) : (flags & ~lightBits);
                decor.setSystemUiVisibility(flags);
            }
        });
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("(window.__back && window.__back()) ? '1' : '0'", new ValueCallback<String>() {
            @Override public void onReceiveValue(String value) {
                if (value == null || !value.contains("1")) finish();
            }
        });
    }

    /* ---------- importação de EPUB (armazenamento) ---------- */
    // SAF: o usuário escolhe o arquivo e o sistema concede acesso só a ele.
    // Nenhuma permissão ampla de armazenamento é necessária (e no Android 13+
    // READ_EXTERNAL_STORAGE nem daria acesso a EPUBs).
    private void pickEpub() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try {
            startActivityForResult(i, REQ_EPUB);
        } catch (Exception e) {
            toast("Nenhum seletor de arquivos disponível");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_EPUB || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        final Uri uri = data.getData();
        try {
            getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException ignored) { }
        web.evaluateJavascript("window.__onBusy(true)", null);
        new Thread(new Runnable() {
            @Override public void run() {
                String json = null;
                try {
                    json = Epub.parse(copyToCache(uri)).toString();
                } catch (Throwable t) {
                    json = null;
                }
                final String payload = json;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        web.evaluateJavascript("window.__onBusy(false)", null);
                        if (payload == null) {
                            web.evaluateJavascript("window.__onError('EPUB invalido, protegido ou sem capitulos')", null);
                        } else {
                            web.evaluateJavascript("window.__onBook(" + payload + ")", null);
                        }
                    }
                });
            }
        }).start();
    }

    private File copyToCache(Uri uri) throws IOException {
        File out = new File(getCacheDir(), "import.epub");
        InputStream is = getContentResolver().openInputStream(uri);
        if (is == null) throw new IOException("sem acesso ao arquivo");
        try {
            OutputStream os = new FileOutputStream(out);
            byte[] buf = new byte[16384];
            int n;
            while ((n = is.read(buf)) > 0) os.write(buf, 0, n);
            os.close();
        } finally {
            is.close();
        }
        return out;
    }

    /* ---------- rede: busca de livros e download de EPUB ---------- */
    // GET simples; com out != null grava os bytes, senao devolve o texto.
    private static String httpGet(String url, File out) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(25000);
        c.setRequestProperty("User-Agent", "Estante/0.3 (Android)");
        c.setInstanceFollowRedirects(true);
        int code = c.getResponseCode();
        if (code < 200 || code >= 300) { c.disconnect(); throw new IOException("HTTP " + code); }
        InputStream in = c.getInputStream();
        try {
            if (out == null) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[16384];
                int n;
                while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
                return new String(bos.toByteArray(), "UTF-8");
            }
            OutputStream os = new FileOutputStream(out);
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
            os.close();
            return null;
        } finally {
            in.close();
            c.disconnect();
        }
    }

    class Bridge {
        @JavascriptInterface
        public void bars(String hex, boolean light) {
            applyBars(hex, light, true);
        }

        @JavascriptInterface
        public void pick() {
            runOnUiThread(new Runnable() {
                @Override public void run() { pickEpub(); }
            });
        }

        @JavascriptInterface
        public void getJson(final String url) {
            new Thread(new Runnable() {
                @Override public void run() {
                    String payload = null;
                    try { payload = httpGet(url, null); } catch (Throwable ignored) { }
                    final String p = payload;
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            web.evaluateJavascript("window.__onJson(" + JSONObject.quote(p) + ")", null);
                        }
                    });
                }
            }).start();
        }

        @JavascriptInterface
        public void fetchEpub(final String url, final String id) {
            web.evaluateJavascript("window.__onBusy(true)", null);
            new Thread(new Runnable() {
                @Override public void run() {
                    String json = null;
                    try {
                        File f = new File(getCacheDir(), "download.epub");
                        httpGet(url, f);
                        JSONObject o = Epub.parse(f);
                        o.put("id", id);
                        o.put("source", "gutenberg");
                        o.put("public", true);
                        json = o.toString();
                    } catch (Throwable ignored) { }
                    final String p = json;
                    runOnUiThread(new Runnable() {
                        @Override public void run() {
                            web.evaluateJavascript("window.__onBusy(false)", null);
                            if (p == null) web.evaluateJavascript("window.__onError('Nao consegui baixar este livro')", null);
                            else web.evaluateJavascript("window.__onBook(" + p + ")", null);
                        }
                    });
                }
            }).start();
        }

        @JavascriptInterface
        public void openUrl(String url) {
            try {
                Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            } catch (Exception e) {
                toast("Sem app para abrir o link");
            }
        }

        @JavascriptInterface
        public void share(String text) {
            try {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain");
                i.putExtra(Intent.EXTRA_TEXT, text);
                startActivity(Intent.createChooser(i, "Compartilhar trecho"));
            } catch (Exception e) {
                toast("Não foi possível compartilhar");
            }
        }

        @JavascriptInterface
        public void copy(String text) {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("trecho", text));
        }
    }

    private void toast(final String msg) {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
