package net.reanstudios.persistence;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public final class PersistentDataBuilder {

    private final Plugin plugin;
    private final ItemStack item;
    private final ItemMeta meta;

    private PersistentDataBuilder(final @NotNull Plugin plugin, final @NotNull ItemStack item) {
        this.plugin = plugin;
        this.item = item;
        this.meta = item.getItemMeta();
        if (meta == null) throw new IllegalStateException("Item has no ItemMeta");
    }

    public static @NotNull PersistentDataBuilder of(final @NotNull Plugin plugin, final @NotNull ItemStack item) {
        return new PersistentDataBuilder(plugin, item);
    }

    private @NotNull NamespacedKey key(final @NotNull String name) {
        return new NamespacedKey(plugin, name);
    }

    public @NotNull PersistentDataBuilder setString(final @NotNull String key, final @NotNull String value) {
        meta.getPersistentDataContainer().set(key(key), PersistentDataType.STRING, value);
        return this;
    }

    public @NotNull PersistentDataBuilder setInt(final @NotNull String key, final int value) {
        meta.getPersistentDataContainer().set(key(key), PersistentDataType.INTEGER, value);
        return this;
    }

    public @NotNull PersistentDataBuilder setLong(final @NotNull String key, final long value) {
        meta.getPersistentDataContainer().set(key(key), PersistentDataType.LONG, value);
        return this;
    }

    public @NotNull PersistentDataBuilder setDouble(final @NotNull String key, final double value) {
        meta.getPersistentDataContainer().set(key(key), PersistentDataType.DOUBLE, value);
        return this;
    }

    public @NotNull PersistentDataBuilder setBoolean(final @NotNull String key, final boolean value) {
        meta.getPersistentDataContainer().set(key(key), PersistentDataType.BYTE, (byte) (value ? 1 : 0));
        return this;
    }

    public @NotNull PersistentDataBuilder setUuid(final @NotNull String key, final @NotNull UUID value) {
        meta.getPersistentDataContainer().set(key(key), PersistentDataType.STRING, value.toString());
        return this;
    }

    public @NotNull PersistentDataBuilder remove(final @NotNull String key) {
        meta.getPersistentDataContainer().remove(key(key));
        return this;
    }

    public @NotNull ItemStack build() {
        item.setItemMeta(meta);
        return item;
    }

    public static @Nullable String getString(final @NotNull Plugin plugin, final @NotNull ItemStack item, final @NotNull String key) {
        final ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;
        return meta.getPersistentDataContainer().get(new NamespacedKey(plugin, key), PersistentDataType.STRING);
    }

    public static @Nullable Integer getInt(final @NotNull Plugin plugin, final @NotNull ItemStack item, final @NotNull String key) {
        final ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;
        return meta.getPersistentDataContainer().get(new NamespacedKey(plugin, key), PersistentDataType.INTEGER);
    }

    public static @Nullable Long getLong(final @NotNull Plugin plugin, final @NotNull ItemStack item, final @NotNull String key) {
        final ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;
        return meta.getPersistentDataContainer().get(new NamespacedKey(plugin, key), PersistentDataType.LONG);
    }

    public static @Nullable Double getDouble(final @NotNull Plugin plugin, final @NotNull ItemStack item, final @NotNull String key) {
        final ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;
        return meta.getPersistentDataContainer().get(new NamespacedKey(plugin, key), PersistentDataType.DOUBLE);
    }

    public static boolean getBoolean(final @NotNull Plugin plugin, final @NotNull ItemStack item, final @NotNull String key) {
        final ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        final Byte value = meta.getPersistentDataContainer().get(new NamespacedKey(plugin, key), PersistentDataType.BYTE);
        return value != null && value == (byte) 1;
    }

    public static boolean has(final @NotNull Plugin plugin, final @NotNull ItemStack item, final @NotNull String key) {
        final ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        final NamespacedKey namespacedKey = new NamespacedKey(plugin, key);
        final PersistentDataContainer container = meta.getPersistentDataContainer();
        return container.has(namespacedKey, PersistentDataType.STRING)
                || container.has(namespacedKey, PersistentDataType.INTEGER)
                || container.has(namespacedKey, PersistentDataType.LONG)
                || container.has(namespacedKey, PersistentDataType.DOUBLE)
                || container.has(namespacedKey, PersistentDataType.BYTE);
    }
}
