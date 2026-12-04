package com.github.groundbreakingmc.mylib.database.kv.encoders;

import com.github.groundbreakingmc.mylib.database.kv.KeyValueEncoder;
import org.jetbrains.annotations.NotNull;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Stores a {@link Long}, {@link Double}, {@link Boolean} or {@link String} as a type byte followed
 * by the value, so one repository can hold values of all four types.
 */
public final class ScalarEncoder implements KeyValueEncoder<Object> {

    private static final byte LONG = 0;
    private static final byte DOUBLE = 1;
    private static final byte BOOLEAN = 2;
    private static final byte STRING = 3;

    @Override
    public byte @NotNull [] encode(@NotNull Object value) {
        return write(out -> writeValue(out, value));
    }

    @Override
    public @NotNull Object decode(byte @NotNull [] data) {
        return read(data, ScalarEncoder::readValue);
    }

    static void writeValue(DataOutputStream out, Object value) throws IOException {
        switch (value) {
            case Long number -> {
                out.writeByte(LONG);
                out.writeLong(number);
            }
            case Double number -> {
                out.writeByte(DOUBLE);
                out.writeDouble(number);
            }
            case Boolean flag -> {
                out.writeByte(BOOLEAN);
                out.writeBoolean(flag);
            }
            case String text -> {
                out.writeByte(STRING);
                out.writeUTF(text);
            }
            default -> throw new IllegalArgumentException("Can't store a " + value.getClass().getName());
        }
    }

    static Object readValue(DataInputStream in) throws IOException {
        final byte type = in.readByte();
        return switch (type) {
            case LONG -> in.readLong();
            case DOUBLE -> in.readDouble();
            case BOOLEAN -> in.readBoolean();
            case STRING -> in.readUTF();
            default -> throw new IOException("Unknown value type " + type);
        };
    }

    static byte[] write(Writer writer) {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream(64);
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            writer.write(out);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
        return bytes.toByteArray();
    }

    static <T> T read(byte[] data, Reader<T> reader) {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(data))) {
            return reader.read(in);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    interface Writer {
        void write(DataOutputStream out) throws IOException;
    }

    interface Reader<T> {
        T read(DataInputStream in) throws IOException;
    }
}
