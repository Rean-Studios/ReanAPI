package net.reanstudios.command.builder;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;

public final class CommandArgument<T> {

    private final @NotNull String name;
    private final @NotNull Function<String, T> parser;
    private final @NotNull BiFunction<CommandSender, String, List<String>> suggester;
    private final boolean optional;
    private final @Nullable T defaultValue;

    private CommandArgument(final @NotNull String name, final @NotNull Function<String, T> parser, final @NotNull BiFunction<CommandSender, String, List<String>> suggester, final boolean optional, final @Nullable T defaultValue) {
        this.name = name;
        this.parser = parser;
        this.suggester = suggester;
        this.optional = optional;
        this.defaultValue = defaultValue;
    }

    public @NotNull String name() { return name; }
    public boolean optional() { return optional; }
    public @Nullable T defaultValue() { return defaultValue; }

    public @Nullable T parse(final @NotNull String raw) {
        try {
            return parser.apply(raw);
        } catch (final Exception ex) {
            return null;
        }
    }

    public @NotNull List<String> suggest(final @NotNull CommandSender sender, final @NotNull String partial) {
        final List<String> all = suggester.apply(sender, partial);
        if (all == null) return List.of();
        final List<String> filtered = new ArrayList<>();
        final String lower = partial.toLowerCase();
        for (final String s : all) {
            if (s.toLowerCase().startsWith(lower)) filtered.add(s);
        }
        return filtered;
    }

    public static @NotNull CommandArgument<String> string(final @NotNull String name) {
        return new CommandArgument<>(name, Function.identity(), (s, p) -> List.of(), false, null);
    }

    public static @NotNull CommandArgument<Integer> integer(final @NotNull String name) {
        return new CommandArgument<>(name, Integer::parseInt, (s, p) -> List.of(), false, null);
    }

    public static @NotNull CommandArgument<Integer> integer(final @NotNull String name, final int min, final int max) {
        return new CommandArgument<>(name, raw -> {
            final int value = Integer.parseInt(raw);
            if (value < min || value > max) throw new IllegalArgumentException("out of range");
            return value;
        }, (s, p) -> List.of(), false, null);
    }

    public static @NotNull CommandArgument<Double> decimal(final @NotNull String name) {
        return new CommandArgument<>(name, Double::parseDouble, (s, p) -> List.of(), false, null);
    }

    public static @NotNull CommandArgument<Boolean> bool(final @NotNull String name) {
        return new CommandArgument<>(name, Boolean::parseBoolean, (s, p) -> List.of("true", "false"), false, null);
    }

    public static @NotNull CommandArgument<Player> player(final @NotNull String name) {
        return new CommandArgument<>(name, Bukkit::getPlayerExact, (s, p) -> onlineNames(), false, null);
    }

    public static @NotNull CommandArgument<UUID> uuid(final @NotNull String name) {
        return new CommandArgument<>(name, UUID::fromString, (s, p) -> List.of(), false, null);
    }

    public static @NotNull CommandArgument<Material> material(final @NotNull String name) {
        return new CommandArgument<>(name, raw -> Material.matchMaterial(raw.toUpperCase()), (s, p) -> materialNames(), false, null);
    }

    public static <E extends Enum<E>> @NotNull CommandArgument<E> enumValue(final @NotNull String name, final @NotNull Class<E> type) {
        return new CommandArgument<>(name, raw -> Enum.valueOf(type, raw.toUpperCase()), (s, p) -> {
            final List<String> list = new ArrayList<>();
            for (final E value : type.getEnumConstants()) list.add(value.name().toLowerCase());
            return list;
        }, false, null);
    }

    public static @NotNull CommandArgument<String> choice(final @NotNull String name, final @NotNull String... choices) {
        final List<String> list = Arrays.asList(choices);
        return new CommandArgument<>(name, raw -> {
            if (!list.contains(raw)) throw new IllegalArgumentException("not a valid choice");
            return raw;
        }, (s, p) -> list, false, null);
    }

    public static @NotNull CommandArgument<String> greedy(final @NotNull String name) {
        return new CommandArgument<>(name, Function.identity(), (s, p) -> List.of(), false, null);
    }

    public @NotNull CommandArgument<T> optional() {
        return new CommandArgument<>(name, parser, suggester, true, defaultValue);
    }

    public @NotNull CommandArgument<T> withDefault(final @NotNull T defaultValue) {
        return new CommandArgument<>(name, parser, suggester, true, defaultValue);
    }

    public @NotNull CommandArgument<T> suggests(final @NotNull BiFunction<CommandSender, String, List<String>> suggester) {
        return new CommandArgument<>(name, parser, suggester, optional, defaultValue);
    }

    private static @NotNull List<String> onlineNames() {
        final List<String> names = new ArrayList<>();
        for (final Player p : Bukkit.getOnlinePlayers()) names.add(p.getName());
        return names;
    }

    private static @NotNull List<String> materialNames() {
        final List<String> names = new ArrayList<>();
        for (final Material m : Material.values()) {
            if (!m.isLegacy()) names.add(m.name().toLowerCase());
        }
        return names;
    }
}
