package com.imagemanager.transform;

import javafx.scene.image.*;
import javafx.scene.paint.Color;

/**
 * Symétrie VERTICALE (miroir haut-bas).
 *
 * COURS - ALGORITHME :
 * Le pixel en (x, y) va en position (x, H-1-y).
 * On "retourne" l'image autour de l'axe horizontal central.
 */
public class VerticalSymmetryTransform implements ImageTransform {

    @Override
    public Image apply(Image image) {
        int w = (int) image.getWidth();
        int h = (int) image.getHeight();

        PixelReader reader = image.getPixelReader();
        WritableImage result = new WritableImage(w, h);
        PixelWriter writer = result.getPixelWriter();

        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                // Pixel (x,y) → (x, H-1-y)
                writer.setColor(x, h - 1 - y, reader.getColor(x, y));
            }
        }
        return result;
    }

    @Override
    public String getName() {
        return "Symétrie Verticale";
    }
}
