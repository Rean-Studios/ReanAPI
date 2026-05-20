package net.reanstudios.gui.component;

import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class GuiButton {

    private final @NotNull ItemStack item;
    private final @NotNull Consumer<InventoryClickEvent> handler;

    public GuiButton(final @NotNull ItemStack item, final @NotNull Consumer<InventoryClickEvent> handler) {
        this.item = item;
        this.handler = handler;
    }

    public @NotNull ItemStack item() { return item; }
    public @NotNull Consumer<InventoryClickEvent> handler() { return handler; }
}
