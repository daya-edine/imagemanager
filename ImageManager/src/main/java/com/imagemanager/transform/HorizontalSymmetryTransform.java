package com.imagemanager.transform;

import javafx.scene.image.*;
import javafx.scene.paint.Color;

/**
 * Symétrie HORIZONTALE (miroir gauche-droite).
 *
 * COURS - ALGORITHME :
 * Le pixel en (x, y) va en position (W-1-x, y).
 * On "retourne" l'image autour de l'axe vertical central.
 */
public class HorizontalSymmetryTransform implements ImageTransform {

    @Override
    public Image apply(Image image) {
        int w = (int) image.getWidth();
        int h = (int) image.getHeight();

        PixelReader reader = image.getPixelReader();
        WritableImage result = new WritableImage(w, h);
        PixelWriter writer = result.getPixelWriter();

        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                // Pixel (x,y) → (W-1-x, y)
                writer.setColor(w - 1 - x, y, reader.getColor(x, y));
            }
        }
        return result;
    }

    @Override
    public String getName() {
        return "Symétrie Horizontale";
    }
}
