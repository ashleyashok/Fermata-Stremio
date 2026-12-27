package me.aap.fermata.media.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class YoutubeSearchTest {
	@Test
	public void acceptsAssistantPhrasings() {
		assertEquals("Live jazz", YoutubeSearch.extract("  YouTube Live jazz  "));
		assertEquals("A & B", YoutubeSearch.extract("SEARCH You Tube for A & B"));
		assertEquals("春", YoutubeSearch.extract("YouTube:春"));
		assertEquals("AC/DC", YoutubeSearch.extract("play AC/DC on YouTube"));
		assertEquals("R&B + live", YoutubeSearch.extract("Search for R&B + live in You Tube"));
	}

	@Test
	public void leavesOtherMediaAlone() {
		assertNull(YoutubeSearch.extract(null));
		assertNull(YoutubeSearch.extract("   "));
		assertNull(YoutubeSearch.extract("YouTube"));
		assertNull(YoutubeSearch.extract("Severance season 2 episode 3"));
		assertNull(YoutubeSearch.extract("YouTubers at work"));
		assertNull(YoutubeSearch.extract("podcast about YouTube stars"));
	}
}
