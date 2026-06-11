package com.uni.booksearcher.controller;

import com.uni.booksearcher.model.Book;
import com.uni.booksearcher.model.BookRepository;
import com.uni.booksearcher.view.BookView;

import java.util.List;

/**
 * Controller class responsible for handling the logic of book searching.
 * It connects the View (UI) and the Model (BookRepository).
 * 
 * Follows the Single Responsibility Principle by only managing search operations.
 */
public class BookSearchController {

    public static final String EMPTY_QUERY_MESSAGE = "Please enter a search query.";
    public static final String NO_RESULTS_MESSAGE = "No results found.";
    public static final String NETWORK_ERROR_MESSAGE = "Network error. Please try again.";
    public static final String STARTUP_QUERY = "subject:programming";

    private final BookView view;
    private final BookRepository repository;
    private final NetworkStatusChecker networkStatusChecker;
    private final BookCacheStore cacheStore;

    /**
     * Constructs a new BookSearchController.
     * @param view The View interface implemented by the Activity/Fragment.
     * @param repository The repository handling network calls.
     */
    public BookSearchController(BookView view, BookRepository repository) {
        this(view, repository, () -> true, null);
    }

    /**
     * Constructs a new BookSearchController with an injectable network checker.
     * @param view The View interface implemented by the Activity/Fragment.
     * @param repository The repository handling network calls.
     * @param networkStatusChecker Dependency used to detect offline state before search.
     */
    public BookSearchController(BookView view, BookRepository repository, NetworkStatusChecker networkStatusChecker) {
        this(view, repository, networkStatusChecker, null);
    }

    /**
     * Constructs a new BookSearchController with injectable network checker and cache store.
     */
    public BookSearchController(BookView view, BookRepository repository, NetworkStatusChecker networkStatusChecker, BookCacheStore cacheStore) {
        this.view = view;
        this.repository = repository;
        this.networkStatusChecker = networkStatusChecker != null ? networkStatusChecker : () -> true;
        this.cacheStore = cacheStore;
    }

    /**
     * Triggered when the user clicks the search button.
     * @param query The text entered by the user.
     */
    public void onSearchButtonClicked(String query) {
        String trimmedQuery = query == null ? "" : query.trim();
        if (trimmedQuery.isEmpty()) {
            view.showError(EMPTY_QUERY_MESSAGE);
            return;
        }

        CachedBooks cachedBooks = getCachedBooks();
        if (cachedBooks != null && trimmedQuery.equalsIgnoreCase(cachedBooks.getQuery())
                && cachedBooks.getBooks() != null && !cachedBooks.getBooks().isEmpty()) {
            view.showBooks(cachedBooks.getBooks());
            return;
        }

        if (!networkStatusChecker.isNetworkAvailable()) {
            showCachedResultsOrError(NETWORK_ERROR_MESSAGE);
            return;
        }

        view.showLoading();
        repository.searchBooks(trimmedQuery, new BookRepository.BooksCallback() {
            @Override
            public void onSuccess(List<Book> books) {
                view.hideLoading();
                if (books == null || books.isEmpty()) {
                    view.showError(NO_RESULTS_MESSAGE);
                } else {
                    saveCache(trimmedQuery, books);
                    view.showBooks(books);
                }
            }

            @Override
            public void onError(String error) {
                view.hideLoading();
                String fallbackMessage = resolveFallbackErrorMessage(error);
                showCachedResultsOrError(fallbackMessage);
            }
        });
    }

    /**
     * Loads a default set of books for the home screen using a real API query.
     */
    public void loadFeaturedBooks() {
        CachedBooks cachedBooks = getCachedBooks();
        if (cachedBooks != null && cachedBooks.getBooks() != null && !cachedBooks.getBooks().isEmpty()) {
            view.showBooks(cachedBooks.getBooks());
            return;
        }

        if (!networkStatusChecker.isNetworkAvailable()) {
            showCachedResultsOrError(NETWORK_ERROR_MESSAGE);
            return;
        }

        view.showLoading();
        repository.searchBooks(STARTUP_QUERY, new BookRepository.BooksCallback() {
            @Override
            public void onSuccess(List<Book> books) {
                view.hideLoading();
                if (books == null || books.isEmpty()) {
                    view.showError(NO_RESULTS_MESSAGE);
                } else {
                    saveCache(STARTUP_QUERY, books);
                    view.showBooks(books);
                }
            }

            @Override
            public void onError(String error) {
                view.hideLoading();
                String fallbackMessage = resolveFallbackErrorMessage(error);
                showCachedResultsOrError(fallbackMessage);
            }
        });
    }

    private CachedBooks getCachedBooks() {
        return cacheStore != null ? cacheStore.getLastSuccessfulResults() : null;
    }

    private void saveCache(String query, List<Book> books) {
        if (cacheStore != null) {
            cacheStore.saveLastSuccessfulResults(query, books);
        }
    }

    private String resolveFallbackErrorMessage(String error) {
        if (BookRepository.ERROR_RATE_LIMITED.equals(error)) {
            return BookRepository.ERROR_RATE_LIMITED;
        }

        if (BookRepository.ERROR_API_NOT_CONFIGURED.equals(error)) {
            return BookRepository.ERROR_API_NOT_CONFIGURED;
        }

        return NETWORK_ERROR_MESSAGE;
    }

    private void showCachedResultsOrError(String fallbackMessage) {
        CachedBooks cachedBooks = getCachedBooks();
        if (cachedBooks != null && cachedBooks.getBooks() != null && !cachedBooks.getBooks().isEmpty()) {
            view.showBooks(cachedBooks.getBooks());
        } else {
            view.showError(fallbackMessage);
        }
    }
}