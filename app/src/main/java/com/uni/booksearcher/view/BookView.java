package com.uni.booksearcher.view;

import com.uni.booksearcher.model.Book;
import java.util.List;

public interface BookView {
    void showLoading();
    void hideLoading();
    void showBooks(List<Book> books);
    void showError(String message);
}