package net.reanstudios.utility;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class NumberUtil {

    private static final DecimalFormat DECIMAL = new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.US));
    private static final DecimalFormat WHOLE = new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.US));
    private static final String[] SUFFIXES = {"", "k", "M", "B", "T", "Qa", "Qi"};

    private NumberUtil() {
        throw new AssertionError();
    }

    public static @NotNull String format(final double value) {
        return DECIMAL.format(value);
    }

    public static @NotNull String format(final long value) {
        return WHOLE.format(value);
    }

    public static @NotNull String compact(final double value) {
        if (value < 1000.0) return DECIMAL.format(value);
        final int exp = (int) (Math.log10(Math.abs(value)) / 3.0);
        final int safeExp = Math.min(exp, SUFFIXES.length - 1);
        final double scaled = value / Math.pow(1000.0, safeExp);
        return new DecimalFormat("#0.##", DecimalFormatSymbols.getInstance(Locale.US)).format(scaled) + SUFFIXES[safeExp];
    }

    public static @Nullable Integer parseInt(final @NotNull String input) {
        try {
            return Integer.parseInt(input.trim());
        } catch (final NumberFormatException ex) {
            return null;
        }
    }

    public static @Nullable Long parseLong(final @NotNull String input) {
        try {
            return Long.parseLong(input.trim());
        } catch (final NumberFormatException ex) {
            return null;
        }
    }

    public static @Nullable Double parseDouble(final @NotNull String input) {
        try {
            return Double.parseDouble(input.trim());
        } catch (final NumberFormatException ex) {
            return null;
        }
    }

    public static int clamp(final int value, final int min, final int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static double clamp(final double value, final double min, final double max) {
        return Math.max(min, Math.min(max, value));
    }

    public static long clamp(final long value, final long min, final long max) {
        return Math.max(min, Math.min(max, value));
    }

    public static @NotNull String roman(final int value) {
        if (value < 1 || value > 3999) return String.valueOf(value);
        final int[] nums = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        final String[] glyphs = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
        final StringBuilder sb = new StringBuilder();
        int remaining = value;
        for (int i = 0; i < nums.length; i++) {
            while (remaining >= nums[i]) {
                sb.append(glyphs[i]);
                remaining -= nums[i];
            }
        }
        return sb.toString();
    }

    public static @NotNull String ordinal(final int value) {
        final int mod100 = value % 100;
        if (mod100 >= 11 && mod100 <= 13) return value + "th";
        return switch (value % 10) {
            case 1 -> value + "st";
            case 2 -> value + "nd";
            case 3 -> value + "rd";
            default -> value + "th";
        };
    }

    public static int percent(final long part, final long total) {
        if (total == 0L) return 0;
        return (int) Math.round(((double) part / (double) total) * 100.0);
    }
}
