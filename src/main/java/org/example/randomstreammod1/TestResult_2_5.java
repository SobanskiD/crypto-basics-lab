package org.example.randomstreammod1;

/**
 * Zadanie pkt 2 - wynik testu FIPS: obliczone statystyki + odpowiedz TAK/NIE
 * (SPELNIONY/NIESPELNIONY).
 */
public record TestResult_2_5(String name, String details, boolean passed) {

    @Override
    public String toString(){
        String verdict = passed ? "Spelniony" : "Niespelniony";
        return name + "\n  " + details + "\n  Wynik: " + verdict;
    }
}
