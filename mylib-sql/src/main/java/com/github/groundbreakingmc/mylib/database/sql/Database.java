package com.github.groundbreakingmc.mylib.database.sql;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnknownNullability;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Advanced database wrapper with HikariCP connection pooling and a fluent query-builder API.
 *
 * <p>Create an instance via the fluent {@link Builder}:
 * <pre>{@code
 * // SQLite — no pooling by default
 * Database db = Database.builder()
 *         .sqlite("/data/app.db")
 *         .build();
 *
 * // MySQL with HikariCP
 * Database db = Database.builder()
 *         .mysql("localhost", "mydb")
 *         .credentials("root", "secret")
 *         .poolSize(4, 16)
 *         .build();
 *
 * // PostgreSQL with custom params
 * Database db = Database.builder()
 *         .postgresql("localhost", "mydb", "?sslmode=require")
 *         .credentials("pg", "secret")
 *         .build();
 * }</pre>
 */
@SuppressWarnings("unused")
public class Database implements AutoCloseable {

    private final ConnectionProvider connectionProvider;
    private final DatabaseType type;

    private Database(@NotNull ConnectionProvider connectionProvider, @NotNull DatabaseType type) {
        this.connectionProvider = connectionProvider;
        this.type = type;
    }

    // -------------------------------------------------------------------------
    // Quick factory helpers
    // -------------------------------------------------------------------------

    /**
     * Starts a builder.
     *
     * @return the builder
     */
    public static @NotNull Builder builder() {
        return new Builder();
    }

    /**
     * Opens an SQLite database without connection pooling.
     *
     * @param filePath the path of the database file
     * @return the database
     * @throws IllegalStateException if the SQLite driver is missing
     */
    public static @NotNull Database sqlite(@NotNull String filePath) {
        return builder().sqlite(filePath).build();
    }

    /**
     * Opens an SQLite database without connection pooling.
     *
     * @param file the database file
     * @return the database
     * @throws IllegalStateException if the SQLite driver is missing
     */
    public static @NotNull Database sqlite(@NotNull File file) {
        return builder().sqlite(file).build();
    }

    /**
     * Connects to MySQL on the default port without connection pooling.
     *
     * @param host     the server host
     * @param database the database name
     * @param username the user
     * @param password the password
     * @return the database
     * @throws IllegalStateException if the MySQL driver is missing
     */
    public static @NotNull Database mysql(@NotNull String host, @NotNull String database,
                                          @NotNull String username, @NotNull String password) {
        return builder().mysql(host, database).credentials(username, password).useSimpleConnection().build();
    }

    /**
     * Connects to PostgreSQL on the default port without connection pooling.
     *
     * @param host     the server host
     * @param database the database name
     * @param username the user
     * @param password the password
     * @return the database
     * @throws IllegalStateException if the PostgreSQL driver is missing
     */
    public static @NotNull Database postgresql(@NotNull String host, @NotNull String database,
                                               @NotNull String username, @NotNull String password) {
        return builder().postgresql(host, database).credentials(username, password).useSimpleConnection().build();
    }

    // -------------------------------------------------------------------------
    // Type accessor
    // -------------------------------------------------------------------------

    /**
     * Returns the type of the database, which decides the SQL dialect of the query builders.
     *
     * @return the type
     */
    public @NotNull DatabaseType type() {
        return this.type;
    }

    // -------------------------------------------------------------------------
    // Core execution
    // -------------------------------------------------------------------------

    /**
     * Runs an INSERT, UPDATE or DELETE statement in its own transaction.
     *
     * @param query  the SQL, with {@code ?} for each parameter
     * @param params the parameters, in the order of the {@code ?}
     * @return the number of affected rows
     * @throws SQLException if the statement fails
     */
    public int executeUpdate(@NotNull String query, @NotNull Object... params) throws SQLException {
        try (final Connection conn = this.connection()) {
            return this.executeUpdate(conn, query, params);
        }
    }

