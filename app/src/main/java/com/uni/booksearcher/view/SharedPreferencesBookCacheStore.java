package com.uni.booksearcher.view;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.uni.booksearcher.controller.BookCacheStore;
import com.uni.booksearcher.controller.CachedBooks;
import com.uni.booksearcher.model.Book;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Stores the last successful search results in SharedPreferences so the app can reuse them when
 * Google Books is rate limited or unavailable.
 */
public class SharedPreferencesBookCacheStore implements BookCacheStore {

    private static final String PREFS_NAME = "book_search_cache";
    private static final String KEY_QUERY = "last_query";
    private static final String KEY_BOOKS_JSON = "last_books_json";

    private final SharedPreferences sharedPreferences;
    private final Gson gson;

    public SharedPreferencesBookCacheStore(Context context) {
        this.sharedPreferences = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    @Override
    public void saveLastSuccessfulResults(String query, List<Book> books) {
        if (books == null || books.isEmpty()) {
            return;
        }

        sharedPreferences.edit()
                .putString(KEY_QUERY, query)
                .putString(KEY_BOOKS_JSON, gson.toJson(books))
                .apply();
    }

    @Override
    public CachedBooks getLastSuccessfulResults() {
        String query = sharedPreferences.getString(KEY_QUERY, null);
        String booksJson = sharedPreferences.getString(KEY_BOOKS_JSON, null);
        if (query == null || booksJson == null) {
            return null;
        }

        Book[] booksArray = gson.fromJson(booksJson, Book[].class);
        List<Book> books = booksArray != null ? Arrays.asList(booksArray) : Collections.emptyList();
        if (books.isEmpty()) {
            return null;
        }

        return new CachedBooks(query, books);
    }
}

