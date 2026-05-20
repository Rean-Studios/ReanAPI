package net.reanstudios.gui.menu;

import org.jetbrains.annotations.NotNull;

public final class ChestGui extends Gui {

    public ChestGui(final int rows, final @NotNull String title) {
        super(Math.max(9, Math.min(54, rows * 9)), title);
    }

    public static @NotNull ChestGui rows(final int rows, final @NotNull String title) {
        return new ChestGui(rows, title);
    }
}
