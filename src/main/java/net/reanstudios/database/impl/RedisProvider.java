package net.reanstudios.database.impl;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.logging.Logger;

public final class RedisProvider {

    private static final Logger LOGGER = Logger.getLogger(RedisProvider.class.getName());

    private final String host;
    private final int port;
    private final @Nullable String password;
    private final int database;
    private final ExecutorService executor;

    private @Nullable JedisPool pool;

    public RedisProvider(final @NotNull String host, final int port, final @Nullable String password, final int database) {
        this.host = host;
        this.port = port;
        this.password = password;
        this.database = database;
        this.executor = Executors.newFixedThreadPool(Math.max(2, Runtime.getRuntime().availableProcessors() / 2), runnable -> {
            final Thread t = new Thread(runnable, "ReanAPI-Redis");
            t.setDaemon(true);
            return t;
        });
    }

    public void connect() {
        final JedisPoolConfig config = new JedisPoolConfig();
        config.setMaxTotal(16);
        config.setMaxIdle(8);
        config.setMinIdle(2);
        config.setTestOnBorrow(true);

        if (password != null && !password.isEmpty()) {
            this.pool = new JedisPool(config, host, port, 2000, password, database);
        } else {
            this.pool = new JedisPool(config, host, port, 2000, null, database);
        }
    }

    public void disconnect() {
        executor.shutdown();
        if (pool != null && !pool.isClosed()) pool.close();
    }

    public boolean isConnected() {
        return pool != null && !pool.isClosed();
    }

    public @NotNull Jedis resource() {
        if (pool == null) throw new IllegalStateException("Redis not connected");
        return pool.getResource();
    }

    public void use(final @NotNull Consumer<Jedis> action) {
        try (final Jedis jedis = resource()) {
            action.accept(jedis);
        } catch (final Exception ex) {
            LOGGER.severe("Redis action failed: " + ex.getMessage());
        }
    }

    public <T> @Nullable T compute(final @NotNull Function<Jedis, T> action) {
        try (final Jedis jedis = resource()) {
            return action.apply(jedis);
        } catch (final Exception ex) {
            LOGGER.severe("Redis compute failed: " + ex.getMessage());
            return null;
        }
    }

    public @NotNull CompletableFuture<Void> runAsync(final @NotNull Consumer<Jedis> action) {
        return CompletableFuture.runAsync(() -> use(action), executor);
    }

    public <T> @NotNull CompletableFuture<T> supplyAsync(final @NotNull Function<Jedis, T> action) {
        return CompletableFuture.supplyAsync(() -> compute(action), executor);
    }

    public void set(final @NotNull String key, final @NotNull String value) {
        use(jedis -> jedis.set(key, value));
    }

    public void setEx(final @NotNull String key, final @NotNull String value, final long seconds) {
        use(jedis -> jedis.setex(key, seconds, value));
    }

    public @Nullable String get(final @NotNull String key) {
        return compute(jedis -> jedis.get(key));
    }

    public void delete(final @NotNull String key) {
        use(jedis -> jedis.del(key));
    }

    public boolean exists(final @NotNull String key) {
        final Boolean result = compute(jedis -> jedis.exists(key));
        return result != null && result;
    }

    public void publish(final @NotNull String channel, final @NotNull String message) {
        use(jedis -> jedis.publish(channel, message));
    }
}
