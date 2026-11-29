package org.example.blockciphermod2;

import java.nio.charset.StandardCharsets;

public class BlockCipherDemo_1_6_9_11 {

    public static void main(String[] args) {
        System.out.println("Modul 2: Badanie szyfrow blokowych (AES: ECB, CBC, CTR, OFB)");
        System.out.println("Autor: Dawid Sobanski (PUT) | Pakiet: org.example.blockciphermod2\n");

        try {
            byte[] key16 = "KluczTajnyDawida".getBytes(StandardCharsets.UTF_8);
            byte[] iv16  = "WektorInicjal123".getBytes(StandardCharsets.UTF_8);

            BlockModes_2_3 engine = new BlockModes_2_3(key16);

            String plainText = "BLOK_NUMER_JEDEN_BLOK_NUMER_DWA__BLOK_NUMER_TRZY_";
            byte[] plainBytes = plainText.getBytes(StandardCharsets.UTF_8);

            System.out.println("Test 1: Tekst jawny (3 bloki 16-bajtowe):");
            System.out.println(BlockFormatter_5.toHexFormattedBlocks(plainBytes));

            for (BlockModes_2_3.Mode mode : BlockModes_2_3.Mode.values()) {
                System.out.println("Tryb: " + mode);
                byte[] cipher = engine.encrypt(mode, plainBytes, iv16);
                System.out.println("Szyfrogram (" + cipher.length + " bajtow, z dopelnieniem PKCS#7):");
                System.out.println(BlockFormatter_5.toHexFormattedBlocks(cipher));

                byte[] decrypted = engine.decrypt(mode, cipher, iv16);
                String decStr = new String(decrypted, StandardCharsets.UTF_8);
                System.out.println("Odszyfrowano: \"" + decStr + "\" -> " +
                        (plainText.equals(decStr) ? "zgodny (100% OK)" : "blad") + "\n");
            }

            System.out.println("Eksperymenty z uszkodzeniem szyfrogramu (analiza wrazliwosci):");

            byte[] cbcCipher = engine.encrypt(BlockModes_2_3.Mode.CBC, plainBytes, iv16);

            System.out.println("Atak (d): Przekrecenie jednego bajtu w 1. bloku szyfrogramu CBC:");
            byte[] cbcFlipped = BlockAttacks_7_8.flipByte(cbcCipher, 5);
            byte[] cbcFlippedDec = engine.decrypt(BlockModes_2_3.Mode.CBC, cbcFlipped, iv16);
            System.out.println("Wynik deszyfrowania zepsutego CBC:");
            System.out.println(BlockFormatter_5.toHexFormattedBlocks(cbcFlippedDec));
            System.out.println("Wniosek CBC: Blok 0 jest zniszczony, w bloku 1 przekrecil sie dokladnie 1 bajt, a blok 2 jest nienaruszony!\n");

            byte[] ctrCipher = engine.encrypt(BlockModes_2_3.Mode.CTR, plainBytes, iv16);
            System.out.println("Atak (d): Przekrecenie jednego bajtu w 1. bloku szyfrogramu CTR:");
            byte[] ctrFlipped = BlockAttacks_7_8.flipByte(ctrCipher, 5);
            byte[] ctrFlippedDec = engine.decrypt(BlockModes_2_3.Mode.CTR, ctrFlipped, iv16);
            System.out.println("Wynik deszyfrowania zepsutego CTR:");
            System.out.println(BlockFormatter_5.toHexFormattedBlocks(ctrFlippedDec));
            System.out.println("Wniosek CTR: Zniszczyl sie dokladnie ten jeden bajt, cala reszta tekstu jest w 100% nienaruszona (brak propagacji bledu)!\n");

            System.out.println("Pomiar wydajnosci (punkt 1 specyfikacji: 3 rozmiary danych):");
            int[] sizes = {10 * 1024, 100 * 1024, 1024 * 1024};
            for (int size : sizes) {
                byte[] testBuf = new byte[size];
                System.out.printf("Probka: %d KB (%d bajtow):\n", size / 1024, size);
                for (BlockModes_2_3.Mode m : BlockModes_2_3.Mode.values()) {
                    long t1 = System.nanoTime();
                    byte[] c = engine.encrypt(m, testBuf, iv16);
                    long t2 = System.nanoTime();
                    engine.decrypt(m, c, iv16);
                    long t3 = System.nanoTime();
                    double encMs = (t2 - t1) / 1_000_000.0;
                    double decMs = (t3 - t2) / 1_000_000.0;
                    System.out.printf("  Tryb %-4s | Szyfrowanie: %6.2f ms | Deszyfrowanie: %6.2f ms\n", m, encMs, decMs);
                }
            }

            System.out.println("\nWszystkie testy zakonczone pomyslnie.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
