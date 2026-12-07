package com.moti.nfb;

import android.content.Intent;
import android.view.MenuItem;
import android.view.View;
import android.widget.PopupMenu;

final class Menu {
	static void show(final MainActivity a, View anchor) {
		PopupMenu p = new PopupMenu(a, anchor);
		p.getMenu().add(0, 1, 0, R.string.m_find);
		p.getMenu().add(0, 2, 0, R.string.m_fwd);
		p.getMenu().add(0, 3, 0, R.string.m_home);
		p.getMenu().add(0, 4, 0, R.string.m_desktop).setCheckable(true).setChecked(a.desktop);
		p.getMenu().add(0, 5, 0, R.string.m_share);
		p.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
			public boolean onMenuItemClick(MenuItem m) {
				switch (m.getItemId()) {
					case 1: a.web.reload(); break;
					case 2: if (a.web.canGoForward()) a.web.goForward(); break;
					case 3: a.web.loadUrl(MainActivity.HOME); break;
					case 4: a.setDesktop(!a.desktop); break;
					case 5:
						Intent i = new Intent(Intent.ACTION_SEND);
						i.setType("text/plain");
						i.putExtra(Intent.EXTRA_TEXT, a.web.getUrl());
						a.startActivity(Intent.createChooser(i, null));
						break;
				}
				return true;
			}
		});
		p.show();
	}
}
