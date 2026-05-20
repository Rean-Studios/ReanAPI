package net.reanstudios.utility;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class RandomUtil {

    private RandomUtil() {
        throw new AssertionError();
    }

    public static int range(final int min, final int max) {
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }

    public static double range(final double min, final double max) {
        return ThreadLocalRandom.current().nextDouble(min, max);
    }

    public static <T> T element(final List<T> list) {
        if (list.isEmpty()) return null;
        return list.get(ThreadLocalRandom.current().nextInt(list.size()));
    }

    public static boolean chance(final double percent) {
        return ThreadLocalRandom.current().nextDouble() * 100 < percent;
    }
}
