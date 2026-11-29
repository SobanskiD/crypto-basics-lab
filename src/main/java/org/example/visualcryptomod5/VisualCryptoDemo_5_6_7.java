package org.example.visualcryptomod5;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class VisualCryptoDemo_5_6_7 {

    public static void main(String[] args) {
        System.out.println("Modul 5: Kryptografia wizualna (Naor-Shamir 2 z 2) - demo");
        System.out.println("Autor: Dawid Sobanski (PUT) | Pakiet: org.example.visualcryptomod5\n");

        try {
            String secretText = "PUT KRYPTO 2026";
            System.out.println("Krok 1: Generowanie obrazu sekretu o tresci: \"" + secretText + "\"...");
            BufferedImage secretImg = VisualSecretSharing_1_2_4.createSecretTextImage(secretText, 300, 100);

            File outDir = new File("data");
            if (!outDir.exists()) outDir.mkdirs();

            File secretFile = new File(outDir, "1_sekret_oryginal.png");
            ImageIO.write(secretImg, "png", secretFile);
            System.out.println("  Zapisano oryginal: " + secretFile.getAbsolutePath());

            System.out.println("\nKrok 2: Podzial sekretu na 2 udzialy schematem (2, 2)...");
            VisualSecretSharing_1_2_4.Shares shares = VisualSecretSharing_1_2_4.generateShares(secretImg);

            File share1File = new File(outDir, "2_udzial_1.png");
            File share2File = new File(outDir, "3_udzial_2.png");
            ImageIO.write(shares.share1(), "png", share1File);
            ImageIO.write(shares.share2(), "png", share2File);
            System.out.println("  Zapisano Udzial 1: " + share1File.getAbsolutePath() + " (szum losowy)");
            System.out.println("  Zapisano Udzial 2: " + share2File.getAbsolutePath() + " (szum losowy)");

            System.out.println("\nKrok 3: Nakladanie udzialow (symulacja zlozenia folii, operacja OR)...");
            BufferedImage overlay = VisualSecretSharing_1_2_4.overlayShares(shares.share1(), shares.share2());

            File overlayFile = new File(outDir, "4_zlozone_udzialy_rekonstrukcja.png");
            ImageIO.write(overlay, "png", overlayFile);
            System.out.println("  Zapisano zrekonstruowany sekret: " + overlayFile.getAbsolutePath());
            System.out.println("  Otworz plik " + overlayFile.getName() + " i zobacz tajny napis bez zadnych obliczen!");

            System.out.println("\nDemonstracja kryptografii wizualnej zakonczona pomyslnie.");

        }
        catch (Exception e) {
            System.err.println("Blad podczas demonstracji: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
