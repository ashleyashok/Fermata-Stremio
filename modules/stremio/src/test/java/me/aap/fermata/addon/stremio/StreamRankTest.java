package me.aap.fermata.addon.stremio;

import static org.junit.Assert.*;

import org.junit.Test;

public class StreamRankTest {
	@Test
	public void prefersFullHdOver720AndUhd() {
		assertTrue(StreamRank.score("Movie.1080p.WEB") > StreamRank.score("HD 720P"));
		assertTrue(StreamRank.score("HD 720P") > StreamRank.score("4K UHD"));
		assertTrue(StreamRank.score("Unknown") > StreamRank.score("2160p HDR"));
		assertEquals(StreamRank.score("Full HD"), StreamRank.score("FHD"));
	}

	@Test
	public void ignoresUnrelatedNumbersAndPrefersConservativeRankingForConflicts() {
		assertEquals(StreamRank.score("Unknown"), StreamRank.score("21080p"));
		assertEquals(StreamRank.score("4k"), StreamRank.score("UHD / 1080p"));
	}
}
