package me.aap.fermata.addon.tv;

import static org.junit.Assert.*;

import org.junit.Test;

public class FreeTvTest {
	@Test
	public void recognisesOnlyTheRequestedFeed() {
		assertTrue(FreeTv.matches(" https://iptv-org.github.io/iptv/index.m3u "));
		assertFalse(FreeTv.matches(null));
		assertFalse(FreeTv.matches("https://iptv-org.github.io/iptv/countries/uk.m3u"));
		assertFalse(FreeTv.matches(FreeTv.URL + "?custom=true"));
	}

	@Test
	public void builtInIdIsNeverSavedAlongsideUserSources() {
		assertArrayEquals(new int[]{7, 1, 42}, FreeTv.customIds(new int[]{0, 7, 1, 42}));
		assertArrayEquals(new int[0], FreeTv.customIds(new int[]{0}));
		assertArrayEquals(new int[]{1, 2}, FreeTv.customIds(new int[]{1, 2}));
	}
}
