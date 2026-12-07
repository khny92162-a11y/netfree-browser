package com.moti.nfb;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.net.http.SslError;
import android.webkit.SslErrorHandler;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.Map;

final class Web extends WebViewClient {
	private final MainActivity a;
	private final Map<String, X509Certificate> okd = new HashMap<String, X509Certificate>();
	Web(MainActivity a) { this.a = a; }

	@Override public boolean shouldOverrideUrlLoading(WebView v, String url) {
		if (url.startsWith("http:") || url.startsWith("https:") || url.startsWith("about:") || url.startsWith("data:") || url.startsWith("blob:")) return false;
		try {
			Intent i = url.startsWith("intent:") ? Intent.parseUri(url, Intent.URI_INTENT_SCHEME) : new Intent(Intent.ACTION_VIEW, Uri.parse(url));
			i.addCategory(Intent.CATEGORY_BROWSABLE);
			i.setComponent(null);
			a.startActivity(i);
		} catch (Exception e) { }
		return true;
	}

	@Override public void onPageStarted(WebView v, String url, Bitmap icon) { a.onUrl(url); }
	@Override public void onPageFinished(WebView v, String url) { a.onUrl(url); }

	/** No blind proceed: only if NetFree's bundled public CA really signed this site's cert. */
	@Override public void onReceivedSslError(final WebView v, final SslErrorHandler h, SslError err) {
		final String host = Uri.parse(err.getUrl()).getHost();
		final X509Certificate leaf = Trust.leaf(err.getCertificate());
		if (leaf != null && leaf.equals(okd.get(host))) { h.proceed(); return; }
		new Thread(new Runnable() { public void run() {
			final boolean ok = Trust.ok(a, host, leaf);
			a.runOnUiThread(new Runnable() { public void run() {
				if (ok) { okd.put(host, leaf); h.proceed(); }
				else { h.cancel(); Toast.makeText(a, R.string.ssl_bad, Toast.LENGTH_LONG).show(); }
			} });
		} }).start();
	}
}
