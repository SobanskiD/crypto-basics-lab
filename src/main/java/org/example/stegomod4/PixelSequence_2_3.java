package org.example.stegomod4;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Random;

/*
    Trajektoria pikseli
 */
public class PixelSequence_2_3 {

    public enum TraversalOrder {
        SEQUENTIAL_ROW_WISE, // Od lewej do prawej, od gory do dolu
        PRNG_KEY_SCATTERED
    }

    // Generowanie tablicy pikseli
    public static int[] generateOrder(int totalPixels, TraversalOrder order, String passwordKey) {
        int[] indices = new int[totalPixels];
        for (int i = 0; i < totalPixels; i++) {
            indices[i] = i;
        }

        if (order == TraversalOrder.SEQUENTIAL_ROW_WISE || passwordKey == null || passwordKey.trim().isEmpty()) {
            return indices;
        }

        // Tasowanie Fishera-Yatesa
        long seed = deriveSeedFromPassword(passwordKey);
        Random prng = new Random(seed);

        for (int i = totalPixels - 1; i > 0; i--) {
            int j = prng.nextInt(i + 1);
            int temp = indices[i];
            indices[i] = indices[j];
            indices[j] = temp;
        }

        return indices;
    }

    private static long deriveSeedFromPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            long seed = 0;
            for (int i = 0; i < 8; i++) {
                seed = (seed << 8) | (hash[i] & 0xFFL);
            }
            return seed;
        } catch (NoSuchAlgorithmException e) {
            return password.hashCode();
        }
    }
}
