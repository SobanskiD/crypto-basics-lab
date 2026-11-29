package org.example.stegomod4;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/*
CarrierImage_3_5_8: bezstratny nosnik obrazowy.
* Obraz w skali szarosci -> 8 bit (1 kanal), kolorowy -> 24 bit RGB (3 kanaly R, G, B).
* LSB osadzane sa w kazdej probce (piksel x kanal), kanal alfa jest przechowywany osobno i nie jest modyfikowany.
*/
public class CarrierImage_3_5_8 {

    private final BufferedImage image;   // TYPE_BYTE_GRAY (1 kanal) lub TYPE_3BYTE_BGR (kanaly R, G, B)
    private final int channels;          // 1 = szarosc, 3 = RGB
    private final byte[] alpha;

    public CarrierImage_3_5_8(BufferedImage image) {
        if (image == null) {
            throw new IllegalArgumentException("Obraz nie moze byc null");
        }
        this.image = isGrayscale(image) ? toGrayscale(image) : toRgb24(image);
        this.channels = this.image.getRaster().getNumBands();
        this.alpha = extractAlpha(image);
    }

    private CarrierImage_3_5_8(BufferedImage raster, byte[] alpha) {
        this.image = raster;
        this.channels = raster.getRaster().getNumBands();
        this.alpha = alpha;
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

    public void saveToFile(File file) throws IOException {
        String name = file.getName();
        int dot = name.lastIndexOf('.');
        String ext = dot >= 0 ? name.substring(dot + 1) : "bmp";
        saveToFile(file, ext);
    }

    public void saveToFile(File file, String formatName) throws IOException {
        String ext = formatName.toLowerCase();
        if (ext.equals("jpg") || ext.equals("jpeg")) {
            System.err.println("Uwaga: Zapisujesz steganogram jako JPEG. To uszkodzi osadzone dane!");
        }

        if (alpha == null) {
            if (!ImageIO.write(image, ext, file)) {
                throw new IOException("Brak wbudowanego writera dla formatu: " + formatName);
            }
            return;
        }

        if (ext.equals("bmp")) {
            writeBmp32WithAlpha(file);
            return;
        }

        if (!ImageIO.write(toArgb(), ext, file)) {
            throw new IOException("Brak wbudowanego writera (z kanalem alfa) dla formatu: " + formatName);
        }
    }

    public CarrierImage_3_5_8 deepCopy() {
        BufferedImage copy = new BufferedImage(image.getWidth(), image.getHeight(), image.getType());
        copy.setData(image.getData());
        return new CarrierImage_3_5_8(copy, alpha == null ? null : alpha.clone());
    }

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

    public int getPixelSample(int x, int y, int channel) {
        return image.getRaster().getSample(x, y, channel);
    }

    public void setPixelSample(int x, int y, int channel, int value) {
        image.getRaster().setSample(x, y, channel, value & 0xFF);
    }

    // Probka o indeksie liniowym: (y * szerokosc + x) * kanaly + kanal
    public int getSample(int sampleIdx) {
        int pixel = sampleIdx / channels;
        return getPixelSample(pixel % image.getWidth(), pixel / image.getWidth(), sampleIdx % channels);
    }

    public void setSample(int sampleIdx, int value) {
        int pixel = sampleIdx / channels;
        setPixelSample(pixel % image.getWidth(), pixel / image.getWidth(), sampleIdx % channels, value);
    }

    public int getChannels() {
        return channels;
    }

    public boolean isColor() {
        return channels == 3;
    }

    public int getTotalSamples() {
        return getTotalPixels() * channels;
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

    public boolean hasAlpha() {
        return alpha != null;
    }

    public BufferedImage getBufferedImage() {
        return alpha == null ? image : toArgb();
    }

    // Obraz jest szary, gdy w kazdym pikselu R == G == B
    private static boolean isGrayscale(BufferedImage src) {
        if (src.getType() == BufferedImage.TYPE_BYTE_GRAY) {
            return true;
        }
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                if (r != g || g != b) {
                    return false;
                }
            }
        }
        return true;
    }

