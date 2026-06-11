package com.uni.booksearcher.controller;

import com.uni.booksearcher.model.Book;

import java.util.List;

public interface BookFavoritesStore {
    List<Book> getFavorites();
    boolean isFavorite(Book book);
    boolean toggleFavorite(Book book);
    void clearFavorites();
}

