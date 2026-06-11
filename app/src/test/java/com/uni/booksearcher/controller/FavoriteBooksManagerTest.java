package com.uni.booksearcher.controller;

import com.uni.booksearcher.model.Book;
import com.uni.booksearcher.model.VolumeInfo;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FavoriteBooksManagerTest {

    private final FavoriteBooksManager manager = new FavoriteBooksManager();

    @Test
    public void toggleFavorite_addsAndRemovesById() {
        Book book = createBook("book-1", "Clean Code", "Robert C. Martin");
        List<Book> favorites = new ArrayList<>();

        favorites = manager.toggleFavorite(favorites, book);
        assertTrue(manager.isFavorite(favorites, book));
        assertEquals(1, favorites.size());

        favorites = manager.toggleFavorite(favorites, book);
        assertFalse(manager.isFavorite(favorites, book));
        assertTrue(favorites.isEmpty());
    }

    @Test
    public void normalizeFavorites_removesDuplicateEntries() {
        Book duplicateOne = createBook("book-1", "Clean Code", "Robert C. Martin");
        Book duplicateTwo = createBook("book-1", "Clean Code", "Robert C. Martin");

        List<Book> favorites = manager.normalizeFavorites(Arrays.asList(duplicateOne, duplicateTwo));

        assertEquals(1, favorites.size());
        assertTrue(manager.isFavorite(favorites, duplicateOne));
    }

    @Test
    public void toggleFavorite_usesTitleAndAuthorWhenIdMissing() {
        Book book = createBook(null, "The Pragmatic Programmer", "Andrew Hunt");
        List<Book> favorites = new ArrayList<>();

        favorites = manager.toggleFavorite(favorites, book);
        assertTrue(manager.isFavorite(favorites, book));

        Book sameBookWithoutId = createBook(null, "The Pragmatic Programmer", "Andrew Hunt");
        favorites = manager.toggleFavorite(favorites, sameBookWithoutId);
        assertFalse(manager.isFavorite(favorites, book));
    }

    private Book createBook(String id, String title, String author) {
        Book book = new Book();
        book.setId(id);

        VolumeInfo volumeInfo = new VolumeInfo();
        volumeInfo.setTitle(title);
        volumeInfo.setAuthors(author != null ? Collections.singletonList(author) : null);
        book.setVolumeInfo(volumeInfo);

        return book;
    }
}


