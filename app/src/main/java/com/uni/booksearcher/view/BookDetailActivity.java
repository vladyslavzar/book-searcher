package com.uni.booksearcher.view;

import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.uni.booksearcher.R;
import com.uni.booksearcher.model.Book;
import com.uni.booksearcher.model.VolumeInfo;

import java.util.List;

public class BookDetailActivity extends AppCompatActivity {

    public static final String EXTRA_BOOK_DATA = "BOOK_DATA";

    private SharedPreferencesBookFavoritesStore favoritesStore;
    private Button favoriteButton;
    private Book currentBook;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);
        setTitle(R.string.book_details);

        favoritesStore = new SharedPreferencesBookFavoritesStore(this);

        TextView titleText = findViewById(R.id.bookTitleText);
        TextView authorText = findViewById(R.id.bookAuthorText);
        TextView descText = findViewById(R.id.bookDescriptionText);
        ImageView coverImage = findViewById(R.id.bookCoverImage);
        favoriteButton = findViewById(R.id.favoriteButton);

        currentBook = getSerializableExtraCompat();
        VolumeInfo volumeInfo = currentBook != null ? currentBook.getVolumeInfo() : null;

        if (volumeInfo == null) {
            titleText.setText(R.string.no_book_data);
            authorText.setText(R.string.unknown_author);
            descText.setText(R.string.no_description_available);
            coverImage.setImageResource(R.drawable.book_cover_placeholder);
        } else {
            String title = volumeInfo.getTitle();
            titleText.setText(title != null && !title.trim().isEmpty() ? title : getString(R.string.unknown_title));

            List<String> authors = volumeInfo.getAuthors();
            if (authors != null && !authors.isEmpty()) {
                authorText.setText(TextUtils.join(", ", authors));
            } else {
                authorText.setText(R.string.unknown_author);
            }

            String description = volumeInfo.getDescription();
            if (description != null && !description.trim().isEmpty()) {
                descText.setText(description);
            } else {
                descText.setText(R.string.no_description_available);
            }

            String thumbUrl = volumeInfo.getThumbnailUrl();
            if (thumbUrl != null) {
                Glide.with(this)
                        .load(thumbUrl)
                        .placeholder(R.drawable.book_cover_placeholder)
                        .error(R.drawable.book_cover_placeholder)
                        .into(coverImage);
            } else {
                coverImage.setImageResource(R.drawable.book_cover_placeholder);
            }
        }

        updateFavoriteButton();
    }

    private Book getSerializableExtraCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return getIntent().getSerializableExtra(EXTRA_BOOK_DATA, Book.class);
        }

        return (Book) getIntent().getSerializableExtra(EXTRA_BOOK_DATA);
    }

    private void updateFavoriteButton() {
        if (favoriteButton == null) {
            return;
        }

        if (currentBook == null) {
            favoriteButton.setEnabled(false);
            favoriteButton.setText(R.string.favorite_unavailable);
            favoriteButton.setOnClickListener(null);
            return;
        }

        favoriteButton.setEnabled(true);
        favoriteButton.setText(favoritesStore.isFavorite(currentBook) ? R.string.remove_from_favorites : R.string.add_to_favorites);
        favoriteButton.setOnClickListener(v -> {
            boolean isFavorite = favoritesStore.toggleFavorite(currentBook);
            favoriteButton.setText(isFavorite ? R.string.remove_from_favorites : R.string.add_to_favorites);
            Toast.makeText(
                    BookDetailActivity.this,
                    isFavorite ? R.string.saved_to_favorites : R.string.removed_from_favorites,
                    Toast.LENGTH_SHORT
            ).show();
        });
    }
}