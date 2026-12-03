package com.github.groundbreakingmc.mylib.logger.file;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.zip.GZIPOutputStream;

/**
 * Asynchronous file logger with automatic log rotation and archiving.
 * <p>
 * All write operations are performed in a background thread via ExecutorService.
 * When a log file exceeds the size limit, it's automatically archived to a gzip file.
 * An existing log file is archived the same way when the logger is created.
 * After the first failed write the logger stops writing.
 */
public class FileLogger implements AutoCloseable {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static volatile @Nullable ExecutorService globalExecutor;

    private final Path logPath;
    private final int maxSize;
    private final ExecutorService executor;

    private volatile boolean failed = false;
    private volatile boolean closed = false;

    // accessed only from executor thread
    private BufferedWriter writer;
    private long currentSize = 0;

    /**
     * Creates a logger that writes to {@code latest.log} in the folder, rotates it at 2 MiB and uses the
     * shared background thread.
     *
     * @param logFolder the folder of the log file and its archives; created if missing
     * @throws IOException if the folder cannot be created, or the existing log cannot be archived or opened
     */
    public FileLogger(@NotNull String logFolder) throws IOException {
        this(logFolder, "latest.log", 2 << 20, globalExecutor());
    }

    /**
     * Creates a logger that writes to the given file, rotates it at 2 MiB and uses the shared background
     * thread.
     *
     * @param logFolder   the folder of the log file and its archives; created if missing
     * @param logFileName the name of the log file in the folder
     * @throws IOException if the folder cannot be created, or the existing log cannot be archived or opened
     */
    public FileLogger(@NotNull String logFolder, @NotNull String logFileName) throws IOException {
        this(logFolder, logFileName, 2 << 20, globalExecutor());
    }

    /**
     * Creates a logger that writes to the given file and uses the shared background thread.
     *
     * @param logFolder   the folder of the log file and its archives; created if missing
     * @param logFileName the name of the log file in the folder
     * @param maxSize     the size in bytes after which the file is archived and started anew
     * @throws IOException if the folder cannot be created, or the existing log cannot be archived or opened
     */
    public FileLogger(@NotNull String logFolder, @NotNull String logFileName, int maxSize) throws IOException {
        this(logFolder, logFileName, maxSize, globalExecutor());
    }

