package com.uni.booksearcher.controller;

import com.uni.booksearcher.model.Book;

import java.util.List;

/**
 * Value object for cached search results.
 */
public class CachedBooks {
    private final String query;
    private final List<Book> books;

    public CachedBooks(String query, List<Book> books) {
        this.query = query;
        this.books = books;
    }

    public String getQuery() {
        return query;
    }

    public List<Book> getBooks() {
        return books;
    }
}

