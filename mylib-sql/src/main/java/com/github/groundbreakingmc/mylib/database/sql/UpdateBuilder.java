package com.github.groundbreakingmc.mylib.database.sql;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.sql.SQLException;
import java.util.*;

/**
 * Type-safe UPDATE query builder using Step Builder Pattern.
 * Ensures at least one SET value is provided before WHERE clause or execution.
 */
@SuppressWarnings("unused")
public class UpdateBuilder {

    /**
     * Starts an UPDATE statement.
     *
     * @param database the database to run it on
     * @param table    the table
     * @return the step that takes the new values
     */
    public static @NotNull UpdateStep update(@NotNull Database database, @NotNull String table) {
        return new Builder(database, table);
    }

    /**
     * Step 1: Must specify at least one SET value
     */
    public interface UpdateStep {
        /**
         * Sets a column.
         *
         * @param column the column
         * @param value  the new value, or {@code null} for SQL {@code NULL}
         * @return the next step
         */
        @NotNull SetStep set(@NotNull String column, @Nullable Object value);

        /**
         * Sets several columns.
         *
         * @param values the new value of each column
         * @return the next step
         */
        @NotNull SetStep set(@NotNull Map<String, Object> values);
    }

    /**
     * Step 2: After first SET, can add more values or add WHERE clause
     */
    public interface SetStep extends WhereStep, ExecuteStep {
        /**
         * Sets a column.
         *
         * @param column the column
         * @param value  the new value, or {@code null} for SQL {@code NULL}
         * @return this step
         */
        @NotNull SetStep set(@NotNull String column, @Nullable Object value);

        /**
         * Sets several columns.
         *
         * @param values the new value of each column
         * @return this step
         */
        @NotNull SetStep set(@NotNull Map<String, Object> values);
    }

    /**
     * Step 3: Can add WHERE conditions
     */
    public interface WhereStep extends ExecuteStep {
        /**
         * Adds the first condition. Without conditions the statement updates every row.
         *
         * @param condition the condition, with {@code ?} for each parameter
         * @param params    the parameters, in the order of the {@code ?}
         * @return the step that takes more conditions
         */
        @NotNull ConditionStep where(@NotNull String condition, @NotNull Object... params);
    }

    /**
     * Step 4: After WHERE, can add AND/OR or execute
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
         * @return the number of updated rows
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
         * Returns the parameters of the statement: the new values, then the parameters of the
         * conditions.
         *
         * @return a new array of the parameters
         */
        @NotNull Object[] getParameters();

        /**
         * Prepares the statement to run many times with different parameters.
         *
         * @return the prepared statement
         */
        @NotNull UpdateQuery prepare();
    }

    /**
     * Internal builder implementation
     */
    private static class Builder implements UpdateStep, SetStep, ConditionStep {

        private final Database database;
        private final String table;
        private final Map<String, Object> setValues = new LinkedHashMap<>();
        private final List<String> conditions = new ArrayList<>();
        private final List<Object> conditionParams = new ArrayList<>();

        private Builder(@NotNull Database database, @NotNull String table) {
            this.database = database;
            this.table = table;
        }

        @Override
        public SetStep set(@NotNull String column, @Nullable Object value) {
            this.setValues.put(column, value);
            return this;
        }

        @Override
        public SetStep set(@NotNull Map<String, Object> values) {
            this.setValues.putAll(values);
            return this;
        }

        @Override
        public ConditionStep where(@NotNull String condition, @NotNull Object... params) {
            this.conditions.add(condition);
            this.conditionParams.addAll(Arrays.asList(params));
            return this;
        }

        @Override
        public ConditionStep and(@NotNull String condition, @NotNull Object... params) {
            this.conditions.add(condition);
            this.conditionParams.addAll(Arrays.asList(params));
            return this;
        }

        @Override
        public ConditionStep or(@NotNull String condition, @NotNull Object... params) {
            if (!this.conditions.isEmpty()) {
                final String lastCondition = this.conditions.remove(this.conditions.size() - 1);
                this.conditions.add("(" + lastCondition + " OR " + condition + ")");
                this.conditionParams.addAll(Arrays.asList(params));
            }
            return this;
        }

        @Override
        public String buildQuery() {
            final StringBuilder query = new StringBuilder("UPDATE ").append(this.table).append(" SET ");

            final List<String> setParts = new ArrayList<>();
            for (final String column : this.setValues.keySet()) {
                setParts.add(column + " = ?");
            }
            query.append(String.join(", ", setParts));

            if (!this.conditions.isEmpty()) {
                query.append(" WHERE ").append(String.join(" AND ", this.conditions));
            }

            return query.toString();
        }

        @Override
        public int execute() throws SQLException {
            final List<Object> allParams = new ArrayList<>(this.setValues.values());
            allParams.addAll(this.conditionParams);
            return this.database.executeUpdate(buildQuery(), allParams.toArray());
        }

        @Override
        public Object[] getParameters() {
            final List<Object> allParams = new ArrayList<>(this.setValues.values());
            allParams.addAll(this.conditionParams);
            return allParams.toArray();
        }

        @Override
        public UpdateQuery prepare() {
            final int paramCount = this.setValues.size() + this.conditionParams.size();
            return new UpdateQuery(this.database, buildQuery(), paramCount);
        }
    }
}
