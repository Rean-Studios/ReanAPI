package net.reanstudios.cooldown;

import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class CooldownService<K> {

    private final Map<K, Long> cooldowns = new ConcurrentHashMap<>();

    public void apply(final @NotNull K key, final @NotNull Duration duration) {
        cooldowns.put(key, System.currentTimeMillis() + duration.toMillis());
    }

    public boolean isOnCooldown(final @NotNull K key) {
        final Long expiry = cooldowns.get(key);
        if (expiry == null) return false;
        if (System.currentTimeMillis() >= expiry) {
            cooldowns.remove(key);
            return false;
        }
        return true;
    }

    public long remainingMillis(final @NotNull K key) {
        final Long expiry = cooldowns.get(key);
        if (expiry == null) return 0L;
        final long remaining = expiry - System.currentTimeMillis();
        return Math.max(0L, remaining);
    }

    public long remainingSeconds(final @NotNull K key) {
        return (remainingMillis(key) + 999L) / 1000L;
    }

    public @NotNull Duration remaining(final @NotNull K key) {
        return Duration.ofMillis(remainingMillis(key));
    }

    public void clear(final @NotNull K key) {
        cooldowns.remove(key);
    }

    public void clearAll() {
        cooldowns.clear();
    }

    public int size() {
        return cooldowns.size();
    }
}
