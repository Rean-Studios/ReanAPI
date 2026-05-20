package net.reanstudios.utility;

import net.reanstudios.item.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public final class PlayerUtil {

    private PlayerUtil() {
        throw new AssertionError();
    }

    public static @Nullable Player findOnline(final @NotNull String name) {
        return Bukkit.getPlayerExact(name);
    }

    public static @NotNull OfflinePlayer offline(final @NotNull UUID uuid) {
        return Bukkit.getOfflinePlayer(uuid);
    }

    public static boolean hasFullInventory(final @NotNull Player player) {
        return player.getInventory().firstEmpty() == -1;
    }

    public static boolean give(final @NotNull Player player, final @NotNull ItemStack item) {
        if (hasFullInventory(player)) {
            player.getWorld().dropItemNaturally(player.getLocation(), item);
            return false;
        }
        player.getInventory().addItem(item);
        return true;
    }

    public static int countItems(final @NotNull Player player, final @NotNull Material material) {
        int count = 0;
        for (final ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == material) count += item.getAmount();
        }
        return count;
    }

    public static boolean removeItems(final @NotNull Player player, final @NotNull Material material, final int amount) {
        if (countItems(player, material) < amount) return false;
        int remaining = amount;
        final ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length && remaining > 0; i++) {
            final ItemStack item = contents[i];
            if (item == null || item.getType() != material) continue;
            final int take = Math.min(remaining, item.getAmount());
            item.setAmount(item.getAmount() - take);
            if (item.getAmount() == 0) contents[i] = null;
            remaining -= take;
        }
        player.getInventory().setContents(contents);
        return true;
    }

    public static void clearEffects(final @NotNull Player player) {
        for (final PotionEffect effect : player.getActivePotionEffects()) {
            player.removePotionEffect(effect.getType());
        }
    }

    public static void fullHeal(final @NotNull Player player) {
        player.setHealth(player.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH) == null ? 20.0 : player.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue());
        player.setFoodLevel(20);
        player.setSaturation(20f);
        player.setFireTicks(0);
        clearEffects(player);
    }

    public static void resetState(final @NotNull Player player) {
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.setGameMode(GameMode.SURVIVAL);
        player.setExp(0f);
        player.setLevel(0);
        fullHeal(player);
    }

    public static void playSound(final @NotNull Player player, final @NotNull Sound sound, final float volume, final float pitch) {
        player.playSound(player.getLocation(), sound, volume, pitch);
    }

    public static void playClick(final @NotNull Player player) {
        playSound(player, Sound.UI_BUTTON_CLICK, 0.5f, 1.2f);
    }

    public static void playError(final @NotNull Player player) {
        playSound(player, Sound.BLOCK_NOTE_BLOCK_BASS, 0.7f, 0.5f);
    }

    public static @NotNull ItemStack head(final @NotNull Player player) {
        return ItemBuilder.of(Material.PLAYER_HEAD).build();
    }
}
