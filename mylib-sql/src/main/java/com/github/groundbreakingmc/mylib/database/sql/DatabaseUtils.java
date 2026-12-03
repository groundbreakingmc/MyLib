package com.github.groundbreakingmc.mylib.database.sql;

import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

/**
 * Utility helpers for database configuration.
 *
 * <p>Exposes {@link MySQLParams} — a fluent builder for MySQL/MariaDB query-string parameters.
 * JDBC URLs are built by {@link Database.Builder}
 * ({@code Database.builder().mysql(…).credentials(…).build()}).
 */
@SuppressWarnings("unused")
@UtilityClass
public final class DatabaseUtils {

    /**
     * Starts building the connection parameters of MySQL or MariaDB.
     *
     * <pre>{@code
     * String params = DatabaseUtils.mysqlParams()
     *         .useSSL(false)
     *         .serverTimezone("UTC")
     *         .autoReconnect(true)
     *         .build();   // → "?useSSL=false&serverTimezone=UTC&autoReconnect=true"
     *
     * Database db = Database.builder()
     *         .mysql("localhost", "mydb", params)
     *         .credentials("root", "secret")
     *         .build();
     * }</pre>
     *
     * @return the builder
     */
    public @NotNull MySQLParams mysqlParams() {
        return new MySQLParams();
    }

    // -------------------------------------------------------------------------

    /**
     * Builds the connection parameters of MySQL or MariaDB, such as {@code ?useSSL=false&autoReconnect=true}.
     */
    public static final class MySQLParams {

        private final StringBuilder params = new StringBuilder();
        private boolean hasParams = false;

        private MySQLParams() {
        }

        /**
         * Sets {@code useSSL}.
         *
         * @param use whether to connect over SSL
         * @return this builder
         */
        public @NotNull MySQLParams useSSL(boolean use) {
            return this.addParam("useSSL=" + use);
        }

        /**
         * Sets {@code serverTimezone}.
         *
         * @param timezone the time zone of the server, such as {@code UTC}
         * @return this builder
         */
        public @NotNull MySQLParams serverTimezone(@NotNull String timezone) {
            return this.addParam("serverTimezone=" + timezone);
        }

        /**
         * Sets {@code autoReconnect}.
         *
         * @param auto whether the driver reconnects after a lost connection
         * @return this builder
         */
        public @NotNull MySQLParams autoReconnect(boolean auto) {
            return this.addParam("autoReconnect=" + auto);
        }

        /**
         * Sets {@code characterEncoding}.
         *
         * @param encoding the encoding, such as {@code UTF-8}
         * @return this builder
         */
        public @NotNull MySQLParams characterEncoding(@NotNull String encoding) {
            return this.addParam("characterEncoding=" + encoding);
        }

        /**
         * Sets {@code allowPublicKeyRetrieval}.
         *
         * @param allow whether the driver may ask the server for its public key
         * @return this builder
         */
        public @NotNull MySQLParams allowPublicKeyRetrieval(boolean allow) {
            return this.addParam("allowPublicKeyRetrieval=" + allow);
        }

        /**
         * Adds any {@code key=value} parameter.
         *
         * @param key   the key
         * @param value the value
         * @return this builder
         */
        public @NotNull MySQLParams param(@NotNull String key, @NotNull String value) {
            return this.addParam(key + "=" + value);
        }

        private MySQLParams addParam(@NotNull String param) {
            this.params.append(this.hasParams ? "&" : "?");
            this.params.append(param);
            this.hasParams = true;
            return this;
        }

        /**
         * Builds the parameters.
         *
         * @return the parameters, starting with {@code ?}, or an empty string if there are none
         */
        public @NotNull String build() {
            return this.params.toString();
        }

        @Override
        public @NotNull String toString() {
            return build();
        }
    }
}
