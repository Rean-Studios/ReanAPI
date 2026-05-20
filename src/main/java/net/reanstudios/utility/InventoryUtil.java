package net.reanstudios.utility;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class InventoryUtil {

    private InventoryUtil() {
        throw new AssertionError();
    }

    public static int firstEmpty(final @NotNull Inventory inventory) {
        return inventory.firstEmpty();
    }

    public static int countEmpty(final @NotNull Inventory inventory) {
        int count = 0;
        for (final ItemStack item : inventory.getContents()) {
            if (item == null || item.getType() == Material.AIR) count++;
        }
        return count;
    }

    public static boolean isFull(final @NotNull Inventory inventory) {
        return firstEmpty(inventory) == -1;
    }

    public static boolean isEmpty(final @NotNull Inventory inventory) {
        for (final ItemStack item : inventory.getContents()) {
            if (item != null && item.getType() != Material.AIR) return false;
        }
        return true;
    }

    public static int count(final @NotNull Inventory inventory, final @NotNull Material material) {
        int count = 0;
        for (final ItemStack item : inventory.getContents()) {
            if (item != null && item.getType() == material) count += item.getAmount();
        }
        return count;
    }

    public static int countMatching(final @NotNull Inventory inventory, final @NotNull ItemStack target) {
        int count = 0;
        for (final ItemStack item : inventory.getContents()) {
            if (item != null && item.isSimilar(target)) count += item.getAmount();
        }
        return count;
    }

    public static boolean hasSpace(final @NotNull Inventory inventory, final @NotNull ItemStack item) {
        final int max = item.getMaxStackSize();
        int needed = item.getAmount();
        for (final ItemStack existing : inventory.getContents()) {
            if (existing == null || existing.getType() == Material.AIR) {
                needed -= max;
            } else if (existing.isSimilar(item)) {
                needed -= max - existing.getAmount();
            }
            if (needed <= 0) return true;
        }
        return false;
    }

    public static void clearMatching(final @NotNull Inventory inventory, final @NotNull Material material) {
        final ItemStack[] contents = inventory.getContents();
        for (int i = 0; i < contents.length; i++) {
            if (contents[i] != null && contents[i].getType() == material) contents[i] = null;
        }
        inventory.setContents(contents);
    }
}
