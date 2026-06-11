package com.uni.booksearcher.view;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.uni.booksearcher.controller.BookFavoritesStore;
import com.uni.booksearcher.controller.FavoriteBooksManager;
import com.uni.booksearcher.model.Book;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SharedPreferencesBookFavoritesStore implements BookFavoritesStore {

    private static final String PREFS_NAME = "book_favorites";
    private static final String KEY_FAVORITES_JSON = "favorite_books_json";

    private final SharedPreferences sharedPreferences;
    private final Gson gson;
    private final FavoriteBooksManager favoriteBooksManager;

    public SharedPreferencesBookFavoritesStore(Context context) {
        this.sharedPreferences = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
        this.favoriteBooksManager = new FavoriteBooksManager();
    }

    @Override
    public List<Book> getFavorites() {
        String favoritesJson = sharedPreferences.getString(KEY_FAVORITES_JSON, null);
        if (favoritesJson == null) {
            return new ArrayList<>();
        }

        Book[] favoritesArray = gson.fromJson(favoritesJson, Book[].class);
        List<Book> favorites = favoritesArray != null ? new ArrayList<>(Arrays.asList(favoritesArray)) : new ArrayList<>();
        return favoriteBooksManager.normalizeFavorites(favorites);
    }

    @Override
    public boolean isFavorite(Book book) {
        return favoriteBooksManager.isFavorite(getFavorites(), book);
    }

    @Override
    public boolean toggleFavorite(Book book) {
        List<Book> updatedFavorites = favoriteBooksManager.toggleFavorite(getFavorites(), book);
        if (updatedFavorites.isEmpty()) {
            sharedPreferences.edit().remove(KEY_FAVORITES_JSON).apply();
            return false;
        }

        sharedPreferences.edit()
                .putString(KEY_FAVORITES_JSON, gson.toJson(updatedFavorites))
                .apply();
        return favoriteBooksManager.isFavorite(updatedFavorites, book);
    }

    @Override
    public void clearFavorites() {
        sharedPreferences.edit().remove(KEY_FAVORITES_JSON).apply();
    }
}

