package org.example.visualcryptomod5;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.security.SecureRandom;

public class VisualSecretSharing_1_2_4 {

    private static final int[][] PATTERNS = {
            {1, 1, 0, 0},
            {0, 0, 1, 1},
            {1, 0, 1, 0},
            {0, 1, 0, 1},
            {1, 0, 0, 1},
            {0, 1, 1, 0}
    };

    private static final SecureRandom RNG = new SecureRandom();

    public record Shares(BufferedImage share1, BufferedImage share2) {}

    public static Shares generateShares(BufferedImage original) {
        int width = original.getWidth();
        int height = original.getHeight();

        int outWidth = width * 2;
        int outHeight = height * 2;

        BufferedImage share1 = new BufferedImage(outWidth, outHeight, BufferedImage.TYPE_INT_RGB);
        BufferedImage share2 = new BufferedImage(outWidth, outHeight, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                boolean isBlack = isPixelBlack(original, x, y);

                int patternIdx = RNG.nextInt(PATTERNS.length);
                int[] p1 = PATTERNS[patternIdx];
                int[] p2;

                if (!isBlack) {
                    p2 = p1;
                } else {
                    p2 = new int[4];
                    for (int i = 0; i < 4; i++) {
                        p2[i] = (p1[i] == 1) ? 0 : 1;
                    }
                }

                setSubpixels(share1, x * 2, y * 2, p1);
                setSubpixels(share2, x * 2, y * 2, p2);
            }
        }

        return new Shares(share1, share2);
    }

    public static BufferedImage overlayShares(BufferedImage share1, BufferedImage share2) {
        if (share1.getWidth() != share2.getWidth() || share1.getHeight() != share2.getHeight()) {
            throw new IllegalArgumentException("Wymiary obu udzialow musza byc identyczne!");
        }

        int width = share1.getWidth();
        int height = share1.getHeight();
        BufferedImage overlay = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                boolean black1 = isPixelBlack(share1, x, y);
                boolean black2 = isPixelBlack(share2, x, y);

                if (black1 || black2) {
                    overlay.setRGB(x, y, 0x000000);
                } else {
                    overlay.setRGB(x, y, 0xFFFFFF);
                }
            }
        }

        return overlay;
    }

    public static BufferedImage createSecretTextImage(String text, int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);

        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.BOLD, 22));
        g.drawString(text, 15, height / 2 + 8);
        g.dispose();

        return img;
    }

    private static boolean isPixelBlack(BufferedImage img, int x, int y) {
        int rgb = img.getRGB(x, y);
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        int luminance = (int) (0.299 * r + 0.587 * g + 0.114 * b);
        return luminance < 128;
    }

    private static void setSubpixels(BufferedImage target, int startX, int startY, int[] subpixels) {
        int[][] coords = {{0, 0}, {1, 0}, {0, 1}, {1, 1}};
        for (int i = 0; i < 4; i++) {
            int px = startX + coords[i][0];
            int py = startY + coords[i][1];
            int color = (subpixels[i] == 1) ? 0x000000 : 0xFFFFFF;
            target.setRGB(px, py, color);
        }
    }
}
