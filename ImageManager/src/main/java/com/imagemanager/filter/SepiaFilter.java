package com.imagemanager.filter;

import javafx.scene.image.Image;
import javafx.scene.paint.Color;


public class SepiaFilter extends AbstractFilter {

    @Override
    public Image apply(Image image) {
        int width  = (int) image.getWidth();
        int height = (int) image.getHeight();

        Color[][] pixels = readPixels(image);
        Color[][] result = new Color[width][height];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Color c = pixels[x][y];
                double r = c.getRed();
                double g = c.getGreen();
                double b = c.getBlue();

                // Formule sépia standard
                double newR = clamp(r * 0.393 + g * 0.769 + b * 0.189);
                double newG = clamp(r * 0.349 + g * 0.686 + b * 0.168);
                double newB = clamp(r * 0.272 + g * 0.534 + b * 0.131);

                result[x][y] = new Color(newR, newG, newB, c.getOpacity());
            }
        }

        return buildImage(result, width, height);
    }

    @Override
    public String getName() {
        return "Sepia";
    }
}
