package com.uni.booksearcher.view;

import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.uni.booksearcher.R;
import com.uni.booksearcher.controller.BookSearchController;
import com.uni.booksearcher.model.Book;
import com.uni.booksearcher.model.BookRepository;
import com.uni.booksearcher.model.VolumeInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

@RunWith(AndroidJUnit4.class)
public class MainActivityTest {

    @Before
    public void setUp() {
        BookSearchControllerProvider.reset();
        clearAppState();
    }

    @After
    public void tearDown() {
        BookSearchControllerProvider.reset();
        clearAppState();
    }

    @Test
    public void testEmptySearchQuery_showsError() {
        BookSearchControllerProvider.setFactory((view, context) ->
                new BookSearchController(view, createFakeRepository(createBooks()), () -> true));

        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                EditText searchInput = activity.findViewById(R.id.searchInput);
                searchInput.setText("");

                Button searchButton = activity.findViewById(R.id.searchButton);
                searchButton.performClick();
            });

            InstrumentationRegistry.getInstrumentation().waitForIdleSync();

            scenario.onActivity(activity -> {
                TextView errorText = activity.findViewById(R.id.errorText);
                assertEquals(View.VISIBLE, errorText.getVisibility());
                assertEquals(BookSearchController.EMPTY_QUERY_MESSAGE, errorText.getText().toString());
            });
        }
    }

    private BookRepository createFakeRepository(List<Book> books) {
        return new BookRepository() {
            @Override
            public void searchBooks(String query, BookRepository.BooksCallback callback) {
                callback.onSuccess(books);
            }
        };
    }

    private List<Book> createBooks() {
        VolumeInfo volumeInfo = new VolumeInfo();
        volumeInfo.setTitle("Reference title");
        volumeInfo.setAuthors(Collections.singletonList("Reference author"));
        volumeInfo.setDescription("Reference description.");

        Book book = new Book();
        book.setId("reference-1");
        book.setVolumeInfo(volumeInfo);

        return Collections.singletonList(book);
    }

    private void clearAppState() {
        Context context = ApplicationProvider.getApplicationContext();
        context.getSharedPreferences("book_search_history", Context.MODE_PRIVATE).edit().clear().commit();
        context.getSharedPreferences("book_favorites", Context.MODE_PRIVATE).edit().clear().commit();
    }
}