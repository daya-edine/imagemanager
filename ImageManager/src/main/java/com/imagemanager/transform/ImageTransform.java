package com.imagemanager.transform;

import javafx.scene.image.Image;

/**
 * Interface pour les transformations géométriques.
 *
 * COURS : Même principe que ImageFilter.
 * On sépare les filtres (couleur) des transformations (géométrie).
 * C'est le principe de SÉPARATION DES RESPONSABILITÉS (SRP - SOLID).
 */
public interface ImageTransform {
    Image apply(Image image);
    String getName();
}
