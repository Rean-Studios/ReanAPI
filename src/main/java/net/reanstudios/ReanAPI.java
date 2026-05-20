package net.reanstudios;

import com.tcoded.folialib.FoliaLib;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginLogger;
import org.jetbrains.annotations.NotNull;

import net.reanstudios.command.*;
import net.reanstudios.event.*;
import net.reanstudios.gui.*;
import net.reanstudios.hook.*;
import net.reanstudios.message.*;
import net.reanstudios.scheduler.*;
import net.reanstudios.command.builder.*;

public final class ReanAPI {

    private static ReanAPI instance;

    private final Plugin plugin;
    private final FoliaLib foliaLib;
    private final SchedulerService scheduler;
    private final CommandManager commandManager;
    private final GuiManager guiManager;
    private final EventBus eventBus;
    private final HookManager hookManager;
    private final MessageService messageService;
    private final PluginLogger pluginLogger;

    private ReanAPI(final @NotNull Plugin plugin) {
        this.plugin = plugin;
        this.foliaLib = new FoliaLib(plugin);
        this.scheduler = new SchedulerService(this);
        this.commandManager = new CommandManager(this);
        this.guiManager = new GuiManager(this);
        this.eventBus = new EventBus(this);
        this.hookManager = new HookManager(this);
        this.messageService = new MessageService();
        this.pluginLogger = new PluginLogger(plugin);
    }

    public static @NotNull ReanAPI bootstrap(final @NotNull Plugin plugin) {
        if (instance != null) throw new IllegalStateException("ReanAPI already bootstrapped");
        instance = new ReanAPI(plugin);
        instance.guiManager.register();
        return instance;
    }

    public static @NotNull ReanAPI get() {
        if (instance == null) throw new IllegalStateException("ReanAPI not bootstrapped — call FlameAPI.bootstrap(plugin) in onEnable");
        return instance;
    }

    public void shutdown() {
        if (foliaLib != null) foliaLib.getScheduler().cancelAllTasks();
        if (guiManager != null) guiManager.shutdown();
        if (hookManager != null) hookManager.shutdown();
        instance = null;
    }

    public @NotNull CommandBuilder command(final @NotNull String name) {
        return CommandBuilder.of(this, name);
    }

    public @NotNull Plugin plugin() { return plugin; }
    public @NotNull FoliaLib foliaLib() { return foliaLib; }
    public @NotNull SchedulerService scheduler() { return scheduler; }
    public @NotNull CommandManager commands() { return commandManager; }
    public @NotNull GuiManager gui() { return guiManager; }
    public @NotNull EventBus events() { return eventBus; }
    public @NotNull HookManager hooks() { return hookManager; }
    public @NotNull MessageService messages() { return messageService; }
    public @NotNull PluginLogger logger() { return pluginLogger; }
}
