package com.uni.booksearcher.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.uni.booksearcher.R;
import com.uni.booksearcher.controller.BookSearchController;
import com.uni.booksearcher.controller.SearchHistoryStore;
import com.uni.booksearcher.model.Book;

import java.util.ArrayList;
import java.util.List;

/**
 * The main screen of the application that allows users to search for books.
 * Acts as the View in the MVC architectural pattern.
 */
public class MainActivity extends AppCompatActivity implements BookView, BookAdapter.OnBookClickListener {

    private EditText searchInput;
    private Button searchButton;
    private Button clearRecentSearchesButton;
    private LinearLayout recentSearchesContainer;
    private ChipGroup recentSearchesGroup;
    private ProgressBar progressBar;
    private TextView errorText;
    private RecyclerView recyclerView;

    private BookAdapter adapter;
    private BookSearchController controller;
    private SearchHistoryStore searchHistoryStore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // UI Component Initialization
        searchInput = findViewById(R.id.searchInput);
        searchButton = findViewById(R.id.searchButton);
        clearRecentSearchesButton = findViewById(R.id.clearRecentSearchesButton);
        recentSearchesContainer = findViewById(R.id.recentSearchesContainer);
        recentSearchesGroup = findViewById(R.id.recentSearchesGroup);
        progressBar = findViewById(R.id.progressBar);
        errorText = findViewById(R.id.errorText);
        recyclerView = findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);
        adapter = new BookAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);

        searchHistoryStore = new SharedPreferencesSearchHistoryStore(this);

        controller = BookSearchControllerProvider.create(this, this);
        renderRecentSearches(searchHistoryStore.getRecentSearches());
        controller.loadFeaturedBooks();

        clearRecentSearchesButton.setOnClickListener(v -> {
            searchHistoryStore.clearSearches();
            renderRecentSearches(searchHistoryStore.getRecentSearches());
        });

        searchButton.setOnClickListener(v -> performSearch());
        searchInput.setOnEditorActionListener((textView, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch();
                return true;
            }
            return false;
        });
    }

    private void performSearch() {
        performSearch(searchInput.getText().toString());
    }

    private void performSearch(String query) {
        hideKeyboard();
        String trimmedQuery = query == null ? "" : query.trim();
        if (!trimmedQuery.isEmpty()) {
            searchInput.setText(trimmedQuery);
            searchInput.setSelection(trimmedQuery.length());
            searchHistoryStore.recordSearch(trimmedQuery);
            renderRecentSearches(searchHistoryStore.getRecentSearches());
        }

        controller.onSearchButtonClicked(trimmedQuery);
    }

    private void hideKeyboard() {
        View currentFocus = getCurrentFocus();
        if (currentFocus == null) {
            currentFocus = searchInput;
        }

        InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (inputMethodManager != null && currentFocus != null) {
            inputMethodManager.hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
        }
        searchInput.clearFocus();
    }

    private void renderRecentSearches(List<String> recentSearches) {
        recentSearchesGroup.removeAllViews();

        if (recentSearches == null || recentSearches.isEmpty()) {
            recentSearchesContainer.setVisibility(View.GONE);
            return;
        }

        for (String recentSearch : recentSearches) {
            Chip chip = new Chip(this);
            chip.setText(recentSearch);
            chip.setCheckable(false);
            chip.setClickable(true);
            chip.setOnClickListener(v -> {
                searchInput.setText(recentSearch);
                searchInput.setSelection(recentSearch.length());
                performSearch(recentSearch);
            });
            recentSearchesGroup.addView(chip);
        }

        recentSearchesContainer.setVisibility(View.VISIBLE);
    }

    @Override
    public void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        errorText.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);
    }

    @Override
    public void hideLoading() {
        progressBar.setVisibility(View.GONE);
    }

    @Override
    public void showBooks(List<Book> books) {
        progressBar.setVisibility(View.GONE);
        errorText.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
        adapter.setBooks(books);
    }

    @Override
    public void showError(String message) {
        progressBar.setVisibility(View.GONE);
        errorText.setVisibility(View.VISIBLE);
        errorText.setText(message);
        recyclerView.setVisibility(adapter != null && adapter.getItemCount() > 0 ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onBookClick(Book book) {
        Intent intent = new Intent(this, BookDetailActivity.class);
        intent.putExtra(BookDetailActivity.EXTRA_BOOK_DATA, book);
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_favorites) {
            startActivity(new Intent(this, FavoritesActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}