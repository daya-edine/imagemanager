package com.imagemanager.filter;

import javafx.scene.image.Image;
import javafx.scene.paint.Color;


public class GreyscaleFilter extends AbstractFilter {

    @Override
    public Image apply(Image image) {
        int width  = (int) image.getWidth();
        int height = (int) image.getHeight();

        // 1. Lecture des pixels originaux
        Color[][] pixels = readPixels(image);

        // 2. Transformation pixel par pixel
        Color[][] result = new Color[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Color c = pixels[x][y];


                double gray = (c.getRed() + c.getGreen() + c.getBlue()) / 3.0;


                result[x][y] = new Color(gray, gray, gray, c.getOpacity());
            }
        }


        return buildImage(result, width, height);
    }

    @Override
    public String getName() {
        return "Greyscale";
    }
}
