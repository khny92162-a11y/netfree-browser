package com.moti.nfbrowser;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.http.SslError;
import android.view.View;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

final class Clients {
	static void attach(Activity act, WebView web, EditText address, ProgressBar progress, TextView status) {
		web.setWebViewClient(new WebViewClient() {
			@Override
			public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
				String scheme = req.getUrl().getScheme();
				if ("http".equals(scheme) || "https".equals(scheme)) return false;
				try { act.startActivity(new Intent(Intent.ACTION_VIEW, req.getUrl())); } catch (Exception ignored) { }
				return true;
			}

			@Override
			public void onPageStarted(WebView view, String url, Bitmap favicon) {
				address.setText(url);
			}

			@Override
			public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
				// Never bypass: an untrusted certificate is refused, exactly like a normal browser.
				handler.cancel();
				status.setTextColor(Color.rgb(180, 0, 0));
				status.setText("החיבור המאובטח נדחה (תעודה לא מאושרת). אם זה בנטפרי, בדוק שתעודת נטפרי מותקנת.");
			}
		});
		web.setWebChromeClient(new WebChromeClient() {
			@Override
			public void onProgressChanged(WebView view, int p) {
				progress.setProgress(p);
				progress.setVisibility(p >= 100 ? View.INVISIBLE : View.VISIBLE);
			}
		});
	}
}
