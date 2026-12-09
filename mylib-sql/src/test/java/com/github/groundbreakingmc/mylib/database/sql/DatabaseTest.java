package com.github.groundbreakingmc.mylib.database.sql;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatabaseTest {

    private static final String INSERT = "INSERT INTO items(id, name) VALUES (?, ?)";

    @TempDir
    Path folder;

    private Database database;

    @BeforeEach
    void open() throws SQLException {
        this.database = Database.sqlite(this.folder.resolve("test.db").toFile());
        this.database.createTables("CREATE TABLE items(id INTEGER PRIMARY KEY, name TEXT NOT NULL)");
    }

    @AfterEach
    void close() {
        this.database.close();
    }

    @Test
    void failedUpdateWritesNothing() throws SQLException {
        this.database.executeUpdate(INSERT, 2, "second");

        // Three rows in one statement: the first fits, the second repeats an id.
        assertThrows(SQLException.class, () -> this.database.executeUpdate(
                "INSERT INTO items(id, name) VALUES (1, 'first'), (2, 'the same id'), (3, 'third')"));

        assertEquals(1, this.rows());
    }

    @Test
    void databaseGoesOnAfterFailedUpdate() throws SQLException {
        this.database.executeUpdate(INSERT, 1, "first");
        assertThrows(SQLException.class, () -> this.database.executeUpdate(INSERT, 1, "the same id"));

        // Nothing is left open or locked: the next update is written at once.
        this.database.executeUpdate(INSERT, 2, "second");

        assertEquals(2, this.rows());
    }

    @Test
    void transactionWritesAllStatements() throws SQLException {
        this.database.transaction(connection -> {
            this.database.executeUpdate(connection, INSERT, 1, "first");
            this.database.executeUpdate(connection, INSERT, 2, "second");
        });

        assertEquals(2, this.rows());
    }

    @Test
    void transactionIsNotWrittenUntilItEnds() throws SQLException {
        final int[] seenInside = new int[1];
        this.database.transaction(connection -> {
            this.database.executeUpdate(connection, INSERT, 1, "first");
            // Another connection: it sees only what is written for good.
            seenInside[0] = this.rows();
            this.database.executeUpdate(connection, INSERT, 2, "second");
        });

        assertEquals(0, seenInside[0]);
        assertEquals(2, this.rows());
    }

    @Test
    void failedStatementUndoesTheTransaction() throws SQLException {
        assertThrows(SQLException.class, () -> this.database.transaction(connection -> {
            this.database.executeUpdate(connection, INSERT, 1, "first");
            this.database.executeUpdate(connection, INSERT, 1, "the same id");
        }));

        assertEquals(0, this.rows());
    }

    @Test
    void exceptionInTheCallbackUndoesTheTransaction() throws SQLException {
        assertThrows(IllegalStateException.class, () -> this.database.transaction(connection -> {
            this.database.executeUpdate(connection, INSERT, 1, "first");
            throw new IllegalStateException("thrown by the test");
        }));

        assertEquals(0, this.rows());
    }

    @Test
    void errorInTheCallbackUndoesTheTransaction() throws SQLException {
        assertThrows(TestError.class, () -> this.database.transaction(connection -> {
            this.database.executeUpdate(connection, INSERT, 1, "first");
            throw new TestError();
        }));

        assertEquals(0, this.rows());
    }

    @Test
    void databaseGoesOnAfterFailedTransaction() throws SQLException {
        assertThrows(SQLException.class, () -> this.database.transaction(connection -> {
            this.database.executeUpdate(connection, INSERT, 1, "first");
            this.database.executeUpdate(connection, INSERT, 1, "the same id");
        }));

        this.database.executeUpdate(INSERT, 2, "second");

        assertEquals(1, this.rows());
    }

    private int rows() throws SQLException {
        final Integer rows = this.database.queryFirst("SELECT COUNT(*) FROM items", row -> row.getInt(1));
        return rows == null ? 0 : rows;
    }

    /** Stands for an error of the JVM, such as a class that cannot be loaded, in the middle of a transaction. */
    private static final class TestError extends Error {
    }
}
