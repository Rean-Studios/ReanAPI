package net.reanstudios.gui;

import net.reanstudios.gui.component.GuiButton;
import net.reanstudios.utility.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public abstract class Gui implements InventoryHolder {

    protected final Inventory inventory;
    protected final Map<Integer, GuiButton> buttons = new HashMap<>();
    protected Consumer<InventoryCloseEvent> closeHandler;
    protected boolean cancelClicks = true;

    public Gui(final int size, final @NotNull String title) {
        this.inventory = Bukkit.createInventory(this, size, ColorUtil.parse(title));
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    public void setItem(final int slot, final @NotNull ItemStack item) {
        inventory.setItem(slot, item);
        buttons.remove(slot);
    }

    public void setButton(final int slot, final @NotNull ItemStack item, final @NotNull Consumer<InventoryClickEvent> handler) {
        inventory.setItem(slot, item);
        buttons.put(slot, new GuiButton(item, handler));
    }

    public void setButton(final int slot, final @NotNull GuiButton button) {
        inventory.setItem(slot, button.item());
        buttons.put(slot, button);
    }

    public void onClose(final @NotNull Consumer<InventoryCloseEvent> handler) {
        this.closeHandler = handler;
    }

    public void cancelClicks(final boolean cancel) {
        this.cancelClicks = cancel;
    }

    public boolean cancelClicks() {
        return cancelClicks;
    }

    public void handleClick(final @NotNull InventoryClickEvent event) {
        if (cancelClicks) event.setCancelled(true);
        final GuiButton button = buttons.get(event.getRawSlot());
        if (button != null) button.handler().accept(event);
    }

    public void handleClose(final @NotNull InventoryCloseEvent event) {
        if (closeHandler != null) closeHandler.accept(event);
    }

    public void open(final @NotNull Player player) {
        player.openInventory(inventory);
    }

    public void clear() {
        inventory.clear();
        buttons.clear();
    }
}
