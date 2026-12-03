package com.github.groundbreakingmc.mylib.database.kv.encoders.utils;

import org.jetbrains.annotations.NotNull;

/**
 * Writes numbers into byte arrays and reads them back, big-endian.
 */
public final class ByteUtils {

    private ByteUtils() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Writes an {@code int} as 4 bytes.
     *
     * @param bytes  the array
     * @param offset where the first byte goes
     * @param value  the number
     */
    public static void putInt(byte @NotNull [] bytes, int offset, int value) {
        for (int i = 3; i >= 0; i--) {
            bytes[offset + i] = (byte) (value & 0xFF);
            value >>= 8;
        }
    }

    /**
     * Reads an {@code int} written by {@link #putInt}.
     *
     * @param bytes  the array
     * @param offset where the first byte is
     * @return the number
     */
    public static int bytesToInt(byte @NotNull [] bytes, int offset) {
        int result = 0;
        for (int i = 0; i < 3; i++) {
            result <<= 8;
            result |= (bytes[offset + i] & 0xFF);
        }
        return result;
    }

    /**
     * Writes a {@code long} as 8 bytes.
     *
     * @param bytes  the array
     * @param offset where the first byte goes
     * @param value  the number
     */
    public static void putLong(byte @NotNull [] bytes, int offset, long value) {
        for (int i = 7; i >= 0; i--) {
            bytes[offset + i] = (byte) (value & 0xFF);
            value >>= 8;
        }
    }

    /**
     * Reads a {@code long} written by {@link #putLong}.
     *
     * @param bytes  the array
     * @param offset where the first byte is
     * @return the number
     */
    public static long bytesToLong(byte @NotNull [] bytes, int offset) {
        long result = 0;
        for (int i = 0; i < 8; i++) {
            result <<= 8;
            result |= (bytes[offset + i] & 0xFF);
        }
        return result;
    }

    /**
     * Writes a {@code double} as 8 bytes.
     *
     * @param bytes  the array
     * @param offset where the first byte goes
     * @param value  the number
     */
    public static void putDouble(byte @NotNull [] bytes, int offset, double value) {
        putLong(bytes, offset, Double.doubleToLongBits(value));
    }

    /**
     * Reads a {@code double} written by {@link #putDouble}.
     *
     * @param bytes  the array
     * @param offset where the first byte is
     * @return the number
     */
    public static double bytesToDouble(byte @NotNull [] bytes, int offset) {
        return Double.longBitsToDouble(bytesToLong(bytes, offset));
    }

    /**
     * Writes a {@code float} as 4 bytes.
     *
     * @param bytes  the array
     * @param offset where the first byte goes
     * @param value  the number
     */
    public static void putFloat(byte @NotNull [] bytes, int offset, float value) {
        putInt(bytes, offset, Float.floatToIntBits(value));
    }

    /**
     * Reads a {@code float} written by {@link #putFloat}.
     *
     * @param bytes  the array
     * @param offset where the first byte is
     * @return the number
     */
    public static float bytesToFloat(byte @NotNull [] bytes, int offset) {
        return Float.intBitsToFloat(bytesToInt(bytes, offset));
    }
}