    /**
     * Creates a logger that writes to the given file on the given executor.
     * <p>
     * The executor must run the tasks one at a time, for example a single-thread executor, because the
     * file is written without locks. {@link #close()} shuts it down.
     *
     * @param logFolder   the folder of the log file and its archives; created if missing
     * @param logFileName the name of the log file in the folder
     * @param maxSize     the size in bytes after which the file is archived and started anew
     * @param executor    the executor that writes the file
     * @throws IOException if the folder cannot be created, or the existing log cannot be archived or opened
     */
    public FileLogger(@NotNull String logFolder, @NotNull String logFileName, int maxSize, @NotNull ExecutorService executor) throws IOException {
        this.logPath = Path.of(logFolder, logFileName);
        this.maxSize = maxSize;
        this.executor = executor;

        Files.createDirectories(this.logPath.getParent());
        this.archiveIfExists();
        this.writer = Files.newBufferedWriter(this.logPath, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    /**
     * Writes an entry with the current time to the file in the background. Does nothing after the logger
     * is closed or a write failed.
     *
     * @param logEntry supplies the entry text; called on the background thread
     */
    public void log(@NotNull Supplier<String> logEntry) {
        if (this.failed || this.closed) return;
        this.executor.execute(() -> {
            if (this.failed || this.closed) return;

            try {
                final String entry = time() + logEntry.get();
                final int entrySize = entry.getBytes(StandardCharsets.UTF_8).length + System.lineSeparator().length();

                if (this.currentSize + entrySize > this.maxSize) {
                    this.rotateLog();
                }

                this.writer.write(entry);
                this.writer.newLine();
                this.writer.flush();
                this.currentSize += entrySize;
            } catch (final IOException e) {
                // There is nowhere to report the error, so stop writing
                this.failed = true;
            }
        });
    }

    /**
     * Closes the logger and releases resources.
     * <p>
     * If a custom executor was provided, it will be shut down.
     * The global executor is not affected.
     */
    @Override
    public void close() {
        if (this.closed) return;
        this.closed = true;

        this.executor.execute(() -> {
            try {
                this.writer.close();
            } catch (final IOException e) {
                // Ignore
            }
        });

        if (this.executor != globalExecutor) {
            this.executor.shutdown();
            try {
                this.executor.awaitTermination(2, TimeUnit.SECONDS);
            } catch (final InterruptedException e) {
                Thread.currentThread().interrupt();
                this.executor.shutdownNow();
            }
        }
    }

    /**
     * Shuts down the shared background thread used by loggers created without an executor, waiting up to
     * two seconds for queued entries. Loggers created later start a new one.
     */
    public static void shutdownGlobalExecutor() {
        synchronized (FileLogger.class) {
            if (globalExecutor != null) {
                globalExecutor.shutdown();
                try {
                    globalExecutor.awaitTermination(2, TimeUnit.SECONDS);
                } catch (final InterruptedException e) {
                    Thread.currentThread().interrupt();
                    globalExecutor.shutdownNow();
                } finally {
                    globalExecutor = null;
                }
            }
        }
    }

    // ===== Utility Methods =====

    private static ExecutorService globalExecutor() {
        if (globalExecutor == null) {
            synchronized (FileLogger.class) {
                if (globalExecutor == null) {
                    globalExecutor = Executors.newSingleThreadExecutor(r -> {
                        final Thread thread = new Thread(r, "MyLib-FileLogger-Thread");
                        thread.setDaemon(true);
                        return thread;
                    });
                }
            }
        }
        return globalExecutor;
    }


    private static String time() {
        final Calendar cal = Calendar.getInstance();
        final int year = cal.get(Calendar.YEAR);
        final int month = cal.get(Calendar.MONTH) + 1;
        final int day = cal.get(Calendar.DAY_OF_MONTH);
        final int hour = cal.get(Calendar.HOUR_OF_DAY);
        final int minute = cal.get(Calendar.MINUTE);
        final int second = cal.get(Calendar.SECOND);

        return new String(new char[]{
                '[',
                // yyyy
                (char) ('0' + year / 1000), (char) ('0' + (year / 100) % 10), (char) ('0' + (year / 10) % 10), (char) ('0' + year % 10),
                '-',
                (char) ('0' + month / 10), (char) ('0' + month % 10), // MM
                '-',
                (char) ('0' + day / 10), (char) ('0' + day % 10), // dd
                ' ',
                (char) ('0' + hour / 10), (char) ('0' + hour % 10), // hh
                ':',
                (char) ('0' + minute / 10), (char) ('0' + minute % 10), // mm
                ':',
                (char) ('0' + second / 10), (char) ('0' + second % 10), // ss
                ']',
                ' '
        });
    }

    private void archiveIfExists() throws IOException {
        if (!Files.exists(this.logPath) && Files.size(this.logPath) > 0) return;

        final String date = LocalDateTime.now().format(DATE_FORMATTER);
        int index = 1;
        Path archivePath;
        do {
            archivePath = this.logPath.getParent().resolve(date + "-" + index + ".log.gz");
            index++;
        } while (Files.exists(archivePath));

        try (final InputStream in = Files.newInputStream(this.logPath);
             final GZIPOutputStream gzip = new GZIPOutputStream(Files.newOutputStream(archivePath))) {
            in.transferTo(gzip);
        }

        Files.delete(this.logPath);
    }

    // called only from executor thread
    private void rotateLog() throws IOException {
        this.writer.close();
        this.archiveIfExists();
        this.writer = Files.newBufferedWriter(this.logPath, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        this.currentSize = 0;
    }
}
