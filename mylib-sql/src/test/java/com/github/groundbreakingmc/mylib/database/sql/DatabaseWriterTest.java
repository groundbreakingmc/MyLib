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
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatabaseWriterTest {

    private static final String INSERT = "INSERT INTO items(id, name) VALUES (?, ?)";

    @TempDir
    Path folder;

    private Database database;
    private DatabaseWriter writer;

    @BeforeEach
    void open() throws SQLException {
        this.database = Database.sqlite(this.folder.resolve("test.db").toFile());
        this.database.createTables("CREATE TABLE items(id INTEGER PRIMARY KEY, name TEXT NOT NULL)");

        // The failures here are expected, so they are kept out of the test output.
        final Logger logger = Logger.getAnonymousLogger();
        logger.setLevel(Level.OFF);
        this.writer = new DatabaseWriter(this.database, "test-writer", logger, Duration.ofHours(1));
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

    private int rows() {
        return this.writer.read(database -> database.queryFirst("SELECT COUNT(*) FROM items", row -> row.getInt(1)))
                .join();
    }
}
