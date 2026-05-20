package net.reanstudios.database;

import com.zaxxer.hikari.HikariDataSource;
import org.jetbrains.annotations.NotNull;

import java.sql.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class DatabaseProvider {

    protected static final Logger LOGGER = Logger.getLogger(DatabaseProvider.class.getName());

    protected HikariDataSource dataSource;
    protected final ExecutorService executor;

    protected DatabaseProvider() {
        this.executor = Executors.newFixedThreadPool(Math.max(2, Runtime.getRuntime().availableProcessors() / 2),
                runnable -> {
                    final Thread thread = new Thread(runnable, "ReanAPI-DB");
                    thread.setDaemon(true);
                    return thread;
                });
    }

    public abstract void connect();

    public void disconnect() {
        executor.shutdown();
        if (dataSource != null && !dataSource.isClosed()) dataSource.close();
    }

    public boolean isConnected() {
        return dataSource != null && !dataSource.isClosed();
    }

    public @NotNull Connection connection() throws SQLException {
        if (dataSource == null) throw new IllegalStateException("Database not connected");
        return dataSource.getConnection();
    }

    public @NotNull CompletableFuture<Integer> update(final @NotNull String sql, final @NotNull Object... params) {
        return CompletableFuture.supplyAsync(() -> {
            try (final Connection con = connection();
                 final PreparedStatement stmt = prepare(con, sql, params)) {
                return stmt.executeUpdate();
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Update failed: " + sql, e);
                throw new RuntimeException(e);
            }
        }, executor);
    }

    public @NotNull CompletableFuture<Void> query(final @NotNull String sql, final @NotNull Consumer<ResultSet> consumer, final @NotNull Object... params) {
        return CompletableFuture.runAsync(() -> {
            try (final Connection con = connection();
                 final PreparedStatement stmt = prepare(con, sql, params);
                 final ResultSet rs = stmt.executeQuery()) {
                consumer.accept(rs);
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Query failed: " + sql, e);
                throw new RuntimeException(e);
            }
        }, executor);
    }

    public <T> @NotNull CompletableFuture<T> queryOne(final @NotNull String sql, final @NotNull Function<ResultSet, T> mapper, final @NotNull Object... params) {
        return CompletableFuture.supplyAsync(() -> {
            try (final Connection con = connection();
                 final PreparedStatement stmt = prepare(con, sql, params);
                 final ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapper.apply(rs) : null;
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "QueryOne failed: " + sql, e);
                throw new RuntimeException(e);
            }
        }, executor);
    }

    public @NotNull CompletableFuture<Void> execute(final @NotNull String ddl) {
        return CompletableFuture.runAsync(() -> {
            try (final Connection con = connection();
                 final Statement stmt = con.createStatement()) {
                stmt.execute(ddl);
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "DDL failed: " + ddl, e);
                throw new RuntimeException(e);
            }
        }, executor);
    }

    private @NotNull PreparedStatement prepare(final @NotNull Connection con, final @NotNull String sql, final @NotNull Object[] params) throws SQLException {
        final PreparedStatement stmt = con.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) stmt.setObject(i + 1, params[i]);
        return stmt;
    }
}
