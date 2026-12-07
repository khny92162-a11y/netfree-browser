package com.moti.nfb;

import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebView;

final class Chrome extends WebChromeClient {
	private final MainActivity a;
	Chrome(MainActivity a) { this.a = a; }

	@Override public void onProgressChanged(WebView v, int p) { a.onProgress(p); }
	@Override public void onShowCustomView(View view, CustomViewCallback cb) { a.showFull(view, cb); }
	@Override public void onHideCustomView() { a.hideFull(); }

	@Override public boolean onShowFileChooser(WebView w, ValueCallback<Uri[]> cb, FileChooserParams p) {
		a.pickMany(cb);
		return true;
	}

	/** Android 4.1 to 4.3 (hidden API, called by reflection). */
	public void openFileChooser(ValueCallback<Uri> cb, String type, String capture) { a.pickOne(cb); }
	public void openFileChooser(ValueCallback<Uri> cb, String type) { a.pickOne(cb); }

	static Intent picker() {
		Intent i = new Intent(Intent.ACTION_GET_CONTENT);
		i.addCategory(Intent.CATEGORY_OPENABLE);
		i.setType("*/*");
		return Intent.createChooser(i, null);
	}
}
