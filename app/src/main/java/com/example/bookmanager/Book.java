package com.example.bookmanager;

import java.io.Serializable;
import java.util.List;

public class Book implements Serializable {
    private String id;
    private String title;
    private List<String> authors;
    private String publishedDate;
    private int pageCount;

    public Book() {}

    public Book(String id, String title, List<String> authors, String publishedDate, int pageCount) {
        this.id = id;
        this.title = title;
        this.authors = authors;
        this.publishedDate = publishedDate;
        this.pageCount = pageCount;
    }

    // get/set
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public List<String> getAuthors() { return authors; }
    public void setAuthors(List<String> authors) { this.authors = authors; }

    public String getPublishedDate() { return publishedDate; }
    public void setPublishedDate(String publishedDate) { this.publishedDate = publishedDate; }

    public int getPageCount() { return pageCount; }
    public void setPageCount(int pageCount) { this.pageCount = pageCount; }

    public String getAuthorsFormatted() {
        if (authors == null || authors.isEmpty()) return "Unknown Author";
        return String.join(", ", authors);
    }
}