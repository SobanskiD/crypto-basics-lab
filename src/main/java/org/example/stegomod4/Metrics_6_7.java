package org.example.stegomod4;

/*
 Porównuje piksele oryginału i stetogramu
 */
public class Metrics_6_7 {

    public record MetricsResult(
            String mode,
            int totalPixels,
            int modifiedPixels,
            double modifiedPercentage,
            int maxDifference,
            double mse,
            double psnrDb
    ) {
        @Override
        public String toString() {
            String psnrStr = Double.isInfinite(psnrDb) ? "Nieskonczonosc (obrazy identyczne)" : String.format("%.2f dB", psnrDb);
            return String.format(
                    "--- Metryki jakosci obrazu (%s: Oryginal vs Steganogram) ---\n" +
                    "• Zmienione probki (piksel x kanal): %d z %d (%.2f%% calosci)\n" +
                    "• Maksymalna zmiana wartosci kanalu: %d (w skali 0..255)\n" +
                    "• Sredni blad kwadratowy (MSE): %.6f\n" +
                    "• Stosunek sygnalu do szumu (PSNR): %s\n" +
                    "• Ocena percepcyjna: %s",
                    mode, modifiedPixels, totalPixels, modifiedPercentage,
                    maxDifference, mse, psnrStr,
                    evaluateQuality(psnrDb)
            );
        }

        private static String evaluateQuality(double psnr) {
            if (Double.isInfinite(psnr) || psnr >= 50.0) {
                return "Doskonala (zmiany calkowicie niewidoczne dla oka)";
            } else if (psnr >= 40.0) {
                return "Bardzo dobra (niewidoczne w normalnych warunkach)";
            } else if (psnr >= 30.0) {
                return "Srednia (mozliwy widoczny szum na jednolitym tle)";
            } else {
                return "Niska (wyrazne znieksztalcenia jasnosci)";
            }
        }
    }

    public static MetricsResult compare(CarrierImage_3_5_8 original, CarrierImage_3_5_8 stego) {
        if (original.getWidth() != stego.getWidth() || original.getHeight() != stego.getHeight()) {
            throw new IllegalArgumentException("Wymiary porownywanych obrazow musza byc identyczne!");
        }
        if (original.getChannels() != stego.getChannels()) {
            throw new IllegalArgumentException("Oba obrazy musza miec ten sam tryb (szarosc / RGB)!");
        }

        int width = original.getWidth();
        int height = original.getHeight();
        int channels = original.getChannels();
        int totalPixels = width * height * channels; // liczba probek (piksel x kanal)

        int modifiedPixels = 0;
        int maxDiff = 0;
        double sumSquaredErrors = 0.0;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) for (int c = 0; c < channels; c++) {
                int s1 = original.getPixelSample(x, y, c);
                int s2 = stego.getPixelSample(x, y, c);

                int diff = Math.abs(s1 - s2);
                if (diff != 0) {
                    modifiedPixels++;
                }

                if (diff > maxDiff) maxDiff = diff;
                sumSquaredErrors += (diff * diff);
            }
        }

        // MSE: suma kwadratow bledow / liczba probek (piksel x kanal)
        double mse = sumSquaredErrors / (double) totalPixels;

        // PSNR = 10 * log10(255^2 / MSE)
        double psnrDb;
        if (mse == 0.0) {
            psnrDb = Double.POSITIVE_INFINITY;
        } else {
            psnrDb = 10.0 * Math.log10((255.0 * 255.0) / mse);
        }

        double modPercent = ((double) modifiedPixels / (double) totalPixels) * 100.0;

        return new MetricsResult(channels == 3 ? "24-bit RGB" : "8-bit Gray", totalPixels, modifiedPixels, modPercent, maxDiff, mse, psnrDb);
    }
}
