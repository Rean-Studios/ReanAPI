package net.reanstudios.command;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CommandContext {

    private final @NotNull CommandSender sender;
    private final @NotNull String label;
    private final @NotNull String[] args;

    public CommandContext(final @NotNull CommandSender sender, final @NotNull String label, final @NotNull String[] args) {
        this.sender = sender;
        this.label = label;
        this.args = args;
    }

    public @NotNull CommandSender sender() { return sender; }
    public @NotNull String label() { return label; }
    public @NotNull String[] args() { return args; }

    public @Nullable Player asPlayer() {
        return sender instanceof Player p ? p : null;
    }

    public boolean isPlayer() {
        return sender instanceof Player;
    }

    public @Nullable String arg(final int index) {
        return index >= 0 && index < args.length ? args[index] : null;
    }

    public @NotNull String argOrEmpty(final int index) {
        final String value = arg(index);
        return value == null ? "" : value;
    }

    public int argInt(final int index, final int def) {
        try {
            return Integer.parseInt(argOrEmpty(index));
        } catch (NumberFormatException ignored) {
            return def;
        }
    }

    public double argDouble(final int index, final double def) {
        try {
            return Double.parseDouble(argOrEmpty(index));
        } catch (NumberFormatException ignored) {
            return def;
        }
    }
}
