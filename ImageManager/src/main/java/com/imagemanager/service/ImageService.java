package com.imagemanager.service;

import com.imagemanager.dao.MetadataDAO;
import com.imagemanager.filter.*;
import com.imagemanager.model.ImageLibrary;
import com.imagemanager.model.ImageModel;
import com.imagemanager.transform.*;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.util.List;


public class ImageService {

    private final ImageLibrary library;  // Le modèle
    private final MetadataDAO dao;       // L'accès aux données

    private ImageModel currentImage;     // Image actuellement affichée
    private Image currentDisplayedImage; // Version avec filtres appliqués

    public ImageService() {
        this.library = new ImageLibrary();
        this.dao     = new MetadataDAO();
    }


    public ImageModel loadImage(File file) {
        ImageModel model = new ImageModel(file);
        library.addImage(model);
        currentImage = model;
        currentDisplayedImage = model.getImage();
        return model;
    }

    // ===================== APPLICATION DES FILTRES =====================


    public Image applyFilter(ImageFilter filter) {
        if (currentDisplayedImage == null) return null;

        currentDisplayedImage = filter.apply(currentDisplayedImage);

        if (currentImage != null) {
            currentImage.addAppliedFilter(filter.getName());
        }

        return currentDisplayedImage;
    }


    public Image applyTransform(ImageTransform transform) {
        if (currentDisplayedImage == null) return null;

        currentDisplayedImage = transform.apply(currentDisplayedImage);

        if (currentImage != null) {
            currentImage.addAppliedFilter(transform.getName());
        }

        return currentDisplayedImage;
    }


    public Image resetImage() {
        if (currentImage == null) return null;
        currentDisplayedImage = currentImage.getImage();
        currentImage.clearFilters();
        return currentDisplayedImage;
    }

    // ===================== CHIFFREMENT =====================


    public Image encryptImage(String password) {
        if (currentImage == null) return null;

        EncryptionFilter filter = new EncryptionFilter(password, true);
        Image encrypted = filter.apply(currentImage.getImage());

        // Remplace l'image originale (comportement attendu par le sujet)
        currentImage.setImage(encrypted);
        currentDisplayedImage = encrypted;
        currentImage.addAppliedFilter("Encryption");

        return encrypted;
    }


    public Image decryptImage(String password) {
        if (currentImage == null) return null;

        EncryptionFilter filter = new EncryptionFilter(password, false);
        Image decrypted = filter.apply(currentImage.getImage());

        currentImage.setImage(decrypted);
        currentDisplayedImage = decrypted;

        return decrypted;
    }

    // ===================== GESTION DES TAGS =====================

    public void addTag(String tag) {
        if (currentImage != null) currentImage.addTag(tag);
    }

    public void removeTag(String tag) {
        if (currentImage != null) currentImage.removeTag(tag);
    }

    public List<String> getCurrentTags() {
        return currentImage != null ? currentImage.getTags() : List.of();
    }

    public List<ImageModel> searchByTag(String tag) {
        return library.searchByTag(tag);
    }

    public List<String> getAllTags() {
        return library.getAllTags();
    }

    // ===================== SAUVEGARDE IMAGE =====================


    public void saveCurrentImage(File file) throws IOException {
        if (currentDisplayedImage == null) return;

        // Conversion Image JavaFX → BufferedImage AWT → fichier PNG
        var buffered = SwingFXUtils.fromFXImage(currentDisplayedImage, null);
        ImageIO.write(buffered, "png", file);
    }

    // ===================== PERSISTANCE JSON =====================


    public void saveMetadata() throws IOException {
        dao.save(library);
    }


    public void loadMetadata() {
        var metadata = dao.load();
        dao.applyMetadata(library, metadata);
    }

    // ===================== FACTORY DE FILTRES =====================


    public static ImageFilter createFilterByName(String name) {
        return switch (name) {
            case "Greyscale"           -> new GreyscaleFilter();
            case "Sepia"               -> new SepiaFilter();
            case "RGB Swap (G,B,R)"    -> new RGBSwapFilter();
            case "Prewitt (contours)"  -> new PrewittFilter();
            default                    -> null;
        };
    }

    // ===================== GETTERS =====================

    public ImageLibrary getLibrary()            { return library; }
    public ImageModel getCurrentImage()         { return currentImage; }
    public Image getCurrentDisplayedImage()     { return currentDisplayedImage; }

    public void setCurrentImage(ImageModel model) {
        this.currentImage = model;
        this.currentDisplayedImage = model.getImage();
    }
}
