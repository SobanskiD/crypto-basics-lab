package org.example.visualcryptomod5;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Scanner;

public class VisualCryptoApp_2_3 {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("Modul 5: Kryptografia wizualna");
        System.out.println("Autor: Dawid Sobanski (PUT) | Pakiet: org.example.visualcryptomod5");

        while (running) {
            System.out.println("\nMenu glowne:");
            System.out.println("1. Podziel obraz / napis na 2 udzialy");
            System.out.println("2. Zloz 2 udzialy w calosc (nakladanie)");
            System.out.println("3. Informacje i teoria (INFO)");
            System.out.println("4. Pelny pokaz automatyczny (Demo)");
            System.out.println("0. Wyjdz");
            System.out.print("Wybierz opcje [0-4]: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> handleGenerateShares(scanner);
                case "2" -> handleOverlay(scanner);
                case "3" -> printTheoreticalLecture();
                case "4" -> VisualCryptoDemo_5_6_7.main(new String[0]);
                case "0" -> {
                    System.out.println("Koniec programu.");
                    running = false;
                }
                default -> System.out.println("Nieprawidlowy wybor.");
            }
        }
    }

    private static void handleGenerateShares(Scanner scanner) {
        try {
            System.out.print("Podaj sciezke do czarno-bialego obrazu [lub ENTER dla napisu tekstowego]: ");
            String inPath = scanner.nextLine().trim();
            BufferedImage secret;
            if (inPath.isEmpty()) {
                System.out.print("Wpisz tajny napis do wygenerowania na obrazie: ");
                String text = scanner.nextLine().trim();
                if (text.isEmpty()) text = "PUT KRYPTO";
                secret = VisualSecretSharing_1_2_4.createSecretTextImage(text, 300, 100);
            } else {
                secret = ImageIO.read(new File(inPath));
            }

            VisualSecretSharing_1_2_4.Shares shares = VisualSecretSharing_1_2_4.generateShares(secret);
            File dataDir = new File("data");
            if (!dataDir.exists()) dataDir.mkdirs();

            File f1 = new File(dataDir, "udzial1.png");
            File f2 = new File(dataDir, "udzial2.png");
            ImageIO.write(shares.share1(), "png", f1);
            ImageIO.write(shares.share2(), "png", f2);

            System.out.println("Sukces: Wygenerowano i zapisano udzialy:");
            System.out.println("  -> " + f1.getAbsolutePath());
            System.out.println("  -> " + f2.getAbsolutePath());
        } catch (Exception e) {
            System.err.println("Blad: " + e.getMessage());
        }
    }

    private static void handleOverlay(Scanner scanner) {
        try {
            System.out.print("Podaj sciezke do Udzialu 1 [domyslnie data/udzial1.png]: ");
            String p1 = scanner.nextLine().trim();
            if (p1.isEmpty()) p1 = "data/udzial1.png";

            System.out.print("Podaj sciezke do Udzialu 2 [domyslnie data/udzial2.png]: ");
            String p2 = scanner.nextLine().trim();
            if (p2.isEmpty()) p2 = "data/udzial2.png";

            BufferedImage s1 = ImageIO.read(new File(p1));
            BufferedImage s2 = ImageIO.read(new File(p2));

            if (s1 == null || s2 == null) {
                System.err.println("Blad: Nie udalo sie wczytac jednego z plikow!");
                return;
            }

            File dataDir = new File("data");
            if (!dataDir.exists()) dataDir.mkdirs();

            BufferedImage overlay = VisualSecretSharing_1_2_4.overlayShares(s1, s2);
            File out = new File(dataDir, "zlozone_rekonstrukcja.png");
            ImageIO.write(overlay, "png", out);

            System.out.println("Sukces: Zlozono udzialy i zapisano w: " + out.getAbsolutePath());
        } catch (Exception e) {
            System.err.println("Blad: " + e.getMessage());
        }
    }

    private static void printTheoreticalLecture() {
        System.out.println("Modul 5: Kryptografia wizualna - Specyfikacja i Teoria (INFO)");
        System.out.println("""
        1. Opis algorytmu (schemat progowy 2-z-2 Naora-Shamira):
           Kryptografia wizualna umozliwia podzial obrazu czarno-bialego na 2 udzialy (folie).
           Zadna pojedyncza folia nie ujawnia chocby 1 bitu informacji o obrazie (jest losowym szumem).
           Rekonstrukcja sekretu odbywa sie bez uzycia komputera, bezposrednio przez ludzkie oko
           poprzez fizyczne nalozenie na siebie dwoch przezroczystych folii (optyczna operacja OR).
           
           Podzial na subpiksele (2x2):
           Kazdy piksel sekretu rozszerzany jest do bloku 2x2 subpikseli (rozmiar udzialu rosnie 2-krotnie):
           - BIALY piksel: oba udzialy otrzymuja TEN SAM losowy wzorzec 2 czarnych i 2 bialych klockow.
             Po nalozeniu (OR) widac 2 czarne kropki (50% czerni -> oko odbiera jako tlo jasne).
           - CZARNY piksel: udzial 2 otrzymuje ODWROCENIE (negacje) wzorca z udzialu 1.
             Po nalozeniu (OR) widac 4 czarne kropki (100% czerni -> oko odbiera jako pelna czern).
             
        2. Specyfikacja zalozen (Pkt 2 ze specyfikacji):
           - Dane wejsciowe: Obraz rastrowy czarno-bialy (lub tekst konwertowany na grafike), format PNG/JPEG/BMP.
           - Obsluga przezroczystosci (Alpha): Piksele przezroczyste traktowane sa jako biale tlo.
           - Rozmiar danych: Dowolny wymiar NxM (udzialy oraz rekonstrukcja maja wymiary 2Nx2M).
           - Format danych wyjsciowych: Bezstratny format PNG (udzial1.png, udzial2.png, zlozone_rekonstrukcja.png).
           - Ograniczenia: Wersja najprostsza (2 udzialy bez korekcji formatu, zachowanie zaszumienia tla 50%).
           - Srodowisko programistyczne: Java 21, pakiet java.awt.image, javax.imageio.
           
        3. Pomoc i obsluga bledow:
           - Walidacja istnienia i poprawnosci formatu plikow graficznych.
           - Weryfikacja zgodnosci wymiarow obu skladanych udzialow przed nalozeniem.
           - Zabezpieczenie przed brakiem plikow i nieprawidlowymi wspolrzednymi.
        """);
    }
}
