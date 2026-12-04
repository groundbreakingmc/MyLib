package com.github.groundbreakingmc.mylib.database.sql;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.UnknownNullability;

import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Talks to a database on one thread of its own, so that callers never wait for it. Writes and
 * reads run in the order they were asked for, and a read sees the writes asked for before it.
 *
 * <p>Rows that come often, such as log entries, can be {@linkplain #batch(String, Object...) batched}:
 * they are collected and written together at a fixed interval, after the writes asked for before
 * that moment.
 */
public final class DatabaseWriter {

    private final Database database;
    private final Logger logger;
    private final ScheduledExecutorService executor;
    /** Guarded by itself: callers add from their threads, the writer thread takes all. */
    private final Map<String, List<Object[]>> batches = new LinkedHashMap<>();

    /**
     * Starts the writer thread.
     *
     * @param database      the database to write to
     * @param threadName    the name of the writer thread
     * @param logger        where failed writes are reported
     * @param batchInterval how often batched rows are written
     */
    public DatabaseWriter(@NotNull Database database, @NotNull String threadName, @NotNull Logger logger,
                          @NotNull Duration batchInterval) {
        this.database = database;
        this.logger = logger;
        this.executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
            final Thread thread = new Thread(runnable, threadName);
            thread.setDaemon(true);
            return thread;
        });
        final long interval = batchInterval.toMillis();
        this.executor.scheduleWithFixedDelay(this::flushBatches, interval, interval, TimeUnit.MILLISECONDS);
    }

    /**
     * Runs an update on the writer thread. A failure is logged.
     *
     * @param query      the statement
     * @param parameters its parameters
     */
    public void write(@NotNull String query, @NotNull Object... parameters) {
        this.executor.execute(() -> {
            try {
                this.database.executeUpdate(query, parameters);
            } catch (final SQLException e) {
                this.logger.log(Level.SEVERE, "Failed to write to the database: " + query, e);
            }
        });
    }

    /**
     * Adds a row to be written with the next batch of its statement.
     *
     * @param query      the statement
     * @param parameters its parameters
     */
    public void batch(@NotNull String query, @NotNull Object... parameters) {
        synchronized (this.batches) {
            this.batches.computeIfAbsent(query, key -> new ArrayList<>()).add(parameters);
        }
    }

    /**
     * Runs a read on the writer thread.
     *
     * @param read what to read
     * @param <T>  the result type
     * @return the result, or a future failed with the {@link SQLException}
     */
    public <T> @NotNull CompletableFuture<T> read(@NotNull Read<T> read) {
        final CompletableFuture<T> result = new CompletableFuture<>();
        this.executor.execute(() -> {
            try {
                result.complete(read.run(this.database));
            } catch (final SQLException | RuntimeException e) {
                result.completeExceptionally(e);
            }
        });
        return result;
    }

    /**
     * Writes what is still waiting and stops the thread. Blocks until that is done or the timeout
     * passes. The database stays open.
     *
     * @param timeout how long to wait
     */
    public void close(@NotNull Duration timeout) {
        this.executor.execute(this::flushBatches);
        this.executor.shutdown();
        try {
            if (!this.executor.awaitTermination(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
                this.logger.warning("The database was not fully written in " + timeout.toSeconds() + " seconds");
            }
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void flushBatches() {
        final Map<String, List<Object[]>> pending;
        synchronized (this.batches) {
            if (this.batches.isEmpty()) return;
            pending = new LinkedHashMap<>(this.batches);
            this.batches.clear();
        }

        for (final Map.Entry<String, List<Object[]>> batch : pending.entrySet()) {
            try {
                this.database.executeBatch(batch.getKey(), batch.getValue());
            } catch (final SQLException e) {
                this.logger.log(Level.SEVERE, "Failed to write " + batch.getValue().size() + " rows: " + batch.getKey(), e);
            }
        }
    }

    /**
     * A read that runs on the writer thread.
     *
     * @param <T> the result type
     */
    @FunctionalInterface
    public interface Read<T> {

        /**
         * Reads from the database.
         *
         * @param database the database
         * @return the result
         * @throws SQLException if the read fails
         */
        @UnknownNullability T run(@NotNull Database database) throws SQLException;
    }
}
