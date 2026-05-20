package net.reanstudios.gui;

import net.reanstudios.ReanAPI;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public final class GuiManager implements Listener {

    private final ReanAPI api;
    private boolean registered;

    public GuiManager(final @NotNull ReanAPI api) {
        this.api = api;
    }

    public void register() {
        if (registered) return;
        api.plugin().getServer().getPluginManager().registerEvents(this, api.plugin());
        registered = true;
    }

    public void shutdown() {
        if (!registered) return;
        HandlerList.unregisterAll(this);
        registered = false;
    }

    @EventHandler
    public void onClick(final @NotNull InventoryClickEvent event) {
        final InventoryHolder holder = event.getInventory().getHolder();
        if (holder instanceof Gui gui) gui.handleClick(event);
    }

    @EventHandler
    public void onDrag(final @NotNull InventoryDragEvent event) {
        final InventoryHolder holder = event.getInventory().getHolder();
        if (holder instanceof Gui gui && gui.cancelClicks()) event.setCancelled(true);
    }

    @EventHandler
    public void onClose(final @NotNull InventoryCloseEvent event) {
        final InventoryHolder holder = event.getInventory().getHolder();
        if (holder instanceof Gui gui) gui.handleClose(event);
    }
}
