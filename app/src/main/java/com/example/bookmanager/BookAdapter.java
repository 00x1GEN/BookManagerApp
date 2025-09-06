package com.example.bookmanager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {
    private List<Book> books;
    private OnBookClickListener listener;

    public interface OnBookClickListener {
        void onBookClick(Book book);
        void onAddToLibrary(Book book);
    }

    public BookAdapter(List<Book> books, OnBookClickListener listener) {
        this.books = books;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = books.get(position);
        holder.bind(book, listener);
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    public void updateBooks(List<Book> newBooks) {
        books = newBooks;
        notifyDataSetChanged();
    }

    static class BookViewHolder extends RecyclerView.ViewHolder {
        private TextView title, author, publishedDate, pageCount;
        private Button actionButton;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.title);
            author = itemView.findViewById(R.id.author);
            publishedDate = itemView.findViewById(R.id.published_date);
            pageCount = itemView.findViewById(R.id.page_count);
            actionButton = itemView.findViewById(R.id.action_button);
        }

        public void bind(Book book, OnBookClickListener listener) {
            title.setText(book.getTitle());
            author.setText(book.getAuthorsFormatted());
            publishedDate.setText(book.getPublishedDate() != null ? book.getPublishedDate() : "Unknown date");
            pageCount.setText(book.getPageCount() > 0 ? book.getPageCount() + " pages" : "Pages unknown");

            itemView.setOnClickListener(v -> listener.onBookClick(book));
            actionButton.setOnClickListener(v -> listener.onAddToLibrary(book));
        }
    }
}