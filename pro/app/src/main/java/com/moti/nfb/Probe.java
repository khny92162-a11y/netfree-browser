package com.moti.nfb;

import android.content.Context;
import java.net.InetAddress;
import java.net.Socket;
import java.net.URL;
import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.util.List;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

/** Connects to the host (through NetFree as usual) and returns the chain only if it verifies up to NetFree's bundled root. */
final class Probe {
	static X509Certificate[] chain(Context c, String host) {
		HttpsURLConnection u = null;
		try {
			KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
			ks.load(null, null);
			List<X509Certificate> cas = Trust.cas(c);
			for (int i = 0; i < cas.size(); i++) ks.setCertificateEntry("nf" + i, cas.get(i));
			TrustManagerFactory f = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
			f.init(ks);
			final X509TrustManager base = (X509TrustManager) f.getTrustManagers()[0];
			final X509Certificate[][] got = new X509Certificate[1][];
			X509TrustManager tm = new X509TrustManager() {
				public void checkClientTrusted(X509Certificate[] ch, String a) throws java.security.cert.CertificateException { base.checkClientTrusted(ch, a); }
				public void checkServerTrusted(X509Certificate[] ch, String a) throws java.security.cert.CertificateException { base.checkServerTrusted(ch, a); got[0] = ch; }
				public X509Certificate[] getAcceptedIssuers() { return base.getAcceptedIssuers(); }
			};
			SSLContext ctx = SSLContext.getInstance("TLS");
			ctx.init(null, new TrustManager[] { tm }, null);
			u = (HttpsURLConnection) new URL("https://" + host + "/").openConnection();
			u.setSSLSocketFactory(new Tls12(ctx.getSocketFactory()));
			u.setConnectTimeout(8000);
			u.setReadTimeout(8000);
			u.setRequestMethod("HEAD");
			u.connect();
			return got[0];
		} catch (Exception e) {
			return null;
		} finally {
			if (u != null) u.disconnect();
		}
	}

	/** Old Android (4.x) has TLS 1.2 but leaves it off; turn it on. */
	static final class Tls12 extends SSLSocketFactory {
		private final SSLSocketFactory d;
		Tls12(SSLSocketFactory d) { this.d = d; }
		private Socket on(Socket s) {
			if (s instanceof SSLSocket) {
				SSLSocket x = (SSLSocket) s;
				java.util.ArrayList<String> p = new java.util.ArrayList<String>();
				for (String v : x.getSupportedProtocols()) if (v.startsWith("TLS")) p.add(v);
				x.setEnabledProtocols(p.toArray(new String[0]));
			}
			return s;
		}
		public String[] getDefaultCipherSuites() { return d.getDefaultCipherSuites(); }
		public String[] getSupportedCipherSuites() { return d.getSupportedCipherSuites(); }
		public Socket createSocket(Socket s, String h, int p, boolean a) throws java.io.IOException { return on(d.createSocket(s, h, p, a)); }
		public Socket createSocket(String h, int p) throws java.io.IOException { return on(d.createSocket(h, p)); }
		public Socket createSocket(String h, int p, InetAddress l, int lp) throws java.io.IOException { return on(d.createSocket(h, p, l, lp)); }
		public Socket createSocket(InetAddress h, int p) throws java.io.IOException { return on(d.createSocket(h, p)); }
		public Socket createSocket(InetAddress h, int p, InetAddress l, int lp) throws java.io.IOException { return on(d.createSocket(h, p, l, lp)); }
	}
}
