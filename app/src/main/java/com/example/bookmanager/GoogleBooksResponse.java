package com.example.bookmanager;

import java.util.List;

public class GoogleBooksResponse {
    private List<BookItem> items;

    public List<BookItem> getItems() { return items; }
    public void setItems(List<BookItem> items) { this.items = items; }

    public static class BookItem {
        private String id;
        private VolumeInfo volumeInfo;

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public VolumeInfo getVolumeInfo() { return volumeInfo; }
        public void setVolumeInfo(VolumeInfo volumeInfo) { this.volumeInfo = volumeInfo; }
    }

    public static class VolumeInfo {
        private String title;
        private List<String> authors;
        private String publishedDate;
        private Integer pageCount;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public List<String> getAuthors() { return authors; }
        public void setAuthors(List<String> authors) { this.authors = authors; }

        public String getPublishedDate() { return publishedDate; }
        public void setPublishedDate(String publishedDate) { this.publishedDate = publishedDate; }

        public Integer getPageCount() { return pageCount; }
        public void setPageCount(Integer pageCount) { this.pageCount = pageCount; }
    }
}
