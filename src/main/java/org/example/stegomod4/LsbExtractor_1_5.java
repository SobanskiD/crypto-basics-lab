package org.example.stegomod4;

import java.nio.ByteBuffer;
import java.util.Arrays;

/*
LsbExtractor_1_5: odczytuje bity steganogramu
*/
public class LsbExtractor_1_5 {

    private final int bitsPerPixel;
    private final PixelSequence_2_3.TraversalOrder order;
    private final String passwordKey;

    public LsbExtractor_1_5(int bitsPerPixel, PixelSequence_2_3.TraversalOrder order, String passwordKey) {
        if (bitsPerPixel != 1 && bitsPerPixel != 2 && bitsPerPixel != 4) {
            throw new IllegalArgumentException("Obslugiwana liczba bitow LSB na piksel: 1, 2 lub 4.");
        }
        this.bitsPerPixel = bitsPerPixel;
        this.order = order;
        this.passwordKey = passwordKey;
    }

    public LsbExtractor_1_5() {
        this(1, PixelSequence_2_3.TraversalOrder.SEQUENTIAL_ROW_WISE, null);
    }

    public MessageFrame_3 extract(CarrierImage_3_5_8 stegoImage) throws StegoException_3_4 {
        int width = stegoImage.getWidth();
        int totalPixels = stegoImage.getTotalPixels();
        int[] pixelOrder = PixelSequence_2_3.generateOrder(totalPixels, order, passwordKey);

        BitReader bitReader = new BitReader(stegoImage, pixelOrder, width, bitsPerPixel);

        byte[] headerBytes = bitReader.readBytes(MessageFrame_3.HEADER_SIZE_BYTES);

        byte[] magicCheck = Arrays.copyOfRange(headerBytes, 0, 4);
        if (!Arrays.equals(magicCheck, MessageFrame_3.MAGIC)) {
            throw new StegoException_3_4("Brak poprawnego znacznika 'STEG' w nosniku. Obraz nie zawiera ukrytych danych lub uzyto zlego hasla/liczby bitow.");
        }

        ByteBuffer headerBuf = ByteBuffer.wrap(headerBytes);
        headerBuf.getInt();
        int payloadLength = headerBuf.getInt();

        if (payloadLength < 0 || payloadLength > stegoImage.getTotalPixels()) {
            throw new StegoException_3_4("Nieprawidlowa lub uszkodzona dlugosc wiadomosci w naglowku: " + payloadLength);
        }

        int remainingBytesToRead = payloadLength + MessageFrame_3.FOOTER_SIZE_BYTES;
        byte[] remainingBytes = bitReader.readBytes(remainingBytesToRead);

        byte[] fullFrame = new byte[MessageFrame_3.HEADER_SIZE_BYTES + remainingBytesToRead];
        System.arraycopy(headerBytes, 0, fullFrame, 0, MessageFrame_3.HEADER_SIZE_BYTES);
        System.arraycopy(remainingBytes, 0, fullFrame, MessageFrame_3.HEADER_SIZE_BYTES, remainingBytesToRead);

        return MessageFrame_3.unpack(fullFrame);
    }

    private static class BitReader {
        private final CarrierImage_3_5_8 image;
        private final int[] pixelOrder;
        private final int width;
        private final int bitsPerPixel;
        private final int bitMask;

        private int pixelStep = 0;

        public BitReader(CarrierImage_3_5_8 image, int[] pixelOrder, int width, int bitsPerPixel) {
            this.image = image;
            this.pixelOrder = pixelOrder;
            this.width = width;
            this.bitsPerPixel = bitsPerPixel;
            this.bitMask = (1 << bitsPerPixel) - 1;
        }

        private int nextPixelChunk() throws StegoException_3_4 {
            if (pixelStep >= pixelOrder.length) {
                throw new StegoException_3_4("Nieoczekiwany koniec obrazu podczas odczytu danych steganograficznych.");
            }
            int pixelIdx = pixelOrder[pixelStep++];
            int x = pixelIdx % width;
            int y = pixelIdx / width;
            int sample = image.getPixelSample(x, y);
            return sample & bitMask;
        }

        public byte[] readBytes(int count) throws StegoException_3_4 {
            byte[] result = new byte[count];
            int currentByte = 0;
            int bitsCollected = 0;

            for (int i = 0; i < count; i++) {
                while (bitsCollected < 8) {
                    int chunk = nextPixelChunk();
                    currentByte = (currentByte << bitsPerPixel) | chunk;
                    bitsCollected += bitsPerPixel;
                }
                int excessBits = bitsCollected - 8;
                int byteVal = (currentByte >> excessBits) & 0xFF;
                result[i] = (byte) byteVal;

                currentByte = currentByte & ((1 << excessBits) - 1);
                bitsCollected = excessBits;
            }
            return result;
        }
    }
}
