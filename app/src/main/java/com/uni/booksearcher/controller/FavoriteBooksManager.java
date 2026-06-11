package com.uni.booksearcher.controller;

import com.uni.booksearcher.model.Book;
import com.uni.booksearcher.model.VolumeInfo;

import java.util.ArrayList;
import java.util.List;

public class FavoriteBooksManager {

    public List<Book> toggleFavorite(List<Book> currentFavorites, Book book) {
        List<Book> normalizedFavorites = normalizeFavorites(currentFavorites);
        String targetKey = getBookKey(book);
        if (targetKey == null) {
            return normalizedFavorites;
        }

        int existingIndex = indexOf(normalizedFavorites, targetKey);
        if (existingIndex >= 0) {
            normalizedFavorites.remove(existingIndex);
        } else {
            normalizedFavorites.add(book);
        }

        return normalizedFavorites;
    }

    public boolean isFavorite(List<Book> currentFavorites, Book book) {
        String targetKey = getBookKey(book);
        if (targetKey == null) {
            return false;
        }

        return indexOf(normalizeFavorites(currentFavorites), targetKey) >= 0;
    }

    public List<Book> normalizeFavorites(List<Book> favorites) {
        List<Book> normalizedFavorites = new ArrayList<>();
        if (favorites == null) {
            return normalizedFavorites;
        }

        for (Book favoriteBook : favorites) {
            String favoriteKey = getBookKey(favoriteBook);
            if (favoriteKey == null || indexOf(normalizedFavorites, favoriteKey) >= 0) {
                continue;
            }

            normalizedFavorites.add(favoriteBook);
        }

        return normalizedFavorites;
    }

    private int indexOf(List<Book> favorites, String targetKey) {
        for (int i = 0; i < favorites.size(); i++) {
            if (targetKey.equals(getBookKey(favorites.get(i)))) {
                return i;
            }
        }
        return -1;
    }

    private String getBookKey(Book book) {
        if (book == null) {
            return null;
        }

        String id = normalize(book.getId());
        if (id != null) {
            return "id:" + id;
        }

        VolumeInfo volumeInfo = book.getVolumeInfo();
        if (volumeInfo == null) {
            return null;
        }

        String title = normalize(volumeInfo.getTitle());
        String author = firstAuthor(volumeInfo.getAuthors());
        if (title == null && author == null) {
            return null;
        }

        return "fallback:" + safeValue(title) + "|" + safeValue(author);
    }

    private String firstAuthor(List<String> authors) {
        if (authors == null || authors.isEmpty()) {
            return null;
        }
        return normalize(authors.get(0));
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }

        String trimmedValue = value.trim();
        return trimmedValue.isEmpty() ? null : trimmedValue;
    }

    private String safeValue(String value) {
        return value != null ? value : "";
    }
}

