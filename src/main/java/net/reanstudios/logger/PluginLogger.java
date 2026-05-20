package net.reanstudios.logger;

import net.kyori.adventure.text.Component;
import net.reanstudios.utility.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public final class PluginLogger {

    private final Plugin plugin;
    private final String prefix;
    private boolean debugEnabled;

    public PluginLogger(final @NotNull Plugin plugin) {
        this(plugin, "<gray>[<gold>" + plugin.getName() + "</gold>]</gray>");
    }

    public PluginLogger(final @NotNull Plugin plugin, final @NotNull String prefix) {
        this.plugin = plugin;
        this.prefix = prefix;
    }

    public void info(final @NotNull String message) {
        send("<white>" + message, false);
    }

    public void success(final @NotNull String message) {
        send("<green>" + message, false);
    }

    public void warn(final @NotNull String message) {
        send("<yellow>" + message, false);
    }

    public void error(final @NotNull String message) {
        send("<red>" + message, false);
    }

    public void error(final @NotNull String message, final @NotNull Throwable throwable) {
        send("<red>" + message + ": " + throwable.getMessage(), false);
        throwable.printStackTrace();
    }

    public void debug(final @NotNull String message) {
        if (!debugEnabled) return;
        send("<dark_gray>[DEBUG] <gray>" + message, false);
    }

    public void raw(final @NotNull String miniMessage) {
        send(miniMessage, true);
    }

    public void debugEnabled(final boolean enabled) {
        this.debugEnabled = enabled;
    }

    private void send(final @NotNull String message, final boolean omitPrefix) {
        final String full = omitPrefix ? message : prefix + " " + message;
        final Component component = ColorUtil.parse(full);
        Bukkit.getConsoleSender().sendMessage(component);
    }

    public @NotNull Plugin plugin() {
        return plugin;
    }
}
