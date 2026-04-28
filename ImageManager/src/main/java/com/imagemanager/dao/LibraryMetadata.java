package com.imagemanager.dao;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;


public class LibraryMetadata {

    @JsonProperty("images")
    private List<ImageMetadata> images;

    public LibraryMetadata() {
        this.images = new ArrayList<>();
    }

    public List<ImageMetadata> getImages() { return images; }
    public void setImages(List<ImageMetadata> images) { this.images = images; }


    public static class ImageMetadata {

        @JsonProperty("filename")
        private String filename;

        @JsonProperty("tags")
        private List<String> tags;

        @JsonProperty("filters")
        private List<String> filters;


        public ImageMetadata() {
            this.tags    = new ArrayList<>();
            this.filters = new ArrayList<>();
        }

        public ImageMetadata(String filename, List<String> tags, List<String> filters) {
            this.filename = filename;
            this.tags     = new ArrayList<>(tags);
            this.filters  = new ArrayList<>(filters);
        }

        public String getFilename() { return filename; }
        public void setFilename(String filename) { this.filename = filename; }

        public List<String> getTags() { return tags; }
        public void setTags(List<String> tags) { this.tags = tags; }

        public List<String> getFilters() { return filters; }
        public void setFilters(List<String> filters) { this.filters = filters; }
    }
}
