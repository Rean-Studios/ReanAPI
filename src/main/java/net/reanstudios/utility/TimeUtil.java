package net.reanstudios.utility;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

public final class TimeUtil {

    private TimeUtil() {
        throw new AssertionError();
    }

    public static @Nullable Duration parse(final @NotNull String input) {
        if (input.isBlank()) return null;
        final String trimmed = input.trim().toLowerCase();
        long totalMillis = 0L;
        final StringBuilder buffer = new StringBuilder();

        for (int i = 0; i < trimmed.length(); i++) {
            final char c = trimmed.charAt(i);
            if (Character.isDigit(c)) {
                buffer.append(c);
                continue;
            }
            if (buffer.isEmpty()) return null;
            final long value = Long.parseLong(buffer.toString());
            buffer.setLength(0);
            totalMillis += switch (c) {
                case 'd' -> value * 86_400_000L;
                case 'h' -> value * 3_600_000L;
                case 'm' -> value * 60_000L;
                case 's' -> value * 1_000L;
                case 't' -> value * 50L;
                default -> throw new IllegalArgumentException("Unknown unit: " + c);
            };
        }
        if (!buffer.isEmpty()) totalMillis += Long.parseLong(buffer.toString()) * 1_000L;
        return Duration.ofMillis(totalMillis);
    }

    public static @NotNull String format(final @NotNull Duration duration) {
        long seconds = duration.getSeconds();
        if (seconds < 1) return "0s";

        final long days = seconds / 86_400L;
        seconds %= 86_400L;
        final long hours = seconds / 3_600L;
        seconds %= 3_600L;
        final long minutes = seconds / 60L;
        seconds %= 60L;

        final StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append("d ");
        if (hours > 0) sb.append(hours).append("h ");
        if (minutes > 0) sb.append(minutes).append("m ");
        if (seconds > 0) sb.append(seconds).append("s");
        return sb.toString().trim();
    }

    public static @NotNull String formatShort(final @NotNull Duration duration) {
        final long seconds = duration.getSeconds();
        if (seconds < 60) return seconds + "s";
        if (seconds < 3_600) return (seconds / 60L) + "m";
        if (seconds < 86_400) return (seconds / 3_600L) + "h";
        return (seconds / 86_400L) + "d";
    }

    public static long ticksToMillis(final long ticks) {
        return ticks * 50L;
    }

    public static long millisToTicks(final long millis) {
        return millis / 50L;
    }

    public static long secondsToTicks(final long seconds) {
        return seconds * 20L;
    }
}
