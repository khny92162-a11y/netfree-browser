package com.moti.nfbrowser;

import android.graphics.Color;
import android.widget.TextView;

import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.util.Enumeration;

final class CertCheck {
	/** Looks in the device's CA store for a user-installed certificate whose name mentions NetFree. */
	static String status(TextView status) {
		try {
			KeyStore ks = KeyStore.getInstance("AndroidCAStore");
			ks.load(null);
			int userCerts = 0;
			boolean netfree = false;
			for (Enumeration<String> e = ks.aliases(); e.hasMoreElements(); ) {
				String alias = e.nextElement();
				if (!alias.startsWith("user:")) continue;
				userCerts++;
				X509Certificate c = (X509Certificate) ks.getCertificate(alias);
				String name = c.getSubjectX500Principal().getName().toLowerCase();
				if (name.contains("netfree")) netfree = true;
			}
			if (netfree) {
				status.setTextColor(Color.rgb(0, 120, 0));
				return "תעודת נטפרי מותקנת. הדפדפן סומך עליה.";
			}
			status.setTextColor(Color.rgb(160, 100, 0));
			return userCerts > 0
					? "יש " + userCerts + " תעודות משתמש, אבל לא נמצאה תעודה בשם NetFree."
					: "לא מותקנת תעודת משתמש. בנטפרי צריך להתקין את תעודת נטפרי.";
		} catch (Exception ex) {
			return "לא הצלחתי לבדוק תעודות: " + ex.getMessage();
		}
	}
}
