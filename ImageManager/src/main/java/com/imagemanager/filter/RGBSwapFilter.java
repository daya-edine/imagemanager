package com.imagemanager.filter;

import javafx.scene.image.Image;
import javafx.scene.paint.Color;


public class RGBSwapFilter extends AbstractFilter {

    @Override
    public Image apply(Image image) {
        int width  = (int) image.getWidth();
        int height = (int) image.getHeight();

        Color[][] pixels = readPixels(image);
        Color[][] result = new Color[width][height];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Color c = pixels[x][y];


                result[x][y] = new Color(
                    c.getGreen(),
                    c.getBlue(),
                    c.getRed(),
                    c.getOpacity()
                );
            }
        }

        return buildImage(result, width, height);
    }

    @Override
    public String getName() {
        return "RGB Swap (G,B,R)";
    }
}
