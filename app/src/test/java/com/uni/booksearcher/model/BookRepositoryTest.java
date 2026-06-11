package com.uni.booksearcher.model;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class BookRepositoryTest {

    private MockWebServer server;
    private BookRepository repository;

    @Before
    public void setUp() throws Exception {
        server = new MockWebServer();
        server.start();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(server.url("/"))
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        repository = new BookRepository(retrofit.create(GoogleBooksApi.class));
    }

    @After
    public void tearDown() throws Exception {
        server.shutdown();
    }

    @Test
    public void searchBooks_parsesApiResponse() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{" +
                        "\"items\":[{" +
                        "\"id\":\"book-1\"," +
                        "\"volumeInfo\":{" +
                        "\"title\":\"Clean Code\"," +
                        "\"authors\":[\"Robert C. Martin\"]," +
                        "\"description\":\"A handbook of agile software craftsmanship.\"," +
                        "\"imageLinks\":{\"thumbnail\":\"http://example.com/cover.jpg\"}" +
                        "}}]" +
                        "}"));

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<List<Book>> booksRef = new AtomicReference<>();
        AtomicReference<String> errorRef = new AtomicReference<>();

        repository.searchBooks("android", new BookRepository.BooksCallback() {
            @Override
            public void onSuccess(List<Book> books) {
                booksRef.set(books);
                latch.countDown();
            }

            @Override
            public void onError(String error) {
                errorRef.set(error);
                latch.countDown();
            }
        });

        assertTrue(latch.await(3, TimeUnit.SECONDS));
        assertNull(errorRef.get());
        assertNotNull(booksRef.get());
        assertEquals(1, booksRef.get().size());
        assertEquals("book-1", booksRef.get().get(0).getId());
        assertEquals("Clean Code", booksRef.get().get(0).getVolumeInfo().getTitle());
        assertEquals("Robert C. Martin", booksRef.get().get(0).getVolumeInfo().getAuthors().get(0));
        assertEquals("A handbook of agile software craftsmanship.", booksRef.get().get(0).getVolumeInfo().getDescription());
        assertEquals("https://example.com/cover.jpg", booksRef.get().get(0).getVolumeInfo().getThumbnailUrl());

        RecordedRequest request = server.takeRequest(3, TimeUnit.SECONDS);
        assertNotNull(request);
        assertEquals("/volumes?q=android", request.getPath());
    }

    @Test
    public void searchBooks_includesConfiguredApiKey() throws Exception {
        BookRepository keyedRepository = createRepository("demo-key");

        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"kind\":\"books#volumes\",\"totalItems\":0}"));

        CountDownLatch latch = new CountDownLatch(1);

        keyedRepository.searchBooks("android", new BookRepository.BooksCallback() {
            @Override
            public void onSuccess(List<Book> books) {
                latch.countDown();
            }

            @Override
            public void onError(String error) {
                latch.countDown();
            }
        });

        assertTrue(latch.await(3, TimeUnit.SECONDS));

        RecordedRequest request = server.takeRequest(3, TimeUnit.SECONDS);
        assertNotNull(request);
        assertEquals("/volumes?q=android&key=demo-key", request.getPath());
    }

    @Test
    public void searchBooks_returnsEmptyListWhenApiOmitsItems() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"kind\":\"books#volumes\",\"totalItems\":0}"));

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<List<Book>> booksRef = new AtomicReference<>();

        repository.searchBooks("unknown", new BookRepository.BooksCallback() {
            @Override
            public void onSuccess(List<Book> books) {
                booksRef.set(books);
                latch.countDown();
            }

            @Override
            public void onError(String error) {
                latch.countDown();
            }
        });

        assertTrue(latch.await(3, TimeUnit.SECONDS));
        assertNotNull(booksRef.get());
        assertTrue(booksRef.get().isEmpty());
    }

    private BookRepository createRepository(String apiKey) {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(server.url("/"))
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        return new BookRepository(retrofit.create(GoogleBooksApi.class), apiKey);
    }

    @Test
    public void searchBooks_reportsServerErrors() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(500));

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> errorRef = new AtomicReference<>();

        repository.searchBooks("android", new BookRepository.BooksCallback() {
            @Override
            public void onSuccess(List<Book> books) {
                latch.countDown();
            }

            @Override
            public void onError(String error) {
                errorRef.set(error);
                latch.countDown();
            }
        });

        assertTrue(latch.await(3, TimeUnit.SECONDS));
        assertEquals("Server returned an error", errorRef.get());
    }

    @Test
    public void searchBooks_reportsApiNotConfiguredOn403() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(403));

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> errorRef = new AtomicReference<>();

        repository.searchBooks("android", new BookRepository.BooksCallback() {
            @Override
            public void onSuccess(List<Book> books) {
                latch.countDown();
            }

            @Override
            public void onError(String error) {
                errorRef.set(error);
                latch.countDown();
            }
        });

        assertTrue(latch.await(3, TimeUnit.SECONDS));
        assertEquals(BookRepository.ERROR_API_NOT_CONFIGURED, errorRef.get());
    }
}



