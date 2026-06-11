package com.uni.booksearcher.view;

import android.app.Activity;
import android.content.Context;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.view.menu.MenuBuilder;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.ChipGroup;

import com.uni.booksearcher.R;
import com.uni.booksearcher.controller.BookSearchController;
import com.uni.booksearcher.model.Book;
import com.uni.booksearcher.model.BookRepository;
import com.uni.booksearcher.model.VolumeInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class MainActivityE2ETest {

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
    public void openingFavoritesFromOverflowMenu_showsFavoritesScreen() {
        BookSearchControllerProvider.setFactory((view, context) ->
                new BookSearchController(view, createFakeRepository(createBooks()), () -> true));

        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                MenuBuilder menu = new MenuBuilder(activity);
                activity.onCreateOptionsMenu(menu);

                MenuItem favoritesItem = menu.findItem(R.id.action_favorites);
                assertNotNull(favoritesItem);
                activity.onOptionsItemSelected(favoritesItem);
            });

            InstrumentationRegistry.getInstrumentation().waitForIdleSync();

            FavoritesActivity favoritesActivity = getCurrentResumedActivity(FavoritesActivity.class);
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                TextView emptyText = favoritesActivity.findViewById(R.id.favoritesEmptyText);
                assertEquals(View.VISIBLE, emptyText.getVisibility());
            });
        }
    }

    @Test
    public void searchShowsResultsAndOpensDetailScreen() {
        List<Book> books = createBooks();
        BookSearchControllerProvider.setFactory((view, context) ->
                new BookSearchController(view, createFakeRepository(books), () -> true));

        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                EditText searchInput = activity.findViewById(R.id.searchInput);
                searchInput.setText("Harry Potter");
                Button searchButton = activity.findViewById(R.id.searchButton);
                searchButton.performClick();
            });

            InstrumentationRegistry.getInstrumentation().waitForIdleSync();

            scenario.onActivity(activity -> {
                EditText searchInput = activity.findViewById(R.id.searchInput);
                assertFalse(searchInput.isFocused());

                RecyclerView recyclerView = activity.findViewById(R.id.recyclerView);
                assertEquals(View.VISIBLE, recyclerView.getVisibility());
                assertEquals(1, recyclerView.getAdapter().getItemCount());
                recyclerView.scrollToPosition(0);
            });

            InstrumentationRegistry.getInstrumentation().waitForIdleSync();

            scenario.onActivity(activity -> {
                RecyclerView recyclerView = activity.findViewById(R.id.recyclerView);
                RecyclerView.ViewHolder holder = recyclerView.findViewHolderForAdapterPosition(0);
                assertNotNull(holder);

                TextView titleText = holder.itemView.findViewById(R.id.itemTitleText);
                assertEquals("Harry Potter and the Sorcerer's Stone", titleText.getText().toString());

                holder.itemView.performClick();
            });

            InstrumentationRegistry.getInstrumentation().waitForIdleSync();

            BookDetailActivity detailActivity = getCurrentResumedActivity(BookDetailActivity.class);
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                TextView titleText = detailActivity.findViewById(R.id.bookTitleText);
                TextView authorText = detailActivity.findViewById(R.id.bookAuthorText);
                TextView descriptionText = detailActivity.findViewById(R.id.bookDescriptionText);

                assertEquals("Harry Potter and the Sorcerer's Stone", titleText.getText().toString());
                assertEquals("J.K. Rowling", authorText.getText().toString());
                assertEquals("A magical journey.", descriptionText.getText().toString());
            });
        }
    }

    @Test
    public void offlineSearchShowsNetworkError() {
        BookSearchControllerProvider.setFactory((view, context) ->
                new BookSearchController(view, createFakeRepository(createBooks()), () -> false));

        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                EditText searchInput = activity.findViewById(R.id.searchInput);
                searchInput.setText("android");
                Button searchButton = activity.findViewById(R.id.searchButton);
                searchButton.performClick();
            });

            InstrumentationRegistry.getInstrumentation().waitForIdleSync();

            scenario.onActivity(activity -> {
                TextView errorText = activity.findViewById(R.id.errorText);
                assertEquals(View.VISIBLE, errorText.getVisibility());
                assertEquals(BookSearchController.NETWORK_ERROR_MESSAGE, errorText.getText().toString());
            });
        }
    }

    @Test
    public void recentSearchesCanBeClearedFromMainScreen() {
        BookSearchControllerProvider.setFactory((view, context) ->
                new BookSearchController(view, createFakeRepository(createBooks()), () -> true));

        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            scenario.onActivity(activity -> {
                EditText searchInput = activity.findViewById(R.id.searchInput);
                searchInput.setText("android");
                Button searchButton = activity.findViewById(R.id.searchButton);
                searchButton.performClick();
            });

            InstrumentationRegistry.getInstrumentation().waitForIdleSync();

            scenario.onActivity(activity -> {
                LinearLayout recentSearchesContainer = activity.findViewById(R.id.recentSearchesContainer);
                ChipGroup recentSearchesGroup = activity.findViewById(R.id.recentSearchesGroup);

                assertEquals(View.VISIBLE, recentSearchesContainer.getVisibility());
                assertTrue(recentSearchesGroup.getChildCount() > 0);

                Button clearRecentSearchesButton = activity.findViewById(R.id.clearRecentSearchesButton);
                clearRecentSearchesButton.performClick();
            });

            InstrumentationRegistry.getInstrumentation().waitForIdleSync();

            scenario.onActivity(activity -> {
                LinearLayout recentSearchesContainer = activity.findViewById(R.id.recentSearchesContainer);
                ChipGroup recentSearchesGroup = activity.findViewById(R.id.recentSearchesGroup);

                assertEquals(View.GONE, recentSearchesContainer.getVisibility());
                assertEquals(0, recentSearchesGroup.getChildCount());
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
        volumeInfo.setTitle("Harry Potter and the Sorcerer's Stone");
        volumeInfo.setAuthors(Collections.singletonList("J.K. Rowling"));
        volumeInfo.setDescription("A magical journey.");

        Book book = new Book();
        book.setId("hp-1");
        book.setVolumeInfo(volumeInfo);

        return Collections.singletonList(book);
    }

    private <T extends Activity> T getCurrentResumedActivity(Class<T> activityClass) {
        final Activity[] resumedActivity = new Activity[1];
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Collection<Activity> resumedActivities = ActivityLifecycleMonitorRegistry.getInstance()
                    .getActivitiesInStage(Stage.RESUMED);
            if (!resumedActivities.isEmpty()) {
                resumedActivity[0] = resumedActivities.iterator().next();
            }
        });

        assertNotNull("Expected a resumed activity", resumedActivity[0]);
        assertTrue(activityClass.isInstance(resumedActivity[0]));
        return activityClass.cast(resumedActivity[0]);
    }

    private void clearAppState() {
        Context context = ApplicationProvider.getApplicationContext();
        context.getSharedPreferences("book_search_history", Context.MODE_PRIVATE).edit().clear().commit();
        context.getSharedPreferences("book_favorites", Context.MODE_PRIVATE).edit().clear().commit();
    }
}