    /**
     * Runs an INSERT, UPDATE or DELETE statement on a connection. On a connection of its own the
     * statement is committed at once. Inside {@link #transaction(TransactionCallback)} it is a part of
     * the transaction: it is committed or rolled back together with the other statements.
     *
     * @param connection the connection
     * @param query      the SQL, with {@code ?} for each parameter
     * @param params     the parameters, in the order of the {@code ?}
     * @return the number of affected rows
     * @throws SQLException if the statement fails
     */
    public int executeUpdate(@NotNull Connection connection, @NotNull String query,
                             @NotNull Object... params) throws SQLException {
        try (final PreparedStatement stmt = connection.prepareStatement(query)) {
            this.setParameters(stmt, params);
            return stmt.executeUpdate();
        }
    }

    /**
     * Runs a statement once for each set of parameters, in one batch and one transaction. This is
     * much faster than calling {@link #executeUpdate} in a loop.
     *
     * @param sql       the SQL, with {@code ?} for each parameter
     * @param paramSets the parameters of each run, each matching the {@code ?} in {@code sql}
     * @return the update count of each run, see {@link Statement#executeBatch()}
     * @throws SQLException if the batch fails; then nothing is written
     */
    public int @NotNull [] executeBatch(@NotNull String sql, @NotNull List<Object[]> paramSets) throws SQLException {
        if (paramSets.isEmpty()) return new int[0];
        try (final Connection conn = this.connection()) {
            conn.setAutoCommit(false);
            try (final PreparedStatement stmt = conn.prepareStatement(sql)) {
                for (final Object[] params : paramSets) {
                    this.setParameters(stmt, params);
                    stmt.addBatch();
                }
                final int[] results = stmt.executeBatch();
                conn.commit();
                return results;
            } catch (final Throwable th) {
                // Whatever was thrown: switching auto-commit back on below writes the rows that are not rolled back.
                conn.rollback();
                throw th;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Query execution
    // -------------------------------------------------------------------------

    /**
     * Runs a query and maps every row.
     *
     * @param query  the SQL, with {@code ?} for each parameter
     * @param mapper turns a row into a value
     * @param params the parameters, in the order of the {@code ?}
     * @param <T>    the value type
     * @return the values, in the order of the rows
     * @throws SQLException if the query fails
     */
    public <T> @NotNull List<T> query(@NotNull String query, @NotNull ResultSetMapper<T> mapper,
                                      @NotNull Object... params) throws SQLException {
        try (final Connection conn = this.connection()) {
            return this.query(conn, query, mapper, params);
        }
    }

    /**
     * Runs a query on a connection and maps every row.
     *
     * @param connection the connection
     * @param query      the SQL, with {@code ?} for each parameter
     * @param mapper     turns a row into a value
     * @param params     the parameters, in the order of the {@code ?}
     * @param <T>        the value type
     * @return the values, in the order of the rows
     * @throws SQLException if the query fails
     */
    public <T> @NotNull List<T> query(@NotNull Connection connection, @NotNull String query,
                                      @NotNull ResultSetMapper<T> mapper, @NotNull Object... params) throws SQLException {
        try (final PreparedStatement stmt = connection.prepareStatement(query)) {
            this.setParameters(stmt, params);
            try (final ResultSet rs = stmt.executeQuery()) {
                final List<T> results = new ArrayList<>();
                while (rs.next()) results.add(mapper.map(rs));
                return results;
            }
        }
    }

    /**
     * Runs a query and maps the first row.
     *
     * @param query  the SQL, with {@code ?} for each parameter
     * @param mapper turns a row into a value
     * @param params the parameters, in the order of the {@code ?}
     * @param <T>    the value type
     * @return the value, or {@code null} if there are no rows
     * @throws SQLException if the query fails
     */
    public <T> @Nullable T queryFirst(@NotNull String query, @NotNull ResultSetMapper<T> mapper,
                                      @NotNull Object... params) throws SQLException {
        try (final Connection conn = this.connection()) {
            return this.queryFirst(conn, query, mapper, params);
        }
    }

    /**
     * Runs a query on a connection and maps the first row.
     *
     * @param connection the connection
     * @param query      the SQL, with {@code ?} for each parameter
     * @param mapper     turns a row into a value
     * @param params     the parameters, in the order of the {@code ?}
     * @param <T>        the value type
     * @return the value, or {@code null} if there are no rows
     * @throws SQLException if the query fails
     */
    public <T> @Nullable T queryFirst(@NotNull Connection connection, @NotNull String query,
                                      @NotNull ResultSetMapper<T> mapper, @NotNull Object... params) throws SQLException {
        try (final PreparedStatement stmt = connection.prepareStatement(query)) {
            this.setParameters(stmt, params);
            try (final ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapper.map(rs) : null;
            }
        }
    }

    /**
     * Checks whether a query returns any row.
     *
     * @param query  the SQL, with {@code ?} for each parameter
     * @param params the parameters, in the order of the {@code ?}
     * @return {@code true} if there is a row
     * @throws SQLException if the query fails
     */
    public boolean exists(@NotNull String query, @NotNull Object... params) throws SQLException {
        try (final Connection conn = this.connection()) {
            return this.exists(conn, query, params);
        }
    }

    /**
     * Checks whether a query on a connection returns any row.
     *
     * @param connection the connection
     * @param query      the SQL, with {@code ?} for each parameter
     * @param params     the parameters, in the order of the {@code ?}
     * @return {@code true} if there is a row
     * @throws SQLException if the query fails
     */
    public boolean exists(@NotNull Connection connection, @NotNull String query,
                          @NotNull Object... params) throws SQLException {
        try (final PreparedStatement stmt = connection.prepareStatement(query)) {
            this.setParameters(stmt, params);
            try (final ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    // -------------------------------------------------------------------------
    // Transactions
    // -------------------------------------------------------------------------

    /**
     * Runs statements in one transaction: either all of them are written or none. If the callback
     * throws, the transaction is rolled back and the exception is thrown on.
     *
     * <p>The callback passes its connection to the methods that take one, such as
     * {@link #executeUpdate(Connection, String, Object...)}. The methods without a connection open
     * their own and stay outside the transaction.
     *
     * @param callback runs the statements on the given connection
     * @throws SQLException if a statement or the commit fails
     */
    public void transaction(@NotNull TransactionCallback callback) throws SQLException {
        try (final Connection conn = connection()) {
            conn.setAutoCommit(false);
            try {
                callback.execute(conn);
                conn.commit();
            } catch (final Throwable th) {
                // An Error too: switching auto-commit back on below writes the statements that are not rolled back.
                conn.rollback();
                throw th;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // -------------------------------------------------------------------------
    // DDL
    // -------------------------------------------------------------------------

    /**
     * Runs CREATE TABLE statements, or any other statements without parameters, one after another.
     *
     * @param queries the statements
     * @throws SQLException if a statement fails
     */
    public void createTables(@NotNull String... queries) throws SQLException {
        try (final Connection conn = connection();
             final Statement stmt = conn.createStatement()) {
            for (final String query : queries) {
                stmt.execute(query);
            }
        }
    }

    /**
     * Takes a connection, from the pool if pooling is on. The caller closes it.
     *
     * @return the connection
     * @throws SQLException if no connection can be made
     */
    public @NotNull Connection connection() throws SQLException {
        return this.connectionProvider.connection();
    }

    // -------------------------------------------------------------------------
    // Query builder entry points
    // -------------------------------------------------------------------------

    /**
     * Starts a SELECT query.
     *
     * @param columns the columns to select; none selects {@code *}
     * @return the step that takes the table
     */
    public @NotNull SelectBuilder.SelectStep select(@NotNull String... columns) {
        return SelectBuilder.select(this, columns);
    }

    /**
     * Starts an INSERT statement.
     *
     * @param table the table
     * @return the step that takes the values
     */
    public @NotNull InsertBuilder.InsertStep insert(@NotNull String table) {
        return InsertBuilder.insert(this, table);
    }

    /**
     * Starts an UPDATE statement.
     *
     * @param table the table
     * @return the step that takes the new values
     */
    public @NotNull UpdateBuilder.UpdateStep update(@NotNull String table) {
        return UpdateBuilder.update(this, table);
    }

    /**
     * Starts a DELETE statement.
     *
     * @param table the table
     * @return the step that takes the conditions
     */
    public @NotNull DeleteBuilder.DeleteStep delete(@NotNull String table) {
        return DeleteBuilder.delete(this, table);
    }

    @Override
    public void close() {
        this.connectionProvider.close();
    }

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    private void setParameters(@NotNull PreparedStatement stmt, @NotNull Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
    }

    // -------------------------------------------------------------------------
    // Functional interfaces
    // -------------------------------------------------------------------------

    /**
     * Maps a single {@link ResultSet} row to an object of type {@code T}.
     */
    @FunctionalInterface
    public interface ResultSetMapper<T> {

        /**
         * Maps the current row.
         *
         * @param rs the result set, at the row to map
         * @return the value
         * @throws SQLException if a column cannot be read
         */
        @UnknownNullability T map(@NotNull ResultSet rs) throws SQLException;
    }

    /**
     * Callback used inside {@link #transaction(TransactionCallback)}.
     */
    @FunctionalInterface
    public interface TransactionCallback {

        /**
         * Runs statements on the connection of the transaction.
         *
         * @param connection the connection; do not close it or change its auto-commit
         * @throws SQLException if a statement fails
         */
        void execute(@NotNull Connection connection) throws SQLException;
    }

    // -------------------------------------------------------------------------
    // Builder
    // -------------------------------------------------------------------------

    /**
     * Fluent builder for {@link Database}.
     *
     * <p>Use one of the {@code sqlite()}, {@code mysql()}, {@code mariadb()},
     * {@code postgresql()}, {@code h2Memory()}, or {@code h2File()} methods to
     * set the JDBC URL and database type in a single call instead of assembling
     * the URL manually via {@link DatabaseUtils}.
     */
    public static class Builder {

        private String jdbcUrl;
        private String username;
        private String password;
        private DatabaseType databaseType = DatabaseType.MYSQL;
        private boolean usePooling = true;
        private int minIdle = 4;
        private int maxPoolSize = 16;
        private long connectionTimeout = 10_000L;
        private long idleTimeout = 600_000L;
        private long maxLifetime = 1_800_000L;

        private Builder() {
        }

        // -- Raw URL (kept for power-users / custom JDBC drivers) --------------

        /**
         * Sets the JDBC URL. Call {@link #type(DatabaseType)} too, so that the query builders use the
         * right SQL dialect.
         *
         * @param jdbcUrl the JDBC URL
         * @return this builder
         */
        public @NotNull Builder jdbcUrl(@NotNull String jdbcUrl) {
            this.jdbcUrl = jdbcUrl;
            return this;
        }

        /**
         * Sets the type of the database. Needed only with {@link #jdbcUrl(String)}; the other methods set
         * it themselves.
         *
         * @param type the type
         * @return this builder
         */
        public @NotNull Builder type(@NotNull DatabaseType type) {
            this.databaseType = type;
            return this;
        }

        // -- Convenience URL builders ------------------------------------------

        /**
         * Uses an SQLite file, without connection pooling.
         *
         * @param filePath the path of the database file
         * @return this builder
         */
        public @NotNull Builder sqlite(@NotNull String filePath) {
            this.jdbcUrl = "jdbc:sqlite:" + filePath;
            this.databaseType = DatabaseType.SQLITE;
            this.usePooling = false;
            return this;
        }

        /**
         * Uses an SQLite file, without connection pooling.
         *
         * @param file the database file
         * @return this builder
         */
        public @NotNull Builder sqlite(@NotNull File file) {
            return this.sqlite(file.getAbsolutePath());
        }

        /**
         * Uses MySQL on the default port, 3306.
         *
         * @param host     the server host
         * @param database the database name
         * @return this builder
         */
        public @NotNull Builder mysql(@NotNull String host, @NotNull String database) {
            return this.mysql(host, 3306, database, null);
        }

        /**
         * Uses MySQL.
         *
         * @param host     the server host
         * @param port     the server port
         * @param database the database name
         * @return this builder
         */
        public @NotNull Builder mysql(@NotNull String host, int port, @NotNull String database) {
            return this.mysql(host, port, database, null);
        }

        /**
         * Uses MySQL on the default port, 3306, with connection parameters.
         *
         * @param host     the server host
         * @param database the database name
         * @param params   the connection parameters, such as {@code ?useSSL=false}; the {@code ?} may be omitted
         * @return this builder
         */
        public @NotNull Builder mysql(@NotNull String host, @NotNull String database, @Nullable String params) {
            return this.mysql(host, 3306, database, params);
        }

        /**
         * Uses MySQL with connection parameters.
         *
         * @param host     the server host
         * @param port     the server port
         * @param database the database name
         * @param params   the connection parameters, such as {@code ?useSSL=false}; the {@code ?} may be omitted
         * @return this builder
         */
        public @NotNull Builder mysql(@NotNull String host, int port,
                                      @NotNull String database, @Nullable String params) {
            this.jdbcUrl = buildNetworkUrl("jdbc:mysql", host, port, database, params);
            this.databaseType = DatabaseType.MYSQL;
            return this;
        }

        /**
         * Uses MariaDB on the default port, 3306.
         *
         * @param host     the server host
         * @param database the database name
         * @return this builder
         */
        public @NotNull Builder mariadb(@NotNull String host, @NotNull String database) {
            return this.mariadb(host, 3306, database, null);
        }

        /**
         * Uses MariaDB.
         *
         * @param host     the server host
         * @param port     the server port
         * @param database the database name
         * @return this builder
         */
        public @NotNull Builder mariadb(@NotNull String host, int port, @NotNull String database) {
            return this.mariadb(host, port, database, null);
        }

        /**
         * Uses MariaDB on the default port, 3306, with connection parameters.
         *
         * @param host     the server host
         * @param database the database name
         * @param params   the connection parameters; the leading {@code ?} may be omitted
         * @return this builder
         */
        public @NotNull Builder mariadb(@NotNull String host, @NotNull String database, @Nullable String params) {
            return this.mariadb(host, 3306, database, params);
        }

        /**
         * Uses MariaDB with connection parameters.
         *
         * @param host     the server host
         * @param port     the server port
         * @param database the database name
         * @param params   the connection parameters; the leading {@code ?} may be omitted
         * @return this builder
         */
        public @NotNull Builder mariadb(@NotNull String host, int port,
                                        @NotNull String database, @Nullable String params) {
            this.jdbcUrl = buildNetworkUrl("jdbc:mariadb", host, port, database, params);
            this.databaseType = DatabaseType.MARIADB;
            return this;
        }

        /**
         * Uses PostgreSQL on the default port, 5432.
         *
         * @param host     the server host
         * @param database the database name
         * @return this builder
         */
        public @NotNull Builder postgresql(@NotNull String host, @NotNull String database) {
            return this.postgresql(host, 5432, database, null);
        }

        /**
         * Uses PostgreSQL.
         *
         * @param host     the server host
         * @param port     the server port
         * @param database the database name
         * @return this builder
         */
        public @NotNull Builder postgresql(@NotNull String host, int port, @NotNull String database) {
            return this.postgresql(host, port, database, null);
        }

        /**
         * Uses PostgreSQL on the default port, 5432, with connection parameters.
         *
         * @param host     the server host
         * @param database the database name
         * @param params   the connection parameters, such as {@code ?sslmode=require}; the {@code ?} may be omitted
         * @return this builder
         */
        public @NotNull Builder postgresql(@NotNull String host, @NotNull String database, @Nullable String params) {
            return this.postgresql(host, 5432, database, params);
        }

        /**
         * Uses PostgreSQL with connection parameters.
         *
         * @param host     the server host
         * @param port     the server port
         * @param database the database name
         * @param params   the connection parameters, such as {@code ?sslmode=require}; the {@code ?} may be omitted
         * @return this builder
         */
        public @NotNull Builder postgresql(@NotNull String host, int port,
                                           @NotNull String database, @Nullable String params) {
            this.jdbcUrl = buildNetworkUrl("jdbc:postgresql", host, port, database, params);
            this.databaseType = DatabaseType.POSTGRESQL;
            return this;
        }

        /**
         * Uses an H2 database in memory, without connection pooling.
         *
         * @param databaseName the name of the database
         * @return this builder
         */
        public @NotNull Builder h2Memory(@NotNull String databaseName) {
            this.jdbcUrl = "jdbc:h2:mem:" + databaseName;
            this.databaseType = DatabaseType.H2;
            this.usePooling = false;
            return this;
        }

        /**
         * Uses an H2 database file.
         *
         * @param filePath the path of the database file
         * @return this builder
         */
        public @NotNull Builder h2File(@NotNull String filePath) {
            this.jdbcUrl = "jdbc:h2:file:" + filePath;
            this.databaseType = DatabaseType.H2;
            return this;
        }

        // -- Credentials -------------------------------------------------------

        /**
         * Sets the user and the password.
         *
         * @param username the user, or {@code null} for none
         * @param password the password, or {@code null} for none
         * @return this builder
         */
        public @NotNull Builder credentials(@Nullable String username, @Nullable String password) {
            this.username = username;
            this.password = password;
            return this;
        }

        // -- Pool settings -----------------------------------------------------

        /**
         * Sets the size of the connection pool. The defaults are 4 and 16.
         *
         * @param min the number of idle connections the pool keeps
         * @param max the most connections the pool opens
         * @return this builder
         */
        public @NotNull Builder poolSize(int min, int max) {
            this.minIdle = min;
            this.maxPoolSize = max;
            return this;
        }

        /**
         * Sets how long to wait for a connection from the pool. The default is 10 seconds.
         *
         * @param millis the time in milliseconds
         * @return this builder
         */
        public @NotNull Builder connectionTimeout(long millis) {
            this.connectionTimeout = millis;
            return this;
        }

        /**
         * Sets how long a connection may stay idle in the pool before it is closed. The default is
         * 10 minutes.
         *
         * @param millis the time in milliseconds
         * @return this builder
         */
        public @NotNull Builder idleTimeout(long millis) {
            this.idleTimeout = millis;
            return this;
        }

        /**
         * Sets the longest life of a connection in the pool. The default is 30 minutes.
         *
         * @param millis the time in milliseconds
         * @return this builder
         */
        public @NotNull Builder maxLifetime(long millis) {
            this.maxLifetime = millis;
            return this;
        }

        /**
         * Turns connection pooling off: every {@link Database#connection()} opens a new connection straight
         * from the driver of the database type.
         *
         * @return this builder
         */
        public @NotNull Builder useSimpleConnection() {
            this.usePooling = false;
            return this;
        }

        /**
         * Turns HikariCP connection pooling on. It is on by default, except for SQLite and H2 in memory.
         *
         * @return this builder
         */
        public @NotNull Builder usePooling() {
            this.usePooling = true;
            return this;
        }

        // -- Build -------------------------------------------------------------

        /**
         * Creates the database.
         *
         * @return the database
         * @throws IllegalStateException if no URL is set or the driver of the database type is missing
         * @throws RuntimeException      if HikariCP cannot start the pool
         */
        public @NotNull Database build() {
            if (this.jdbcUrl == null || this.jdbcUrl.isEmpty()) {
                throw new IllegalStateException(
                        "JDBC URL must be specified — use sqlite(), mysql(), postgresql(), etc.");
            }
            final Driver driver = this.jdbcUrl.startsWith(this.databaseType.jdbcScheme() + ":")
                    ? loadDriver(this.databaseType)
                    : null;
            final ConnectionProvider provider = this.usePooling
                    ? HikariConnectionProvider.create(this.jdbcUrl, this.username, this.password,
                    this.minIdle, this.maxPoolSize,
                    this.connectionTimeout, this.idleTimeout, this.maxLifetime)
                    : new SimpleConnectionProvider(driver, this.jdbcUrl, this.username, this.password);
            return new Database(provider, this.databaseType);
        }

        /**
         * Loads the driver of a database type. Loading its class also registers it for HikariCP:
         * {@link java.sql.DriverManager} discovers only the drivers on the server's class path, not
         * those in plugin libraries.
         */
        private static @NotNull Driver loadDriver(@NotNull DatabaseType type) {
            try {
                return (Driver) Class.forName(type.driverClass()).getDeclaredConstructor().newInstance();
            } catch (final ClassNotFoundException e) {
                throw new IllegalStateException("The " + type + " driver is missing: " + type.driverClass(), e);
            } catch (final ReflectiveOperationException | ClassCastException e) {
                throw new IllegalStateException("The " + type + " driver cannot be created: " + type.driverClass(), e);
            }
        }

        private static String buildNetworkUrl(@NotNull String scheme, @NotNull String host, int port,
                                              @NotNull String database, @Nullable String params) {
            final StringBuilder url = new StringBuilder(scheme)
                    .append("://").append(host).append(":").append(port).append("/").append(database);
            if (params != null && !params.isEmpty()) {
                if (!params.startsWith("?")) url.append("?");
                url.append(params);
            }
            return url.toString();
        }
    }

    // -------------------------------------------------------------------------
    // Connection providers
    // -------------------------------------------------------------------------

    private interface ConnectionProvider {

        Connection connection() throws SQLException;

        void close();
    }

    /**
     * Opens a new connection each time, without pooling.
     *
     * <p>The driver of the database type is asked directly. {@link DriverManager} is used only for a URL
     * of another scheme: on its first call it loads every driver on the server's class path, and on Paper
     * that includes MySQL Connector/J, which starts a cleanup thread of its own.
     */
    private record SimpleConnectionProvider(
            @Nullable Driver driver,
            String jdbcUrl,
            String username,
            String password
    ) implements ConnectionProvider {

        @Override
        public Connection connection() throws SQLException {
            if (this.driver == null) {
                return (this.username != null)
                        ? DriverManager.getConnection(this.jdbcUrl, this.username, this.password)
                        : DriverManager.getConnection(this.jdbcUrl);
            }
            final Properties properties = new Properties();
            if (this.username != null) properties.setProperty("user", this.username);
            if (this.password != null) properties.setProperty("password", this.password);
            final Connection connection = this.driver.connect(this.jdbcUrl, properties);
            if (connection == null) {
                throw new SQLException("The driver " + this.driver.getClass().getName()
                        + " does not accept the URL " + this.jdbcUrl);
            }
            return connection;
        }

        @Override
        public void close() {
            // Nothing to close for simple connections
        }
    }

    /**
     * HikariCP connection provider
     */
    private static class HikariConnectionProvider implements ConnectionProvider {

        private final HikariDataSource dataSource;

        private HikariConnectionProvider(HikariDataSource dataSource) {
            this.dataSource = dataSource;
        }

        static ConnectionProvider create(String jdbcUrl, String username, String password,
                                         int minIdle, int maxPoolSize, long connectionTimeout,
                                         long idleTimeout, long maxLifetime) {
            try {
                final HikariConfig config = new HikariConfig();
                config.setJdbcUrl(jdbcUrl);
                if (username != null) config.setUsername(username);
                if (password != null) config.setPassword(password);
                config.setMinimumIdle(minIdle);
                config.setMaximumPoolSize(maxPoolSize);
                config.setConnectionTimeout(connectionTimeout);
                config.setIdleTimeout(idleTimeout);
                config.setMaxLifetime(maxLifetime);
                return new HikariConnectionProvider(new HikariDataSource(config));
            } catch (final Throwable th) {
                throw new RuntimeException("Failed to initialise HikariCP. " +
                        "Make sure it is on the runtime classpath.", th);
            }
        }

        @Override
        public Connection connection() throws SQLException {
            return this.dataSource.getConnection();
        }

        @Override
        public void close() {
            try {
                if (!this.dataSource.isClosed()) this.dataSource.close();
            } catch (final Exception ignored) {
            }
        }
    }
}
