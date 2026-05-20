package net.reanstudios.command;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public final class TabCompleteHelper {

    private TabCompleteHelper() {
        throw new AssertionError();
    }

    public static @NotNull List<String> filter(final @NotNull Collection<String> source, final @NotNull String partial) {
        final String lower = partial.toLowerCase(Locale.ROOT);
        final List<String> result = new ArrayList<>();
        for (final String value : source) {
            if (value.toLowerCase(Locale.ROOT).startsWith(lower)) result.add(value);
        }
        return result;
    }

    public static @NotNull List<String> playerNames(final @NotNull String partial) {
        final List<String> names = new ArrayList<>();
        for (final Player player : Bukkit.getOnlinePlayers()) names.add(player.getName());
        return filter(names, partial);
    }

    public static @NotNull List<String> worldNames(final @NotNull String partial) {
        final List<String> names = new ArrayList<>();
        for (final World world : Bukkit.getWorlds()) names.add(world.getName());
        return filter(names, partial);
    }

    public static @NotNull List<String> materials(final @NotNull String partial) {
        final List<String> names = new ArrayList<>();
        for (final Material material : Material.values()) {
            if (!material.isLegacy()) names.add(material.name().toLowerCase(Locale.ROOT));
        }
        return filter(names, partial);
    }

    public static <E extends Enum<E>> @NotNull List<String> enumValues(final @NotNull Class<E> type, final @NotNull String partial) {
        final List<String> names = new ArrayList<>();
        for (final E value : type.getEnumConstants()) names.add(value.name().toLowerCase(Locale.ROOT));
        return filter(names, partial);
    }

    public static @NotNull List<String> numbers(final int min, final int max, final @NotNull String partial) {
        final List<String> result = new ArrayList<>();
        for (int i = min; i <= max; i++) {
            final String s = String.valueOf(i);
            if (s.startsWith(partial)) result.add(s);
        }
        return result;
    }

    public static @NotNull List<String> of(final @NotNull String... values) {
        return List.of(values);
    }
}
