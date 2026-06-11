package com.uni.booksearcher.view;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.uni.booksearcher.controller.RecentSearchManager;
import com.uni.booksearcher.controller.SearchHistoryStore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SharedPreferencesSearchHistoryStore implements SearchHistoryStore {

    private static final String PREFS_NAME = "book_search_history";
    private static final String KEY_RECENT_QUERIES_JSON = "recent_queries_json";

    private final SharedPreferences sharedPreferences;
    private final Gson gson;
    private final RecentSearchManager recentSearchManager;

    public SharedPreferencesSearchHistoryStore(Context context) {
        this.sharedPreferences = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
        this.recentSearchManager = new RecentSearchManager();
    }

    @Override
    public List<String> getRecentSearches() {
        String recentQueriesJson = sharedPreferences.getString(KEY_RECENT_QUERIES_JSON, null);
        if (recentQueriesJson == null) {
            return new ArrayList<>();
        }

        String[] recentQueriesArray = gson.fromJson(recentQueriesJson, String[].class);
        List<String> recentQueries = recentQueriesArray != null ? new ArrayList<>(Arrays.asList(recentQueriesArray)) : new ArrayList<>();
        return recentSearchManager.normalizeSearches(recentQueries);
    }

    @Override
    public void recordSearch(String query) {
        List<String> updatedRecentSearches = recentSearchManager.recordSearch(getRecentSearches(), query);
        if (updatedRecentSearches.isEmpty()) {
            sharedPreferences.edit().remove(KEY_RECENT_QUERIES_JSON).apply();
            return;
        }

        sharedPreferences.edit()
                .putString(KEY_RECENT_QUERIES_JSON, gson.toJson(updatedRecentSearches))
                .apply();
    }

    @Override
    public void clearSearches() {
        sharedPreferences.edit().remove(KEY_RECENT_QUERIES_JSON).apply();
    }
}

