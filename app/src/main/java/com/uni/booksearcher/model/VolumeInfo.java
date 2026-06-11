package com.uni.booksearcher.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class VolumeInfo implements Serializable {
    private String title;
    private List<String> authors;
    private String description;

    @SerializedName("imageLinks")
    private ImageLinks imageLinks;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public List<String> getAuthors() { return authors; }
    public void setAuthors(List<String> authors) { this.authors = authors; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public void setImageLinks(ImageLinks imageLinks) { this.imageLinks = imageLinks; }

    public String getThumbnailUrl() {
        String thumbnail = imageLinks != null ? imageLinks.getThumbnail() : null;
        if (thumbnail != null && !thumbnail.trim().isEmpty()) {
            return thumbnail.replace("http:", "https:");
        }
        return null;
    }

    public static class ImageLinks implements Serializable {
        @SerializedName("thumbnail")
        private String thumbnail;

        public String getThumbnail() {
            return thumbnail;
        }

        public void setThumbnail(String thumbnail) {
            this.thumbnail = thumbnail;
        }
    }
}