package org.example.blockciphermod2;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

/*
Klasa formatujaca bloki bajtow do czytelnego wyswietlania w konsoli (HEX, bity, podzial na bloki 16B).
*/
public class BlockFormatter_5 {

    public static String toHexFormattedBlocks(byte[] data) {
        StringBuilder sb = new StringBuilder();
        int bs = BlockModes_2_3.BLOCK_SIZE;
        int numBlocks = (int) Math.ceil((double) data.length / bs);

        for (int i = 0; i < numBlocks; i++) {
            sb.append(String.format("Blok [%02d]: ", i));
            int start = i * bs;
            int end = Math.min(start + bs, data.length);

            // Format na HEX
            for (int j = start; j < end; j++) {
                sb.append(String.format("%02X ", data[j]));
            }
            for (int j = end; j < start + bs; j++) {
                sb.append("   ");
            }

            sb.append(" | ASCII: ");
            for (int j = start; j < end; j++) {
                char c = (char) data[j];
                sb.append((c >= 32 && c <= 126) ? c : '.');
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
