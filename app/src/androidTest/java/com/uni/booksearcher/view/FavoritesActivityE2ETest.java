package com.uni.booksearcher.view;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import com.uni.booksearcher.R;
import com.uni.booksearcher.model.Book;
import com.uni.booksearcher.model.VolumeInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Collection;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class FavoritesActivityE2ETest {

    @Before
    public void setUp() {
        clearAppState();
    }

    @After
    public void tearDown() {
        clearAppState();
    }

    @Test
    public void favoriteButtonTogglesAndPersistsToFavoritesScreen() {
        Book book = createBook(
                "refactoring-1",
                "Refactoring",
                "Martin Fowler",
                "Improving the design of existing code."
        );

        try (ActivityScenario<BookDetailActivity> detailScenario = ActivityScenario.launch(createDetailIntent(book))) {
            detailScenario.onActivity(activity -> {
                Button favoriteButton = activity.findViewById(R.id.favoriteButton);
                assertEquals(activity.getString(R.string.add_to_favorites), favoriteButton.getText().toString());
                favoriteButton.performClick();
            });

            InstrumentationRegistry.getInstrumentation().waitForIdleSync();

            detailScenario.onActivity(activity -> {
                Button favoriteButton = activity.findViewById(R.id.favoriteButton);
                assertEquals(activity.getString(R.string.remove_from_favorites), favoriteButton.getText().toString());
            });
        }

        try (ActivityScenario<FavoritesActivity> favoritesScenario = ActivityScenario.launch(FavoritesActivity.class)) {
            favoritesScenario.onActivity(activity -> {
                RecyclerView recyclerView = activity.findViewById(R.id.favoritesRecyclerView);
                assertEquals(View.VISIBLE, recyclerView.getVisibility());
                assertNotNull(recyclerView.getAdapter());
                assertEquals(1, recyclerView.getAdapter().getItemCount());
                recyclerView.scrollToPosition(0);
            });

            InstrumentationRegistry.getInstrumentation().waitForIdleSync();

            favoritesScenario.onActivity(activity -> {
                RecyclerView recyclerView = activity.findViewById(R.id.favoritesRecyclerView);
                RecyclerView.ViewHolder holder = recyclerView.findViewHolderForAdapterPosition(0);
                assertNotNull(holder);
                TextView titleText = holder.itemView.findViewById(R.id.itemTitleText);
                assertEquals("Refactoring", titleText.getText().toString());
            });
        }
    }

    @Test
    public void tappingFavoriteInFavoritesScreenOpensBookDetails() {
        Book book = createBook(
                "clean-code-1",
                "Clean Code",
                "Robert C. Martin",
                "A handbook of agile software craftsmanship."
        );

        SharedPreferencesBookFavoritesStore favoritesStore = new SharedPreferencesBookFavoritesStore(getContext());
        favoritesStore.toggleFavorite(book);

        try (ActivityScenario<FavoritesActivity> scenario = ActivityScenario.launch(FavoritesActivity.class)) {
            scenario.onActivity(activity -> {
                RecyclerView recyclerView = activity.findViewById(R.id.favoritesRecyclerView);
                assertEquals(View.VISIBLE, recyclerView.getVisibility());
                assertNotNull(recyclerView.getAdapter());
                assertEquals(1, recyclerView.getAdapter().getItemCount());
                recyclerView.scrollToPosition(0);
            });

            InstrumentationRegistry.getInstrumentation().waitForIdleSync();

            scenario.onActivity(activity -> {
                RecyclerView recyclerView = activity.findViewById(R.id.favoritesRecyclerView);
                RecyclerView.ViewHolder holder = recyclerView.findViewHolderForAdapterPosition(0);
                assertNotNull(holder);

                TextView titleText = holder.itemView.findViewById(R.id.itemTitleText);
                assertEquals("Clean Code", titleText.getText().toString());

                holder.itemView.performClick();
            });

            InstrumentationRegistry.getInstrumentation().waitForIdleSync();

            BookDetailActivity detailActivity = getCurrentResumedActivity(BookDetailActivity.class);
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                TextView titleText = detailActivity.findViewById(R.id.bookTitleText);
                TextView authorText = detailActivity.findViewById(R.id.bookAuthorText);
                TextView descriptionText = detailActivity.findViewById(R.id.bookDescriptionText);
                Button favoriteButton = detailActivity.findViewById(R.id.favoriteButton);

                assertEquals("Clean Code", titleText.getText().toString());
                assertEquals("Robert C. Martin", authorText.getText().toString());
                assertEquals("A handbook of agile software craftsmanship.", descriptionText.getText().toString());
                assertEquals(detailActivity.getString(R.string.remove_from_favorites), favoriteButton.getText().toString());
            });
        }
    }

    private Intent createDetailIntent(Book book) {
        Intent intent = new Intent(getContext(), BookDetailActivity.class);
        intent.putExtra(BookDetailActivity.EXTRA_BOOK_DATA, book);
        return intent;
    }

    private Book createBook(String id, String title, String author, String description) {
        VolumeInfo volumeInfo = new VolumeInfo();
        volumeInfo.setTitle(title);
        volumeInfo.setAuthors(Collections.singletonList(author));
        volumeInfo.setDescription(description);

        Book book = new Book();
        book.setId(id);
        book.setVolumeInfo(volumeInfo);
        return book;
    }

    private Context getContext() {
        return ApplicationProvider.getApplicationContext();
    }

    private <T extends Activity> T getCurrentResumedActivity(Class<T> activityClass) {
        final Activity[] resumedActivity = new Activity[1];
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Collection<Activity> resumedActivities = ActivityLifecycleMonitorRegistry.getInstance()
                    .getActivitiesInStage(Stage.RESUMED);
            for (Activity activity : resumedActivities) {
                if (activityClass.isInstance(activity)) {
                    resumedActivity[0] = activity;
                    break;
                }
            }
        });

        assertNotNull("Expected a resumed activity", resumedActivity[0]);
        return activityClass.cast(resumedActivity[0]);
    }

    private void clearAppState() {
        Context context = getContext();
        context.getSharedPreferences("book_search_history", Context.MODE_PRIVATE).edit().clear().commit();
        context.getSharedPreferences("book_favorites", Context.MODE_PRIVATE).edit().clear().commit();
    }
}





