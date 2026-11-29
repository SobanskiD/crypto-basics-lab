package org.example.stegomod4;


/*
Ochrona przed przepełnieniem - oblicza pojemnosc i odejmuje 12 bramek narzutu
 */
public class Capacity_3 {

    public record CapacityInfo(
            int imageWidth,
            int imageHeight,
            int totalPixels,
            int channels,
            int bitsPerPixel,
            long rawCapacityBits,
            long rawCapacityBytes,
            long usablePayloadBytes
    ) {
        @Override
        public String toString() {
            return String.format(
                    "Pojemnosc nosnika (%s): %dx%d (%d pikseli) | LSB: %d bit/kanal | " +
                    "Surowy bufor: %d bajtow | Maksymalna tresc (payload): %d bajtow (%.2f KB)",
                    channels == 3 ? "24-bit RGB" : "8-bit Gray",
                    imageWidth, imageHeight, totalPixels, bitsPerPixel,
                    rawCapacityBytes, usablePayloadBytes, usablePayloadBytes / 1024.0
            );
        }
    }

    public static class CapacityExceededException extends StegoException_3_4 {
        private final long requiredBytes;
        private final long availableBytes;

        public CapacityExceededException(long requiredBytes, long availableBytes) {
            super(String.format("Zbyt duza wiadomosc! Wymagane: %d bajtow (z ramka), dostepne w nosniku: %d bajtow.",
                    requiredBytes, availableBytes));
            this.requiredBytes = requiredBytes;
            this.availableBytes = availableBytes;
        }

        public long getRequiredBytes() {
            return requiredBytes;
        }

        public long getAvailableBytes() {
            return availableBytes;
        }
    }

    public static CapacityInfo calculate(CarrierImage_3_5_8 image, int bitsPerPixel) {
        if (bitsPerPixel < 1 || bitsPerPixel > 8) {
            throw new IllegalArgumentException("Liczba bitow LSB na piksel musi byc z zakresu [1..8]");
        }

        int w = image.getWidth();
        int h = image.getHeight();
        int totalPixels = image.getTotalPixels();

        long rawBits = (long) image.getTotalSamples() * bitsPerPixel;
        long rawBytes = rawBits / 8;
        long usablePayloadBytes = Math.max(0, rawBytes - MessageFrame_3.OVERHEAD_BYTES);

        return new CapacityInfo(
                w, h, totalPixels, image.getChannels(), bitsPerPixel,
                rawBits, rawBytes, usablePayloadBytes
        );
    }

    public static void validateFit(CarrierImage_3_5_8 image, int bitsPerPixel, int totalFrameBytes) throws CapacityExceededException {
        CapacityInfo info = calculate(image, bitsPerPixel);
        if (totalFrameBytes > info.rawCapacityBytes()) {
            throw new CapacityExceededException(totalFrameBytes, info.rawCapacityBytes());
        }
    }
}
