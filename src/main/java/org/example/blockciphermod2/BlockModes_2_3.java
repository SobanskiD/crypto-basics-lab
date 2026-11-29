package org.example.blockciphermod2;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.GeneralSecurityException;
import java.util.Arrays;



public class BlockModes_2_3 {

    public static final int BLOCK_SIZE = 16;

    public enum Mode {
        ECB, CBC, CTR, OFB
    }

    private final byte[] keyBytes;
    private final SecretKeySpec keySpec;

    public BlockModes_2_3(byte[] key16Bytes) {
        if (key16Bytes == null || key16Bytes.length != 16) {
            throw new IllegalArgumentException("Klucz AES musi miec dokladnie 16 bajtow (128 bitow)!");
        }
        this.keyBytes = Arrays.copyOf(key16Bytes, 16);
        this.keySpec = new SecretKeySpec(this.keyBytes, "AES");
    }

    //  Szyfrowanie dokladnie jednego 16-bajtowego bloku przez AES
    public byte[] encryptSingleBlockECB(byte[] block16) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/ECB/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, keySpec);
        return cipher.doFinal(block16);
    }

    //  Deszyfrowanie dokladnie jednego 16-bajtowego bloku przez AES
    public byte[] decryptSingleBlockECB(byte[] block16) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/ECB/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, keySpec);
        return cipher.doFinal(block16);
    }

    // : dodaje bajty o wartosci rownej liczbie brakujacych bajtow
    public static byte[] padPKCS7(byte[] data) {
        int padLen = BLOCK_SIZE - (data.length % BLOCK_SIZE);
        byte[] padded = Arrays.copyOf(data, data.length + padLen);
        for (int i = data.length; i < padded.length; i++) {
            padded[i] = (byte) padLen;
        }
        return padded;
    }

    public static byte[] unpadPKCS7(byte[] padded) throws IllegalArgumentException {
        if (padded == null || padded.length == 0 || padded.length % BLOCK_SIZE != 0) {
            throw new IllegalArgumentException("Nieprawidlowa dlugosc danych z dopelnieniem!");
        }
        int padLen = padded[padded.length - 1] & 0xFF;
        if (padLen < 1 || padLen > BLOCK_SIZE) {
            throw new IllegalArgumentException("Uszkodzone dopelnienie PKCS#7: " + padLen);
        }
        for (int i = padded.length - padLen; i < padded.length; i++) {
            if ((padded[i] & 0xFF) != padLen) {
                throw new IllegalArgumentException("Niespojne bajty dopelnienia PKCS#7!");
            }
        }
        return Arrays.copyOf(padded, padded.length - padLen);
    }

    public byte[] encrypt(Mode mode, byte[] data, byte[] iv16) throws GeneralSecurityException {
        byte[] padded = padPKCS7(data);
        int numBlocks = padded.length / BLOCK_SIZE;
        byte[] ciphertext = new byte[padded.length];

        switch (mode) {
            //dwa identyczne bloki tekstu beda widoczne
            case ECB -> {
                for (int i = 0; i < numBlocks; i++) {
                    byte[] block = Arrays.copyOfRange(padded, i * BLOCK_SIZE, (i + 1) * BLOCK_SIZE);
                    byte[] enc = encryptSingleBlockECB(block);
                    System.arraycopy(enc, 0, ciphertext, i * BLOCK_SIZE, BLOCK_SIZE);
                }
            }
            // XOR i mieszanie z poprzednim kawałkiem
            case CBC -> {
                byte[] previous = Arrays.copyOf(iv16, BLOCK_SIZE);
                for (int i = 0; i < numBlocks; i++) {
                    byte[] block = Arrays.copyOfRange(padded, i * BLOCK_SIZE, (i + 1) * BLOCK_SIZE);
                    byte[] xored = xorBlocks(block, previous);
                    byte[] enc = encryptSingleBlockECB(xored);
                    System.arraycopy(enc, 0, ciphertext, i * BLOCK_SIZE, BLOCK_SIZE);
                    previous = enc;
                }
            }
            // Szyfrowanie licznika zwykłymi numerami i nakladamy XOR z naszymi literami
            case CTR -> {
                byte[] counter = Arrays.copyOf(iv16, BLOCK_SIZE);
                for (int i = 0; i < numBlocks; i++) {
                    byte[] keyStream = encryptSingleBlockECB(counter);
                    byte[] block = Arrays.copyOfRange(padded, i * BLOCK_SIZE, (i + 1) * BLOCK_SIZE);
                    byte[] cBlock = xorBlocks(block, keyStream);
                    System.arraycopy(cBlock, 0, ciphertext, i * BLOCK_SIZE, BLOCK_SIZE);
                    incrementCounter(counter);
                }
            }
            // podobnie do CTR rowniez szyfruje ale nie zwyklymi numerami  maszynka szyfruje swoje poprzedni wejscia
            case OFB -> {
                byte[] state = Arrays.copyOf(iv16, BLOCK_SIZE);
                for (int i = 0; i < numBlocks; i++) {
                    state = encryptSingleBlockECB(state);
                    byte[] block = Arrays.copyOfRange(padded, i * BLOCK_SIZE, (i + 1) * BLOCK_SIZE);
                    byte[] cBlock = xorBlocks(block, state);
                    System.arraycopy(cBlock, 0, ciphertext, i * BLOCK_SIZE, BLOCK_SIZE);
                }
            }
        }
        return ciphertext;
    }

    public byte[] decrypt(Mode mode, byte[] ciphertext, byte[] iv16) throws GeneralSecurityException {
        if (ciphertext.length % BLOCK_SIZE != 0) {
            throw new IllegalArgumentException("Szyfrogram musi byc wielokrotnoscia 16 bajtow!");
        }
        int numBlocks = ciphertext.length / BLOCK_SIZE;
        byte[] decryptedPadded = new byte[ciphertext.length];

        switch (mode) {
            case ECB -> {
                for (int i = 0; i < numBlocks; i++) {
                    byte[] block = Arrays.copyOfRange(ciphertext, i * BLOCK_SIZE, (i + 1) * BLOCK_SIZE);
                    byte[] dec = decryptSingleBlockECB(block);
                    System.arraycopy(dec, 0, decryptedPadded, i * BLOCK_SIZE, BLOCK_SIZE);
                }
            }
            case CBC -> {
                byte[] previous = Arrays.copyOf(iv16, BLOCK_SIZE);
                for (int i = 0; i < numBlocks; i++) {
                    byte[] block = Arrays.copyOfRange(ciphertext, i * BLOCK_SIZE, (i + 1) * BLOCK_SIZE);
                    byte[] dec = decryptSingleBlockECB(block);
                    byte[] plain = xorBlocks(dec, previous);
                    System.arraycopy(plain, 0, decryptedPadded, i * BLOCK_SIZE, BLOCK_SIZE);
                    previous = block;
                }
            }
            case CTR -> {
                byte[] counter = Arrays.copyOf(iv16, BLOCK_SIZE);
                for (int i = 0; i < numBlocks; i++) {
                    byte[] keyStream = encryptSingleBlockECB(counter);
                    byte[] block = Arrays.copyOfRange(ciphertext, i * BLOCK_SIZE, (i + 1) * BLOCK_SIZE);
                    byte[] pBlock = xorBlocks(block, keyStream);
                    System.arraycopy(pBlock, 0, decryptedPadded, i * BLOCK_SIZE, BLOCK_SIZE);
                    incrementCounter(counter);
                }
            }
            case OFB -> {
                byte[] state = Arrays.copyOf(iv16, BLOCK_SIZE);
                for (int i = 0; i < numBlocks; i++) {
                    state = encryptSingleBlockECB(state);
                    byte[] block = Arrays.copyOfRange(ciphertext, i * BLOCK_SIZE, (i + 1) * BLOCK_SIZE);
                    byte[] pBlock = xorBlocks(block, state);
                    System.arraycopy(pBlock, 0, decryptedPadded, i * BLOCK_SIZE, BLOCK_SIZE);
                }
            }
        }

        try {
            return unpadPKCS7(decryptedPadded);
        } catch (Exception e) {
            return decryptedPadded;
        }
    }

    private static byte[] xorBlocks(byte[] a, byte[] b) {
        byte[] res = new byte[BLOCK_SIZE];
        for (int i = 0; i < BLOCK_SIZE; i++) {
            res[i] = (byte) (a[i] ^ b[i]);
        }
        return res;
    }

    private static void incrementCounter(byte[] counter) {
        for (int i = counter.length - 1; i >= 0; i--) {
            counter[i]++;
            if (counter[i] != 0) break;
        }
    }
}
