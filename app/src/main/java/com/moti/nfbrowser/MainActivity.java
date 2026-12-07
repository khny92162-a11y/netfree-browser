package com.moti.nfbrowser;

import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

public class MainActivity extends Activity {
	private static final String HOME = "https://www.google.com";

	private WebView web;
	private EditText address;
	private ProgressBar progress;
	private TextView status;

	@Override
	protected void onCreate(Bundle saved) {
		super.onCreate(saved);
		setContentView(buildUi());
		setupWebView();
		status.setText(CertCheck.status(status));

		Uri data = getIntent() != null ? getIntent().getData() : null;
		if (saved != null) web.restoreState(saved);
		else open(data != null ? data.toString() : HOME);
	}

	private View buildUi() {
		LinearLayout root = new LinearLayout(this);
		root.setOrientation(LinearLayout.VERTICAL);

		LinearLayout bar = new LinearLayout(this);
		bar.setOrientation(LinearLayout.HORIZONTAL);
		bar.setGravity(Gravity.CENTER_VERTICAL);
		bar.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);

		Button back = smallButton("‹");
		back.setOnClickListener(v -> { if (web.canGoBack()) web.goBack(); });
		Button fwd = smallButton("›");
		fwd.setOnClickListener(v -> { if (web.canGoForward()) web.goForward(); });
		Button reload = smallButton("⟳");
		reload.setOnClickListener(v -> web.reload());

		address = new EditText(this);
		address.setSingleLine(true);
		address.setHint("כתובת או חיפוש");
		address.setImeOptions(EditorInfo.IME_ACTION_GO);
		address.setSelectAllOnFocus(true);
		address.setOnEditorActionListener((v, id, ev) -> {
			boolean enter = ev != null && ev.getKeyCode() == KeyEvent.KEYCODE_ENTER && ev.getAction() == KeyEvent.ACTION_DOWN;
			if (id == EditorInfo.IME_ACTION_GO || enter) { open(address.getText().toString()); web.requestFocus(); return true; }
			return false;
		});

		bar.addView(back);
		bar.addView(fwd);
		bar.addView(address, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
		bar.addView(reload);

		progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
		progress.setMax(100);

		status = new TextView(this);
		status.setPadding(16, 4, 16, 4);
		status.setTextSize(12);

		web = new WebView(this);

		root.addView(bar);
		root.addView(progress, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 8));
		root.addView(status);
		root.addView(web, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
		return root;
	}

	private Button smallButton(String text) {
		Button b = new Button(this);
		b.setText(text);
		b.setTextSize(18);
		b.setMinWidth(0);
		b.setMinimumWidth(0);
		b.setPadding(24, 0, 24, 0);
		return b;
	}

	private void setupWebView() {
		WebSettings s = web.getSettings();
		s.setJavaScriptEnabled(true);
		s.setDomStorageEnabled(true);
		s.setLoadWithOverviewMode(true);
		s.setUseWideViewPort(true);
		s.setBuiltInZoomControls(true);
		s.setDisplayZoomControls(false);
		s.setMediaPlaybackRequiresUserGesture(false);

		Clients.attach(this, web, address, progress, status);
	}

	private void open(String input) {
		String q = input.trim();
		if (q.isEmpty()) return;
		String url;
		if (q.startsWith("http://") || q.startsWith("https://")) url = q;
		else if (!q.contains(" ") && q.contains(".")) url = "https://" + q;
		else url = "https://www.google.com/search?q=" + Uri.encode(q);
		web.loadUrl(url);
	}

	@Override
	public void onBackPressed() {
		if (web.canGoBack()) web.goBack();
		else super.onBackPressed();
	}

	@Override
	protected void onSaveInstanceState(Bundle out) {
		super.onSaveInstanceState(out);
		web.saveState(out);
	}
}
