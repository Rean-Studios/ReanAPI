package net.reanstudios.entry;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SimpleDataEntry<K, V> {

    private final @NotNull K key;
    private @Nullable V value;

    public SimpleDataEntry(final @NotNull K key, final @Nullable V value) {
        this.key = key;
        this.value = value;
    }

    public static <K, V> @NotNull SimpleDataEntry<K, V> of(final @NotNull K key, final @Nullable V value) {
        return new SimpleDataEntry<>(key, value);
    }

    public @NotNull K key() { return key; }
    public @Nullable V value() { return value; }
    public void value(final @Nullable V value) { this.value = value; }
}
