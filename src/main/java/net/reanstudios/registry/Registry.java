package net.reanstudios.registry;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Registry<K, V> {

    protected final Map<K, V> entries = new ConcurrentHashMap<>();

    public void register(final @NotNull K key, final @NotNull V value) {
        entries.put(key, value);
    }

    public @Nullable V get(final @NotNull K key) {
        return entries.get(key);
    }

    public @NotNull V getOrThrow(final @NotNull K key) {
        final V value = entries.get(key);
        if (value == null) throw new IllegalArgumentException("No entry for key: " + key);
        return value;
    }

    public boolean contains(final @NotNull K key) {
        return entries.containsKey(key);
    }

    public void remove(final @NotNull K key) {
        entries.remove(key);
    }

    public @NotNull Collection<V> values() {
        return Collections.unmodifiableCollection(entries.values());
    }

    public @NotNull Collection<K> keys() {
        return Collections.unmodifiableCollection(entries.keySet());
    }

    public int size() {
        return entries.size();
    }

    public void clear() {
        entries.clear();
    }
}
