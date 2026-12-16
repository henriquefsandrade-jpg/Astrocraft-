package com.astrocraft.jogo;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.widget.Toast;

import java.io.OutputStream;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.webkit.WebViewAssetLoader;

// O Astrocraft roda dentro de uma WebView em tela cheia. Os arquivos do jogo ficam em app/src/main/assets
// e são servidos por um endereço https local, para o salvamento (localStorage/IndexedDB) funcionar direito.
public class MainActivity extends Activity {
    private static final String START_URL = "https://appassets.androidplatform.net/assets/index.html";
    private static final int PEDIDO_ABRIR = 1;
    private static final int PEDIDO_SALVAR = 2;
    private WebView web;
    // seletor de arquivo aberto pelo jogo (importar skin, mundo, música)
    private ValueCallback<Uri[]> escolhaPendente;
    // arquivo exportado pelo jogo esperando o jogador escolher onde salvar
    private byte[] salvarPendente;

    // o jogo baixa arquivos (exportar mundo) com links blob:, que a WebView não baixa sozinha.
    // Este script pega o clique nesses links, lê o arquivo e entrega para o app salvar.
    private static final String JS_DOWNLOADS =
            "(function(){if(window.__astroDl)return;window.__astroDl=1;"
            + "document.addEventListener('click',function(e){var a=e.target&&e.target.closest?e.target.closest('a[download]'):null;"
            + "if(!a||!/^(blob|data):/.test(a.href))return;e.preventDefault();e.stopPropagation();"
            + "fetch(a.href).then(function(r){return r.blob();}).then(function(b){var fr=new FileReader();"
            + "fr.onload=function(){var d=String(fr.result);AstroApp.salvar(a.download||'arquivo',b.type||'application/octet-stream',d.slice(d.indexOf(',')+1));};"
            + "fr.readAsDataURL(b);});},true);})()";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        web = new WebView(this);
        web.setBackgroundColor(0xff000000);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);

        web.addJavascriptInterface(new Ponte(), "AstroApp");
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (escolhaPendente != null) escolhaPendente.onReceiveValue(null);
                escolhaPendente = callback;
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                if (params.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE) i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                try {
                    startActivityForResult(Intent.createChooser(i, "Escolher arquivo"), PEDIDO_ABRIR);
                } catch (Exception e) {
                    escolhaPendente = null;
                    callback.onReceiveValue(null);
                    return false;
                }
                return true;
            }
        });
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return loader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                view.evaluateJavascript(JS_DOWNLOADS, null);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                if ("appassets.androidplatform.net".equals(u.getHost())) return false;
                // links de fora abrem no navegador do celular
                try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception ignored) { }
                return true;
            }
        });

        if (savedInstanceState != null) web.restoreState(savedInstanceState);
        else web.loadUrl(START_URL);
        telaCheia();
    }

    private void telaCheia() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) telaCheia();
    }

    // o botão voltar do celular funciona como a tecla Esc do jogo (pausa / fecha menus)
    @Override
    public void onBackPressed() {
        web.evaluateJavascript(
                "(function(){var o={key:'Escape',code:'Escape',keyCode:27,which:27,bubbles:true};"
                        + "document.dispatchEvent(new KeyboardEvent('keydown',o));"
                        + "document.dispatchEvent(new KeyboardEvent('keyup',o));})()", null);
    }

    @Override
    protected void onPause() {
        super.onPause();
        web.onPause();
        web.pauseTimers();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
        web.resumeTimers();
        telaCheia();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    protected void onDestroy() {
        if (web != null) web.destroy();
        super.onDestroy();
    }

    // o jogo pede para salvar um arquivo: abre o "Salvar como" do Android
    private class Ponte {
        @JavascriptInterface
        public void salvar(final String nome, final String tipo, final String base64) {
            runOnUiThread(() -> {
                try {
                    salvarPendente = Base64.decode(base64, Base64.DEFAULT);
                    Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                    i.addCategory(Intent.CATEGORY_OPENABLE);
                    i.setType(tipo == null || tipo.isEmpty() ? "application/octet-stream" : tipo);
                    i.putExtra(Intent.EXTRA_TITLE, nome);
                    startActivityForResult(i, PEDIDO_SALVAR);
                } catch (Exception e) {
                    salvarPendente = null;
                    Toast.makeText(MainActivity.this, "Não deu para salvar o arquivo", Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override
    protected void onActivityResult(int pedido, int resultado, Intent dados) {
        super.onActivityResult(pedido, resultado, dados);
        if (pedido == PEDIDO_ABRIR) {
            if (escolhaPendente == null) return;
            Uri[] escolhidos = null;
            if (resultado == RESULT_OK && dados != null) {
                if (dados.getClipData() != null) {
                    int n = dados.getClipData().getItemCount();
                    escolhidos = new Uri[n];
                    for (int k = 0; k < n; k++) escolhidos[k] = dados.getClipData().getItemAt(k).getUri();
                } else if (dados.getData() != null) {
                    escolhidos = new Uri[]{dados.getData()};
                }
            }
            escolhaPendente.onReceiveValue(escolhidos);
            escolhaPendente = null;
        } else if (pedido == PEDIDO_SALVAR) {
            byte[] bytes = salvarPendente;
            salvarPendente = null;
            if (resultado != RESULT_OK || dados == null || dados.getData() == null || bytes == null) return;
            try (OutputStream out = getContentResolver().openOutputStream(dados.getData())) {
                out.write(bytes);
                Toast.makeText(this, "Arquivo salvo", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Não deu para salvar o arquivo", Toast.LENGTH_LONG).show();
            }
        }
    }
}
