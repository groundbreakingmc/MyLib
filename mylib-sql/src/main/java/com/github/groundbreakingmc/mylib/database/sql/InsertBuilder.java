package com.github.groundbreakingmc.mylib.database.sql;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Type-safe INSERT / UPSERT query builder using the Step Builder Pattern.
 *
 * <p>Dialect matrix:
 * <table>
 *   <caption>SQL syntax per dialect and strategy</caption>
 *   <tr><th>Strategy</th><th>SQLite</th><th>MySQL / MariaDB</th><th>PostgreSQL / H2</th></tr>
 *   <tr><td>{@code orIgnore()}</td>
 *       <td>{@code INSERT OR IGNORE INTO …}</td>
 *       <td>{@code INSERT IGNORE INTO …}</td>
 *       <td>{@code INSERT INTO … ON CONFLICT DO NOTHING}</td></tr>
 *   <tr><td>{@code orReplace()}</td>
 *       <td>{@code INSERT OR REPLACE INTO …}</td>
 *       <td colspan="2">throws {@link UnsupportedOperationException}</td></tr>
 *   <tr><td>{@code upsert(conflictCols, updateCols)}</td>
 *       <td>{@code INSERT OR REPLACE INTO …}</td>
 *       <td>{@code … ON DUPLICATE KEY UPDATE col=VALUES(col)}</td>
 *       <td>{@code … ON CONFLICT (pk) DO UPDATE SET col=EXCLUDED.col}</td></tr>
 * </table>
 */
@SuppressWarnings("unused")
public class InsertBuilder {

    /**
     * Starts an INSERT statement.
     *
     * @param database the database to run it on
     * @param table    the table
     * @return the step that takes the values
     */
    public static @NotNull InsertStep insert(@NotNull Database database, @NotNull String table) {
        return new Builder(database, table);
    }

    // -------------------------------------------------------------------------
    // Step interfaces
    // -------------------------------------------------------------------------

    /**
     * Step 1: Must specify at least one column/value.
     */
    public interface InsertStep {

        /**
         * Sets the value of a column.
         *
         * @param column the column
         * @param value  the value, or {@code null} for SQL {@code NULL}
         * @return the next step
         */
        @NotNull ValueStep value(@NotNull String column, @Nullable Object value);

        /**
         * Sets the values of several columns.
         *
         * @param values the value of each column
         * @return the next step
         */
        @NotNull ValueStep values(@NotNull Map<String, Object> values);
    }

    /**
     * Step 2: Can add more values, pick a conflict strategy, or execute.
     */
    public interface ValueStep extends ExecuteStep {

        /**
         * Sets the value of a column.
         *
         * @param column the column
         * @param value  the value, or {@code null} for SQL {@code NULL}
         * @return this step
         */
        @NotNull ValueStep value(@NotNull String column, @Nullable Object value);

        /**
         * Sets the values of several columns.
         *
         * @param values the value of each column
         * @return this step
         */
        @NotNull ValueStep values(@NotNull Map<String, Object> values);

        /**
         * Skips the row if it breaks a uniqueness constraint.
         *
         * @return the final step
         */
        @NotNull ExecuteStep orIgnore();

        /**
         * Replaces the conflicting row with {@code INSERT OR REPLACE}. Only SQLite supports it.
         *
         * @return the final step
         * @throws UnsupportedOperationException if the database is not SQLite
         */
        @NotNull ExecuteStep orReplace();

        /**
         * Inserts the row, or updates the given columns of the row it conflicts with.
         *
         * <ul>
         *   <li><b>MySQL / MariaDB</b>: {@code ON DUPLICATE KEY UPDATE col=VALUES(col), …};
         *       {@code conflictTarget} is ignored.</li>
         *   <li><b>SQLite</b>: {@code INSERT OR REPLACE INTO …}; {@code conflictTarget} and
         *       {@code updateColumns} are ignored.</li>
         *   <li><b>PostgreSQL / H2</b>: {@code ON CONFLICT (conflictTarget) DO UPDATE SET col=EXCLUDED.col, …}</li>
         * </ul>
         *
         * @param conflictTarget the primary key or unique columns; required for PostgreSQL and H2
         * @param updateColumns  the columns to overwrite when the row already exists
         * @return the final step
         */
        @NotNull ExecuteStep upsert(@NotNull String[] conflictTarget, @NotNull String... updateColumns);
    }

    /**
     * Final step: execute immediately or prepare for reuse.
     */
    public interface ExecuteStep {

        /**
         * Runs the statement.
         *
         * @return the number of affected rows
         * @throws SQLException          if the statement fails
         * @throws IllegalStateException if an upsert has no {@code conflictTarget} where one is required
         */
        int execute() throws SQLException;

        /**
         * Builds the SQL without running it.
         *
         * @return the SQL, with {@code ?} for the values
         * @throws IllegalStateException if an upsert has no {@code conflictTarget} where one is required
         */
        @NotNull String buildQuery();

        /**
         * Returns the values in the order of the columns.
         *
         * @return a new array of the values
         */
        @NotNull Object[] getValues();

        /**
         * Prepares the statement to run many times with different values.
         *
         * @return the prepared statement
         */
        @NotNull InsertQuery prepare();
    }

