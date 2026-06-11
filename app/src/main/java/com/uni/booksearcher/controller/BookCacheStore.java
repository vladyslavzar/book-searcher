package com.uni.booksearcher.controller;

import com.uni.booksearcher.model.Book;

import java.util.List;

/**
 * Abstracts persistence for the last successful book search results.
 */
public interface BookCacheStore {
    void saveLastSuccessfulResults(String query, List<Book> books);

    CachedBooks getLastSuccessfulResults();
}

