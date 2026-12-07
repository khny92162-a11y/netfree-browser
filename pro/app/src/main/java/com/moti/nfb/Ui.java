package com.moti.nfb;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;

/** Builds the screen in code: one slim bar on top, the page below. */
final class Ui {
	static void build(final MainActivity a) {
		if (android.os.Build.VERSION.SDK_INT < 21) android.webkit.CookieSyncManager.createInstance(a);
		int d = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1, a.getResources().getDisplayMetrics());
		a.root = new FrameLayout(a);
		LinearLayout col = new LinearLayout(a);
		col.setOrientation(LinearLayout.VERTICAL);
		LinearLayout top = new LinearLayout(a);
		top.setGravity(Gravity.CENTER_VERTICAL);
		top.setPadding(4 * d, 4 * d, 4 * d, 4 * d);
		top.setBackgroundColor(Color.rgb(245, 246, 248));

		ImageButton back = btn(a, android.R.drawable.ic_media_rew, d);
		back.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { if (a.web.canGoBack()) a.web.goBack(); } });
		a.bar = new EditText(a);
		a.bar.setSingleLine(true);
		a.bar.setHint(R.string.hint);
		a.bar.setTextSize(15);
		a.bar.setSelectAllOnFocus(true);
		a.bar.setInputType(InputType.TYPE_TEXT_VARIATION_URI | InputType.TYPE_CLASS_TEXT);
		a.bar.setImeOptions(EditorInfo.IME_ACTION_GO);
		a.bar.setPadding(12 * d, 8 * d, 12 * d, 8 * d);
		GradientDrawable g = new GradientDrawable();
		g.setColor(Color.WHITE);
		g.setCornerRadius(20 * d);
		g.setStroke(d, Color.rgb(210, 214, 220));
		a.bar.setBackgroundDrawable(g);
		ImageButton menu = btn(a, android.R.drawable.ic_menu_more, d);
		menu.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { Menu.show(a, v); } });
		top.addView(back);
		top.addView(a.bar, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
		top.addView(menu);

		a.prog = new ProgressBar(a, null, android.R.attr.progressBarStyleHorizontal);
		a.prog.setMax(100);
		a.web = new WebView(a);
		col.addView(top);
		col.addView(a.prog, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 3 * d));
		col.addView(a.web, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
		a.root.addView(col);
		a.setContentView(a.root);
	}

	private static ImageButton btn(MainActivity a, int icon, int d) {
		ImageButton b = new ImageButton(a);
		b.setImageResource(icon);
		b.setBackgroundColor(Color.TRANSPARENT);
		b.setColorFilter(Color.rgb(60, 64, 72));
		b.setPadding(10 * d, 8 * d, 10 * d, 8 * d);
		return b;
	}
}
