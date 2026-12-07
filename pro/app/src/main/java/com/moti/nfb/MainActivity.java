package com.moti.nfb;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

public class MainActivity extends Activity {
	static final String HOME = "file:///android_asset/home.html";
	static final String SEARCH = "https://duckduckgo.com/html/?q=";
	WebView web;
	EditText bar;
	ProgressBar prog;
	FrameLayout root;
	View full;
	WebChromeClient.CustomViewCallback fullCb;
	ValueCallback<Uri[]> many;
	ValueCallback<Uri> one;
	boolean desktop;
	String mobileUa;

	@Override protected void onCreate(Bundle b) {
		super.onCreate(b);
		Ui.build(this);
		WebSettings s = web.getSettings();
		s.setJavaScriptEnabled(true);
		s.setDomStorageEnabled(true);
		s.setDatabaseEnabled(true);
		s.setLoadWithOverviewMode(true);
		s.setUseWideViewPort(true);
		s.setBuiltInZoomControls(true);
		s.setDisplayZoomControls(false);
		s.setSupportZoom(true);
		s.setMediaPlaybackRequiresUserGesture(false);
		s.setCacheMode(WebSettings.LOAD_DEFAULT);
		mobileUa = s.getUserAgentString();
		if (Build.VERSION.SDK_INT >= 21) {
			s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
			CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);
		}
		CookieManager.getInstance().setAcceptCookie(true);
		web.setWebViewClient(new Web(this));
		web.setWebChromeClient(new Chrome(this));
		web.setDownloadListener(new Dl(this));
		bar.setOnEditorActionListener(new TextView.OnEditorActionListener() {
			public boolean onEditorAction(TextView v, int id, KeyEvent e) { go(bar.getText().toString()); return true; }
		});
		if (b != null) web.restoreState(b);
		else open(getIntent());
		if (web.getUrl() == null) web.loadUrl(HOME);
	}

	void open(Intent i) {
		Uri u = i == null ? null : i.getData();
		if (u != null) web.loadUrl(u.toString());
	}

	@Override protected void onNewIntent(Intent i) { super.onNewIntent(i); open(i); }
	@Override protected void onSaveInstanceState(Bundle b) { super.onSaveInstanceState(b); web.saveState(b); }
	@Override protected void onPause() { super.onPause(); web.onPause(); CookieSync.flush(); }
	@Override protected void onResume() { super.onResume(); web.onResume(); }

	void go(String t) {
		t = t.trim();
		if (t.length() == 0) return;
		String url;
		if (t.matches("^[a-zA-Z][a-zA-Z0-9+.-]*://.*")) url = t;
		else if (!t.contains(" ") && t.contains(".")) url = "https://" + t;
		else url = SEARCH + Uri.encode(t);
		web.loadUrl(url);
		web.requestFocus();
		((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(bar.getWindowToken(), 0);
	}

	void onUrl(String u) { if (!bar.hasFocus()) bar.setText(u == null || u.startsWith("file:") ? "" : u); }

	void onProgress(int p) {
		prog.setProgress(p);
		prog.setVisibility(p >= 100 ? View.GONE : View.VISIBLE);
	}

	void setDesktop(boolean on) {
		desktop = on;
		web.getSettings().setUserAgentString(on ? mobileUa.replace("Mobile", "").replaceAll("\\(Linux;[^)]*\\)", "(X11; Linux x86_64)") : mobileUa);
		web.reload();
	}

	void showFull(View v, WebChromeClient.CustomViewCallback cb) {
		if (full != null) { cb.onCustomViewHidden(); return; }
		full = v;
		fullCb = cb;
		v.setBackgroundColor(Color.BLACK);
		root.addView(v, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
		getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
	}

	void hideFull() {
		if (full == null) return;
		root.removeView(full);
		full = null;
		getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
		if (fullCb != null) fullCb.onCustomViewHidden();
		fullCb = null;
	}

	void pickMany(ValueCallback<Uri[]> cb) {
		if (many != null) many.onReceiveValue(null);
		many = cb;
		startActivityForResult(Chrome.picker(), 7);
	}

	void pickOne(ValueCallback<Uri> cb) {
		if (one != null) one.onReceiveValue(null);
		one = cb;
		startActivityForResult(Chrome.picker(), 7);
	}

	@Override protected void onActivityResult(int req, int res, Intent d) {
		Uri u = res == RESULT_OK && d != null ? d.getData() : null;
		if (many != null) { many.onReceiveValue(u == null ? null : new Uri[] { u }); many = null; }
		if (one != null) { one.onReceiveValue(u); one = null; }
	}

	@Override public void onBackPressed() {
		if (full != null) hideFull();
		else if (web.canGoBack()) web.goBack();
		else super.onBackPressed();
	}
}
