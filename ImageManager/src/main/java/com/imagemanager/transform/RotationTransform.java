package com.imagemanager.transform;

import javafx.scene.image.*;
import javafx.scene.paint.Color;

/**
 * Rotation de l'image de 90° dans le sens horaire.
 *
 * COURS - ALGORITHME ROTATION 90° :
 * Si l'image originale est de taille W×H,
 * la nouvelle image est de taille H×W (largeur et hauteur échangées).
 *
 * Pour un pixel en (x, y) dans l'original :
 * Sa nouvelle position est (H - 1 - y, x)
 *
 * Visualisation (3×2 → 2×3) :
 * Original :    Après rotation horaire :
 * 1 2 3         4 1
 * 4 5 6         5 2
 *               6 3
 */
public class RotationTransform implements ImageTransform {

    @Override
    public Image apply(Image image) {
        int w = (int) image.getWidth();
        int h = (int) image.getHeight();

        PixelReader reader = image.getPixelReader();

        // Après rotation 90° : largeur = h, hauteur = w
        WritableImage result = new WritableImage(h, w);
        PixelWriter writer = result.getPixelWriter();

        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                Color color = reader.getColor(x, y);
                // Nouvelle position : (h-1-y, x)
                writer.setColor(h - 1 - y, x, color);
            }
        }

        return result;
    }

    @Override
    public String getName() {
        return "Rotation 90°";
    }
}
