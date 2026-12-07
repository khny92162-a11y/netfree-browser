package com.moti.nfb;

import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.URLUtil;
import android.widget.Toast;

final class Dl implements DownloadListener {
	private final MainActivity a;
	Dl(MainActivity a) { this.a = a; }

	public void onDownloadStart(String url, String ua, String cd, String mime, long len) {
		try {
			if (android.os.Build.VERSION.SDK_INT >= 23 && android.os.Build.VERSION.SDK_INT <= 28
					&& a.checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") != 0) {
				a.requestPermissions(new String[] { "android.permission.WRITE_EXTERNAL_STORAGE" }, 9);
				return;
			}
			String name = URLUtil.guessFileName(url, cd, mime);
			DownloadManager.Request r = new DownloadManager.Request(Uri.parse(url));
			r.setMimeType(mime);
			r.addRequestHeader("User-Agent", ua);
			String c = CookieManager.getInstance().getCookie(url);
			if (c != null) r.addRequestHeader("Cookie", c);
			r.setTitle(name);
			r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
			r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name);
			((DownloadManager) a.getSystemService(Context.DOWNLOAD_SERVICE)).enqueue(r);
			Toast.makeText(a, R.string.dl_start, Toast.LENGTH_SHORT).show();
		} catch (Exception e) {
			Toast.makeText(a, e.getMessage(), Toast.LENGTH_LONG).show();
		}
	}
}
