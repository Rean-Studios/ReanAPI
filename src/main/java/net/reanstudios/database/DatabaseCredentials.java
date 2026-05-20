package net.reanstudios.database;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record DatabaseCredentials(
        @NotNull String host,
        int port,
        @NotNull String database,
        @NotNull String username,
        @NotNull String password,
        int poolSize,
        @Nullable String extraParams
) {

    public DatabaseCredentials {
        if (poolSize < 1) throw new IllegalArgumentException("poolSize must be >= 1");
    }

    public static @NotNull DatabaseCredentials of(final @NotNull String host, final int port, final @NotNull String database, final @NotNull String username, final @NotNull String password) {
        return new DatabaseCredentials(host, port, database, username, password, 10, null);
    }

    public @NotNull DatabaseCredentials withPoolSize(final int poolSize) {
        return new DatabaseCredentials(host, port, database, username, password, poolSize, extraParams);
    }

    public @NotNull DatabaseCredentials withExtraParams(final @NotNull String extra) {
        return new DatabaseCredentials(host, port, database, username, password, poolSize, extra);
    }
}
