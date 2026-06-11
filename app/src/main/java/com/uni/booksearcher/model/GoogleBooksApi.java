package com.uni.booksearcher.model;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface GoogleBooksApi {
    @GET("volumes")
    Call<BookApiResponse> searchBooks(@Query("q") String query, @Query("key") String apiKey);
}