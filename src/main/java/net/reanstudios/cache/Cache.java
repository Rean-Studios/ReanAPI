package net.reanstudios.cache;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public interface Cache<K, V> {

    @Nullable V get(final @NotNull K key);

    @NotNull V getOrCompute(final @NotNull K key, final @NotNull Function<K, V> loader);

    void put(final @NotNull K key, final @NotNull V value);

    void invalidate(final @NotNull K key);

    void invalidateAll();

    int size();

    boolean contains(final @NotNull K key);
}
