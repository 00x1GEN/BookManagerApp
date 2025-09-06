package com.example.bookmanager;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class BookStorageHelper {
    private static final String PREF_NAME = "BookLibrary";
    private static final String KEY_BOOKS = "saved_books";

    private SharedPreferences sharedPreferences;
    private Gson gson;

    public BookStorageHelper(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void saveBook(Book book) {
        List<Book> books = getSavedBooks();
        // check if exists
        for (Book b : books) {
            if (b.getId().equals(book.getId())) {
                return; // book exists
            }
        }
        books.add(book);
        saveBooks(books);
    }

    public List<Book> getSavedBooks() {
        String json = sharedPreferences.getString(KEY_BOOKS, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<Book>>(){}.getType();
        return gson.fromJson(json, type);
    }

    public void removeBook(String bookId) {
        List<Book> books = getSavedBooks();
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId().equals(bookId)) {
                books.remove(i);
                break;
            }
        }
        saveBooks(books);
    }

    private void saveBooks(List<Book> books) {
        String json = gson.toJson(books);
        sharedPreferences.edit().putString(KEY_BOOKS, json).apply();
    }
}