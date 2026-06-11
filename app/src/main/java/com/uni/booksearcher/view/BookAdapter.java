package com.uni.booksearcher.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.uni.booksearcher.R;
import com.uni.booksearcher.model.Book;

import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    private List<Book> books;
    private final OnBookClickListener listener;

    public interface OnBookClickListener {
        void onBookClick(Book book);
    }

    public BookAdapter(List<Book> books, OnBookClickListener listener) {
        this.books = books;
        this.listener = listener;
    }

    public void setBooks(List<Book> books) {
        this.books = books;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = books.get(position);
        holder.bind(book, listener);
    }

    @Override
    public int getItemCount() {
        return books != null ? books.size() : 0;
    }

    static class BookViewHolder extends RecyclerView.ViewHolder {
        private TextView titleText;
        private TextView authorText;
        private ImageView coverImage;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.itemTitleText);
            authorText = itemView.findViewById(R.id.itemAuthorText);
            coverImage = itemView.findViewById(R.id.itemCoverImage);
        }

        public void bind(Book book, OnBookClickListener listener) {
            String unknownTitle = itemView.getContext().getString(R.string.unknown_title);
            String unknownAuthor = itemView.getContext().getString(R.string.unknown_author);

            if (book.getVolumeInfo() != null) {
                String title = book.getVolumeInfo().getTitle();
                titleText.setText(title != null && !title.trim().isEmpty() ? title : unknownTitle);

                if (book.getVolumeInfo().getAuthors() != null && !book.getVolumeInfo().getAuthors().isEmpty()) {
                    authorText.setText(book.getVolumeInfo().getAuthors().get(0));
                } else {
                    authorText.setText(unknownAuthor);
                }

                String thumbnailUrl = book.getVolumeInfo().getThumbnailUrl();
                if (thumbnailUrl != null) {
                    Glide.with(itemView.getContext())
                            .load(thumbnailUrl)
                            .placeholder(R.drawable.book_cover_placeholder)
                            .error(R.drawable.book_cover_placeholder)
                            .into(coverImage);
                } else {
                    coverImage.setImageResource(R.drawable.book_cover_placeholder);
                }
            } else {
                titleText.setText(unknownTitle);
                authorText.setText(unknownAuthor);
                coverImage.setImageResource(R.drawable.book_cover_placeholder);
            }

            coverImage.setContentDescription(itemView.getContext().getString(R.string.book_cover_description));
            itemView.setOnClickListener(v -> listener.onBookClick(book));
        }
    }
}