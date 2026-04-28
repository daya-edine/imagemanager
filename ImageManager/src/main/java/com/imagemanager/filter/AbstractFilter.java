package com.imagemanager.filter;

import javafx.scene.image.*;
import javafx.scene.paint.Color;


public abstract class AbstractFilter implements ImageFilter {


    protected Color[][] readPixels(Image image) {
        int width  = (int) image.getWidth();
        int height = (int) image.getHeight();
        PixelReader reader = image.getPixelReader();

        Color[][] pixels = new Color[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                pixels[x][y] = reader.getColor(x, y);
            }
        }
        return pixels;
    }


    protected Image buildImage(Color[][] pixels, int width, int height) {
        WritableImage result = new WritableImage(width, height);
        PixelWriter writer = result.getPixelWriter();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                writer.setColor(x, y, clamp(pixels[x][y]));
            }
        }
        return result;
    }


    protected Color clamp(Color color) {
        double r = Math.max(0, Math.min(1, color.getRed()));
        double g = Math.max(0, Math.min(1, color.getGreen()));
        double b = Math.max(0, Math.min(1, color.getBlue()));
        return new Color(r, g, b, color.getOpacity());
    }


    protected double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
