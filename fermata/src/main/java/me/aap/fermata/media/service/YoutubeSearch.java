package me.aap.fermata.media.service;

import java.util.regex.Pattern;

/** Only explicit YouTube requests take precedence over library and Stremio searches. */
final class YoutubeSearch {
	private static final Pattern PREFIX = Pattern.compile(
			"(?i)^(?:(?:search|find|play)\\s+)?(?:on\\s+)?you\\s*tube(?:\\s+for)?(?:\\s*:\\s*|\\s+)(.+)$");
	private static final Pattern SUFFIX = Pattern.compile(
			"(?i)^(?:(?:search(?:\\s+for)?|find|play)\\s+)?(.+?)\\s+(?:on|in)\\s+you\\s*tube$");

	private YoutubeSearch() {
	}

	static String extract(String request) {
		if (request == null) return null;
		String text = request.trim();
		var m = PREFIX.matcher(text);
		if (!m.matches()) {
			m = SUFFIX.matcher(text);
			if (!m.matches()) return null;
		}
		return m.group(1).trim();
	}
}
