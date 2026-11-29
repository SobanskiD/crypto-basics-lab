package org.example.blockciphermod2;

import java.util.Arrays;

public class BlockAttacks_7_8 {

    public static byte[] removeBlock(byte[] data, int blockIndex) {
        int bs = BlockModes_2_3.BLOCK_SIZE;
        int totalBlocks = data.length / bs;
        if (blockIndex < 0 || blockIndex >= totalBlocks || totalBlocks <= 1) return data;

        byte[] result = new byte[data.length - bs];
        System.arraycopy(data, 0, result, 0, blockIndex * bs);
        System.arraycopy(data, (blockIndex + 1) * bs, result, blockIndex * bs, (totalBlocks - blockIndex - 1) * bs);
        return result;
    }

    public static byte[] duplicateBlock(byte[] data, int blockIndex) {
        int bs = BlockModes_2_3.BLOCK_SIZE;
        int totalBlocks = data.length / bs;
        if (blockIndex < 0 || blockIndex >= totalBlocks) return data;

        byte[] result = new byte[data.length + bs];
        System.arraycopy(data, 0, result, 0, (blockIndex + 1) * bs);
        System.arraycopy(data, blockIndex * bs, result, (blockIndex + 1) * bs, bs); // wstawienie kopii
        System.arraycopy(data, (blockIndex + 1) * bs, result, (blockIndex + 2) * bs, (totalBlocks - blockIndex - 1) * bs);
        return result;
    }

    public static byte[] swapBlocks(byte[] data, int blockIdx1, int blockIdx2) {
        int bs = BlockModes_2_3.BLOCK_SIZE;
        byte[] copy = Arrays.copyOf(data, data.length);
        byte[] b1 = Arrays.copyOfRange(copy, blockIdx1 * bs, (blockIdx1 + 1) * bs);
        byte[] b2 = Arrays.copyOfRange(copy, blockIdx2 * bs, (blockIdx2 + 1) * bs);

        System.arraycopy(b2, 0, copy, blockIdx1 * bs, bs);
        System.arraycopy(b1, 0, copy, blockIdx2 * bs, bs);
        return copy;
    }

    public static byte[] flipByte(byte[] data, int byteOffset) {
        byte[] copy = Arrays.copyOf(data, data.length);
        if (byteOffset >= 0 && byteOffset < copy.length) {
            copy[byteOffset] ^= 0xFF;
        }
        return copy;
    }

    public static byte[] swapBytesInsideBlock(byte[] data, int blockIndex, int offset1, int offset2) {
        byte[] copy = Arrays.copyOf(data, data.length);
        int base = blockIndex * BlockModes_2_3.BLOCK_SIZE;
        byte temp = copy[base + offset1];
        copy[base + offset1] = copy[base + offset2];
        copy[base + offset2] = temp;
        return copy;
    }

    public static byte[] removeSingleByte(byte[] data, int byteOffset) {
        if (byteOffset < 0 || byteOffset >= data.length) return data;
        byte[] res = new byte[data.length - 1];
        System.arraycopy(data, 0, res, 0, byteOffset);
        System.arraycopy(data, byteOffset + 1, res, byteOffset, data.length - byteOffset - 1);
        return res;
    }
}
