package org.example;

import org.example.randomstreammod1.BbsGenerator_1_3;
import org.example.randomstreammod1.BitFile_2_6;
import org.example.randomstreammod1.BlumNumber_1_3;
import org.example.randomstreammod1.FipsTests_2_5;
import org.example.randomstreammod1.TestResult_2_5;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.List;
/**
 * Zadanie pkt 4 i 5 - 3 rozne ciagi BBS po 20 000 bitow i sprawdzenie ich
 */
public class Main {
    public static void main(String[] args) throws IOException {
        SecureRandom random = new SecureRandom();

        // kazdy ciag z innego n i innego ziarna
        for (int k = 1; k <= 3; k++) {
            BlumNumber_1_3 blum = BlumNumber_1_3.generate(512, random);
            BigInteger a = blum.randomSeed(random);
            BbsGenerator_1_3 gen = new BbsGenerator_1_3(blum.getN(), a);
            String bits = gen.nextBits(20000);

            BitFile_2_6.write(Path.of("data", "seq" + k + ".txt"), bits);

            System.out.println("========== CIAG " + k + " (BBS) ==========");
            printAll(bits);
        }
    }

    /** Uruchamia 4 testy FIPS, wypisuje wyniki i podsumowanie (uzywane tez przez inne klasy). */
    static void printAll(String bits) {
        List<TestResult_2_5> results = FipsTests_2_5.runAll(bits);
        int passedCount = 0;

        for (TestResult_2_5 r : results) {
            System.out.println(r);
            if (r.passed()) {
                passedCount++;
            }
        }
        System.out.println(">>> zdane testy: " + passedCount + " z " + results.size());
    }
}