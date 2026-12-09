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
 * <p>Updates that belong together, such as a new clan and its first member, go into one
 * {@linkplain #transaction(Update...) transaction}: a crash or an error never leaves a part of them
 * in the database.
 *
 * <p>Rows that come often, such as log entries, can be {@linkplain #batch(String, Object...) batched}:
 * they are collected and written together at a fixed interval, after the writes asked for before
 * that moment. A read writes the waiting rows first, so it sees them too.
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
     * @return completes when the update is written, fails with the exception if it is not; a caller
     * that does not need to know may ignore it
     */
    public @NotNull CompletableFuture<Void> write(@NotNull String query, @NotNull Object... parameters) {
        return this.run(query, () -> this.database.executeUpdate(query, parameters));
    }

    /**
     * Runs several updates on the writer thread in one transaction: either all of them are written
     * or, if one fails, none. A failure is logged.
     *
     * @param updates the updates, in the order to run them
     * @return completes when the updates are written, fails with the exception if they are not; a
     * caller that does not need to know may ignore it
     */
    public @NotNull CompletableFuture<Void> transaction(@NotNull Update... updates) {
        return this.run(updates[0].query(), () -> this.database.transaction(connection -> {
            for (final Update update : updates) {
                this.database.executeUpdate(connection, update.query(), update.parameters());
            }
        }));
    }

    private @NotNull CompletableFuture<Void> run(@NotNull String query, @NotNull Write write) {
        final CompletableFuture<Void> result = new CompletableFuture<>();
        this.executor.execute(() -> {
            try {
                write.run();
                result.complete(null);
            } catch (final Throwable th) {
                // An Error too: the executor would keep it to itself, and the caller would wait forever.
                this.logger.log(Level.SEVERE, "Failed to write to the database: " + query, th);
                result.completeExceptionally(th);
            }
        });
        return result;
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
     * Runs a read on the writer thread, after the batched rows that are still waiting.
     *
     * @param read what to read
     * @param <T>  the result type
     * @return the result, or a future failed with what the read threw
     */
    public <T> @NotNull CompletableFuture<T> read(@NotNull Read<T> read) {
        final CompletableFuture<T> result = new CompletableFuture<>();
        this.executor.execute(() -> {
            try {
                this.flushBatches();
                result.complete(read.run(this.database));
            } catch (final Throwable th) {
                result.completeExceptionally(th);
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
            } catch (final Throwable th) {
                // Whatever was thrown: let out of here, it would lose the other batches and end the flushing for good.
                this.logger.log(Level.SEVERE, "Failed to write " + batch.getValue().size() + " rows: " + batch.getKey(), th);
            }
        }
    }

    /**
     * One update of a {@linkplain #transaction(Update...) transaction}.
     *
     * @param query      the statement
     * @param parameters its parameters
     */
    public record Update(@NotNull String query, @NotNull Object... parameters) {
    }

    @FunctionalInterface
    private interface Write {

        void run() throws SQLException;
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
