package net.reanstudios.database.impl;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import net.reanstudios.database.DatabaseProvider;
import org.jetbrains.annotations.NotNull;

import java.io.File;

public class SqliteProvider extends DatabaseProvider {

    private final File file;

    public SqliteProvider(final @NotNull File file) {
        this.file = file;
    }

    @Override
    public void connect() {
        if (!file.getParentFile().exists()) file.getParentFile().mkdirs();

        final HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:sqlite:" + file.getAbsolutePath());
        config.setMaximumPoolSize(1);
        config.setMinimumIdle(1);
        config.setConnectionTestQuery("SELECT 1");
        config.setPoolName("ReanAPI-SQLite");

        this.dataSource = new HikariDataSource(config);
    }
}
