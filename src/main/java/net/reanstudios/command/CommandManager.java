package net.reanstudios.command;

import net.reanstudios.ReanAPI;
import net.reanstudios.command.annotation.Command;
import net.reanstudios.command.annotation.Default;
import net.reanstudios.command.annotation.SubCommand;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class CommandManager {

    private static final Logger LOGGER = Logger.getLogger(CommandManager.class.getName());

    private final ReanAPI api;
    private CommandMap commandMap;

    public CommandManager(final @NotNull ReanAPI api) {
        this.api = api;
        try {
            final java.lang.reflect.Field field = Bukkit.getServer().getClass().getDeclaredField("commandMap");
            field.setAccessible(true);
            this.commandMap = (CommandMap) field.get(Bukkit.getServer());
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Could not access command map; falling back to plugin.yml registration", e);
        }
    }

    public void register(final @NotNull AbstractCommand command) {
        final Class<?> clazz = command.getClass();
        final Command meta = clazz.getAnnotation(Command.class);
        if (meta == null) throw new IllegalArgumentException("Class " + clazz.getName() + " is not annotated with @Command");

        final Map<String, Method> subCommands = new HashMap<>();
        Method defaultMethod = null;

        for (final Method method : clazz.getDeclaredMethods()) {
            if (method.isAnnotationPresent(SubCommand.class)) {
                final SubCommand sub = method.getAnnotation(SubCommand.class);
                method.setAccessible(true);
                subCommands.put(sub.value().toLowerCase(Locale.ROOT), method);
                for (final String alias : sub.aliases()) subCommands.put(alias.toLowerCase(Locale.ROOT), method);
            } else if (method.isAnnotationPresent(Default.class)) {
                method.setAccessible(true);
                defaultMethod = method;
            }
        }

        registerWithBukkit(meta, command, subCommands, defaultMethod);
    }

    public void register(final @NotNull Class<? extends AbstractCommand> commandClass) {
        try {
            final Constructor<? extends AbstractCommand> constructor = commandClass.getDeclaredConstructor();
            constructor.setAccessible(true);
            register(constructor.newInstance());
        } catch (Exception e) {
            throw new RuntimeException("Failed to instantiate command: " + commandClass.getName(), e);
        }
    }

    private void registerWithBukkit(final @NotNull Command meta, final @NotNull AbstractCommand instance, final @NotNull Map<String, Method> subCommands, final Method defaultMethod) {
        final PluginCommand bukkitCommand = api.plugin().getServer().getPluginCommand(meta.name());

        final org.bukkit.command.CommandExecutor executor = (sender, command, label, args) -> {
            if (meta.playerOnly() && !(sender instanceof Player)) {
                api.messages().send(sender, "<red>This command is for players only.");
                return true;
            }
            if (!meta.permission().isEmpty() && !sender.hasPermission(meta.permission())) {
                api.messages().send(sender, "<red>You do not have permission.");
                return true;
            }

            final CommandContext context = new CommandContext(sender, label, args);

            if (args.length > 0) {
                final Method sub = subCommands.get(args[0].toLowerCase(Locale.ROOT));
                if (sub != null) {
                    final SubCommand subMeta = sub.getAnnotation(SubCommand.class);
                    if (subMeta.playerOnly() && !(sender instanceof Player)) {
                        api.messages().send(sender, "<red>This sub command is for players only.");
                        return true;
                    }
                    if (!subMeta.permission().isEmpty() && !sender.hasPermission(subMeta.permission())) {
                        api.messages().send(sender, "<red>You do not have permission.");
                        return true;
                    }
                    invoke(sub, instance, new CommandContext(sender, label, slice(args, 1)));
                    return true;
                }
            }

            if (defaultMethod != null) {
                invoke(defaultMethod, instance, context);
                return true;
            }

            instance.onCommand(context);
            return true;
        };

        final org.bukkit.command.TabCompleter tabCompleter = (sender, command, alias, args) -> {
            final CommandContext context = new CommandContext(sender, alias, args);
            if (args.length == 1) {
                final List<String> completions = new ArrayList<>();
                final String partial = args[0].toLowerCase(Locale.ROOT);
                for (final String key : subCommands.keySet()) {
                    if (key.startsWith(partial)) completions.add(key);
                }
                completions.addAll(instance.onTabComplete(context));
                return completions;
            }
            return instance.onTabComplete(context);
        };

        if (bukkitCommand != null) {
            bukkitCommand.setExecutor(executor);
            bukkitCommand.setTabCompleter(tabCompleter);
            return;
        }

        if (commandMap != null) {
            final org.bukkit.command.Command dynamic = new org.bukkit.command.Command(meta.name(), meta.description(), "/" + meta.name(), Arrays.asList(meta.aliases())) {
                @Override
                public boolean execute(final @NotNull CommandSender sender, final @NotNull String commandLabel, final @NotNull String[] args) {
                    return executor.onCommand(sender, this, commandLabel, args);
                }

                @Override
                public @NotNull List<String> tabComplete(final @NotNull CommandSender sender, final @NotNull String alias, final @NotNull String[] args) {
                    final List<String> result = tabCompleter.onTabComplete(sender, this, alias, args);
                    return result == null ? List.of() : result;
                }
            };
            if (!meta.permission().isEmpty()) dynamic.setPermission(meta.permission());
            commandMap.register(api.plugin().getName().toLowerCase(Locale.ROOT), dynamic);
        }
    }

    private void invoke(final @NotNull Method method, final @NotNull Object instance, final @NotNull CommandContext context) {
        try {
            method.invoke(instance, context);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to invoke command method: " + method.getName(), e);
        }
    }

    private @NotNull String[] slice(final @NotNull String[] array, final int from) {
        if (from >= array.length) return new String[0];
        final String[] result = new String[array.length - from];
        System.arraycopy(array, from, result, 0, result.length);
        return result;
    }
}
