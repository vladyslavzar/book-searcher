package com.uni.booksearcher.model;

import android.util.Log;

import com.uni.booksearcher.BuildConfig;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.Collections;
import java.util.List;

/**
 * Repository class that handles data operations.
 * Isolates the network communication logic from the rest of the application.
 */
public class BookRepository {
    private static final String TAG = "BookRepository";
    private static final String BASE_URL = "https://www.googleapis.com/books/v1/";
    public static final String ERROR_RATE_LIMITED = "Google Books is busy right now. Please try again in a moment.";
    public static final String ERROR_API_NOT_CONFIGURED = "Google Books API is not enabled for this key. Enable Books API in Google Cloud Console.";
    private GoogleBooksApi api;
    private final String apiKey;

    /**
     * Default constructor that initializes the Retrofit client.
     */
    public BookRepository() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        this.api = retrofit.create(GoogleBooksApi.class);
        this.apiKey = normalizeApiKey(BuildConfig.GOOGLE_BOOKS_API_KEY);
    }
    
    // for testing (Dependency Injection context)
    public BookRepository(GoogleBooksApi api) {
        this(api, null);
    }

    public BookRepository(GoogleBooksApi api, String apiKey) {
        this.api = api;
        this.apiKey = normalizeApiKey(apiKey);
    }

    public void searchBooks(String query, BooksCallback callback) {
        api.searchBooks(query, apiKey).enqueue(new Callback<BookApiResponse>() {
            @Override
            public void onResponse(Call<BookApiResponse> call, Response<BookApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Book> books = response.body().getItems();
                    callback.onSuccess(books != null ? books : Collections.emptyList());
                } else {
                    String errorBody = null;
                    try {
                        if (response.errorBody() != null) {
                            errorBody = response.errorBody().string();
                        }
                    } catch (Exception ignored) {
                        errorBody = "<unreadable error body>";
                    }

                    safeLogWarning("searchBooks failed: code=" + response.code() +
                            ", message=" + response.message() +
                            ", errorBody=" + errorBody);

                    if (response.code() == 429) {
                        callback.onError(ERROR_RATE_LIMITED);
                        return;
                    }

                    if (response.code() == 403) {
                        callback.onError(ERROR_API_NOT_CONFIGURED);
                        return;
                    }

                    callback.onError("Server returned an error");
                }
            }

            @Override
            public void onFailure(Call<BookApiResponse> call, Throwable t) {
                safeLogError("searchBooks transport failure", t);
                callback.onError(t.getMessage());
            }
        });
    }

    private void safeLogWarning(String message) {
        try {
            Log.w(TAG, message);
        } catch (RuntimeException ignored) {
            // Android Log is not available in plain JVM unit tests.
        }
    }

    private void safeLogError(String message, Throwable throwable) {
        try {
            Log.e(TAG, message, throwable);
        } catch (RuntimeException ignored) {
            // Android Log is not available in plain JVM unit tests.
        }
    }

    private static String normalizeApiKey(String apiKey) {
        if (apiKey == null) {
            return null;
        }

        String trimmedApiKey = apiKey.trim();
        return trimmedApiKey.isEmpty() ? null : trimmedApiKey;
    }

    public interface BooksCallback {
        void onSuccess(List<Book> books);
        void onError(String error);
    }
}