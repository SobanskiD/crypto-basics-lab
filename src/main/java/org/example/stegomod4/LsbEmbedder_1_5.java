package org.example.stegomod4;

/*
LsbEmbedder_1_5: osadza bity wiadomosci w najmlodszych bitach kazdej probki obrazu:
8-bit szarosc (1 probka na piksel) lub 24-bit RGB (3 probki na piksel: R, G, B).
Dla k bitow LSB (1, 2 lub 4) modyfikowane sa najmlodsze bity kazdej wartosci [0..255].
*/
public class LsbEmbedder_1_5 {

    private final int bitsPerPixel;
    private final PixelSequence_2_3.TraversalOrder order;
    private final String passwordKey;

    public LsbEmbedder_1_5(int bitsPerPixel, PixelSequence_2_3.TraversalOrder order, String passwordKey) {
        if (bitsPerPixel != 1 && bitsPerPixel != 2 && bitsPerPixel != 4) {
            throw new IllegalArgumentException("Obslugiwana liczba bitow LSB na piksel: 1, 2 lub 4.");
        }
        this.bitsPerPixel = bitsPerPixel;
        this.order = order;
        this.passwordKey = passwordKey;
    }

    public LsbEmbedder_1_5() {
        this(1, PixelSequence_2_3.TraversalOrder.SEQUENTIAL_ROW_WISE, null);
    }

    public CarrierImage_3_5_8 embed(CarrierImage_3_5_8 carrier, MessageFrame_3 frame) throws StegoException_3_4 {
        byte[] frameBytes = frame.pack();

        Capacity_3.validateFit(carrier, bitsPerPixel, frameBytes.length);

        CarrierImage_3_5_8 stegoImage = carrier.deepCopy();

        int totalSamples = stegoImage.getTotalSamples();

        int[] sampleOrder = PixelSequence_2_3.generateOrder(totalSamples, order, passwordKey);

        int bitMask = (1 << bitsPerPixel) - 1;
        int clearMask = (~bitMask) & 0xFF;

        int totalBitsToEmbed = frameBytes.length * 8;
        int currentBitOffset = 0;
        int step = 0;

        while (currentBitOffset < totalBitsToEmbed && step < totalSamples) {
            int sampleIdx = sampleOrder[step++];

            int sample = stegoImage.getSample(sampleIdx);

            int chunk = extractBitsFromByteArray(frameBytes, currentBitOffset, bitsPerPixel);
            sample = (sample & clearMask) | (chunk & bitMask);
            currentBitOffset += bitsPerPixel;

            stegoImage.setSample(sampleIdx, sample);
        }

        return stegoImage;
    }

    private int extractBitsFromByteArray(byte[] data, int bitOffset, int count) {
        int result = 0;
        for (int i = 0; i < count; i++) {
            int targetBit = bitOffset + i;
            int byteIndex = targetBit / 8;
            int bitInByte = 7 - (targetBit % 8);

            int bitVal = 0;
            if (byteIndex < data.length) {
                bitVal = (data[byteIndex] >> bitInByte) & 1;
            }
            result = (result << 1) | bitVal;
        }
        return result;
    }

    public int getBitsPerPixel() {
        return bitsPerPixel;
    }

    public PixelSequence_2_3.TraversalOrder getOrder() {
        return order;
    }
}
