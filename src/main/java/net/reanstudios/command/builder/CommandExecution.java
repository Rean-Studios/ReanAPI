package net.reanstudios.command.builder;

import net.reanstudios.ReanAPI;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CommandExecution {

    private final ReanAPI api;
    private final @NotNull CommandSender sender;
    private final @NotNull String label;
    private final @NotNull String[] rawArgs;
    private final @NotNull Map<String, Object> parsed = new LinkedHashMap<>();
    private boolean parsedSuccessfully = true;
    private @Nullable String parseError;

    public CommandExecution(final @NotNull ReanAPI api, final @NotNull CommandSender sender, final @NotNull String label, final @NotNull String[] rawArgs, final @NotNull List<CommandArgument<?>> arguments) {
        this.api = api;
        this.sender = sender;
        this.label = label;
        this.rawArgs = rawArgs;
        parseAll(arguments);
    }

    private void parseAll(final @NotNull List<CommandArgument<?>> arguments) {
        for (int i = 0; i < arguments.size(); i++) {
            final CommandArgument<?> arg = arguments.get(i);
            if (i >= rawArgs.length) {
                if (arg.optional()) {
                    parsed.put(arg.name(), arg.defaultValue());
                    continue;
                }
                parsedSuccessfully = false;
                parseError = "Missing argument: <" + arg.name() + ">";
                return;
            }
            final String raw = collectRaw(arguments, i);
            final Object value = arg.parse(raw);
            if (value == null && !arg.optional()) {
                parsedSuccessfully = false;
                parseError = "Invalid value for <" + arg.name() + ">: " + raw;
                return;
            }
            parsed.put(arg.name(), value);
        }
    }

    private @NotNull String collectRaw(final @NotNull List<CommandArgument<?>> arguments, final int index) {
        if (index == arguments.size() - 1 && rawArgs.length > arguments.size()) {
            final StringBuilder sb = new StringBuilder(rawArgs[index]);
            for (int j = index + 1; j < rawArgs.length; j++) sb.append(' ').append(rawArgs[j]);
            return sb.toString();
        }
        return rawArgs[index];
    }

    public @NotNull ReanAPI api() { return api; }
    public @NotNull CommandSender sender() { return sender; }
    public @NotNull String label() { return label; }
    public @NotNull String[] rawArgs() { return rawArgs; }
    public boolean parsedSuccessfully() { return parsedSuccessfully; }
    public @Nullable String parseError() { return parseError; }

    public boolean isPlayer() {
        return sender instanceof Player;
    }

    public @Nullable Player asPlayer() {
        return sender instanceof Player p ? p : null;
    }

    public @NotNull Player requirePlayer() {
        if (!(sender instanceof Player p)) throw new IllegalStateException("Command requires a player sender");
        return p;
    }

    @SuppressWarnings("unchecked")
    public <T> @Nullable T get(final @NotNull String name) {
        return (T) parsed.get(name);
    }

    public <T> @NotNull T require(final @NotNull String name) {
        final T value = get(name);
        if (value == null) throw new IllegalStateException("Argument not present: " + name);
        return value;
    }

    public int getInt(final @NotNull String name) {
        return require(name);
    }

    public double getDouble(final @NotNull String name) {
        return require(name);
    }

    public boolean getBool(final @NotNull String name) {
        return require(name);
    }

    public @NotNull String getString(final @NotNull String name) {
        return require(name);
    }

    public @NotNull List<String> argList() {
        return new ArrayList<>(List.of(rawArgs));
    }

    public void reply(final @NotNull String message) {
        api.messages().send(sender, message);
    }

    public void reply(final @NotNull String message, final @NotNull Object... placeholders) {
        api.messages().send(sender, message, placeholders);
    }
}
