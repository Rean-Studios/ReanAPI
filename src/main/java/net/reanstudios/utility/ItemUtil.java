package net.reanstudios.utility;

import net.reanstudios.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public final class ItemUtil {

    private ItemUtil() {
        throw new AssertionError();
    }

    public static boolean isEmpty(final @Nullable ItemStack item) {
        return item == null || item.getType() == Material.AIR || item.getAmount() <= 0;
    }

    public static boolean isPresent(final @Nullable ItemStack item) {
        return !isEmpty(item);
    }

    public static @NotNull ItemStack air() {
        return new ItemStack(Material.AIR);
    }

    public static @NotNull ItemStack ofAmount(final @NotNull Material material, final int amount) {
        return new ItemStack(material, Math.max(1, Math.min(material.getMaxStackSize(), amount)));
    }

    public static @NotNull ItemStack clone(final @NotNull ItemStack item) {
        return item.clone();
    }

    public static @NotNull ItemStack withAmount(final @NotNull ItemStack item, final int amount) {
        final ItemStack copy = item.clone();
        copy.setAmount(amount);
        return copy;
    }

    public static @NotNull ItemStack playerHead(final @NotNull UUID owner) {
        final ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        final SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer(org.bukkit.Bukkit.getOfflinePlayer(owner));
            head.setItemMeta(meta);
        }
        return head;
    }

    public static @NotNull ItemStack named(final @NotNull Material material, final @NotNull String name) {
        return ItemBuilder.of(material).name(name).build();
    }

    public static @Nullable String plainName(final @NotNull ItemStack item) {
        final ItemMeta meta = item.getItemMeta();
        if (meta == null || meta.displayName() == null) return null;
        return net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(meta.displayName());
    }

    public static boolean isSimilarIgnoreAmount(final @NotNull ItemStack a, final @NotNull ItemStack b) {
        return a.isSimilar(b);
    }
}
