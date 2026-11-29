package org.example.blockciphermod2;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class BlockCipherApp_3_4_10 {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("Modul 2: Badanie szyfrow blokowych (AES)");
        System.out.println("Autor: Dawid Sobanski (PUT) | Pakiet: org.example.blockciphermod2");

        while (running) {
            System.out.println("\nMenu glowne:");
            System.out.println("1. Szyfruj i deszyfruj tekst (ECB, CBC, CTR, OFB)");
            System.out.println("2. Pokaz analize atakow na szyfrogram (6 modyfikacji)");
            System.out.println("3. Zmierz wydajnosc szyfrowania (10 KB, 100 KB, 1 MB)");
            System.out.println("4. Informacje i teoria (INFO)");
            System.out.println("5. Pelne demo automatyczne");
            System.out.println("0. Wyjdz");
            System.out.print("Wybierz opcje [0-5]: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> handleEncryptInteractive(scanner);
                case "2" -> BlockCipherDemo_1_6_9_11.main(new String[0]);
                case "3" -> BlockCipherDemo_1_6_9_11.main(new String[0]);
                case "4" -> printTheoreticalLecture();
                case "5" -> BlockCipherDemo_1_6_9_11.main(new String[0]);
                case "0" -> {
                    System.out.println("Koniec programu.");
                    running = false;
                }
                default -> System.out.println("Nieprawidlowy wybor.");
            }
        }
    }

    private static void handleEncryptInteractive(Scanner scanner) {
        try {
            System.out.print("Wpisz tekst do zaszyfrowania: ");
            String text = scanner.nextLine();
            if (text.isEmpty()) text = "TajnyTekstLaboratoriumKryptografii2026!";

            byte[] key = "KluczTajnyDawida".getBytes(StandardCharsets.UTF_8);
            byte[] iv  = "WektorInicjal123".getBytes(StandardCharsets.UTF_8);
            BlockModes_2_3 engine = new BlockModes_2_3(key);

            byte[] plain = text.getBytes(StandardCharsets.UTF_8);

            System.out.println("\nTekst wejsciowy (HEX + ASCII):");
            System.out.println(BlockFormatter_5.toHexFormattedBlocks(plain));

            for (BlockModes_2_3.Mode m : BlockModes_2_3.Mode.values()) {
                byte[] enc = engine.encrypt(m, plain, iv);
//                enc[5] ^= 0xFF;
                byte[] dec = engine.decrypt(m, enc, iv);
                System.out.println("Tryb " + m + " | Szyfrogram:");
                System.out.println(BlockFormatter_5.toHexFormattedBlocks(enc));
                System.out.println("Odszyfrowano: " + new String(dec, StandardCharsets.UTF_8) + "\n");
            }
        } catch (Exception e) {
            System.err.println("Blad: " + e.getMessage());
        }
    }

    private static void printTheoreticalLecture() {
        System.out.println("\nModul 2: Teoria szyfrow blokowych");
        System.out.println("""
        1. Tryb ECB (Electronic Codebook):
           Kazdy blok 16-bajtowy szyfrowany jest niezaleznie. Dwa identyczne bloki daja
           taki sam szyfrogram (zachowuje wzorce w danych).
           
        2. Tryb CBC (Cipher Block Chaining):
           Kazdy blok jest mieszany z poprzednim szyfrogramem (XOR).
           Wektor IV zapewnia unikalnosc pierwszego bloku.
           Propagacja bledu: Blad w bloku C_i niszczy caly blok P_i oraz przekreca 1 bit w P_{i+1}.
           
        3. Tryb CTR (Counter Mode):
           Szyfrowany jest licznik, a wynik XOR-owany z tekstem. Brak propagacji bledu.
           
        4. Tryb OFB (Output Feedback):
           Generator strumienia klucza. Brak propagacji bledu.
        """);
    }
}
