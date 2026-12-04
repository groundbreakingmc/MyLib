package com.github.groundbreakingmc.mylib.database.kv.encoders;

import com.github.groundbreakingmc.mylib.database.kv.KeyValueEncoder;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

/**
 * Stores named values, such as all the values of one player, as a count followed by name-value
 * pairs. The values are those {@link ScalarEncoder} stores.
 */
public final class ScalarMapEncoder implements KeyValueEncoder<Map<String, Object>> {

    @Override
    public byte @NotNull [] encode(@NotNull Map<String, Object> values) {
        return ScalarEncoder.write(out -> {
            out.writeInt(values.size());
            for (final Map.Entry<String, Object> entry : values.entrySet()) {
                out.writeUTF(entry.getKey());
                ScalarEncoder.writeValue(out, entry.getValue());
            }
        });
    }

    @Override
    public @NotNull Map<String, Object> decode(byte @NotNull [] data) {
        return ScalarEncoder.read(data, in -> {
            final int size = in.readInt();
            final Map<String, Object> values = new HashMap<>(size * 2);
            for (int i = 0; i < size; i++) {
                values.put(in.readUTF(), ScalarEncoder.readValue(in));
            }
            return values;
        });
    }
}
