package org.example.stegomod4;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/*
CarrierImage_3_5_8: obsluguje wylacznie bezstratne obrazy w odcieniach szarosci (Greyscale, 8-bit / 1 bajt na piksel).
* Implementuje i zapisuje obrazy w formacie 8 bitowym ( skala szarosci)
*/
public class CarrierImage_3_5_8 {

    private final BufferedImage image;

    public CarrierImage_3_5_8(BufferedImage image) {
        if (image == null) {
            throw new IllegalArgumentException("Obraz nie moze byc null");
        }
        this.image = ensureGrayscaleFormat(image);
    }

    public static CarrierImage_3_5_8 loadFromFile(File file) throws IOException {
        if (!file.exists()) {
            throw new IOException("Plik nie istnieje: " + file.getAbsolutePath());
        }

        String name = file.getName().toLowerCase();
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            System.err.println("Ostrzezenie: Format JPEG uzywa stratnej kompresji DCT!");
            System.err.println("Kwantyzacja JPEG niszczy bity LSB.");
        }

        BufferedImage loaded = ImageIO.read(file);
        if (loaded == null) {
            throw new IOException("Nie udalo sie zdekodowac pliku jako obrazu: " + file.getName());
        }
        return new CarrierImage_3_5_8(loaded);
    }

    public void saveToFile(File file, String formatName) throws IOException {
        String ext = formatName.toLowerCase();
        if (ext.equals("jpg") || ext.equals("jpeg")) {
            System.err.println("Uwaga: Zapisujesz steganogram jako JPEG. To uszkodzi osadzone dane!");
        }
        boolean ok = ImageIO.write(image, formatName, file);
        if (!ok) {
            throw new IOException("Brak wbudowanego writera dla formatu: " + formatName);
        }
    }

    public CarrierImage_3_5_8 deepCopy() {
        BufferedImage copy = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                copy.getRaster().setSample(x, y, 0, image.getRaster().getSample(x, y, 0));
            }
        }
        return new CarrierImage_3_5_8(copy);
    }

    // Tworzy testowy obraz monochromatyczny
    public static CarrierImage_3_5_8 createBlank(int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int gray = ((x + y) * 255) / Math.max(1, width + height);
                img.getRaster().setSample(x, y, 0, gray);
            }
        }
        return new CarrierImage_3_5_8(img);
    }

    // Pobranie jasnosci piksela w skali szarosci [0..255]
    public int getPixelSample(int x, int y) {
        return image.getRaster().getSample(x, y, 0);
    }

    // Ustawienie nowej jasnosci piksela w skali szarosci [0..255]
    public void setPixelSample(int x, int y, int gray) {
        image.getRaster().setSample(x, y, 0, gray & 0xFF);
    }

    public int getWidth() {
        return image.getWidth();
    }

    public int getHeight() {
        return image.getHeight();
    }

    public int getTotalPixels() {
        return image.getWidth() * image.getHeight();
    }

    public BufferedImage getBufferedImage() {
        return image;
    }

    private BufferedImage ensureGrayscaleFormat(BufferedImage src) {
        if (src.getType() == BufferedImage.TYPE_BYTE_GRAY) {
            return src;
        }
        BufferedImage gray = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g2d = gray.createGraphics();
        g2d.drawImage(src, 0, 0, null);
        g2d.dispose();
        return gray;
    }
}
