package net.reanstudios.database;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public abstract class Repository<T, ID> {

    protected final DatabaseProvider provider;
    protected final String table;
    protected final String idColumn;

    protected Repository(final @NotNull DatabaseProvider provider, final @NotNull String table, final @NotNull String idColumn) {
        this.provider = provider;
        this.table = table;
        this.idColumn = idColumn;
    }

    public abstract @NotNull T mapRow(final @NotNull ResultSet rs) throws SQLException;

    public abstract @NotNull String createTableSql();

    public abstract @NotNull CompletableFuture<Integer> save(final @NotNull T entity);

    public void initialize() {
        provider.execute(createTableSql()).join();
    }

    public @NotNull CompletableFuture<@Nullable T> findById(final @NotNull ID id) {
        return provider.queryOne("SELECT * FROM " + table + " WHERE " + idColumn + " = ?", this::safeMap, id);
    }

    public @NotNull CompletableFuture<List<T>> findAll() {
        return CompletableFuture.supplyAsync(() -> {
            final List<T> result = new ArrayList<>();
            provider.query("SELECT * FROM " + table, rs -> {
                try {
                    while (rs.next()) result.add(mapRow(rs));
                } catch (final SQLException ex) {
                    throw new RuntimeException(ex);
                }
            }).join();
            return result;
        });
    }

    public @NotNull CompletableFuture<List<T>> findWhere(final @NotNull String where, final @NotNull Object... params) {
        return CompletableFuture.supplyAsync(() -> {
            final List<T> result = new ArrayList<>();
            provider.query("SELECT * FROM " + table + " WHERE " + where, rs -> {
                try {
                    while (rs.next()) result.add(mapRow(rs));
                } catch (final SQLException ex) {
                    throw new RuntimeException(ex);
                }
            }, params).join();
            return result;
        });
    }

    public @NotNull CompletableFuture<Integer> deleteById(final @NotNull ID id) {
        return provider.update("DELETE FROM " + table + " WHERE " + idColumn + " = ?", id);
    }

    public @NotNull CompletableFuture<Boolean> exists(final @NotNull ID id) {
        return provider.queryOne("SELECT 1 FROM " + table + " WHERE " + idColumn + " = ? LIMIT 1", rs -> true, id)
                .thenApply(found -> found != null && found);
    }

    public @NotNull CompletableFuture<Long> count() {
        return provider.queryOne("SELECT COUNT(*) FROM " + table, rs -> {
            try {
                return rs.getLong(1);
            } catch (final SQLException ex) {
                return 0L;
            }
        }).thenApply(value -> value == null ? 0L : value);
    }

    protected @NotNull QueryBuilder query() {
        return QueryBuilder.from(provider, table);
    }

    private @NotNull T safeMap(final @NotNull ResultSet rs) {
        try {
            return mapRow(rs);
        } catch (final SQLException ex) {
            throw new RuntimeException(ex);
        }
    }
}
