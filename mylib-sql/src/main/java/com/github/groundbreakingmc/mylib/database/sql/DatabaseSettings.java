package com.github.groundbreakingmc.mylib.database.sql;

import com.github.groundbreakingmc.mylib.config.Config;
import com.github.groundbreakingmc.mylib.config.exception.ConfigException;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.List;
import java.util.regex.Pattern;

/**
 * The database section of a plugin's config, with the keys {@code type}, {@code file},
 * {@code host}, {@code port}, {@code database}, {@code username}, {@code password} and
 * {@code table-prefix}. Needs mylib-config.
 *
 * @param type        the database
 * @param file        the SQLite file
 * @param host        the server of a network database
 * @param port        its port, or {@code 0} for the database's default
 * @param database    the database name on that server
 * @param username    the login
 * @param password    the password
 * @param tablePrefix prepended to every table name
 */
public record DatabaseSettings(@NotNull DatabaseType type, @NotNull File file, @NotNull String host, int port,
                               @NotNull String database, @NotNull String username, @NotNull String password,
                               @NotNull String tablePrefix) {

    private static final List<String> TYPES = List.of("sqlite", "mysql", "mariadb", "postgresql");
    private static final Pattern TABLE_PREFIX = Pattern.compile("[A-Za-z0-9_]*");

    /**
     * Reads the settings.
     *
     * @param section            the database section
     * @param dataFolder         the plugin folder, where the SQLite file is
     * @param defaultDatabase    the database name if none is set
     * @param defaultTablePrefix the table prefix if none is set
     * @return the settings
     * @throws ConfigException if a value cannot be used
     */
    public static @NotNull DatabaseSettings read(@NotNull Config section, @NotNull File dataFolder,
                                                 @NotNull String defaultDatabase, @NotNull String defaultTablePrefix) {
        final DatabaseType type = switch (section.choiceOr("type", "sqlite", TYPES)) {
            case "mysql" -> DatabaseType.MYSQL;
            case "mariadb" -> DatabaseType.MARIADB;
            case "postgresql" -> DatabaseType.POSTGRESQL;
            default -> DatabaseType.SQLITE;
        };

        final String tablePrefix = section.strOr("table-prefix", defaultTablePrefix);
        // Table names cannot be passed as SQL parameters, so the prefix goes into the queries as text.
        if (!TABLE_PREFIX.matcher(tablePrefix).matches()) {
            throw section.error("table-prefix", "may contain only letters, digits and _");
        }

        return new DatabaseSettings(
                type,
                new File(dataFolder, section.strOr("file", "data.db")),
                section.strOr("host", "localhost"),
                section.intBetween("port", 0, 0, 65535),
                section.strOr("database", defaultDatabase),
                section.strOr("username", "root"),
                section.strOr("password", ""),
                tablePrefix
        );
    }

    /**
     * Starts a database builder for these settings; the pool can be tuned before
     * {@link Database.Builder#build()}.
     *
     * @return the builder
     */
    public @NotNull Database.Builder builder() {
        final Database.Builder builder = Database.builder();
        final int port = this.port > 0 ? this.port : this.type.defaultPort();
        return switch (this.type) {
            case SQLITE -> builder.sqlite(this.file);
            case MYSQL -> builder.mysql(this.host, port, this.database).credentials(this.username, this.password);
            case MARIADB -> builder.mariadb(this.host, port, this.database).credentials(this.username, this.password);
            case POSTGRESQL -> builder.postgresql(this.host, port, this.database).credentials(this.username, this.password);
            case H2 -> throw new IllegalStateException("H2 is not read from settings");
        };
    }
}
