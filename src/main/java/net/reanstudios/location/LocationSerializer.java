package net.reanstudios.location;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class LocationSerializer {

    private LocationSerializer() {
        throw new AssertionError();
    }

    public static @NotNull String serialize(final @NotNull Location location) {
        final World world = location.getWorld();
        return (world == null ? "null" : world.getName()) + ";"
                + location.getX() + ";"
                + location.getY() + ";"
                + location.getZ() + ";"
                + location.getYaw() + ";"
                + location.getPitch();
    }

    public static @Nullable Location deserialize(final @NotNull String input) {
        final String[] parts = input.split(";");
        if (parts.length < 4) return null;
        final World world = Bukkit.getWorld(parts[0]);
        if (world == null) return null;
        try {
            final double x = Double.parseDouble(parts[1]);
            final double y = Double.parseDouble(parts[2]);
            final double z = Double.parseDouble(parts[3]);
            final float yaw = parts.length > 4 ? Float.parseFloat(parts[4]) : 0f;
            final float pitch = parts.length > 5 ? Float.parseFloat(parts[5]) : 0f;
            return new Location(world, x, y, z, yaw, pitch);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
