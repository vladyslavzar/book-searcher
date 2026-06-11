package com.uni.booksearcher.controller;

import java.util.List;

public interface SearchHistoryStore {
    List<String> getRecentSearches();
    void recordSearch(String query);
    void clearSearches();
}

