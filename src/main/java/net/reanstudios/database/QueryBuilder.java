package net.reanstudios.database;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;

public final class QueryBuilder {

    private final DatabaseProvider provider;
    private final String table;
    private final List<String> columns = new ArrayList<>();
    private final List<String> conditions = new ArrayList<>();
    private final List<Object> parameters = new ArrayList<>();
    private final List<String> orderBy = new ArrayList<>();
    private final List<String> joins = new ArrayList<>();
    private final LinkedHashMap<String, Object> insertValues = new LinkedHashMap<>();
    private final LinkedHashMap<String, Object> updateValues = new LinkedHashMap<>();

    private @Nullable Integer limit;
    private @Nullable Integer offset;
    private @Nullable String groupBy;

    private QueryBuilder(final @NotNull DatabaseProvider provider, final @NotNull String table) {
        this.provider = provider;
        this.table = table;
    }

    public static @NotNull QueryBuilder from(final @NotNull DatabaseProvider provider, final @NotNull String table) {
        return new QueryBuilder(provider, table);
    }

    public @NotNull QueryBuilder select(final @NotNull String... columns) {
        this.columns.addAll(Arrays.asList(columns));
        return this;
    }

    public @NotNull QueryBuilder where(final @NotNull String condition, final @NotNull Object... params) {
        conditions.add(condition);
        parameters.addAll(Arrays.asList(params));
        return this;
    }

    public @NotNull QueryBuilder whereEquals(final @NotNull String column, final @NotNull Object value) {
        return where(column + " = ?", value);
    }

    public @NotNull QueryBuilder whereIn(final @NotNull String column, final @NotNull Object... values) {
        if (values.length == 0) return this;
        conditions.add(column + " IN (" + placeholders(values.length) + ")");
        parameters.addAll(Arrays.asList(values));
        return this;
    }

    private @NotNull String placeholders(final int count) {
        final StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) sb.append(", ");
            sb.append('?');
        }
        return sb.toString();
    }

    public @NotNull QueryBuilder join(final @NotNull String joinClause) {
        joins.add(joinClause);
        return this;
    }

    public @NotNull QueryBuilder orderBy(final @NotNull String column, final boolean ascending) {
        orderBy.add(column + (ascending ? " ASC" : " DESC"));
        return this;
    }

    public @NotNull QueryBuilder groupBy(final @NotNull String column) {
        this.groupBy = column;
        return this;
    }

    public @NotNull QueryBuilder limit(final int limit) {
        this.limit = limit;
        return this;
    }

    public @NotNull QueryBuilder offset(final int offset) {
        this.offset = offset;
        return this;
    }

    public @NotNull QueryBuilder set(final @NotNull String column, final @NotNull Object value) {
        updateValues.put(column, value);
        return this;
    }

    public @NotNull QueryBuilder value(final @NotNull String column, final @NotNull Object value) {
        insertValues.put(column, value);
        return this;
    }

    public @NotNull String buildSelect() {
        final StringBuilder sb = new StringBuilder("SELECT ");
        sb.append(columns.isEmpty() ? "*" : String.join(", ", columns));
        sb.append(" FROM ").append(table);
        for (final String join : joins) sb.append(' ').append(join);
        if (!conditions.isEmpty()) sb.append(" WHERE ").append(String.join(" AND ", conditions));
        if (groupBy != null) sb.append(" GROUP BY ").append(groupBy);
        if (!orderBy.isEmpty()) sb.append(" ORDER BY ").append(String.join(", ", orderBy));
        if (limit != null) sb.append(" LIMIT ").append(limit);
        if (offset != null) sb.append(" OFFSET ").append(offset);
        return sb.toString();
    }

    public @NotNull String buildInsert() {
        if (insertValues.isEmpty()) throw new IllegalStateException("No values to insert");
        final String cols = String.join(", ", insertValues.keySet());
        return "INSERT INTO " + table + " (" + cols + ") VALUES (" + placeholders(insertValues.size()) + ")";
    }

    public @NotNull String buildUpdate() {
        if (updateValues.isEmpty()) throw new IllegalStateException("No values to update");
        final List<String> assignments = new ArrayList<>();
        for (final String column : updateValues.keySet()) assignments.add(column + " = ?");
        final StringBuilder sb = new StringBuilder("UPDATE ").append(table).append(" SET ").append(String.join(", ", assignments));
        if (!conditions.isEmpty()) sb.append(" WHERE ").append(String.join(" AND ", conditions));
        return sb.toString();
    }

    public @NotNull String buildDelete() {
        final StringBuilder sb = new StringBuilder("DELETE FROM ").append(table);
        if (!conditions.isEmpty()) sb.append(" WHERE ").append(String.join(" AND ", conditions));
        return sb.toString();
    }

    public @NotNull CompletableFuture<Void> queryAsync(final @NotNull Consumer<ResultSet> consumer) {
        return provider.query(buildSelect(), consumer, parameters.toArray());
    }

    public <T> @NotNull CompletableFuture<T> queryOneAsync(final @NotNull Function<ResultSet, T> mapper) {
        return provider.queryOne(buildSelect(), mapper, parameters.toArray());
    }

    public <T> @NotNull CompletableFuture<List<T>> queryListAsync(final @NotNull Function<ResultSet, T> mapper) {
        return CompletableFuture.supplyAsync(() -> {
            final List<T> results = new ArrayList<>();
            provider.query(buildSelect(), rs -> {
                try {
                    while (rs.next()) results.add(mapper.apply(rs));
                } catch (final Exception ex) {
                    throw new RuntimeException(ex);
                }
            }, parameters.toArray()).join();
            return results;
        });
    }

    public @NotNull CompletableFuture<Integer> insertAsync() {
        return provider.update(buildInsert(), insertValues.values().toArray());
    }

    public @NotNull CompletableFuture<Integer> updateAsync() {
        final List<Object> all = new ArrayList<>(updateValues.values());
        all.addAll(parameters);
        return provider.update(buildUpdate(), all.toArray());
    }

    public @NotNull CompletableFuture<Integer> deleteAsync() {
        return provider.update(buildDelete(), parameters.toArray());
    }

    public @NotNull Object[] params() {
        return parameters.toArray();
    }

    public @NotNull Map<String, Object> insertValues() {
        return Map.copyOf(insertValues);
    }
}
