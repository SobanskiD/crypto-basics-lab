package org.example.stegomod4;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.CRC32;

/*
Pakujemy tekst do ramki [MAGIC: STEG] (4B) + [DŁUGOŚĆ] (4B) + [PAYLOAD UTF-8] (NB) + [SUMA CRC32]
 */
public class MessageFrame_3 {

    // 4-bajtowy znacznik poczatku  ASCII 'S','T','E','G'
    public static final byte[] MAGIC = new byte[]{'S', 'T', 'E', 'G'};
    
    // Rozmiar stalego naglowka
    public static final int HEADER_SIZE_BYTES = 8;
    
    // Rozmiar stopki z suma kontrolna: 4 bajty
    public static final int FOOTER_SIZE_BYTES = 4;
    
    // Laczny narzut ramki 8 + 4 = 12 bajtow
    public static final int OVERHEAD_BYTES = HEADER_SIZE_BYTES + FOOTER_SIZE_BYTES;

    private final byte[] payload;

    public MessageFrame_3(byte[] payload) {
        if (payload == null) {
            throw new IllegalArgumentException("Payload nie moze byc null");
        }
        this.payload = Arrays.copyOf(payload, payload.length);
    }

    public static MessageFrame_3 fromText(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Tekst nie moze byc null");
        }
        return new MessageFrame_3(text.getBytes(StandardCharsets.UTF_8));
    }

    public String toText() {
        return new String(payload, StandardCharsets.UTF_8);
    }

    public byte[] getPayload() {
        return Arrays.copyOf(payload, payload.length);
    }

    public int getPayloadLength() {
        return payload.length;
    }

    public int getTotalFrameSize() {
        return OVERHEAD_BYTES + payload.length;
    }

    // [STEG][LEN][PAYLOAD][CRC32]
    public byte[] pack() {
        int totalSize = getTotalFrameSize();
        ByteBuffer buffer = ByteBuffer.allocate(totalSize);

        buffer.put(MAGIC);
        buffer.putInt(payload.length);
        buffer.put(payload);

        // suma kontrolna
        CRC32 crc = new CRC32();
        crc.update(payload);
        int checksum = (int) crc.getValue();

        buffer.putInt(checksum);

        return buffer.array();
    }

    public static MessageFrame_3 unpack(byte[] rawFrameBytes) throws StegoException_3_4 {
        if (rawFrameBytes == null || rawFrameBytes.length < OVERHEAD_BYTES) {
            throw new StegoException_3_4("Za malo danych binarnych, by odczytac naglowek ramki.");
        }

        ByteBuffer buffer = ByteBuffer.wrap(rawFrameBytes);

        byte[] magicCheck = new byte[4];
        buffer.get(magicCheck);
        if (!Arrays.equals(magicCheck, MAGIC)) {
            throw new StegoException_3_4("Brak poprawnego znacznika steganograficznego 'STEG'. Obraz nie zawiera ukrytej wiadomosci.");
        }

        int payloadLength = buffer.getInt();
        if (payloadLength < 0) {
            throw new StegoException_3_4("Uszkodzony naglowek: ujemna dlugosc wiadomosci (" + payloadLength + ").");
        }

        if (buffer.remaining() < payloadLength + FOOTER_SIZE_BYTES) {
            throw new StegoException_3_4("Niekompletna ramka: oczekiwano " + (payloadLength + FOOTER_SIZE_BYTES) 
                    + " bajtow danych i sumy, dostepne tylko: " + buffer.remaining());
        }

        byte[] payloadData = new byte[payloadLength];
        buffer.get(payloadData);

        int expectedChecksum = buffer.getInt();

        CRC32 crc = new CRC32();
        crc.update(payloadData);
        int actualChecksum = (int) crc.getValue();

        if (actualChecksum != expectedChecksum) {
            throw new StegoException_3_4("Blad sumy kontrolnej CRC32! Wiadomosc jest uszkodzona (np. przez stratna kompresje JPEG). "
                    + "Oczekiwano: " + Integer.toHexString(expectedChecksum) + ", obliczono: " + Integer.toHexString(actualChecksum));
        }

        return new MessageFrame_3(payloadData);
    }
}
