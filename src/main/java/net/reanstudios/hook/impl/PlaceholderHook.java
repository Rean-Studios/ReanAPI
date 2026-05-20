package net.reanstudios.hook.impl;

import net.reanstudios.ReanAPI;
import net.reanstudios.hook.Hook;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

public class PlaceholderHook implements Hook {

    private final ReanAPI api;
    private boolean available;

    public PlaceholderHook(final @NotNull ReanAPI api) {
        this.api = api;
    }

    @Override
    public @NotNull String name() {
        return "PlaceholderAPI";
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public void onEnable() {
        this.available = Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null;
    }

    public @NotNull String set(final @NotNull OfflinePlayer player, final @NotNull String text) {
        if (!available) return text;
        return PlaceholderAPI.setPlaceholders(player, text);
    }
}
