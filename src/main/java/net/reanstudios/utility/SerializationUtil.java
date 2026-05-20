package net.reanstudios.utility;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class SerializationUtil {

    private static final Logger LOGGER = Logger.getLogger(SerializationUtil.class.getName());

    private SerializationUtil() {
        throw new AssertionError();
    }

    public static @Nullable String itemToBase64(final @NotNull ItemStack item) {
        try (final ByteArrayOutputStream out = new ByteArrayOutputStream();
             final BukkitObjectOutputStream stream = new BukkitObjectOutputStream(out)) {
            stream.writeObject(item);
            return Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (final Exception ex) {
            LOGGER.log(Level.SEVERE, "Failed to serialize item", ex);
            return null;
        }
    }

    public static @Nullable ItemStack itemFromBase64(final @NotNull String data) {
        try (final ByteArrayInputStream in = new ByteArrayInputStream(Base64.getDecoder().decode(data));
             final BukkitObjectInputStream stream = new BukkitObjectInputStream(in)) {
            return (ItemStack) stream.readObject();
        } catch (final Exception ex) {
            LOGGER.log(Level.SEVERE, "Failed to deserialize item", ex);
            return null;
        }
    }

    public static @Nullable String itemsToBase64(final @NotNull ItemStack[] items) {
        try (final ByteArrayOutputStream out = new ByteArrayOutputStream();
             final BukkitObjectOutputStream stream = new BukkitObjectOutputStream(out)) {
            stream.writeInt(items.length);
            for (final ItemStack item : items) stream.writeObject(item);
            return Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (final Exception ex) {
            LOGGER.log(Level.SEVERE, "Failed to serialize items", ex);
            return null;
        }
    }

    public static @Nullable ItemStack[] itemsFromBase64(final @NotNull String data) {
        try (final ByteArrayInputStream in = new ByteArrayInputStream(Base64.getDecoder().decode(data));
             final BukkitObjectInputStream stream = new BukkitObjectInputStream(in)) {
            final int length = stream.readInt();
            final ItemStack[] items = new ItemStack[length];
            for (int i = 0; i < length; i++) items[i] = (ItemStack) stream.readObject();
            return items;
        } catch (final Exception ex) {
            LOGGER.log(Level.SEVERE, "Failed to deserialize items", ex);
            return null;
        }
    }
}
