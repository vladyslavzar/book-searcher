package com.uni.booksearcher.controller;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class RecentSearchManagerTest {

    private final RecentSearchManager manager = new RecentSearchManager();

    @Test
    public void recordSearch_movesLatestQueryToFrontAndRemovesDuplicates() {
        List<String> updated = manager.recordSearch(Arrays.asList("android", "java", "android"), "  java  ");

        assertEquals(Arrays.asList("java", "android"), updated);
    }

    @Test
    public void recordSearch_limitsHistoryToFiveEntries() {
        List<String> updated = manager.recordSearch(Arrays.asList("one", "two", "three", "four", "five"), "six");

        assertEquals(5, updated.size());
        assertEquals("six", updated.get(0));
        assertTrue(updated.containsAll(Arrays.asList("one", "two", "three", "four")));
    }

    @Test
    public void normalizeSearches_ignoresBlankValues() {
        List<String> updated = manager.normalizeSearches(Arrays.asList("  ", null, "android"));

        assertEquals(Collections.singletonList("android"), updated);
    }

    @Test
    public void recordSearch_keepsHistoryWhenQueryBlank() {
        List<String> updated = manager.recordSearch(Arrays.asList("android", "java"), "   ");

        assertEquals(Arrays.asList("android", "java"), updated);
    }
}


