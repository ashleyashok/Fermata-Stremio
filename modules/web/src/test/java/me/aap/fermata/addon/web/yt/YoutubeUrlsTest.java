package me.aap.fermata.addon.web.yt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class YoutubeUrlsTest {
	@Test
	public void buildsArtworkFromVideoIdsOnly() {
		assertEquals("https://i.ytimg.com/vi/abcd-012_XY/mqdefault.jpg",
				YoutubeUrls.thumbnail("abcd-012_XY"));
		assertNull(YoutubeUrls.thumbnail(""));
		assertNull(YoutubeUrls.thumbnail("https://example.org/image"));
		assertNull(YoutubeUrls.thumbnail("abcd/012_XY"));
	}
}
