package net.reanstudios.scheduler;

import com.tcoded.folialib.wrapper.task.WrappedTask;
import net.reanstudios.ReanAPI;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public final class SchedulerService {

    private final ReanAPI api;

    public SchedulerService(final @NotNull ReanAPI api) {
        this.api = api;
    }

    public @NotNull WrappedTask sync(final @NotNull Runnable runnable) {
        return api.foliaLib().getScheduler().runNextTick(t -> runnable.run());
    }

    public @NotNull WrappedTask async(final @NotNull Runnable runnable) {
        return api.foliaLib().getScheduler().runAsync(t -> runnable.run());
    }

    public @NotNull WrappedTask laterSync(final @NotNull Runnable runnable, final long ticks) {
        return api.foliaLib().getScheduler().runLater(runnable, ticks);
    }

    public @NotNull WrappedTask laterAsync(final @NotNull Runnable runnable, final long ticks) {
        return api.foliaLib().getScheduler().runLaterAsync(runnable, ticks);
    }

    public @NotNull WrappedTask repeatSync(final @NotNull Runnable runnable, final long delay, final long period) {
        return api.foliaLib().getScheduler().runTimer(runnable, delay, period);
    }

    public @NotNull WrappedTask repeatAsync(final @NotNull Runnable runnable, final long delay, final long period) {
        return api.foliaLib().getScheduler().runTimerAsync(runnable, delay, period);
    }

    public @NotNull WrappedTask atEntity(final @NotNull Entity entity, final @NotNull Runnable runnable) {
        return api.foliaLib().getScheduler().runAtEntity(entity, runnable);
    }

    public @NotNull WrappedTask atEntityTimer(final @NotNull Entity entity, final @NotNull Runnable runnable, final long delay, final long period) {
        return api.foliaLib().getScheduler().runAtEntityTimer(entity, runnable, delay, period);
    }

    public @NotNull WrappedTask atLocation(final @NotNull Location location, final @NotNull Runnable runnable) {
        return api.foliaLib().getScheduler().runAtLocation(location, runnable);
    }

    public <T> @NotNull CompletableFuture<T> supplyAsync(final @NotNull java.util.function.Supplier<T> supplier) {
        final CompletableFuture<T> future = new CompletableFuture<>();
        async(() -> {
            try {
                future.complete(supplier.get());
            } catch (Throwable throwable) {
                future.completeExceptionally(throwable);
            }
        });
        return future;
    }

    public @NotNull CompletableFuture<Void> delayed(final long amount, final @NotNull TimeUnit unit, final @NotNull Runnable runnable) {
        final CompletableFuture<Void> future = new CompletableFuture<>();
        laterAsync(() -> {
            try {
                runnable.run();
                future.complete(null);
            } catch (Throwable throwable) {
                future.completeExceptionally(throwable);
            }
        }, unit.toMillis(amount) / 50L);
        return future;
    }
}
