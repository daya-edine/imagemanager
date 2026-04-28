package com.imagemanager.filter;

import javafx.scene.image.*;
import javafx.scene.paint.Color;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class EncryptionFilter extends AbstractFilter {

    private final String password;
    private final boolean encrypt; // true = chiffrer, false = déchiffrer


    public EncryptionFilter(String password, boolean encrypt) {
        this.password = password;
        this.encrypt  = encrypt;
    }

    @Override
    public Image apply(Image image) {
        int width  = (int) image.getWidth();
        int height = (int) image.getHeight();
        int total  = width * height; // nombre total de pixels


        PixelReader reader = image.getPixelReader();
        Color[] pixels = new Color[total];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                pixels[y * width + x] = reader.getColor(x, y);
            }
        }


        List<Integer> indices = generatePermutation(total);


        Color[] result = new Color[total];

        if (encrypt) {

            for (int i = 0; i < total; i++) {
                result[indices.get(i)] = pixels[i];
            }
        } else {

            for (int i = 0; i < total; i++) {
                result[i] = pixels[indices.get(i)];
            }
        }

        WritableImage output = new WritableImage(width, height);
        PixelWriter writer   = output.getPixelWriter();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                writer.setColor(x, y, result[y * width + x]);
            }
        }
        return output;
    }


    private List<Integer> generatePermutation(int size) {
        try {

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] seed = digest.digest(password.getBytes());


            SecureRandom rng = new SecureRandom(seed);


            List<Integer> indices = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                indices.add(i);
            }


            Collections.shuffle(indices, rng);

            return indices;

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 non disponible", e);
        }
    }

    @Override
    public String getName() {
        return encrypt ? "Encryption" : "Decryption";
    }
}
