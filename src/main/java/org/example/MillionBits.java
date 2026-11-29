package org.example;

import org.example.randomstreammod1.BbsGenerator_1_3;
import org.example.randomstreammod1.BitFile_2_6;
import org.example.randomstreammod1.BlumNumber_1_3;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Path;
import java.security.SecureRandom;

/**
 * Zadanie pkt 8 - wygenerowanie generatorem BBS 1 ciagu o dlugosci 1 000 000 bitow
 * i zapisanie do pliku na potrzeby testow pakietem NIST (pkt 9).
 */
public class MillionBits {
    public static void main(String[] args) throws IOException {
        final int LENGTH = 1_000_000;

        SecureRandom random = new SecureRandom();
        BlumNumber_1_3 blum = BlumNumber_1_3.generate(512, random);
        BigInteger a = blum.randomSeed(random);
        BbsGenerator_1_3 gen = new BbsGenerator_1_3(blum.getN(), a);

        System.out.println("Generowanie 1 000 000 bitow generatorem BBS...");
        long start = System.currentTimeMillis();
        String bits = gen.nextBits(LENGTH);
        long ms = System.currentTimeMillis() - start;

        System.out.println("Wygenerowano " + bits.length() + " bitow w " + ms + " ms");
        System.out.println("Czy generator wrocil do punktu startowego (okres <= dlugosc)? " + gen.hasCycledBack());

        Path file = Path.of("data", "million.txt");
        BitFile_2_6.write(file, bits);
        System.out.println("Zapisano 1 000 000 bitow do pliku: " + file);
        System.out.println("Plik data/million.txt jest gotowy do badania pakietem NIST (pkt 9 ze specyfikacji).");
    }
}
