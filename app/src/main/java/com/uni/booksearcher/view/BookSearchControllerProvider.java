package com.uni.booksearcher.view;

import android.content.Context;

import com.uni.booksearcher.controller.BookSearchController;
import com.uni.booksearcher.model.BookRepository;

/**
 * Small factory used by the activity so tests can inject a custom controller setup.
 */
public final class BookSearchControllerProvider {

    @FunctionalInterface
    public interface Factory {
        BookSearchController create(BookView view, Context context);
    }

    private static final Factory DEFAULT_FACTORY = (view, context) ->
            new BookSearchController(view, new BookRepository(), new AndroidNetworkStatusChecker(context));

    private static Factory factory = DEFAULT_FACTORY;

    private BookSearchControllerProvider() {
        // No instances.
    }

    public static synchronized void setFactory(Factory customFactory) {
        factory = customFactory != null ? customFactory : DEFAULT_FACTORY;
    }

    public static synchronized void reset() {
        factory = DEFAULT_FACTORY;
    }

    public static synchronized BookSearchController create(BookView view, Context context) {
        return factory.create(view, context);
    }
}