    // 24-bit RGB, wartosci kolorow bez nakladania przezroczystosci na tlo
    private static BufferedImage toRgb24(BufferedImage src) {
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage rgb = new BufferedImage(w, h, BufferedImage.TYPE_3BYTE_BGR);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                rgb.setRGB(x, y, src.getRGB(x, y) & 0x00FFFFFF);
            }
        }
        return rgb;
    }

    private static BufferedImage toGrayscale(BufferedImage src) {
        if (src.getType() == BufferedImage.TYPE_BYTE_GRAY) {
            return src;
        }
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage gray = new BufferedImage(w, h, BufferedImage.TYPE_BYTE_GRAY);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                int lum = (int) Math.round(0.299 * r + 0.587 * g + 0.114 * b);
                gray.getRaster().setSample(x, y, 0, Math.min(255, lum));
            }
        }
        return gray;
    }

    private static byte[] extractAlpha(BufferedImage src) {
        if (!src.getColorModel().hasAlpha()) {
            return null;
        }
        int w = src.getWidth();
        int h = src.getHeight();
        byte[] a = new byte[w * h];
        boolean anyTransparent = false;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int value = src.getRGB(x, y) >>> 24;
                a[y * w + x] = (byte) value;
                if (value != 0xFF) anyTransparent = true;
            }
        }
        return anyTransparent ? a : null;
    }

    private BufferedImage toArgb() {
        int w = image.getWidth();
        int h = image.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int a = alpha[y * w + x] & 0xFF;
                out.setRGB(x, y, (a << 24) | rgbAt(x, y));
            }
        }
        return out;
    }

    private void writeBmp32WithAlpha(File file) throws IOException {
        int w = image.getWidth();
        int h = image.getHeight();
        int headerSize = 14 + 124;
        int pixelBytes = w * h * 4;

        try (OutputStream out = new BufferedOutputStream(new FileOutputStream(file))) {
            out.write('B');
            out.write('M');
            writeInt(out, headerSize + pixelBytes);
            writeInt(out, 0);
            writeInt(out, headerSize);
            writeInt(out, 124);
            writeInt(out, w);
            writeInt(out, h);            // dodatnia wysokosc = wiersze od dolu
            writeShort(out, 1);          // planes
            writeShort(out, 32);         // bity na piksel
            writeInt(out, 3);            // BI_BITFIELDS
            writeInt(out, pixelBytes);
            writeInt(out, 2835);         // 72 DPI
            writeInt(out, 2835);
            writeInt(out, 0);
            writeInt(out, 0);
            writeInt(out, 0x00FF0000);   // maska R
            writeInt(out, 0x0000FF00);   // maska G
            writeInt(out, 0x000000FF);   // maska B
            writeInt(out, 0xFF000000);   // maska A
            writeInt(out, 0x73524742);   // LCS_sRGB
            for (int i = 0; i < 12; i++) writeInt(out, 0); // endpoints + gamma
            writeInt(out, 4);            // LCS_GM_IMAGES
            writeInt(out, 0);            // profile data
            writeInt(out, 0);            // profile size
            writeInt(out, 0);            // reserved

            for (int y = h - 1; y >= 0; y--) {
                for (int x = 0; x < w; x++) {
                    int rgb = rgbAt(x, y);
                    out.write(rgb);          // B
                    out.write(rgb >>> 8);    // G
                    out.write(rgb >>> 16);   // R
                    out.write(alpha[y * w + x] & 0xFF);
                }
            }
        }
    }

    private int rgbAt(int x, int y) {
        if (channels == 1) {
            int g = getPixelSample(x, y, 0);
            return (g << 16) | (g << 8) | g;
        }
        return (getPixelSample(x, y, 0) << 16) | (getPixelSample(x, y, 1) << 8) | getPixelSample(x, y, 2);
    }

    private static void writeInt(OutputStream out, int v) throws IOException {
        out.write(v);
        out.write(v >>> 8);
        out.write(v >>> 16);
        out.write(v >>> 24);
    }

    private static void writeShort(OutputStream out, int v) throws IOException {
        out.write(v);
        out.write(v >>> 8);
    }
}
