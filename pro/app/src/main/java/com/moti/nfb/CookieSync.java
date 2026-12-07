package com.moti.nfb;

import android.os.Build;
import android.webkit.CookieManager;

final class CookieSync {
	@SuppressWarnings("deprecation")
	static void flush() {
		try {
			if (Build.VERSION.SDK_INT >= 21) CookieManager.getInstance().flush();
			else android.webkit.CookieSyncManager.getInstance().sync();
		} catch (Exception e) { }
	}
}
