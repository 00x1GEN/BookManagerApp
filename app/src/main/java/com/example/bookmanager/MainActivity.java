package com.example.bookmanager;

import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements BookAdapter.OnBookClickListener {

    private static final String BASE_URL = "https://www.googleapis.com/books/v1/";
    private static final int MAX_RESULTS = 7;

    private EditText searchInput;
    private Button searchButton, viewLibraryButton;
    private RecyclerView booksRecyclerView;
    private BookAdapter bookAdapter;
    private BookStorageHelper storageHelper;
    private GoogleBooksService booksService;

    private List<Book> currentBooks = new ArrayList<>();
    private boolean showingLibrary = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupRetrofit();
        storageHelper = new BookStorageHelper(this);

        setupRecyclerView();
        setupListeners();
    }

    private void initializeViews() {
        searchInput = findViewById(R.id.search_input);
        searchButton = findViewById(R.id.search_button);
        viewLibraryButton = findViewById(R.id.view_library_button);
        booksRecyclerView = findViewById(R.id.books_recycler_view);
    }

    private void setupRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        booksService = retrofit.create(GoogleBooksService.class);
    }

    private void setupRecyclerView() {
        bookAdapter = new BookAdapter(currentBooks, this);
        booksRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        booksRecyclerView.setAdapter(bookAdapter);
    }

    private void setupListeners() {
        searchButton.setOnClickListener(v -> performSearch());

        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch();
                return true;
            }
            return false;
        });

        viewLibraryButton.setOnClickListener(v -> showLibrary());
    }

    private void performSearch() {
        String query = searchInput.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(this, "Please enter a search term", Toast.LENGTH_SHORT).show();
            return;
        }

        showingLibrary = false;
        searchBooks(query);
    }

    private void searchBooks(String query) {
        Call<GoogleBooksResponse> call = booksService.searchBooks(query, MAX_RESULTS);
        call.enqueue(new Callback<GoogleBooksResponse>() {
            @Override
            public void onResponse(Call<GoogleBooksResponse> call, Response<GoogleBooksResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Book> books = convertToBooks(response.body());
                    currentBooks.clear();
                    currentBooks.addAll(books);
                    bookAdapter.updateBooks(currentBooks);
                    updateActionButtonText();
                } else {
                    Toast.makeText(MainActivity.this, "Failed to fetch books", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<GoogleBooksResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private List<Book> convertToBooks(GoogleBooksResponse response) {
        List<Book> books = new ArrayList<>();
        if (response.getItems() == null) return books;

        for (GoogleBooksResponse.BookItem item : response.getItems()) {
            Book book = new Book();
            book.setId(item.getId());

            GoogleBooksResponse.VolumeInfo volumeInfo = item.getVolumeInfo();
            if (volumeInfo != null) {
                book.setTitle(volumeInfo.getTitle() != null ? volumeInfo.getTitle() : "Unknown Title");
                book.setAuthors(volumeInfo.getAuthors());
                book.setPublishedDate(volumeInfo.getPublishedDate());
                book.setPageCount(volumeInfo.getPageCount() != null ? volumeInfo.getPageCount() : 0);
            }
            books.add(book);
        }
        return books;
    }

    private void showLibrary() {
        showingLibrary = true;
        List<Book> savedBooks = storageHelper.getSavedBooks();
        currentBooks.clear();
        currentBooks.addAll(savedBooks);
        bookAdapter.updateBooks(currentBooks);
        updateActionButtonText();
    }

    private void updateActionButtonText() {
        bookAdapter.notifyDataSetChanged();
    }

    @Override
    public void onBookClick(Book book) {
        Toast.makeText(this, "Selected: " + book.getTitle(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onAddToLibrary(Book book) {
        if (showingLibrary) {
            // remove
            storageHelper.removeBook(book.getId());
            currentBooks.remove(book);
            bookAdapter.updateBooks(currentBooks);
            Toast.makeText(this, "Removed", Toast.LENGTH_SHORT).show();
        } else {
            // add
            storageHelper.saveBook(book);
            Toast.makeText(this, "Added", Toast.LENGTH_SHORT).show();
        }
    }

}