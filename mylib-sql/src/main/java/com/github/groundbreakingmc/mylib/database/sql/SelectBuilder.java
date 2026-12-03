package com.github.groundbreakingmc.mylib.database.sql;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Type-safe SELECT query builder using the Step Builder Pattern.
 *
 * <p>Convenience additions over the basic API:
 * <ul>
 *   <li>{@link WhereStep#whereIn(String, Collection)} / {@link ConditionStep#andIn(String, Collection)}</li>
 *   <li>{@link WhereStep#whereNull(String)} / {@link WhereStep#whereNotNull(String)}</li>
 * </ul>
 */
@SuppressWarnings("unused")
public class SelectBuilder {

    /**
     * Starts a SELECT query.
     *
     * @param database the database to run it on
     * @param columns  the columns to select; none selects {@code *}
     * @return the step that takes the table
     */
    public static @NotNull SelectStep select(@NotNull Database database, @NotNull String... columns) {
        return new Builder(database, columns);
    }

    // -------------------------------------------------------------------------
    // Step interfaces
    // -------------------------------------------------------------------------

    /**
     * Step 1: Must specify FROM clause.
     */
    public interface SelectStep {

        /**
         * Sets the table to select from.
         *
         * @param table the table name
         * @return the next step
         */
        @NotNull FromStep from(@NotNull String table);
    }

    /**
     * Step 2: Optional JOINs, then WHERE / ORDER / LIMIT / execute.
     */
    public interface FromStep extends WhereStep, ExecuteStep {

        /**
         * Adds an {@code INNER JOIN}.
         *
         * @param table     the joined table
         * @param condition the {@code ON} condition
         * @return this step
         */
        @NotNull FromStep innerJoin(@NotNull String table, @NotNull String condition);

        /**
         * Adds a {@code LEFT JOIN}.
         *
         * @param table     the joined table
         * @param condition the {@code ON} condition
         * @return this step
         */
        @NotNull FromStep leftJoin(@NotNull String table, @NotNull String condition);

        /**
         * Adds a {@code RIGHT JOIN}.
         *
         * @param table     the joined table
         * @param condition the {@code ON} condition
         * @return this step
         */
        @NotNull FromStep rightJoin(@NotNull String table, @NotNull String condition);
    }

    /**
     * Step 3: Optional WHERE.
     */
    public interface WhereStep extends GroupByStep {

        /**
         * Adds the first condition.
         *
         * @param condition the condition, with {@code ?} for each parameter
         * @param params    the parameters, in the order of the {@code ?}
         * @return the step that takes more conditions
         */
        @NotNull ConditionStep where(@NotNull String condition, @NotNull Object... params);

        /**
         * Adds the first condition: the column is one of the values. No values match no rows.
         *
         * @param column the column
         * @param values the values
         * @return the step that takes more conditions
         */
        @NotNull ConditionStep whereIn(@NotNull String column, @NotNull Collection<?> values);

        /**
         * Adds the first condition: the column is {@code NULL}.
         *
         * @param column the column
         * @return the step that takes more conditions
         */
        @NotNull ConditionStep whereNull(@NotNull String column);

        /**
         * Adds the first condition: the column is not {@code NULL}.
         *
         * @param column the column
         * @return the step that takes more conditions
         */
        @NotNull ConditionStep whereNotNull(@NotNull String column);
    }

    /**
     * Step 4: After WHERE — additional conditions or continue.
     */
    public interface ConditionStep extends GroupByStep {

        /**
         * Adds a condition joined with {@code AND}.
         *
         * @param condition the condition, with {@code ?} for each parameter
         * @param params    the parameters, in the order of the {@code ?}
         * @return this step
         */
        @NotNull ConditionStep and(@NotNull String condition, @NotNull Object... params);

        /**
         * Adds a condition joined with {@code AND}: the column is one of the values. No values match no rows.
         *
         * @param column the column
         * @param values the values
         * @return this step
         */
        @NotNull ConditionStep andIn(@NotNull String column, @NotNull Collection<?> values);

        /**
         * Adds a condition joined with {@code AND}: the column is {@code NULL}.
         *
         * @param column the column
         * @return this step
         */
        @NotNull ConditionStep andNull(@NotNull String column);

        /**
         * Adds a condition joined with {@code AND}: the column is not {@code NULL}.
         *
         * @param column the column
         * @return this step
         */
        @NotNull ConditionStep andNotNull(@NotNull String column);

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
     * Step 5: Optional GROUP BY.
     */
    public interface GroupByStep extends OrderByStep {

        /**
         * Adds {@code GROUP BY}.
         *
         * @param columns the columns to group by
         * @return the step that takes {@code HAVING}
         */
        @NotNull HavingStep groupBy(@NotNull String... columns);
    }

    /**
     * Step 6: Optional HAVING.
     */
    public interface HavingStep extends OrderByStep {

        /**
         * Adds {@code HAVING}.
         *
         * @param condition the condition on the groups
         * @return the step that takes {@code ORDER BY}
         */
        @NotNull OrderByStep having(@NotNull String condition);
    }

    /**
     * Step 7: Optional ORDER BY.
     */
    public interface OrderByStep extends LimitStep {

        /**
         * Adds {@code ORDER BY} with any expression.
         *
         * @param expression the expression, such as {@code score DESC, name}
         * @return the step that takes {@code LIMIT}
         */
        @NotNull LimitStep orderBy(@NotNull String expression);

        /**
         * Orders by a column, ascending.
         *
         * @param column the column
         * @return the step that takes {@code LIMIT}
         */
        @NotNull LimitStep asc(@NotNull String column);

        /**
         * Orders by a column, descending.
         *
         * @param column the column
         * @return the step that takes {@code LIMIT}
         */
        @NotNull LimitStep desc(@NotNull String column);
    }

    /**
     * Step 8: Optional LIMIT.
     */
    public interface LimitStep extends ExecuteStep {

        /**
         * Adds {@code LIMIT}.
         *
         * @param limit the most rows to return
         * @return the step that takes {@code OFFSET}
         */
        @NotNull OffsetStep limit(int limit);
    }

    /**
     * Step 9: Optional OFFSET.
     */
    public interface OffsetStep extends ExecuteStep {

        /**
         * Adds {@code OFFSET}.
         *
         * @param offset the number of rows to skip
         * @return the final step
         */
        @NotNull ExecuteStep offset(int offset);
    }

    /**
     * Final step: execute or prepare.
     */
    public interface ExecuteStep {

        /**
         * Runs the query and maps every row.
         *
         * @param mapper turns a row into a value
         * @param <T>    the value type
         * @return the values, in the order of the rows
         * @throws SQLException if the query fails
         */
        <T> @NotNull List<T> fetch(@NotNull Database.ResultSetMapper<T> mapper) throws SQLException;

        /**
         * Runs the query and maps the first row.
         *
         * @param mapper turns a row into a value
         * @param <T>    the value type
         * @return the value, or {@code null} if there are no rows
         * @throws SQLException if the query fails
         */
        <T> @Nullable T fetchFirst(@NotNull Database.ResultSetMapper<T> mapper) throws SQLException;

        /**
         * Runs the query and checks whether it returns any row.
         *
         * @return {@code true} if there is a row
         * @throws SQLException if the query fails
         */
        boolean exists() throws SQLException;

        /**
         * Counts the rows that match the table, joins and conditions. Grouping, order, limit and offset
         * are ignored.
         *
         * @return the number of rows
         * @throws SQLException if the query fails
         */
        long count() throws SQLException;

        /**
         * Builds the SQL without running it.
         *
         * @return the SQL, with {@code ?} for the parameters
         */
        @NotNull String buildQuery();

        /**
         * Prepares the query to run many times with different parameters.
         *
         * @return the prepared query
         */
        @NotNull SelectQuery prepare();
    }

    // -------------------------------------------------------------------------
    // Internal builder
    // -------------------------------------------------------------------------

    private static class Builder implements SelectStep, FromStep, ConditionStep,
            HavingStep, OffsetStep {

        private final Database database;
        private final String[] columns;
        private String table;
        private final List<String> joins = new ArrayList<>();
        private final List<String> conditions = new ArrayList<>();
        private final List<Object> parameters = new ArrayList<>();
        private String groupBy;
        private String having;
        private String orderBy;
        private Integer limit;
        private Integer offset;

        private Builder(@NotNull Database database, @NotNull String... columns) {
            this.database = database;
            this.columns = columns.length == 0 ? new String[]{"*"} : columns;
        }

        // -- FROM / JOIN -------------------------------------------------------

        @Override
        public FromStep from(@NotNull String table) {
            this.table = table;
            return this;
        }

        @Override
        public FromStep innerJoin(@NotNull String table, @NotNull String condition) {
            this.joins.add("INNER JOIN " + table + " ON " + condition);
            return this;
        }

        @Override
        public FromStep leftJoin(@NotNull String table, @NotNull String condition) {
            this.joins.add("LEFT JOIN " + table + " ON " + condition);
            return this;
        }

        @Override
        public FromStep rightJoin(@NotNull String table, @NotNull String condition) {
            this.joins.add("RIGHT JOIN " + table + " ON " + condition);
            return this;
        }

        // -- WHERE / AND / OR --------------------------------------------------

        @Override
        public ConditionStep where(@NotNull String condition, @NotNull Object... params) {
            this.conditions.add(condition);
            this.parameters.addAll(Arrays.asList(params));
            return this;
        }

        @Override
        public ConditionStep whereIn(@NotNull String column, @NotNull Collection<?> values) {
            return addIn(column, values);
        }

        @Override
        public ConditionStep whereNull(@NotNull String column) {
            this.conditions.add(column + " IS NULL");
            return this;
        }

        @Override
        public ConditionStep whereNotNull(@NotNull String column) {
            this.conditions.add(column + " IS NOT NULL");
            return this;
        }

        @Override
        public ConditionStep and(@NotNull String condition, @NotNull Object... params) {
            this.conditions.add(condition);
            this.parameters.addAll(Arrays.asList(params));
            return this;
        }

        @Override
        public ConditionStep andIn(@NotNull String column, @NotNull Collection<?> values) {
            return addIn(column, values);
        }

        @Override
        public ConditionStep andNull(@NotNull String column) {
            this.conditions.add(column + " IS NULL");
            return this;
        }

        @Override
        public ConditionStep andNotNull(@NotNull String column) {
            this.conditions.add(column + " IS NOT NULL");
            return this;
        }

        @Override
        public ConditionStep or(@NotNull String condition, @NotNull Object... params) {
            if (!this.conditions.isEmpty()) {
                final String last = this.conditions.remove(this.conditions.size() - 1);
                this.conditions.add("(" + last + " OR " + condition + ")");
            } else {
                this.conditions.add(condition);
            }
            this.parameters.addAll(Arrays.asList(params));
            return this;
        }

        private ConditionStep addIn(@NotNull String column, @NotNull Collection<?> values) {
            if (values.isEmpty()) {
                // IN () is invalid SQL — produce a condition that never matches
                this.conditions.add("1=0");
                return this;
            }
            final String placeholders = "?, ".repeat(values.size());
            this.conditions.add(column + " IN ("
                    + placeholders.substring(0, placeholders.length() - 2) + ")");
            this.parameters.addAll(values);
            return this;
        }

        // -- GROUP BY / HAVING -------------------------------------------------

        @Override
        public HavingStep groupBy(@NotNull String... columns) {
            this.groupBy = String.join(", ", columns);
            return this;
        }

        @Override
        public OrderByStep having(@NotNull String condition) {
            this.having = condition;
            return this;
        }

        // -- ORDER BY ----------------------------------------------------------

        @Override
        public LimitStep orderBy(@NotNull String expression) {
            this.orderBy = expression;
            return this;
        }

        @Override
        public LimitStep asc(@NotNull String column) {
            this.orderBy = column + " ASC";
            return this;
        }

        @Override
        public LimitStep desc(@NotNull String column) {
            this.orderBy = column + " DESC";
            return this;
        }

        // -- LIMIT / OFFSET ----------------------------------------------------

        @Override
        public OffsetStep limit(int limit) {
            this.limit = limit;
            return this;
        }

        @Override
        public ExecuteStep offset(int offset) {
            this.offset = offset;
            return this;
        }

        // -- Build -------------------------------------------------------------

        @Override
        public String buildQuery() {
            final StringBuilder q = new StringBuilder("SELECT ");
            q.append(String.join(", ", this.columns));
            q.append(" FROM ").append(this.table);

            for (final String join : this.joins) {
                q.append(' ').append(join);
            }
            if (!this.conditions.isEmpty()) {
                q.append(" WHERE ").append(String.join(" AND ", this.conditions));
            }
            if (this.groupBy != null) q.append(" GROUP BY ").append(this.groupBy);
            if (this.having != null) q.append(" HAVING ").append(this.having);
            if (this.orderBy != null) q.append(" ORDER BY ").append(this.orderBy);
            if (this.limit != null) q.append(" LIMIT ").append(this.limit);
            if (this.offset != null) q.append(" OFFSET ").append(this.offset);

            return q.toString();
        }

        // -- Execute -----------------------------------------------------------

        @Override
        public <T> List<T> fetch(@NotNull Database.ResultSetMapper<T> mapper) throws SQLException {
            return this.database.query(buildQuery(), mapper, this.parameters.toArray());
        }

        @Override
        public <T> @Nullable T fetchFirst(@NotNull Database.ResultSetMapper<T> mapper) throws SQLException {
            return this.database.queryFirst(buildQuery(), mapper, this.parameters.toArray());
        }

        @Override
        public boolean exists() throws SQLException {
            return this.database.exists(buildQuery(), this.parameters.toArray());
        }

        @Override
        public long count() throws SQLException {
            final Builder counter = new Builder(this.database, "COUNT(*)");
            counter.table = this.table;
            counter.conditions.addAll(this.conditions);
            counter.parameters.addAll(this.parameters);
            counter.joins.addAll(this.joins);
            final Long result = counter.fetchFirst(rs -> rs.getLong(1));
            return result != null ? result : 0L;
        }

        @Override
        public SelectQuery prepare() {
            return new SelectQuery(this.database, buildQuery(), this.parameters.size());
        }
    }
}
