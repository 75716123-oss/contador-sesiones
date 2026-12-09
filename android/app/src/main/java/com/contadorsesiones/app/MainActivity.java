package com.contadorsesiones.app;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.util.Base64;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.Locale;

public class MainActivity extends Activity {
    private WebView web;
    private byte[] pending;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private static final int REQ_SAVE = 1001;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.parseColor("#0A0A0A"));
        getWindow().setNavigationBarColor(Color.parseColor("#0A0A0A"));
        tts = new TextToSpeech(this, new TextToSpeech.OnInitListener() {
            public void onInit(int status) {
                if (status == TextToSpeech.SUCCESS) {
                    int r = tts.setLanguage(new Locale("es", "PE"));
                    if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                        tts.setLanguage(new Locale("es"));
                    }
                    ttsReady = true;
                }
            }
        });
        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#0A0A0A"));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setTextZoom(100);
        web.addJavascriptInterface(new Bridge(), "AndroidBridge");
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, String url) {
                if (url.startsWith("file:")) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception e) { }
                return true;
            }
        });
        setContentView(web);
        if (state == null) {
            web.loadUrl("file:///android_asset/index.html");
        } else {
            web.restoreState(state);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }

    private File writeShared(String name, String base64) throws Exception {
        byte[] data = Base64.decode(base64, Base64.DEFAULT);
        File dir = new File(getCacheDir(), "shared");
        dir.mkdirs();
        File[] old = dir.listFiles();
        if (old != null) { for (int n = 0; n < old.length; n++) { old[n].delete(); } }
        String safe = name.replaceAll("[^A-Za-z0-9._-]", "_");
        File f = new File(dir, safe);
        FileOutputStream fo = new FileOutputStream(f);
        fo.write(data);
        fo.close();
        return f;
    }

    private void sendShare(Uri uri, String type, String text) {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType(type);
        i.putExtra(Intent.EXTRA_STREAM, uri);
        if (text != null && text.length() > 0) i.putExtra(Intent.EXTRA_TEXT, text);
        i.setClipData(ClipData.newRawUri("", uri));
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        String[] pk = {"com.whatsapp", "com.whatsapp.w4b"};
        for (int k = 0; k < pk.length; k++) {
            try {
                Intent w = new Intent(i);
                w.setPackage(pk[k]);
                startActivity(w);
                return;
            } catch (ActivityNotFoundException e) { }
        }
        startActivity(Intent.createChooser(i, "Compartir"));
    }

    public class Bridge {
        @JavascriptInterface
        public void speak(final String text) {
            runOnUiThread(new Runnable() {
                public void run() {
                    if (!ttsReady) { Toast.makeText(MainActivity.this, "La voz a\u00fan no est\u00e1 lista", Toast.LENGTH_SHORT).show(); return; }
                    tts.stop();
                    tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "informe");
                }
            });
        }

        @JavascriptInterface
        public void stopSpeak() {
            runOnUiThread(new Runnable() {
                public void run() { if (tts != null) tts.stop(); }
            });
        }

        @JavascriptInterface
        public void keepAwake(final boolean on) {
            runOnUiThread(new Runnable() {
                public void run() {
                    if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            });
        }

        @JavascriptInterface
        public void share(final String name, final String mime, String base64, final String text) {
            try {
                File f = writeShared(name, base64);
                final Uri uri = Uri.parse("content://" + getPackageName() + ".share/" + f.getName());
                final String type = mime;
                runOnUiThread(new Runnable() {
                    public void run() { sendShare(uri, type, text); }
                });
            } catch (Exception e) {
                runOnUiThread(new Runnable() {
                    public void run() { Toast.makeText(MainActivity.this, "No se pudo compartir", Toast.LENGTH_LONG).show(); }
                });
            }
        }

        @JavascriptInterface
        public void copyImage(final String name, String base64) {
            try {
                File f = writeShared(name, base64);
                final Uri uri = Uri.parse("content://" + getPackageName() + ".share/" + f.getName());
                runOnUiThread(new Runnable() {
                    public void run() {
                        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        cm.setPrimaryClip(ClipData.newUri(getContentResolver(), "Imagen", uri));
                        Toast.makeText(MainActivity.this, "Imagen copiada \u2713", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(new Runnable() {
                    public void run() { Toast.makeText(MainActivity.this, "No se pudo copiar", Toast.LENGTH_LONG).show(); }
                });
            }
        }

        @JavascriptInterface
        public void save(final String name, final String mime, String base64) {
            try { pending = Base64.decode(base64, Base64.DEFAULT); } catch (Exception e) { pending = null; }
            final String fname = name, type = mime;
            runOnUiThread(new Runnable() {
                public void run() {
                    Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType(type);
                    i.putExtra(Intent.EXTRA_TITLE, fname);
                    startActivityForResult(i, REQ_SAVE);
                }
            });
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req != REQ_SAVE) return;
        if (res == RESULT_OK && data != null && data.getData() != null && pending != null) {
            try {
                OutputStream os = getContentResolver().openOutputStream(data.getData());
                os.write(pending);
                os.close();
                Toast.makeText(this, "Guardado \u2713", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "No se pudo guardar", Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, "No se guard\u00f3", Toast.LENGTH_SHORT).show();
        }
        pending = null;
    }
}
