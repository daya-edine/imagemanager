package com.imagemanager.filter;

import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * Filtre de Prewitt - Détection de contours.
 *
 * COURS : C'est un filtre de CONVOLUTION (opération matricielle).
 * On applique deux matrices (noyaux) Gx et Gy sur l'image.
 * Ces noyaux détectent les changements de luminosité (= les contours).
 *
 * ALGORITHME :
 * 1. Convertir l'image en niveaux de gris
 * 2. Pour chaque pixel (hors bords), appliquer les noyaux Prewitt :
 *
 *   Gx (horizontal) :  [-1, 0, 1]    Gy (vertical) : [-1, -1, -1]
 *                       [-1, 0, 1]                    [ 0,  0,  0]
 *                       [-1, 0, 1]                    [ 1,  1,  1]
 *
 * 3. Magnitude = sqrt(Gx² + Gy²) → plus c'est fort, plus il y a un contour.
 * 4. Le résultat est une image en niveaux de gris montrant les contours.
 */
public class PrewittFilter extends AbstractFilter {

    // Noyaux de Prewitt (3x3)
    private static final int[][] GX = {
        {-1, 0, 1},
        {-1, 0, 1},
        {-1, 0, 1}
    };

    private static final int[][] GY = {
        {-1, -1, -1},
        { 0,  0,  0},
        { 1,  1,  1}
    };

    @Override
    public Image apply(Image image) {
        int width  = (int) image.getWidth();
        int height = (int) image.getHeight();

        Color[][] pixels = readPixels(image);

        // Étape 1 : Convertir en niveaux de gris
        double[][] grey = new double[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Color c = pixels[x][y];
                grey[x][y] = (c.getRed() + c.getGreen() + c.getBlue()) / 3.0;
            }
        }

        // Étape 2 : Appliquer les noyaux Prewitt
        Color[][] result = new Color[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                // Les pixels du bord restent noirs (pas assez de voisins)
                if (x == 0 || x == width - 1 || y == 0 || y == height - 1) {
                    result[x][y] = Color.BLACK;
                    continue;
                }

                double sumX = 0, sumY = 0;

                // Convolution 3x3
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        double g = grey[x + i][y + j];
                        sumX += GX[i + 1][j + 1] * g;
                        sumY += GY[i + 1][j + 1] * g;
                    }
                }

                // Magnitude du gradient
                double magnitude = Math.sqrt(sumX * sumX + sumY * sumY);
                double val = clamp(magnitude);

                result[x][y] = new Color(val, val, val, 1.0);
            }
        }

        return buildImage(result, width, height);
    }

    @Override
    public String getName() {
        return "Prewitt (contours)";
    }
}
