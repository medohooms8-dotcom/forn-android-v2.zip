package com.forn.cards;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
import android.widget.Toast;
import java.io.OutputStream;

public class MainActivity extends Activity {
    private String data;
    private ValueCallback<Uri[]> picker;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) data = state.getString("data");
        WebView web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.addJavascriptInterface(this, "Android");
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (picker != null) picker.onReceiveValue(null);
                picker = cb;
                startActivityForResult(p.createIntent(), 2);
                return true;
            }
        });
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("data", data);
    }

    @JavascriptInterface
    public void backup(String json) {
        data = json;
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
            .setType("application/json").putExtra(Intent.EXTRA_TITLE, "forn-backup-" + System.currentTimeMillis() + ".json");
        startActivityForResult(i, 1);
    }

    @Override
    protected void onActivityResult(int code, int result, Intent i) {
        if (code == 2 && picker != null) {
            picker.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result, i));
            picker = null;
        }
        if (code == 1 && result == RESULT_OK && i != null && data != null) {
            try (OutputStream out = getContentResolver().openOutputStream(i.getData())) {
                out.write(data.getBytes("UTF-8"));
                Toast.makeText(this, "اتحفظت النسخة", Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "النسخة ما اتحفظتش", Toast.LENGTH_LONG).show();
            }
        }
    }
}
