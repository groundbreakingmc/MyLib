package com.github.groundbreakingmc.mylib.database.sql;

import org.jetbrains.annotations.NotNull;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Type-safe DELETE query builder using Step Builder Pattern.
 * Can execute immediately or add WHERE conditions.
 */
@SuppressWarnings("unused")
public class DeleteBuilder {

    /**
     * Starts a DELETE statement.
     *
     * @param database the database to run it on
     * @param table    the table
     * @return the step that takes the conditions
     */
    public static @NotNull DeleteStep delete(@NotNull Database database, @NotNull String table) {
        return new Builder(database, table);
    }

    /**
     * Step 1: Can add WHERE or execute (delete all)
     */
    public interface DeleteStep extends ExecuteStep {
        /**
         * Adds the first condition. Without conditions the statement deletes every row.
         *
         * @param condition the condition, with {@code ?} for each parameter
         * @param params    the parameters, in the order of the {@code ?}
         * @return the step that takes more conditions
         */
        @NotNull ConditionStep where(@NotNull String condition, @NotNull Object... params);
    }

    /**
     * Step 2: After WHERE, can add 'AND/OR' or execute
     */
    public interface ConditionStep extends ExecuteStep {
        /**
         * Adds a condition joined with {@code AND}.
         *
         * @param condition the condition, with {@code ?} for each parameter
         * @param params    the parameters, in the order of the {@code ?}
         * @return this step
         */
        @NotNull ConditionStep and(@NotNull String condition, @NotNull Object... params);

        /**
         * Joins a condition with {@code OR} to the condition added last, in parentheses:
         * {@code a AND (b OR c)}.
         *
         * @param condition the condition, with {@code ?} for each parameter
         * @param params    the parameters, in the order of the {@code ?}
         * @return this step
         */
        @NotNull ConditionStep or(@NotNull String condition, @NotNull Object... params);
    }

    /**
     * Final step: Execute the query or prepare it for reuse
     */
    public interface ExecuteStep {
        /**
         * Runs the statement.
         *
         * @return the number of deleted rows
         * @throws SQLException if the statement fails
         */
        int execute() throws SQLException;

        /**
         * Builds the SQL without running it.
         *
         * @return the SQL, with {@code ?} for the parameters
         */
        @NotNull String buildQuery();

        /**
         * Returns the parameters of the conditions.
         *
         * @return a new array of the parameters
         */
        @NotNull Object[] getParameters();

        /**
         * Prepares the statement to run many times with different parameters.
         *
         * @return the prepared statement
         */
        @NotNull DeleteQuery prepare();
    }

    /**
     * Internal builder implementation
     */
    private static class Builder implements DeleteStep, ConditionStep {

        private final Database database;
        private final String table;
        private final List<String> conditions = new ArrayList<>();
        private final List<Object> parameters = new ArrayList<>();

        private Builder(@NotNull Database database, @NotNull String table) {
            this.database = database;
            this.table = table;
        }

        @Override
        public ConditionStep where(@NotNull String condition, @NotNull Object... params) {
            this.conditions.add(condition);
            this.parameters.addAll(Arrays.asList(params));
            return this;
        }

        @Override
        public ConditionStep and(@NotNull String condition, @NotNull Object... params) {
            this.conditions.add(condition);
            this.parameters.addAll(Arrays.asList(params));
            return this;
        }

        @Override
        public ConditionStep or(@NotNull String condition, @NotNull Object... params) {
            if (!this.conditions.isEmpty()) {
                final String lastCondition = this.conditions.remove(this.conditions.size() - 1);
                this.conditions.add("(" + lastCondition + " OR " + condition + ")");
                this.parameters.addAll(Arrays.asList(params));
            }
            return this;
        }

        @Override
        public String buildQuery() {
            final StringBuilder query = new StringBuilder("DELETE FROM ").append(this.table);

            if (!this.conditions.isEmpty()) {
                query.append(" WHERE ").append(String.join(" AND ", this.conditions));
            }

            return query.toString();
        }

        @Override
        public int execute() throws SQLException {
            return this.database.executeUpdate(buildQuery(), this.parameters.toArray());
        }

        @Override
        public Object[] getParameters() {
            return this.parameters.toArray();
        }

        @Override
        public DeleteQuery prepare() {
            return new DeleteQuery(this.database, buildQuery(), this.parameters.size());
        }
    }
}
