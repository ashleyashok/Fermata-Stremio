package me.aap.fermata.addon.stremio;

import java.util.regex.Pattern;

/** Prefer HD direct links. Leave high-bandwidth 4K behind HD and preserve source order for ties. */
final class StreamRank {
	private static final Pattern FULL_HD = Pattern.compile("(?i)\\b(1080[pi]?|fhd|full[ .-]?hd)\\b");
	private static final Pattern HD = Pattern.compile("(?i)\\b(720[pi]?|hd)\\b");
	private static final Pattern UHD = Pattern.compile("(?i)\\b(2160p?|4k|uhd|8k)\\b");

	static int score(String name) {
		if (UHD.matcher(name).find()) return 1;
		if (FULL_HD.matcher(name).find()) return 4;
		if (HD.matcher(name).find()) return 3;
		return 2;
	}

	private StreamRank() {}
}
