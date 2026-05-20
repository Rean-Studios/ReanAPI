package net.reanstudios.gui.menu;

import de.flamesmp.FlameAPI;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public final class AnvilGuiListener implements Listener {

    private final FlameAPI api;
    private boolean registered;

    public AnvilGuiListener(final @NotNull FlameAPI api) {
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
        if (holder instanceof AnvilGui gui) gui.handleClick(event);
    }

    @EventHandler
    public void onPrepare(final @NotNull PrepareAnvilEvent event) {
        final InventoryHolder holder = event.getInventory().getHolder();
        if (holder instanceof AnvilGui gui) gui.handlePrepare(event);
    }
}
