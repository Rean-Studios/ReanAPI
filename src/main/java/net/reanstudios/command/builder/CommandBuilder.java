package net.reanstudios.command.builder;

import net.reanstudios.ReanAPI;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.logging.Logger;

public final class CommandBuilder {

    private static final Logger LOGGER = Logger.getLogger(CommandBuilder.class.getName());

    private final ReanAPI api;
    private final String name;
    private final List<String> aliases = new ArrayList<>();
    private final Map<String, CommandBuilder> subCommands = new LinkedHashMap<>();
    private final List<CommandArgument<?>> arguments = new ArrayList<>();

    private @Nullable String permission;
    private @Nullable String description;
    private @Nullable String usage;
    private @Nullable String noPermissionMessage;
    private @Nullable String playerOnlyMessage;
    private @Nullable String usageMessage;

    private boolean playerOnly;
    private @Nullable Consumer<CommandExecution> executor;
    private @Nullable BiFunction<CommandSender, String[], List<String>> tabCompleter;

    private CommandBuilder(final @NotNull ReanAPI api, final @NotNull String name) {
        this.api = api;
        this.name = name;
    }

    public static @NotNull CommandBuilder of(final @NotNull ReanAPI api, final @NotNull String name) {
        return new CommandBuilder(api, name);
    }

    public @NotNull CommandBuilder aliases(final @NotNull String... aliases) {
        this.aliases.addAll(Arrays.asList(aliases));
        return this;
    }

    public @NotNull CommandBuilder permission(final @NotNull String permission) {
        this.permission = permission;
        return this;
    }

    public @NotNull CommandBuilder description(final @NotNull String description) {
        this.description = description;
        return this;
    }

    public @NotNull CommandBuilder usage(final @NotNull String usage) {
        this.usage = usage;
        return this;
    }

    public @NotNull CommandBuilder playerOnly() {
        this.playerOnly = true;
        return this;
    }

    public @NotNull CommandBuilder argument(final @NotNull CommandArgument<?> argument) {
        this.arguments.add(argument);
        return this;
    }

    public @NotNull CommandBuilder executes(final @NotNull Consumer<CommandExecution> executor) {
        this.executor = executor;
        return this;
    }

    public @NotNull CommandBuilder onTabComplete(final @NotNull BiFunction<CommandSender, String[], List<String>> tabCompleter) {
        this.tabCompleter = tabCompleter;
        return this;
    }

    public @NotNull CommandBuilder noPermissionMessage(final @NotNull String message) {
        this.noPermissionMessage = message;
        return this;
    }

    public @NotNull CommandBuilder playerOnlyMessage(final @NotNull String message) {
        this.playerOnlyMessage = message;
        return this;
    }

    public @NotNull CommandBuilder usageMessage(final @NotNull String message) {
        this.usageMessage = message;
        return this;
    }

    public @NotNull CommandBuilder sub(final @NotNull String name, final @NotNull Consumer<CommandBuilder> configurer) {
        final CommandBuilder child = new CommandBuilder(api, name);
        configurer.accept(child);
        subCommands.put(name.toLowerCase(Locale.ROOT), child);
        for (final String alias : child.aliases) subCommands.put(alias.toLowerCase(Locale.ROOT), child);
        return this;
    }

    public void register() {
        final org.bukkit.command.Command bukkitCommand = new org.bukkit.command.Command(name, description == null ? "" : description, usage == null ? "/" + name : usage, aliases) {
            @Override
            public boolean execute(final @NotNull CommandSender sender, final @NotNull String label, final @NotNull String[] args) {
                return dispatch(sender, label, args);
            }

            @Override
            public @NotNull List<String> tabComplete(final @NotNull CommandSender sender, final @NotNull String alias, final @NotNull String[] args) {
                final List<String> result = handleTab(sender, args);
                return result == null ? List.of() : result;
            }
        };
        if (permission != null) bukkitCommand.setPermission(permission);

        final PluginCommand existing = api.plugin().getServer().getPluginCommand(name);
        if (existing != null) {
            existing.setExecutor(this::dispatch);
            existing.setTabCompleter((sender, command, alias, args) -> handleTab(sender, args));
            return;
        }
        final CommandMap map = commandMap();
        if (map != null) map.register(api.plugin().getName().toLowerCase(Locale.ROOT), bukkitCommand);
    }

