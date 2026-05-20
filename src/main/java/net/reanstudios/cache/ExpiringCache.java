package net.reanstudios.cache;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class ExpiringCache<K, V> implements Cache<K, V> {

    private final Map<K, Entry<V>> entries = new ConcurrentHashMap<>();
    private final long ttlMillis;
    private final int maxSize;

    public ExpiringCache(final @NotNull Duration ttl) {
        this(ttl, Integer.MAX_VALUE);
    }

    public ExpiringCache(final @NotNull Duration ttl, final int maxSize) {
        this.ttlMillis = ttl.toMillis();
        this.maxSize = maxSize;
    }

    @Override
    public @Nullable V get(final @NotNull K key) {
        final Entry<V> entry = entries.get(key);
        if (entry == null) return null;
        if (entry.isExpired(ttlMillis)) {
            entries.remove(key);
            return null;
        }
        return entry.value;
    }

    @Override
    public @NotNull V getOrCompute(final @NotNull K key, final @NotNull Function<K, V> loader) {
        final V existing = get(key);
        if (existing != null) return existing;
        final V computed = loader.apply(key);
        put(key, computed);
        return computed;
    }

    @Override
    public void put(final @NotNull K key, final @NotNull V value) {
        if (entries.size() >= maxSize) evictOldest();
        entries.put(key, new Entry<>(value, System.currentTimeMillis()));
    }

    @Override
    public void invalidate(final @NotNull K key) {
        entries.remove(key);
    }

    @Override
    public void invalidateAll() {
        entries.clear();
    }

    @Override
    public int size() {
        return entries.size();
    }

    @Override
    public boolean contains(final @NotNull K key) {
        return get(key) != null;
    }

    public void cleanUp() {
        final Iterator<Map.Entry<K, Entry<V>>> it = entries.entrySet().iterator();
        while (it.hasNext()) {
            if (it.next().getValue().isExpired(ttlMillis)) it.remove();
        }
    }

    private void evictOldest() {
        K oldestKey = null;
        long oldestTime = Long.MAX_VALUE;
        for (final Map.Entry<K, Entry<V>> entry : entries.entrySet()) {
            if (entry.getValue().createdAt < oldestTime) {
                oldestTime = entry.getValue().createdAt;
                oldestKey = entry.getKey();
            }
        }
        if (oldestKey != null) entries.remove(oldestKey);
    }

    private record Entry<V>(@NotNull V value, long createdAt) {

        boolean isExpired(final long ttlMillis) {
            return System.currentTimeMillis() - createdAt > ttlMillis;
        }
    }
}
