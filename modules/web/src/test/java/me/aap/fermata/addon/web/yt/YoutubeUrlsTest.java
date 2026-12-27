package me.aap.fermata.addon.web.yt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class YoutubeUrlsTest {
	@Test
	public void separatesHomeFromDirectVideoAndSearchPages() {
		assertTrue(YoutubeUrls.isHomeUrl(YoutubeUrls.HOME));
		assertTrue(YoutubeUrls.isHomeUrl(YoutubeUrls.HOME + "/?app=m#feed"));
		assertFalse(YoutubeUrls.isHomeUrl(null));
		assertFalse(YoutubeUrls.isHomeUrl("/results?search_query=live+jazz"));
		assertFalse(YoutubeUrls.isHomeUrl(YoutubeUrls.withStartTime(
				YoutubeUrls.HOME + "/watch?v=abcd-012_XY", 45000)));
	}

	@Test
	public void buildsArtworkFromVideoIdsOnly() {
		assertEquals("https://i.ytimg.com/vi/abcd-012_XY/mqdefault.jpg",
				YoutubeUrls.thumbnail("abcd-012_XY"));
		assertNull(YoutubeUrls.thumbnail(""));
		assertNull(YoutubeUrls.thumbnail("https://example.org/image"));
		assertNull(YoutubeUrls.thumbnail("abcd/012_XY"));
	}
}
