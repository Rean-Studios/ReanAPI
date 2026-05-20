package net.reanstudios.event;

import net.reanstudios.ReanAPI;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public final class EventBus {

    private final ReanAPI api;

    public EventBus(final @NotNull ReanAPI api) {
        this.api = api;
    }

    public <T extends Event> void listen(final @NotNull Class<T> eventClass, final @NotNull Consumer<T> handler) {
        listen(eventClass, EventPriority.NORMAL, false, handler);
    }

    public <T extends Event> void listen(final @NotNull Class<T> eventClass, final @NotNull EventPriority priority, final boolean ignoreCancelled, final @NotNull Consumer<T> handler) {
        Bukkit.getPluginManager().registerEvent(eventClass, new Listener() {}, priority, (listener, event) -> {
            if (eventClass.isInstance(event)) handler.accept(eventClass.cast(event));
        }, api.plugin(), ignoreCancelled);
    }

    public void register(final @NotNull Listener listener) {
        api.plugin().getServer().getPluginManager().registerEvents(listener, api.plugin());
    }

    public void call(final @NotNull Event event) {
        Bukkit.getPluginManager().callEvent(event);
    }
}
