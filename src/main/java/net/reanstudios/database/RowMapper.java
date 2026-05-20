package net.reanstudios.database;

import org.jetbrains.annotations.NotNull;

import java.sql.ResultSet;
import java.sql.SQLException;

@FunctionalInterface
public interface RowMapper<T> {

    @NotNull T map(final @NotNull ResultSet resultSet) throws SQLException;
}
