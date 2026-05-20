package net.reanstudios.hook;

import net.reanstudios.ReanAPI;
import net.reanstudios.hook.impl.PlaceholderHook;
import net.reanstudios.hook.impl.VaultHook;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class HookManager {

    private final ReanAPI api;
    private final Map<Class<? extends Hook>, Hook> hooks = new HashMap<>();

    public HookManager(final @NotNull ReanAPI api) {
        this.api = api;
        register(new VaultHook());
        register(new PlaceholderHook(api));
    }

    public void register(final @NotNull Hook hook) {
        hooks.put(hook.getClass(), hook);
        if (hook.isAvailable()) hook.onEnable();
    }

    @SuppressWarnings("unchecked")
    public <T extends Hook> @Nullable T get(final @NotNull Class<T> hookClass) {
        return (T) hooks.get(hookClass);
    }

    public boolean isAvailable(final @NotNull Class<? extends Hook> hookClass) {
        final Hook hook = hooks.get(hookClass);
        return hook != null && hook.isAvailable();
    }

    public void shutdown() {
        for (final Hook hook : hooks.values()) {
            if (hook.isAvailable()) hook.onDisable();
        }
        hooks.clear();
    }
}
