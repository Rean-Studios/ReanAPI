package net.reanstudios.database.impl;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import net.reanstudios.database.DatabaseCredentials;
import net.reanstudios.database.DatabaseProvider;
import org.jetbrains.annotations.NotNull;

public final class PostgresProvider extends DatabaseProvider {

    private final DatabaseCredentials credentials;

    public PostgresProvider(final @NotNull DatabaseCredentials credentials) {
        this.credentials = credentials;
    }

    @Override
    public void connect() {
        final HikariConfig config = new HikariConfig();
        final String base = "jdbc:postgresql://" + credentials.host() + ":" + credentials.port() + "/" + credentials.database();
        config.setJdbcUrl(credentials.extraParams() == null ? base : base + "?" + credentials.extraParams());
        config.setUsername(credentials.username());
        config.setPassword(credentials.password());
        config.setMaximumPoolSize(credentials.poolSize());
        config.setPoolName("ReanAPI-Postgres");
        config.setDriverClassName("org.postgresql.Driver");
        config.addDataSourceProperty("reWriteBatchedInserts", "true");

        this.dataSource = new HikariDataSource(config);
    }
}
