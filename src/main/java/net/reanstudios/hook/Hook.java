package net.reanstudios.hook;

import org.jetbrains.annotations.NotNull;

public interface Hook {

    @NotNull String name();

    boolean isAvailable();

    default void onEnable() {}

    default void onDisable() {}
}
