package org.example.stegomod4;

import java.io.File;

public class StegoDemo_6 {

    public static void main(String[] args) {
        System.out.println("Modul 4: Steganografia LSB - pokaz automatyczny");
        System.out.println("Autor: Dawid Sobanski (PUT) | Pakiet: org.example.stegomod4\n");

        try {
            System.out.println("Test 1: Generowanie bezstratnego nosnika testowego (200x200 px)...");
            CarrierImage_3_5_8 original = CarrierImage_3_5_8.createBlank(200, 200);
            Capacity_3.CapacityInfo cap1 = Capacity_3.calculate(original, 1);
            System.out.println("  Pojemnosc: " + cap1);

            System.out.println("\nTest 2: Osadzanie wiadomosci tekstowej (UTF-8) w 1 bicie LSB (sekwencyjnie)...");
            String secretText = "Laboratorium Podstawy Kryptografii - Modul 4 Steganografia. Zażółć gęślą jaźń 123456789!";
            MessageFrame_3 frame = MessageFrame_3.fromText(secretText);

            LsbEmbedder_1_5 embedder1 = new LsbEmbedder_1_5(1, PixelSequence_2_3.TraversalOrder.SEQUENTIAL_ROW_WISE, null);
            CarrierImage_3_5_8 stego1 = embedder1.embed(original, frame);

            LsbExtractor_1_5 extractor1 = new LsbExtractor_1_5(1, PixelSequence_2_3.TraversalOrder.SEQUENTIAL_ROW_WISE, null);
            MessageFrame_3 extractedFrame1 = extractor1.extract(stego1);
            String recoveredText1 = extractedFrame1.toText();

            boolean textMatch = secretText.equals(recoveredText1);
            System.out.println("  Oryginalny tekst : " + secretText);
            System.out.println("  Odczytany tekst  : " + recoveredText1);
            System.out.println("  Zgodnosc danych  : " + (textMatch ? "zgodny (100% OK)" : "blad"));

            System.out.println("\nTest 3: Obliczanie metryk jakosci obrazu (MSE, PSNR)...");
            Metrics_6_7.MetricsResult metrics1 = Metrics_6_7.compare(original, stego1);
            System.out.println(metrics1);

            System.out.println("\nTest 4: Test stego-klucza PRNG (rozproszenie pikseli haslem)...");
            String correctPassword = "TajneHasloDawida2026";
            String wrongPassword = "ZleHasloHisteryka";

            LsbEmbedder_1_5 embedderPrng = new LsbEmbedder_1_5(1, PixelSequence_2_3.TraversalOrder.PRNG_KEY_SCATTERED, correctPassword);
            CarrierImage_3_5_8 stegoPrng = embedderPrng.embed(original, frame);

            LsbExtractor_1_5 extractorGood = new LsbExtractor_1_5(1, PixelSequence_2_3.TraversalOrder.PRNG_KEY_SCATTERED, correctPassword);
            MessageFrame_3 extractedGood = extractorGood.extract(stegoPrng);
            System.out.println("  Odczyt z poprawnym haslem : " + extractedGood.toText());

            LsbExtractor_1_5 extractorBad = new LsbExtractor_1_5(1, PixelSequence_2_3.TraversalOrder.PRNG_KEY_SCATTERED, wrongPassword);
            try {
                extractorBad.extract(stegoPrng);
                System.out.println("  Odczyt ze zlym haslem    : blad (nie powinno sie udac)");
            } catch (StegoException_3_4 e) {
                System.out.println("  Odczyt ze zlym haslem    : zablokowany poprawnie (" + e.getMessage() + ")");
            }

            System.out.println("\nTest 5: Zabezpieczenie przed zbyt duza wiadomoscia (ochrona pojemnosci)...");
            CarrierImage_3_5_8 tinyImage = CarrierImage_3_5_8.createBlank(10, 10);
            byte[] hugeData = new byte[100];
            MessageFrame_3 hugeFrame = new MessageFrame_3(hugeData);

            try {
                LsbEmbedder_1_5 embedderTiny = new LsbEmbedder_1_5(1, PixelSequence_2_3.TraversalOrder.SEQUENTIAL_ROW_WISE, null);
                embedderTiny.embed(tinyImage, hugeFrame);
                System.out.println("  Wynik testu: blad (powinien wystapic wyjatek)");
            } catch (Capacity_3.CapacityExceededException e) {
                System.out.println("  Wynik testu: sukces, zlapano wyjatek: " + e.getMessage());
                System.out.println("  Obraz pozostal nienaruszony (zasada fail-fast).");
            }

            System.out.println("\nTest 6: Proba odczytu z czystego obrazu bez ukrytej wiadomosci...");
            try {
                extractor1.extract(original);
                System.out.println("  Wynik testu: blad (wykryto wiadomosc w pustym obrazie)");
            } catch (StegoException_3_4 e) {
                System.out.println("  Wynik testu: sukces, komunikat: " + e.getMessage());
            }

            System.out.println("\nTest 7: Zapis steganogramu do pliku BMP i ponowny odczyt z dysku...");
            File tempStegoFile = File.createTempFile("stego_demo_", ".bmp");
            stego1.saveToFile(tempStegoFile);
            System.out.println("  Zapisano steganogram: " + tempStegoFile.getAbsolutePath());

            CarrierImage_3_5_8 reloadedImage = CarrierImage_3_5_8.loadFromFile(tempStegoFile);
            MessageFrame_3 reloadedFrame = extractor1.extract(reloadedImage);
            System.out.println("  Odczytano z pliku   : " + reloadedFrame.toText());
            tempStegoFile.deleteOnExit();

            System.out.println("\nTest 8: Kolorowy nosnik 24-bit RGB (LSB w kanalach R, G, B) + zapis BMP...");
            java.awt.image.BufferedImage colorImg = new java.awt.image.BufferedImage(200, 200, java.awt.image.BufferedImage.TYPE_INT_RGB);
            for (int y = 0; y < 200; y++) {
                for (int x = 0; x < 200; x++) {
                    colorImg.setRGB(x, y, (x * 255 / 199) << 16 | (y * 255 / 199) << 8 | ((x + y) * 255 / 398));
                }
            }
            CarrierImage_3_5_8 colorCarrier = new CarrierImage_3_5_8(colorImg);
            System.out.println("  " + Capacity_3.calculate(colorCarrier, 1));
            CarrierImage_3_5_8 colorStego = embedderPrng.embed(colorCarrier, frame);
            File tempColorFile = File.createTempFile("stego_demo_rgb_", ".bmp");
            colorStego.saveToFile(tempColorFile);
            CarrierImage_3_5_8 reloadedColor = CarrierImage_3_5_8.loadFromFile(tempColorFile);
            System.out.println("  Kolorowy po odczycie z BMP: " + reloadedColor.isColor());
            System.out.println("  Odczytano z pliku   : " + extractorGood.extract(reloadedColor).toText());
            System.out.println(Metrics_6_7.compare(colorCarrier, reloadedColor));
            tempColorFile.deleteOnExit();

            System.out.println("\nWszystkie testy steganografii zakonczone pomyslnie.");

        } catch (Exception e) {
            System.err.println("Blad podczas testow: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
