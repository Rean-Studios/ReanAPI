package net.reanstudios.database.impl;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import net.reanstudios.database.DatabaseCredentials;
import net.reanstudios.database.DatabaseProvider;
import org.jetbrains.annotations.NotNull;

public final class MariaDbProvider extends DatabaseProvider {

    private final DatabaseCredentials credentials;

    public MariaDbProvider(final @NotNull DatabaseCredentials credentials) {
        this.credentials = credentials;
    }

    @Override
    public void connect() {
        final HikariConfig config = new HikariConfig();
        final String base = "jdbc:mariadb://" + credentials.host() + ":" + credentials.port() + "/" + credentials.database();
        final String defaults = "useSSL=false&autoReconnect=true&characterEncoding=utf8";
        final String params = credentials.extraParams() == null ? defaults : defaults + "&" + credentials.extraParams();
        config.setJdbcUrl(base + "?" + params);
        config.setUsername(credentials.username());
        config.setPassword(credentials.password());
        config.setMaximumPoolSize(credentials.poolSize());
        config.setPoolName("ReanAPI-MariaDB");
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");

        this.dataSource = new HikariDataSource(config);
    }
}