    // -------------------------------------------------------------------------
    // Internal builder
    // -------------------------------------------------------------------------

    private static class Builder implements InsertStep, ValueStep {

        private final Database database;
        private final String table;
        private final Map<String, Object> valueMap = new LinkedHashMap<>();

        private ConflictStrategy strategy = ConflictStrategy.NONE;
        /**
         * PostgreSQL / H2 conflict target (PK columns).
         */
        private String[] conflictTarget = new String[0];
        /**
         * Columns to overwrite on conflict (UPSERT).
         */
        private String[] updateColumns = new String[0];

        private Builder(@NotNull Database database, @NotNull String table) {
            this.database = database;
            this.table = table;
        }

        // -- Value accumulation ------------------------------------------------

        @Override
        public ValueStep value(@NotNull String column, @Nullable Object value) {
            this.valueMap.put(column, value);
            return this;
        }

        @Override
        public ValueStep values(@NotNull Map<String, Object> values) {
            this.valueMap.putAll(values);
            return this;
        }

        // -- Conflict strategies -----------------------------------------------

        @Override
        public ExecuteStep orIgnore() {
            this.strategy = ConflictStrategy.IGNORE;
            return this;
        }

        @Override
        public ExecuteStep orReplace() {
            if (this.database.type() != DatabaseType.SQLITE) {
                throw new UnsupportedOperationException(
                        "INSERT OR REPLACE is SQLite-specific. Current dialect: "
                                + this.database.type() + ". Use upsert() instead.");
            }
            this.strategy = ConflictStrategy.REPLACE;
            return this;
        }

        @Override
        public ExecuteStep upsert(@NotNull String[] conflictTarget, @NotNull String... updateColumns) {
            this.strategy = ConflictStrategy.UPSERT;
            this.conflictTarget = conflictTarget;
            this.updateColumns = updateColumns;
            return this;
        }

        // -- Query building ----------------------------------------------------

        @Override
        public String buildQuery() {
            final DatabaseType dialect = this.database.type();

            final List<String> columns = new ArrayList<>(this.valueMap.keySet());
            final String columnList = String.join(", ", columns);
            final String placeholders = "?, ".repeat(columns.size());
            final String valClause = "(" + placeholders.substring(0, placeholders.length() - 2) + ")";

            return switch (this.strategy) {
                case NONE -> dialect.insertPrefix()
                        + this.table + " (" + columnList + ") VALUES " + valClause;

                case IGNORE -> dialect.insertIgnorePrefix()
                        + this.table + " (" + columnList + ") VALUES " + valClause
                        + dialect.insertIgnoreSuffix();

                case REPLACE -> dialect.insertOrReplacePrefix()  // SQLite-only guard already checked
                        + this.table + " (" + columnList + ") VALUES " + valClause;

                case UPSERT -> buildUpsertQuery(dialect, columnList, valClause);
            };
        }

        private String buildUpsertQuery(DatabaseType dialect, String columnList, String valClause) {
            return switch (dialect) {
                // SQLite replaces the whole row on conflict — simplest and fully correct
                // for tables without auto-increment PKs in the update set.
                case SQLITE -> "INSERT OR REPLACE INTO " + this.table + " (" + columnList + ") VALUES " + valClause;
                case MYSQL, MARIADB -> {
                    final String updates = Arrays.stream(this.updateColumns)
                            .map(col -> col + "=VALUES(" + col + ")")
                            .collect(Collectors.joining(", "));
                    yield "INSERT INTO " + this.table
                            + " (" + columnList + ") VALUES " + valClause
                            + " ON DUPLICATE KEY UPDATE " + updates;
                }
                case POSTGRESQL, H2 -> {
                    if (this.conflictTarget.length == 0) {
                        throw new IllegalStateException(
                                "conflictTarget must not be empty for " + dialect + " UPSERT.");
                    }
                    final String target = String.join(", ", this.conflictTarget);
                    final String updates = Arrays.stream(this.updateColumns)
                            .map(col -> col + "=EXCLUDED." + col)
                            .collect(Collectors.joining(", "));
                    yield "INSERT INTO " + this.table
                            + " (" + columnList + ") VALUES " + valClause
                            + " ON CONFLICT (" + target + ") DO UPDATE SET " + updates;
                }
            };
        }

        @Override
        public int execute() throws SQLException {
            return this.database.executeUpdate(buildQuery(), this.valueMap.values().toArray());
        }

        @Override
        public Object[] getValues() {
            return this.valueMap.values().toArray();
        }

        @Override
        public InsertQuery prepare() {
            return new InsertQuery(this.database, buildQuery(), this.valueMap.size());
        }
    }

    // -------------------------------------------------------------------------
    // Conflict strategy (internal)
    // -------------------------------------------------------------------------

    private enum ConflictStrategy {
        /**
         * Plain INSERT — fail on conflict.
         */
        NONE,

        /**
         * Skip silently on conflict.
         */
        IGNORE,

        /**
         * Replace on conflict (SQLite only).
         */
        REPLACE,

        /**
         * UPSERT — insert or update on conflict.
         * SQLite: ON CONFLICT(...) DO UPDATE
         * MySQL: ON DUPLICATE KEY UPDATE
         */
        UPSERT
    }
}
