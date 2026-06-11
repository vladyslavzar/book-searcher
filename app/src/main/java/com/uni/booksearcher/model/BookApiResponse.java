package com.uni.booksearcher.model;

import java.util.List;

public class BookApiResponse {
    private List<Book> items;

    public List<Book> getItems() {
        return items;
    }
    
    public void setItems(List<Book> items) {
        this.items = items;
    }
}