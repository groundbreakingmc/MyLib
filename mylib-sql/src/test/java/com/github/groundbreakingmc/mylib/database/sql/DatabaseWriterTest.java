package com.github.groundbreakingmc.mylib.database.sql;

import com.github.groundbreakingmc.mylib.database.sql.DatabaseWriter.Update;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.SQLException;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatabaseWriterTest {

    private static final String INSERT = "INSERT INTO items(id, name) VALUES (?, ?)";
    private static final String INSERT_UNNAMED = "INSERT INTO items(id, name) VALUES (?, 'unnamed')";

    @TempDir
    Path folder;

    private Database database;
    private Logger logger;
    private DatabaseWriter writer;

    @BeforeEach
    void open() throws SQLException {
        this.database = Database.sqlite(this.folder.resolve("test.db").toFile());
        this.database.createTables("CREATE TABLE items(id INTEGER PRIMARY KEY, name TEXT NOT NULL)");

        // The failures here are expected, so they are kept out of the test output.
        this.logger = Logger.getAnonymousLogger();
        this.logger.setLevel(Level.OFF);
        this.writer = new DatabaseWriter(this.database, "test-writer", this.logger, Duration.ofHours(1));
    }

    @AfterEach
    void close() {
        this.writer.close(Duration.ofSeconds(5));
        this.database.close();
    }

    @Test
    void writeTellsWhenItIsDone() {
        this.writer.write(INSERT, 1, "first").join();

        assertEquals(1, this.rows());
    }

    @Test
    void failedWriteFailsItsFuture() {
        this.writer.write(INSERT, 1, "first");
        final CompletableFuture<Void> second = this.writer.write(INSERT, 1, "the same id");

        assertThrows(CompletionException.class, second::join);
    }

    @Test
    void transactionWritesAllUpdates() {
        this.writer.transaction(new Update(INSERT, 1, "first"), new Update(INSERT, 2, "second")).join();

        assertEquals(2, this.rows());
    }

    @Test
    void failedTransactionWritesNothing() {
        final CompletableFuture<Void> result = this.writer.transaction(
                new Update(INSERT, 1, "first"),
                new Update(INSERT, 1, "the same id"));

        assertThrows(CompletionException.class, result::join);
        assertEquals(0, this.rows());
    }

    @Test
    void writerGoesOnAfterFailedTransaction() {
        this.writer.transaction(new Update(INSERT, 1, "first"), new Update(INSERT, 1, "the same id"));
        this.writer.write(INSERT, 2, "second").join();

        assertEquals(1, this.rows());
    }

    @Test
    void readSeesBatchedRows() {
        this.writer.batch(INSERT, 1, "first");
        this.writer.batch(INSERT, 2, "second");

        assertEquals(2, this.rows());
    }

    @Test
    void errorFailsTheFutureOfAWrite() {
        final CompletableFuture<Void> result = this.writer.write(INSERT, 1, new FailingText());

        assertInstanceOf(TestError.class, failureOf(result));
    }

    @Test
    void errorInATransactionWritesNothing() {
        final CompletableFuture<Void> result = this.writer.transaction(
                new Update(INSERT, 1, "first"),
                new Update(INSERT, 2, new FailingText()));

        assertInstanceOf(TestError.class, failureOf(result));
        assertEquals(0, this.rows());
    }

    @Test
    void readGoesOnAfterFailedBatch() {
        this.writer.batch(INSERT, 1, new FailingText());
        this.writer.batch(INSERT_UNNAMED, 2);

        assertEquals(1, this.rows());
    }

    @Test
    void batchesGoOnAfterFailedOne() throws Exception {
        final DatabaseWriter often = new DatabaseWriter(this.database, "test-batches", this.logger, Duration.ofMillis(20));
        try {
            often.batch(INSERT, 1, new FailingText());
            often.batch(INSERT_UNNAMED, 2);
            this.waitForWrittenRows(1);

            often.batch(INSERT_UNNAMED, 3);
            this.waitForWrittenRows(2);
        } finally {
            often.close(Duration.ofSeconds(5));
        }
    }

    private int rows() {
        return this.writer.read(database -> database.queryFirst("SELECT COUNT(*) FROM items", row -> row.getInt(1)))
                .orTimeout(10, TimeUnit.SECONDS)
                .join();
    }

    /** Waits for the rows without a read of the writer, which would write the batched rows by itself. */
    private void waitForWrittenRows(int expected) throws Exception {
        int written = -1;
        for (int i = 0; i < 250 && written != expected; i++) {
            Thread.sleep(20);
            written = this.database.queryFirst("SELECT COUNT(*) FROM items", row -> row.getInt(1));
        }
        assertEquals(expected, written);
    }

    /** What failed the future. One that is not done in time fails with the timeout instead. */
    private static Throwable failureOf(CompletableFuture<?> future) {
        return assertThrows(CompletionException.class, () -> future.orTimeout(10, TimeUnit.SECONDS).join()).getCause();
    }

    /** A parameter that cannot be written: it stands for an error of the JVM in the middle of a write. */
    private static final class FailingText {

        @Override
        public String toString() {
            throw new TestError();
        }
    }

    private static final class TestError extends Error {
    }
}
