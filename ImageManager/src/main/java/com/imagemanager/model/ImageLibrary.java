package com.imagemanager.model;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


public class ImageLibrary {

    // Liste de toutes les images de la bibliothèque
    private List<ImageModel> images;

    public ImageLibrary() {
        this.images = new ArrayList<>();
    }


    public void addImage(ImageModel model) {
        if (model != null && !images.contains(model)) {
            images.add(model);
        }
    }


    public void removeImage(ImageModel model) {
        images.remove(model);
    }


    public List<ImageModel> searchByTag(String tag) {
        return images.stream()
                     .filter(img -> img.hasTag(tag))
                     .collect(Collectors.toList());
    }


    public List<ImageModel> searchByAllTags(List<String> tags) {
        return images.stream()
                     .filter(img -> tags.stream().allMatch(img::hasTag))
                     .collect(Collectors.toList());
    }


    public List<String> getAllTags() {
        return images.stream()
                     .flatMap(img -> img.getTags().stream())
                     .distinct()
                     .sorted()
                     .collect(Collectors.toList());
    }

    public List<ImageModel> getImages() {
        return new ArrayList<>(images);
    }

    public int size() {
        return images.size();
    }

    public void clear() {
        images.clear();
    }
}