    private boolean dispatch(final @NotNull CommandSender sender, final @NotNull org.bukkit.command.Command bukkit, final @NotNull String label, final @NotNull String[] args) {
        return dispatch(sender, label, args);
    }

    private boolean dispatch(final @NotNull CommandSender sender, final @NotNull String label, final @NotNull String[] args) {
        if (playerOnly && !(sender instanceof Player)) {
            api.messages().send(sender, playerOnlyMessage != null ? playerOnlyMessage : "<red>This command is for players only.");
            return true;
        }
        if (permission != null && !permission.isEmpty() && !sender.hasPermission(permission)) {
            api.messages().send(sender, noPermissionMessage != null ? noPermissionMessage : "<red>You do not have permission.");
            return true;
        }
        if (args.length > 0) {
            final CommandBuilder sub = subCommands.get(args[0].toLowerCase(Locale.ROOT));
            if (sub != null) {
                final String[] rest = Arrays.copyOfRange(args, 1, args.length);
                return sub.dispatch(sender, label + " " + args[0], rest);
            }
        }
        if (executor == null) {
            if (!subCommands.isEmpty()) {
                api.messages().send(sender, usageMessage != null ? usageMessage : "<red>Usage: <usage>", "usage", buildUsageHint());
            }
            return true;
        }
        final CommandExecution execution = new CommandExecution(api, sender, label, args, arguments);
        if (!execution.parsedSuccessfully()) {
            api.messages().send(sender, usageMessage != null ? usageMessage : "<red>" + execution.parseError());
            return true;
        }
        executor.accept(execution);
        return true;
    }

    private @Nullable List<String> handleTab(final @NotNull CommandSender sender, final @NotNull String[] args) {
        if (args.length == 1 && !subCommands.isEmpty()) {
            final String partial = args[0].toLowerCase(Locale.ROOT);
            final List<String> result = new ArrayList<>();
            for (final String key : subCommands.keySet()) {
                if (key.startsWith(partial)) result.add(key);
            }
            if (tabCompleter != null) {
                final List<String> extra = tabCompleter.apply(sender, args);
                if (extra != null) result.addAll(extra);
            }
            return result;
        }
        if (args.length >= 2 && subCommands.containsKey(args[0].toLowerCase(Locale.ROOT))) {
            final CommandBuilder sub = subCommands.get(args[0].toLowerCase(Locale.ROOT));
            return sub.handleTab(sender, Arrays.copyOfRange(args, 1, args.length));
        }
        if (!arguments.isEmpty() && args.length - 1 < arguments.size()) {
            final CommandArgument<?> arg = arguments.get(args.length - 1);
            final List<String> suggestions = arg.suggest(sender, args[args.length - 1]);
            if (suggestions != null) return suggestions;
        }
        return tabCompleter != null ? tabCompleter.apply(sender, args) : List.of();
    }

    private @NotNull String buildUsageHint() {
        if (subCommands.isEmpty()) return "/" + name;
        return "/" + name + " <" + String.join("|", subCommands.keySet()) + ">";
    }

    private @Nullable CommandMap commandMap() {
        try {
            final Field field = Bukkit.getServer().getClass().getDeclaredField("commandMap");
            field.setAccessible(true);
            return (CommandMap) field.get(Bukkit.getServer());
        } catch (final Exception ex) {
            LOGGER.warning("Could not access command map: " + ex.getMessage());
            return null;
        }
    }
}
