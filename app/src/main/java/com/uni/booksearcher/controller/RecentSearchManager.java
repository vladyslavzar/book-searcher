package com.uni.booksearcher.controller;

import java.util.ArrayList;
import java.util.List;

public class RecentSearchManager {

    private static final int MAX_RECENT_SEARCHES = 5;

    public List<String> recordSearch(List<String> currentSearches, String query) {
        String normalizedQuery = normalizeQuery(query);
        if (normalizedQuery == null) {
            return normalizeSearches(currentSearches);
        }

        List<String> normalizedCurrentSearches = normalizeSearches(currentSearches);
        List<String> updatedSearches = new ArrayList<>();
        updatedSearches.add(normalizedQuery);

        for (String existingQuery : normalizedCurrentSearches) {
            if (existingQuery.equalsIgnoreCase(normalizedQuery)) {
                continue;
            }

            updatedSearches.add(existingQuery);
            if (updatedSearches.size() >= MAX_RECENT_SEARCHES) {
                break;
            }
        }

        return updatedSearches;
    }

    public List<String> normalizeSearches(List<String> searches) {
        List<String> normalizedSearches = new ArrayList<>();
        if (searches == null) {
            return normalizedSearches;
        }

        for (String query : searches) {
            String normalizedQuery = normalizeQuery(query);
            if (normalizedQuery == null) {
                continue;
            }

            boolean alreadyIncluded = false;
            for (String existingQuery : normalizedSearches) {
                if (existingQuery.equalsIgnoreCase(normalizedQuery)) {
                    alreadyIncluded = true;
                    break;
                }
            }

            if (!alreadyIncluded) {
                normalizedSearches.add(normalizedQuery);
            }

            if (normalizedSearches.size() >= MAX_RECENT_SEARCHES) {
                break;
            }
        }

        return normalizedSearches;
    }

    private String normalizeQuery(String query) {
        if (query == null) {
            return null;
        }

        String trimmedQuery = query.trim();
        return trimmedQuery.isEmpty() ? null : trimmedQuery;
    }
}


