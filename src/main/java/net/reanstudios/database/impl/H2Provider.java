package net.reanstudios.database.impl;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import net.reanstudios.database.DatabaseProvider;
import org.jetbrains.annotations.NotNull;

import java.io.File;

public final class H2Provider extends DatabaseProvider {

    private final File file;
    private final boolean inMemory;

    public H2Provider(final @NotNull File file) {
        this.file = file;
        this.inMemory = false;
    }

    private H2Provider() {
        this.file = new File("memory");
        this.inMemory = true;
    }

    public static @NotNull H2Provider inMemory() {
        return new H2Provider();
    }

    @Override
    public void connect() {
        if (!inMemory && !file.getParentFile().exists()) file.getParentFile().mkdirs();

        final HikariConfig config = new HikariConfig();
        if (inMemory) {
            config.setJdbcUrl("jdbc:h2:mem:reanapi;DB_CLOSE_DELAY=-1;MODE=MySQL");
        } else {
            config.setJdbcUrl("jdbc:h2:file:" + file.getAbsolutePath() + ";MODE=MySQL");
        }
        config.setMaximumPoolSize(5);
        config.setPoolName("ReanAPI-H2");
        config.setDriverClassName("org.h2.Driver");

        this.dataSource = new HikariDataSource(config);
    }
}
