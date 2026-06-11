package com.uni.booksearcher.controller;

import com.uni.booksearcher.model.Book;
import com.uni.booksearcher.model.BookRepository;
import com.uni.booksearcher.view.BookView;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

public class BookSearchControllerTest {

    @Mock
    private BookView mockView;

    @Mock
    private BookRepository mockRepository;

    @Mock
    private BookCacheStore mockCacheStore;

    private BookSearchController controller;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        controller = new BookSearchController(mockView, mockRepository, () -> true, mockCacheStore);
    }

    @Test
    public void testSearchWithEmptyQuery_showsError() {
        controller.onSearchButtonClicked("   ");
        verify(mockView).showError(BookSearchController.EMPTY_QUERY_MESSAGE);
        verify(mockView, never()).showLoading();
        verifyNoInteractions(mockRepository);
    }

    @Test
    public void testSearchWithValidQuery_showsLoadingAndCallsRepository() {
        controller.onSearchButtonClicked("  android  ");

        verify(mockView).showLoading();
        verify(mockRepository).searchBooks(eq("android"), org.mockito.ArgumentMatchers.any(BookRepository.BooksCallback.class));
    }

    @Test
    public void testSearchWithNoNetwork_showsErrorWithoutCallingRepository() {
        BookSearchController offlineController = new BookSearchController(mockView, mockRepository, () -> false);

        offlineController.onSearchButtonClicked("android");

        verify(mockView).showError(BookSearchController.NETWORK_ERROR_MESSAGE);
        verify(mockView, never()).showLoading();
        verifyNoInteractions(mockRepository);
    }

    @Test
    public void testSearchSuccess_withResults_showsBooks() {
        controller.onSearchButtonClicked("android");

        ArgumentCaptor<BookRepository.BooksCallback> captor = ArgumentCaptor.forClass(BookRepository.BooksCallback.class);
        verify(mockRepository).searchBooks(eq("android"), captor.capture());

        List<Book> fakeBooks = new ArrayList<>();
        fakeBooks.add(new Book());

        captor.getValue().onSuccess(fakeBooks);

        verify(mockView).hideLoading();
        verify(mockView).showBooks(fakeBooks);
    }

    @Test
    public void testSearchSuccess_withEmptyResults_showsError() {
        controller.onSearchButtonClicked("unknownbookqwerty");

        ArgumentCaptor<BookRepository.BooksCallback> captor = ArgumentCaptor.forClass(BookRepository.BooksCallback.class);
        verify(mockRepository).searchBooks(anyString(), captor.capture());

        captor.getValue().onSuccess(new ArrayList<>());

        verify(mockView).hideLoading();
        verify(mockView).showError(BookSearchController.NO_RESULTS_MESSAGE);
    }

    @Test
    public void testSearchFailure_showsError() {
        controller.onSearchButtonClicked("android");

        ArgumentCaptor<BookRepository.BooksCallback> captor = ArgumentCaptor.forClass(BookRepository.BooksCallback.class);
        verify(mockRepository).searchBooks(anyString(), captor.capture());

        captor.getValue().onError("Timeout");

        verify(mockView).hideLoading();
        verify(mockView).showError(BookSearchController.NETWORK_ERROR_MESSAGE);
    }

    @Test
    public void testSearchFailure_apiNotConfigured_showsSpecificError() {
        controller.onSearchButtonClicked("android");

        ArgumentCaptor<BookRepository.BooksCallback> captor = ArgumentCaptor.forClass(BookRepository.BooksCallback.class);
        verify(mockRepository).searchBooks(anyString(), captor.capture());

        captor.getValue().onError(BookRepository.ERROR_API_NOT_CONFIGURED);

        verify(mockView).hideLoading();
        verify(mockView).showError(BookRepository.ERROR_API_NOT_CONFIGURED);
    }

    @Test
    public void testSearchUsesCacheWhenSameQueryWasPreviouslySaved() {
        List<Book> cached = new ArrayList<>();
        cached.add(new Book());
        CachedBooks cachedBooks = new CachedBooks("android", cached);
        org.mockito.Mockito.when(mockCacheStore.getLastSuccessfulResults()).thenReturn(cachedBooks);

        controller.onSearchButtonClicked("android");

        verify(mockView).showBooks(cached);
        verifyNoInteractions(mockRepository);
    }

    @Test
    public void testLoadFeaturedBooksUsesCacheWhenAvailable() {
        List<Book> cached = new ArrayList<>();
        cached.add(new Book());
        CachedBooks cachedBooks = new CachedBooks("subject:programming", cached);
        org.mockito.Mockito.when(mockCacheStore.getLastSuccessfulResults()).thenReturn(cachedBooks);

        controller.loadFeaturedBooks();

        verify(mockView).showBooks(cached);
        verifyNoInteractions(mockRepository);
    }
}