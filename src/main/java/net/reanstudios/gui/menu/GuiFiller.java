package net.reanstudios.gui.menu;

import de.flamesmp.api.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class GuiFiller {

    private GuiFiller() {
        throw new AssertionError();
    }

    public static @NotNull ItemStack glass() {
        return ItemBuilder.of(Material.GRAY_STAINED_GLASS_PANE).name(" ").build();
    }

    public static @NotNull ItemStack glass(final @NotNull Material material) {
        return ItemBuilder.of(material).name(" ").build();
    }

    public static void fillAll(final @NotNull Gui gui, final @NotNull ItemStack item) {
        for (int i = 0; i < gui.getInventory().getSize(); i++) {
            if (gui.getInventory().getItem(i) == null) gui.setItem(i, item);
        }
    }

    public static void fillBorder(final @NotNull Gui gui, final @NotNull ItemStack item) {
        final int size = gui.getInventory().getSize();
        final int rows = size / 9;
        for (int i = 0; i < 9; i++) gui.setItem(i, item);
        for (int i = (rows - 1) * 9; i < size; i++) gui.setItem(i, item);
        for (int r = 1; r < rows - 1; r++) {
            gui.setItem(r * 9, item);
            gui.setItem(r * 9 + 8, item);
        }
    }

    public static void fillRow(final @NotNull Gui gui, final int row, final @NotNull ItemStack item) {
        final int start = row * 9;
        for (int i = start; i < start + 9; i++) gui.setItem(i, item);
    }

    public static void fillColumn(final @NotNull Gui gui, final int column, final @NotNull ItemStack item) {
        final int size = gui.getInventory().getSize();
        for (int i = column; i < size; i += 9) gui.setItem(i, item);
    }
}
