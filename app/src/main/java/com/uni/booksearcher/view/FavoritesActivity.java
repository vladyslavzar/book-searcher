package com.uni.booksearcher.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uni.booksearcher.R;
import com.uni.booksearcher.model.Book;

import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity implements BookAdapter.OnBookClickListener {

    private SharedPreferencesBookFavoritesStore favoritesStore;
    private BookAdapter adapter;
    private RecyclerView favoritesRecyclerView;
    private TextView favoritesEmptyText;
    private Button clearFavoritesButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);
        setTitle(R.string.favorites);

        favoritesStore = new SharedPreferencesBookFavoritesStore(this);
        favoritesRecyclerView = findViewById(R.id.favoritesRecyclerView);
        favoritesEmptyText = findViewById(R.id.favoritesEmptyText);
        clearFavoritesButton = findViewById(R.id.clearFavoritesButton);

        favoritesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        favoritesRecyclerView.setHasFixedSize(true);
        adapter = new BookAdapter(new ArrayList<>(), this);
        favoritesRecyclerView.setAdapter(adapter);

        clearFavoritesButton.setOnClickListener(v -> {
            favoritesStore.clearFavorites();
            renderFavorites();
        });

        renderFavorites();
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderFavorites();
    }

    private void renderFavorites() {
        List<Book> favorites = favoritesStore.getFavorites();
        adapter.setBooks(favorites);

        boolean hasFavorites = favorites != null && !favorites.isEmpty();
        favoritesEmptyText.setVisibility(hasFavorites ? View.GONE : View.VISIBLE);
        clearFavoritesButton.setVisibility(hasFavorites ? View.VISIBLE : View.GONE);
        favoritesRecyclerView.setVisibility(hasFavorites ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onBookClick(Book book) {
        Intent intent = new Intent(this, BookDetailActivity.class);
        intent.putExtra(BookDetailActivity.EXTRA_BOOK_DATA, book);
        startActivity(intent);
    }
}

