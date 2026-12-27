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
	public void startupIgnoresStaleVideosWithResumeOff() {
		assertEquals(YoutubeUrls.HOME, YoutubeUrls.startupUrl(null, 0, false));
		for (String path : new String[]{"/watch?v=abcd-012_XY&autoplay=1", "/shorts/abcd-012_XY",
				"/live/abcd-012_XY", "/embed/abcd-012_XY"}) {
			assertEquals(YoutubeUrls.HOME, YoutubeUrls.startupUrl(YoutubeUrls.HOME + path, 23000, false));
		}
	}

	@Test
	public void resumeUsesTheSavedPositionAndRequiresAVideo() {
		String video = YoutubeUrls.HOME + "/watch?v=abcd-012_XY";
		assertEquals(video + "&t=23s", YoutubeUrls.startupUrl(video + "&t=9s", 23000, true));
		assertEquals(YoutubeUrls.HOME, YoutubeUrls.startupUrl(null, 23000, true));
		assertEquals(YoutubeUrls.HOME, YoutubeUrls.startupUrl(YoutubeUrls.HOME + "/watch", 0, true));
	}

	@Test
	public void restoringSearchDoesNotDependOnVideoResume() {
		String results = YoutubeUrls.HOME + "/results?search_query=jazz";
		assertEquals(results, YoutubeUrls.startupUrl(results, 23000, false));
		assertEquals(results, YoutubeUrls.startupUrl(results, 23000, true));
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
