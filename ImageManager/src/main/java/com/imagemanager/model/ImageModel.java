package com.imagemanager.model;

import javafx.scene.image.Image;
import java.io.File;
import java.util.ArrayList;
import java.util.List;


public class ImageModel {

    private File file;           // Fichier source de l'image
    private Image image;         // Image JavaFX chargée en mémoire
    private List<String> tags;   // Tags associés à l'image
    private List<String> appliedFilters; // Historique des filtres appliqués


    public ImageModel(File file) {
        this.file = file;
        this.image = new Image(file.toURI().toString());
        this.tags = new ArrayList<>();
        this.appliedFilters = new ArrayList<>();
    }


    public void addTag(String tag) {
        String trimmed = tag.trim().toLowerCase();
        if (!trimmed.isEmpty() && !tags.contains(trimmed)) {
            tags.add(trimmed);
        }
    }


    public void removeTag(String tag) {
        tags.remove(tag.trim().toLowerCase());
    }


    public boolean hasTag(String tag) {
        return tags.contains(tag.trim().toLowerCase());
    }


    public void addAppliedFilter(String filterName) {
        appliedFilters.add(filterName);
    }


    public void clearFilters() {
        appliedFilters.clear();
    }


    public File getFile() { return file; }

    public Image getImage() { return image; }

    public void setImage(Image image) { this.image = image; }

    public List<String> getTags() { return new ArrayList<>(tags); }

    public void setTags(List<String> tags) { this.tags = tags; }

    public List<String> getAppliedFilters() { return new ArrayList<>(appliedFilters); }

    public void setAppliedFilters(List<String> filters) { this.appliedFilters = filters; }


    public String getFileName() {
        return file.getName();
    }

    @Override
    public String toString() {
        return "ImageModel{file=" + file.getName() + ", tags=" + tags + "}";
    }
}
