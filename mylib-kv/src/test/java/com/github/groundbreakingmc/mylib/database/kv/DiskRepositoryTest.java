package com.github.groundbreakingmc.mylib.database.kv;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class DiskRepositoryTest {

    // -------------------------------------------------------------------------
    // Encoders
    // -------------------------------------------------------------------------

    private static final KeyValueEncoder<String> STRING_ENCODER = new KeyValueEncoder<>() {
        public byte[] encode(String value) {
            return value.getBytes(StandardCharsets.UTF_8);
        }

        public String decode(byte[] data) {
            return new String(data, StandardCharsets.UTF_8);
        }
    };

    private static final KeyValueEncoder<UUID> UUID_ENCODER = new KeyValueEncoder<>() {
        public byte[] encode(UUID value) {
            final var buf = java.nio.ByteBuffer.allocate(16);
            buf.putLong(value.getMostSignificantBits());
            buf.putLong(value.getLeastSignificantBits());
            return buf.array();
        }

        public UUID decode(byte[] data) {
            final var buf = java.nio.ByteBuffer.wrap(data);
            return new UUID(buf.getLong(), buf.getLong());
        }
    };

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private KVRepository<String, String> open(Path dir) {
        return open(dir, RepositoryConfig.defaults());
    }

    private KVRepository<String, String> open(Path dir, RepositoryConfig config) {
        return KVRepository.<String, String>builder()
                .path(dir.resolve("test.db"))
                .keyEncoder(STRING_ENCODER)
                .valueEncoder(STRING_ENCODER)
                .config(config)
                .build();
    }

    /**
     * Polls up to 2 seconds for the writer thread to flush the expected value.
     */
    private static <K, V> void assertEventuallyEquals(KVRepository<K, V> repo, K key, V expected) {
        final long deadline = System.currentTimeMillis() + 2_000;
        while (System.currentTimeMillis() < deadline) {
            if (repo.load(key).map(expected::equals).orElse(false)) return;
            try {
                Thread.sleep(10);
            } catch (final InterruptedException ignored) {
            }
        }
        assertEquals(Optional.of(expected), repo.load(key));
    }

    private static <K, V> void assertEventuallyEmpty(KVRepository<K, V> repo, K key) {
        final long deadline = System.currentTimeMillis() + 2_000;
        while (System.currentTimeMillis() < deadline) {
            if (repo.load(key).isEmpty()) return;
            try {
                Thread.sleep(10);
            } catch (final InterruptedException ignored) {
            }
        }
        assertEquals(Optional.empty(), repo.load(key));
    }

    // -------------------------------------------------------------------------
    // Basic CRUD
    // -------------------------------------------------------------------------

    @Test
    void saveAndLoad(@TempDir Path dir) {
        final var repo = open(dir);
        repo.save("player1", "Alice");
        assertEventuallyEquals(repo, "player1", "Alice");
        repo.close();
    }

    @Test
    void loadReturnsEmptyForMissingKey(@TempDir Path dir) {
        final var repo = open(dir);
        assertEquals(Optional.empty(), repo.load("ghost"));
        repo.close();
    }

    @Test
    void saveOverwritesPreviousValue(@TempDir Path dir) {
        final var repo = open(dir);
        repo.save("key", "first");
        repo.save("key", "second");
        assertEventuallyEquals(repo, "key", "second");
        repo.close();
    }

    @Test
    void deleteRemovesKey(@TempDir Path dir) {
        final var repo = open(dir);
        repo.save("key", "value");
        repo.delete("key");
        assertEventuallyEmpty(repo, "key");
        repo.close();
    }

    @Test
    void deleteNonExistentKeyDoesNotThrow(@TempDir Path dir) {
        final var repo = open(dir);
        assertDoesNotThrow(() -> repo.delete("ghost"));
        repo.close();
    }

    @Test
    void multipleDifferentKeys(@TempDir Path dir) {
        final var repo = open(dir);
        repo.save("a", "1");
        repo.save("b", "2");
        repo.save("c", "3");
        assertEventuallyEquals(repo, "a", "1");
        assertEventuallyEquals(repo, "b", "2");
        assertEventuallyEquals(repo, "c", "3");
        repo.close();
    }

    // -------------------------------------------------------------------------
    // Persistence across restarts
    // -------------------------------------------------------------------------

    @Test
    void dataPersistedAfterReopen(@TempDir Path dir) {
        final var repo = open(dir);
        repo.save("key", "persisted");
        repo.close();

        final var repo2 = open(dir);
        assertEquals(Optional.of("persisted"), repo2.load("key"));
        repo2.close();
    }

    @Test
    void deletePersistedAfterReopen(@TempDir Path dir) {
        final var repo = open(dir);
        repo.save("key", "value");
        repo.delete("key");
        repo.close();

        final var repo2 = open(dir);
        assertEquals(Optional.empty(), repo2.load("key"));
        repo2.close();
    }

    @Test
    void updatePersistedAfterReopen(@TempDir Path dir) {
        final var repo = open(dir);
        repo.save("key", "old");
        repo.save("key", "new");
        repo.close();

        final var repo2 = open(dir);
        assertEquals(Optional.of("new"), repo2.load("key"));
        repo2.close();
    }

    // -------------------------------------------------------------------------
    // Cache
    // -------------------------------------------------------------------------

    @Test
    void cacheReturnsSavedValueImmediately(@TempDir Path dir) {
        final var repo = KVRepository.<String, String>builder()
                .path(dir.resolve("test.db"))
                .keyEncoder(STRING_ENCODER)
                .valueEncoder(STRING_ENCODER)
                .config(RepositoryConfig.withCache())
                .build();

        repo.save("key", "cached");
        // no wait — cache must return value synchronously
        assertEquals(Optional.of("cached"), repo.load("key"));
        repo.close();
    }

    @Test
    void unloadFromCacheDoesNotDeleteFromDisk(@TempDir Path dir) {
        final var repo = KVRepository.<String, String>builder()
                .path(dir.resolve("test.db"))
                .keyEncoder(STRING_ENCODER)
                .valueEncoder(STRING_ENCODER)
                .config(RepositoryConfig.withCache())
                .build();

        repo.save("key", "value");
        repo.close();

        final var repo2 = KVRepository.<String, String>builder()
                .path(dir.resolve("test.db"))
                .keyEncoder(STRING_ENCODER)
                .valueEncoder(STRING_ENCODER)
                .config(RepositoryConfig.withCache())
                .build();

        repo2.unloadFromCache("key");
        assertEquals(Optional.of("value"), repo2.load("key")); // still on disk
        repo2.close();
    }

    // -------------------------------------------------------------------------
    // Visibility of queued writes
    // -------------------------------------------------------------------------

    @Test
    void loadSeesQueuedWritesWithoutCache(@TempDir Path dir) {
        final var repo = open(dir);
        repo.save("key", "first");
        assertEquals(Optional.of("first"), repo.load("key"));
        repo.save("key", "second");
        assertEquals(Optional.of("second"), repo.load("key"));
        repo.delete("key");
        assertEquals(Optional.empty(), repo.load("key"));
        repo.close();
    }

    @Test
    void deletedValueDoesNotReturnToCache(@TempDir Path dir) {
        final var repo = open(dir, RepositoryConfig.withCache());
        repo.save("key", "value");
        repo.close();

        final var repo2 = open(dir, RepositoryConfig.withCache());
        repo2.delete("key");
        // A load right after the delete must not read the old record and cache it again.
        for (int i = 0; i < 100; i++) {
            assertEquals(Optional.empty(), repo2.load("key"));
        }
        repo2.close();

        final var repo3 = open(dir);
        assertEquals(Optional.empty(), repo3.load("key"));
        repo3.close();
    }

    @Test
    void encoderErrorReachesCallerAndWriterKeepsWorking(@TempDir Path dir) {
        final var repo = KVRepository.<String, String>builder()
                .path(dir.resolve("test.db"))
                .keyEncoder(STRING_ENCODER)
                .valueEncoder(
                        value -> {
                            if (value.equals("broken")) throw new IllegalArgumentException("can't encode");
                            return value.getBytes(StandardCharsets.UTF_8);
                        },
                        bytes -> new String(bytes, StandardCharsets.UTF_8))
                .build();

        assertThrows(IllegalArgumentException.class, () -> repo.save("key", "broken"));
        repo.save("key", "fine");
        repo.close();

        final var repo2 = open(dir);
        assertEquals(Optional.of("fine"), repo2.load("key"));
        repo2.close();
    }

    @Test
    void callsAfterCloseThrow(@TempDir Path dir) {
        final var repo = open(dir);
        repo.close();
        assertThrows(IllegalStateException.class, () -> repo.save("key", "value"));
        assertThrows(IllegalStateException.class, () -> repo.delete("key"));
        assertThrows(IllegalStateException.class, () -> repo.load("key"));
        assertThrows(IllegalStateException.class, repo::flush);
        assertDoesNotThrow(repo::close);
    }

    @Test
    void flushCompletesAfterEarlierWrites(@TempDir Path dir) throws Exception {
        final var repo = open(dir);
        for (int i = 0; i < 200; i++) repo.save("key-" + i, "value-" + i);
        repo.delete("key-0");
        repo.flush().get(5, TimeUnit.SECONDS);
        repo.close();

        final var repo2 = open(dir);
        assertEquals(Optional.empty(), repo2.load("key-0"));
        for (int i = 1; i < 200; i++) {
            assertEquals(Optional.of("value-" + i), repo2.load("key-" + i));
        }
        repo2.close();
    }

    // -------------------------------------------------------------------------
    // File lock
    // -------------------------------------------------------------------------

    @Test
    void openingSameFileTwiceThrows(@TempDir Path dir) {
        final var repo = open(dir);
        try {
            assertThrows(IllegalStateException.class, () -> open(dir));
        } finally {
            repo.close();
        }
    }

    @Test
    void canReopenAfterClose(@TempDir Path dir) {
        final var repo = open(dir);
        repo.close();

        assertDoesNotThrow(() -> {
            final var repo2 = open(dir);
            repo2.close();
        });
    }

    // -------------------------------------------------------------------------
    // Concurrency
    // -------------------------------------------------------------------------

    @Test
    void concurrentSavesAllPersisted(@TempDir Path dir) throws Exception {
        final var repo = open(dir);
        final int threadCount = 8;
        final int writesPerThread = 50;

        final var latch = new CountDownLatch(threadCount);
        final var executor = Executors.newFixedThreadPool(threadCount);

        for (int t = 0; t < threadCount; t++) {
            final int tid = t;
            executor.submit(() -> {
                for (int i = 0; i < writesPerThread; i++) {
                    repo.save("thread-" + tid + "-key-" + i, "value-" + i);
                }
                latch.countDown();
            });
        }

        assertTrue(latch.await(10, TimeUnit.SECONDS));
        executor.shutdown();
        repo.close();

        final var repo2 = open(dir);
        for (int t = 0; t < threadCount; t++) {
            for (int i = 0; i < writesPerThread; i++) {
                assertEquals(
                        Optional.of("value-" + i),
                        repo2.load("thread-" + t + "-key-" + i),
                        "Missing: thread-" + t + "-key-" + i
                );
            }
        }
        repo2.close();
    }

    @Test
    void concurrentReadsWhileWriting(@TempDir Path dir) throws Exception {
        final var repo = open(dir);
        repo.save("stable", "present");
        repo.close();

        final var repo2 = open(dir);
        final int readerCount = 4;
        final var latch = new CountDownLatch(readerCount);
        final var executor = Executors.newFixedThreadPool(readerCount + 1);

        executor.submit(() -> {
            for (int i = 0; i < 100; i++) {
                repo2.save("key-" + i, "val-" + i);
            }
        });

        for (int r = 0; r < readerCount; r++) {
            executor.submit(() -> {
                for (int i = 0; i < 200; i++) {
                    assertDoesNotThrow(() -> repo2.load("stable"));
                }
                latch.countDown();
            });
        }

        assertTrue(latch.await(10, TimeUnit.SECONDS));
        executor.shutdown();
        repo2.close();
    }

    // -------------------------------------------------------------------------
    // Compaction
    // -------------------------------------------------------------------------

    @Test
    void compactionPreservesAllLiveData(@TempDir Path dir) {
        final var config = new RepositoryConfig(false, 64, 0.01, 1L);
        final var repo = open(dir, config);

        for (int i = 0; i < 20; i++) {
            repo.save("key-" + i, "value-" + i);
        }
        for (int i = 0; i < 10; i++) {
            repo.save("key-" + i, "updated-" + i);
        }
        repo.close();

        final var repo2 = open(dir);
        for (int i = 0; i < 10; i++) {
            assertEquals(Optional.of("updated-" + i), repo2.load("key-" + i));
        }
        for (int i = 10; i < 20; i++) {
            assertEquals(Optional.of("value-" + i), repo2.load("key-" + i));
        }
        repo2.close();
    }

    @Test
    void compactionRemovesDeletedKeys(@TempDir Path dir) {
        final var config = new RepositoryConfig(false, 64, 0.01, 1L);
        final var repo = open(dir, config);

        repo.save("alive", "yes");
        repo.save("dead", "bye");
        repo.delete("dead");
        repo.close();

        final var repo2 = open(dir);
        assertEquals(Optional.of("yes"), repo2.load("alive"));
        assertEquals(Optional.empty(), repo2.load("dead"));
        repo2.close();
    }

    @Test
    void tempFileOfInterruptedCompactionDoesNotLeakIntoData(@TempDir Path dir) throws Exception {
        // Longer than the compacted file will be, as an interrupted compaction of a bigger file leaves it.
        final byte[] garbage = new byte[64 * 1024];
        Arrays.fill(garbage, (byte) 0xFF);
        Files.write(dir.resolve("test.db.tmp"), garbage);

        final var config = new RepositoryConfig(false, 64, 0.01, 1L);
        final var repo = open(dir, config);
        for (int i = 0; i < 10; i++) repo.save("key-" + i, "value-" + i);
        for (int i = 0; i < 10; i++) repo.save("key-" + i, "updated-" + i);
        repo.close();

        final var repo2 = open(dir);
        for (int i = 0; i < 10; i++) {
            assertEquals(Optional.of("updated-" + i), repo2.load("key-" + i));
        }
        repo2.close();
    }

    // -------------------------------------------------------------------------
    // Damaged files and the first format
    // -------------------------------------------------------------------------

    @Test
    void writeCutOffByCrashIsMovedAside(@TempDir Path dir) throws Exception {
        final var repo = open(dir);
        repo.save("a", "1");
        repo.save("b", "2");
        repo.close();

        // The start of a record whose write a crash cut off.
        Files.write(dir.resolve("test.db"), new byte[]{0, 0, 0, 0, 0, 0, 0}, StandardOpenOption.APPEND);

        final var repo2 = open(dir);
        assertEquals(Optional.of("1"), repo2.load("a"));
        assertEquals(Optional.of("2"), repo2.load("b"));
        repo2.save("c", "3");
        repo2.close();
        assertTrue(hasCorruptFile(dir));

        final var repo3 = open(dir);
        assertEquals(Optional.of("3"), repo3.load("c"));
        repo3.close();
    }

    @Test
    void recordNotMatchingItsChecksumIsCutOff(@TempDir Path dir) throws Exception {
        final var repo = open(dir);
        repo.save("a", "1");
        repo.save("b", "2");
        repo.close();

        // The last byte belongs to the value of "b".
        final Path file = dir.resolve("test.db");
        final byte[] bytes = Files.readAllBytes(file);
        bytes[bytes.length - 1] ^= 1;
        Files.write(file, bytes);

        final var repo2 = open(dir);
        assertEquals(Optional.of("1"), repo2.load("a"));
        assertEquals(Optional.empty(), repo2.load("b"));
        repo2.close();
        assertTrue(hasCorruptFile(dir));
    }

    @Test
    void fileOfFirstFormatIsConverted(@TempDir Path dir) throws Exception {
        final var out = new ByteArrayOutputStream();
        out.write(firstFormatValue("a", "1"));
        out.write(firstFormatValue("b", "2"));
        out.write(firstFormatTombstone("b"));
        out.write(firstFormatValue("c", "3"));
        out.write(firstFormatValue("a", "4"));
        out.write(new byte[]{0, 0, 0}); // a write cut off by a crash
        Files.write(dir.resolve("test.db"), out.toByteArray());

        final var repo = open(dir);
        assertEquals(Optional.of("4"), repo.load("a"));
        assertEquals(Optional.empty(), repo.load("b"));
        assertEquals(Optional.of("3"), repo.load("c"));
        repo.close();

        final byte[] magic = Arrays.copyOf(Files.readAllBytes(dir.resolve("test.db")), 4);
        assertArrayEquals("MLKV".getBytes(StandardCharsets.US_ASCII), magic);

        final var repo2 = open(dir);
        assertEquals(Optional.of("4"), repo2.load("a"));
        assertEquals(Optional.of("3"), repo2.load("c"));
        repo2.close();
    }

    @Test
    void newerFormatVersionIsRefused(@TempDir Path dir) throws Exception {
        final byte[] header = ByteBuffer.allocate(8)
                .put("MLKV".getBytes(StandardCharsets.US_ASCII))
                .putInt(2)
                .array();
        Files.write(dir.resolve("test.db"), header);
        assertThrows(IllegalStateException.class, () -> open(dir));
    }

    private static boolean hasCorruptFile(Path dir) throws IOException {
        try (var files = Files.list(dir)) {
            return files.anyMatch(file -> file.getFileName().toString().startsWith("test.db.corrupt-"));
        }
    }

    // [keyLen(4)][keyBytes][flag=0(1)][valueLen(4)][valueBytes]
    private static byte[] firstFormatValue(String key, String value) {
        final byte[] k = key.getBytes(StandardCharsets.UTF_8);
        final byte[] v = value.getBytes(StandardCharsets.UTF_8);
        return ByteBuffer.allocate(4 + k.length + 1 + 4 + v.length)
                .putInt(k.length).put(k).put((byte) 0).putInt(v.length).put(v)
                .array();
    }

    // [keyLen(4)][keyBytes][flag=1(1)]
    private static byte[] firstFormatTombstone(String key) {
        final byte[] k = key.getBytes(StandardCharsets.UTF_8);
        return ByteBuffer.allocate(4 + k.length + 1)
                .putInt(k.length).put(k).put((byte) 1)
                .array();
    }

    // -------------------------------------------------------------------------
    // Builder — lambda encoders
    // -------------------------------------------------------------------------

    @Test
    void builderLambdaEncoders(@TempDir Path dir) {
        final var repo = KVRepository.<UUID, String>builder()
                .path(dir.resolve("uuid.db"))
                .keyEncoder(UUID_ENCODER)
                .valueEncoder(
                        s -> s.getBytes(StandardCharsets.UTF_8),
                        b -> new String(b, StandardCharsets.UTF_8)
                )
                .build();

        final UUID id = UUID.randomUUID();
        repo.save(id, "player");
        assertEventuallyEquals(repo, id, "player");
        repo.close();
    }

    // -------------------------------------------------------------------------
    // Config validation
    // -------------------------------------------------------------------------

    @Test
    void configRejectsInvalidBatchSize() {
        assertThrows(IllegalArgumentException.class,
                () -> new RepositoryConfig(false, 0, 0.2, 1024));
    }

    @Test
    void configRejectsInvalidCompactRatio() {
        assertThrows(IllegalArgumentException.class,
                () -> new RepositoryConfig(false, 64, 1.0, 1024));
        assertThrows(IllegalArgumentException.class,
                () -> new RepositoryConfig(false, 64, 0.0, 1024));
    }

    @Test
    void configRejectsNegativeCompactBytes() {
        assertThrows(IllegalArgumentException.class,
                () -> new RepositoryConfig(false, 64, 0.2, -1));
    }
}
