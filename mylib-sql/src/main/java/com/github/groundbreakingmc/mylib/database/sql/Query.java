package com.github.groundbreakingmc.mylib.database.sql;

import org.jetbrains.annotations.NotNull;

/**
 * Represents a prepared SQL query that can be executed multiple times
 */
@SuppressWarnings("unused")
public sealed interface Query permits SelectQuery, InsertQuery, UpdateQuery, DeleteQuery {

    /**
     * Get the SQL string for this query
     *
     * @return the SQL
     */
    @NotNull String sql();

    /**
     * Get the number of expected parameters
     *
     * @return the number of {@code ?} in the query
     */
    int parameterCount();


    /**
     * Checks that the number of parameters matches.
     *
     * @param expected the number of {@code ?} in the query
     * @param params   the parameters
     * @throws IllegalArgumentException if the numbers differ
     */
    static void validateParameters(int expected, @NotNull Object[] params) {
        if (params.length != expected) {
            throw new IllegalArgumentException(
                    "Expected " + expected + " parameters but got " + params.length
            );
        }
    }
}
