package me.aap.fermata.addon.tv;

import java.util.Arrays;

final class FreeTv {
	static final String URL = "https://iptv-org.github.io/iptv/index.m3u";

	static boolean matches(String url) {
		return (url != null) && URL.equals(url.trim());
	}

	static int[] customIds(int[] ids) {
		return Arrays.stream(ids).filter(id -> id > 0).toArray();
	}

	private FreeTv() {}
}
