package com.moti.nfb;

import android.content.Context;
import android.net.http.SslCertificate;
import android.os.Build;
import android.os.Bundle;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/** Accepts a cert only if NetFree's public CA (bundled) signed it, it is valid now, and it names the host. */
final class Trust {
	private static List<X509Certificate> cas;

	static synchronized List<X509Certificate> cas(Context c) {
		if (cas != null) return cas;
		cas = new ArrayList<X509Certificate>();
		try {
			InputStream in = c.getResources().openRawResource(R.raw.netfree_ca);
			Collection<? extends Certificate> all = CertificateFactory.getInstance("X.509").generateCertificates(in);
			in.close();
			for (Certificate x : all) cas.add((X509Certificate) x);
		} catch (Exception e) { }
		return cas;
	}

	static X509Certificate leaf(SslCertificate s) {
		try {
			if (Build.VERSION.SDK_INT >= 29) return s.getX509Certificate();
			Bundle b = SslCertificate.saveState(s);
			byte[] der = b == null ? null : b.getByteArray("x509-certificate");
			if (der == null) return null;
			return (X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(new ByteArrayInputStream(der));
		} catch (Exception e) { return null; }
	}

	static boolean ok(Context c, String host, X509Certificate leaf) {
		if (leaf == null || host == null) return false;
		try { leaf.checkValidity(); } catch (Exception e) { return false; }
		if (!names(leaf, host)) return false;
		for (X509Certificate ca : cas(c)) {
			if (!ca.getSubjectX500Principal().equals(leaf.getIssuerX500Principal())) continue;
			try { leaf.verify(ca.getPublicKey()); return true; } catch (Exception e) { }
		}
		X509Certificate[] chain = Probe.chain(c, host);
		if (chain == null) return false;
		for (X509Certificate ca : chain) {
			if (!ca.getSubjectX500Principal().equals(leaf.getIssuerX500Principal())) continue;
			try { leaf.verify(ca.getPublicKey()); return true; } catch (Exception e) { }
		}
		return false;
	}

	private static boolean names(X509Certificate x, String host) {
		host = host.toLowerCase(Locale.US);
		try {
			Collection<List<?>> sans = x.getSubjectAlternativeNames();
			if (sans == null) return false;
			for (List<?> san : sans) {
				if (((Integer) san.get(0)) != 2) continue;
				if (match(String.valueOf(san.get(1)).toLowerCase(Locale.US), host)) return true;
			}
		} catch (Exception e) { }
		return false;
	}

	private static boolean match(String p, String h) {
		if (p.equals(h)) return true;
		if (!p.startsWith("*.")) return false;
		String rest = p.substring(1);
		return h.endsWith(rest) && h.indexOf('.') == h.length() - rest.length();
	}
}
