package org.example;

import org.example.randomstreammod1.BitConverter_6_7;
import org.example.randomstreammod1.BitFile_2_6;
import org.example.randomstreammod1.BlumNumber_1_3;
import org.example.randomstreammod1.StreamCipher_3_7;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Scanner;

/**
 * Zadanie pkt 7 - szyfrowanie wiadomosci szyfrem strumieniowym z BBS
 * i badanie wlasnosci losowych szyfrogramu.
 * Umozliwia wprowadzenie wlasnego tekstu z klawiatury lub uzycie domyslnego (2500 znakow dla FIPS).
 */
public class CipherDemo {
    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);
        SecureRandom random = new SecureRandom();

        System.out.println("Modul 1: Szyfrator strumieniowy BBS");
        System.out.println("Podaj tekst do zaszyfrowania (lub wcisnij ENTER dla tekstu 2500 znakow / 20 000 bitow do FIPS): ");

        String input = scanner.nextLine().trim();
        String text;
        if (input.isEmpty()) {
            text = "Ala ma kota, a kot ma Ale. ".repeat(100).substring(0, 2500);
            System.out.println("Uzyto tekstu domyslnego 2500 znakow (20 000 bitow).");
        } else {
            text = input;
            System.out.println("Wprowadzono tekst: \"" + text + "\"");
        }

        BlumNumber_1_3 blum = BlumNumber_1_3.generate(512, random);
        BigInteger n = blum.getN();
        BigInteger a = blum.randomSeed(random);

        String plainBits = BitConverter_6_7.textToBits(text);
        System.out.println("\nWiadomosc: " + text.length() + " znakow = " + plainBits.length() + " bitow");

        if (plainBits.length() <= 128) {
            System.out.println("Bity tekstu jawnego: " + plainBits);
        } else {
            System.out.println("Bity tekstu jawnego: " + plainBits.substring(0, 80) + "... [lacznie " + plainBits.length() + " bitow]");
        }

        if (plainBits.length() == 20000) {
            System.out.println("\nWiadomosc jawna - test FIPS (oczekiwane: oblane):");
            Main.printAll(plainBits);
        } else {
            System.out.println("(Tekst ma " + plainBits.length() + " bitow; test FIPS wymaga probki dokladnie 20 000 bitow)");
        }

        String cipherBits = StreamCipher_3_7.encrypt(plainBits, n, a);
        if (cipherBits.length() <= 128) {
            System.out.println("Bity szyfrogramu   : " + cipherBits);
        } else {
            System.out.println("Bity szyfrogramu   : " + cipherBits.substring(0, 80) + "... [lacznie " + cipherBits.length() + " bitow]");
        }

        if (cipherBits.length() == 20000) {
            System.out.println("\nSzyfrogram - test FIPS (oczekiwane: 4 z 4 zdane):");
            Main.printAll(cipherBits);
        }

        BitFile_2_6.write(Path.of("data", "plain.txt"), plainBits);
        BitFile_2_6.write(Path.of("data", "cipher.txt"), cipherBits);
        System.out.println("\nZapisano pliki data/plain.txt oraz data/cipher.txt");

        String decryptedBits = StreamCipher_3_7.decrypt(cipherBits, n, a);
        String decryptedText = BitConverter_6_7.bitsToText(decryptedBits);
        System.out.println("Odszyfrowany tekst: \"" + (decryptedText.length() > 60 ? decryptedText.substring(0, 60) + "..." : decryptedText) + "\"");
        System.out.println("Deszyfrowanie poprawnym kluczem daje oryginal? " + decryptedText.equals(text));

        BigInteger wrongA = blum.randomSeed(random);
        String wrongDecryptedBits = StreamCipher_3_7.decrypt(cipherBits, n, wrongA);
        System.out.println("Deszyfrowanie zlym ziarnem daje oryginal? " + wrongDecryptedBits.equals(plainBits) + " (losowość)");

        try {
            StreamCipher_3_7.encrypt(plainBits, BigInteger.valueOf(77), BigInteger.valueOf(3));
        } catch (IllegalStateException e) {
            System.out.println("Maly modul - oczekiwane zabezpieczenie: " + e.getMessage());
        }
    }
}
