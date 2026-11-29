package org.example.stegomod4;

import java.io.File;
import java.util.Scanner;

public class StegoApp_3_4 {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("System steganografii LSB (Modul 4)");
        System.out.println("Autor: Dawid Sobanski (PUT) | Pakiet: org.example.stegomod4");

        while (running) {
            System.out.println("\nMenu glowne:");
            System.out.println("1. Osadz wiadomosc tekstowa w obrazie");
            System.out.println("2. Odczytaj ukryta wiadomosc z obrazu");
            System.out.println("3. Sprawdz pojemnosc nosnika");
            System.out.println("4. Porownaj obrazy i oblicz metryki (MSE / PSNR)");
            System.out.println("5. Informacje i opis teoretyczny (INFO)");
            System.out.println("6. Uruchom automatyczny pakiet testowy (Demo)");
            System.out.println("0. Wyjdz");
            System.out.print("Wybierz opcje [0-6]: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> handleEmbed(scanner);
                case "2" -> handleExtract(scanner);
                case "3" -> handleCapacity(scanner);
                case "4" -> handleCompare(scanner);
                case "5" -> printTheoreticalLectureAndInfo();
                case "6" -> StegoDemo_6.main(new String[0]);
                case "0" -> {
                    System.out.println("Koniec programu. Do widzenia!");
                    running = false;
                }
                default -> System.out.println("Nieprawidlowa opcja. Sprobuj ponownie.");
            }
        }
    }

    private static void handleEmbed(Scanner scanner) {
        try {
            System.out.print("\nPodaj sciezke do obrazu nosnika (PNG lub BMP) [lub ENTER dla wygenerowania testowego]: ");
            String inPath = scanner.nextLine().trim();
            CarrierImage_3_5_8 carrier;
            if (inPath.isEmpty()) {
                System.out.println("Generuje automatyczny obraz nosnika 300x300 px...");
                carrier = CarrierImage_3_5_8.createBlank(300, 300);
            } else {
                carrier = CarrierImage_3_5_8.loadFromFile(new File(inPath));
            }

            System.out.print("Wpisz tekst wiadomosci do ukrycia: ");
            String secretText = scanner.nextLine();

            System.out.print("Liczba bitow LSB na piksel (1, 2 lub 4) [domyslnie 1]: ");
            String bitsStr = scanner.nextLine().trim();
            int bits = bitsStr.isEmpty() ? 1 : Integer.parseInt(bitsStr);

            System.out.print("Podaj haslo steganograficzne (PRNG) [ENTER = zapis sekwencyjny]: ");
            String password = scanner.nextLine().trim();
            PixelSequence_2_3.TraversalOrder order = password.isEmpty() 
                    ? PixelSequence_2_3.TraversalOrder.SEQUENTIAL_ROW_WISE 
                    : PixelSequence_2_3.TraversalOrder.PRNG_KEY_SCATTERED;

            LsbEmbedder_1_5 embedder = new LsbEmbedder_1_5(bits, order, password.isEmpty() ? null : password);
            MessageFrame_3 frame = MessageFrame_3.fromText(secretText);

            CarrierImage_3_5_8 stego = embedder.embed(carrier, frame);

            System.out.print("Podaj sciezke do zapisu steganogramu (np. stego.bmp) [ENTER = stego_output.bmp]: ");
            String outPath = scanner.nextLine().trim();
            if (outPath.isEmpty()) outPath = "stego_output.bmp";

            File outFile = new File(outPath);
            stego.saveToFile(outFile);
            System.out.println("SUKCES! Wiadomosc zostala pomyslnie osadzona w: " + outFile.getAbsolutePath());

            Metrics_6_7.MetricsResult res = Metrics_6_7.compare(carrier, stego);
            System.out.println(res);

        } catch (Exception e) {
            System.err.println("BLAD podczas osadzania: " + e.getMessage());
        }
    }

    private static void handleExtract(Scanner scanner) {
        try {
            System.out.print("\nPodaj sciezke do obrazu steganogramu (PNG / BMP): ");
            String inPath = scanner.nextLine().trim();
            CarrierImage_3_5_8 stego = CarrierImage_3_5_8.loadFromFile(new File(inPath));

            System.out.print("Liczba bitow LSB na piksel uzyta przy zapisie (1, 2 lub 4) [domyslnie 1]: ");
            String bitsStr = scanner.nextLine().trim();
            int bits = bitsStr.isEmpty() ? 1 : Integer.parseInt(bitsStr);

            System.out.print("Podaj haslo steganograficzne (jesli uzyto) [ENTER = brak hasla]: ");
            String password = scanner.nextLine().trim();
            PixelSequence_2_3.TraversalOrder order = password.isEmpty()
                    ? PixelSequence_2_3.TraversalOrder.SEQUENTIAL_ROW_WISE
                    : PixelSequence_2_3.TraversalOrder.PRNG_KEY_SCATTERED;

            LsbExtractor_1_5 extractor = new LsbExtractor_1_5(bits, order, password.isEmpty() ? null : password);
            MessageFrame_3 frame = extractor.extract(stego);

            System.out.println("\n---------------- ODCZYTANA WIADOMOSC ----------------");
            System.out.println(frame.toText());
            System.out.println("-----------------------------------------------------");
            System.out.println("Dlugosc payloadu: " + frame.getPayloadLength() + " bajtow.");
            System.out.println("Integralnosc CRC32 potwierdzona pomyslnie!");

        } catch (Exception e) {
            System.err.println("BLAD podczas odczytu: " + e.getMessage());
        }
    }

    private static void handleCapacity(Scanner scanner) {
        try {
            System.out.print("\nPodaj sciezke do obrazu (PNG/BMP): ");
            String inPath = scanner.nextLine().trim();
            CarrierImage_3_5_8 img = CarrierImage_3_5_8.loadFromFile(new File(inPath));

            System.out.println("\n--- ANALIZA POJEMNOSCI DLA PLIKU: " + inPath + " ---");
            for (int b : new int[]{1, 2, 4}) {
                System.out.println(Capacity_3.calculate(img, b));
            }
        } catch (Exception e) {
            System.err.println("BLAD: " + e.getMessage());
        }
    }

    private static void handleCompare(Scanner scanner) {
        try {
            System.out.print("\nPodaj sciezke do ORYGINALU: ");
            String p1 = scanner.nextLine().trim();
            CarrierImage_3_5_8 img1 = CarrierImage_3_5_8.loadFromFile(new File(p1));

            System.out.print("Podaj sciezke do STEGANOGRAMU: ");
            String p2 = scanner.nextLine().trim();
            CarrierImage_3_5_8 img2 = CarrierImage_3_5_8.loadFromFile(new File(p2));

            Metrics_6_7.MetricsResult res = Metrics_6_7.compare(img1, img2);
            System.out.println("\n" + res);
        } catch (Exception e) {
            System.err.println("BLAD: " + e.getMessage());
        }
    }

    public static void printTheoreticalLectureAndInfo() {
        System.out.println("         Modul 4: Steganografia w plikach graficznch         ");
        System.out.println("""
        1. 
           • Dawid Sobanski, Politechnika Poznanska (PUT)
           • Przedmiot: Podstawy Kryptografii, Laboratorium Modul 4: Steganografia
           • Srodowisko programistyczne: Java 21 (JDK 21), Maven, macOS, pakiet org.example.stegomod4

        2. CEL I ISTOTA STEGANOGRAFII:
           • Steganografia (z greckiego 'steganos' - ukryty, 'graphein' - pisac) to sztuka ukrywania samego
             FAKTU istnienia komunikacji. W przeciwienstwie do kryptografii (gdzie szyfrogram jest jawnie
             widoczny, ale nieczytelny), steganografia maskuje obecnosc tajnej wiadomosci w pozornie
             niewinnym nosniku (pliku graficznym, audio lub wideo).
           • Zgodnie z zasada Kerckhoffsa bezpieczenstwo systemu nie powinno zalezec od tajnosci algorytmu,
             lecz od tajnosci stego-klucza (stego-key).

        3. OPIS ZAIMPLEMENTOWANEGO ALGORYTMU (LSB REPLACEMENT):
           • Obraz w modelu True Color (24-bit RGB) reprezentuje kazdy piksel jako trojke bajtow [R, G, B].
           • Wartosc kazdej skladowej to 8 bitow: b7 b6 b5 b4 b3 b2 b1 b0 (od MSB do LSB).
           • Najmlodszy bit (LSB - Least Significant Bit, b0) ma wage zaledwie 1 w skali [0..255].
             Modyfikacja tego bitu powoduje zmiane odcienia o maksimum 1 jednostke, co jest ponizej progu
             czulosci ludzkiego ukladu wzrokowego (HVS - Human Visual System).
           • Aplikacja umozliwia konfiguracje liczby bitow LSB na kanal:
             - 1 bit LSB: Delta_max = 1 (maksymalna niewidocznosc, PSNR > 60-70 dB).
             - 2 bity LSB: Delta_max = 3 (dwukrotnie wyzsza pojemnosc, PSNR > 50 dB).
             - 4 bity LSB: Delta_max = 15 (bardzo wysoka pojemnosc, mozliwy subtelny szum).

        4. ALGORYTM POMOCNICZY - PERMUTACJA PRNG (STEGO-KLUCZ):
           • Zwykly zapis sekwencyjny wiersz po wierszu ulatwia detekcje stegoanalityczna.
           • Program implementuje pseudolosowe rozpraszanie bitow w calej przestrzeni nosnika:
             1. Haslo uzytkownika jest hashowane kryptograficzna funkcja skrotu SHA-256.
             2. Z digestu wyznaczane jest 64-bitowe ziarno (seed).
             3. Indeksy wszystkich pikseli sa tasowane algorytmem Fishera-Yatesa (Knuth shuffle) w czasie O(N).
             4. Bity wiadomosci sa osadzane w tak wyznaczonej permutacji. Bez hasla odczyt jest niemozliwy!

        5. STRUKTURA BINARNA RAMKI WIADOMOSCI (FRAMING PROTOCOL):
           Aby nosnik byl samomeldowalny i odporny na bledy, kazda wiadomosc pakowana jest w ramke:
           [0..3]   MAGIC BYTES (4 bajty): 'S', 'T', 'E', 'G' (sygnatura wykrywania obecnosci steganogramu)
           [4..7]   LENGTH (4 bajty, int32 Big-Endian): dlugosc wlasciwych danych (payloadu) w bajtach
           [8..N+7] PAYLOAD (N bajtow): ciag bajtow wiadomosci zakodowany w standardzie UTF-8
           [N+8..N+11] CRC32 (4 bajty): suma kontrolna IEEE 802.3 weryfikujaca integralnosc danych

        6. ZABEZPIECZENIE POJEMNOSCI (FAIL-FAST):
           • Pojemnosc surowa nosnika: C_raw = Szerokosc * Wysokosc * kanaly * bity_LSB / 8 [bajtow]
             (kanaly = 3 dla kolorowego 24-bit RGB, 1 dla 8-bit szarosci).
           • Pojemnosc uzyteczna: C_usable = C_raw - 12 bajtow narzutu ramki.
           • Jesli rozmiar wiadomosci przekracza C_raw, klasa Capacity_3 natychmiast rzuca wyjatek
             CapacityExceededException, nie modyfikujac ani jednego bajtu obrazu.

        7. JAKOSC I METRYKI (MSE / PSNR):
           • MSE (Mean Squared Error): sredni kwadrat roznicy barw na piksel i kanal.
           • PSNR (Peak Signal-to-Noise Ratio): 10 * log10(255^2 / MSE) [dB].
           • Wynik PSNR > 40 dB uwazany jest w literaturze naukowej za prog pelnej niewykrywalnosci percepcyjnej.

        8. OGRANICZENIA I FORMATY NOSNIKA:
           • Nosnik musi byc bezstratny: PNG lub BMP. Steganogram zapisywany jest jako BMP
             (24-bit dla koloru, 8-bit dla szarosci, 32-bit gdy obraz ma przezroczystosc).
           • Kompresja stratna (JPEG) dziala w dziedzinie czestotliwosci (transformata DCT) i zeruje bity LSB,
             co nieodwracalnie niszczy steganogram (co nasza suma CRC32 natychmiast wykryje i zglosi).
        """);
        System.out.println("==========================================================================================\n");
    }
}
