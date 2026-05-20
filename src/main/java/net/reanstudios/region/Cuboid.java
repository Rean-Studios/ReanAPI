package net.reanstudios.region;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class Cuboid implements Iterable<Block> {

    private final @NotNull String worldName;
    private final int minX;
    private final int minY;
    private final int minZ;
    private final int maxX;
    private final int maxY;
    private final int maxZ;

    public Cuboid(final @NotNull Location pointA, final @NotNull Location pointB) {
        if (pointA.getWorld() == null || pointB.getWorld() == null) {
            throw new IllegalArgumentException("Locations must have a world");
        }
        if (!pointA.getWorld().equals(pointB.getWorld())) {
            throw new IllegalArgumentException("Locations must be in the same world");
        }
        this.worldName = pointA.getWorld().getName();
        this.minX = Math.min(pointA.getBlockX(), pointB.getBlockX());
        this.minY = Math.min(pointA.getBlockY(), pointB.getBlockY());
        this.minZ = Math.min(pointA.getBlockZ(), pointB.getBlockZ());
        this.maxX = Math.max(pointA.getBlockX(), pointB.getBlockX());
        this.maxY = Math.max(pointA.getBlockY(), pointB.getBlockY());
        this.maxZ = Math.max(pointA.getBlockZ(), pointB.getBlockZ());
    }

    public @NotNull World world() {
        final World world = Bukkit.getWorld(worldName);
        if (world == null) throw new IllegalStateException("World no longer loaded: " + worldName);
        return world;
    }

    public boolean contains(final @NotNull Location location) {
        if (location.getWorld() == null || !location.getWorld().getName().equals(worldName)) return false;
        return location.getX() >= minX && location.getX() <= maxX + 1
                && location.getY() >= minY && location.getY() <= maxY + 1
                && location.getZ() >= minZ && location.getZ() <= maxZ + 1;
    }

    public boolean contains(final @NotNull Player player) {
        return contains(player.getLocation());
    }

    public boolean contains(final @NotNull Vector vector) {
        return vector.getX() >= minX && vector.getX() <= maxX + 1
                && vector.getY() >= minY && vector.getY() <= maxY + 1
                && vector.getZ() >= minZ && vector.getZ() <= maxZ + 1;
    }

    public long volume() {
        return (long) sizeX() * sizeY() * sizeZ();
    }

    public int sizeX() { return maxX - minX + 1; }
    public int sizeY() { return maxY - minY + 1; }
    public int sizeZ() { return maxZ - minZ + 1; }

    public @NotNull Location min() {
        return new Location(world(), minX, minY, minZ);
    }

    public @NotNull Location max() {
        return new Location(world(), maxX, maxY, maxZ);
    }

    public @NotNull Location center() {
        return new Location(world(),
                (minX + maxX) / 2.0 + 0.5,
                (minY + maxY) / 2.0 + 0.5,
                (minZ + maxZ) / 2.0 + 0.5);
    }

    public @NotNull List<Block> blocks() {
        final List<Block> list = new ArrayList<>();
        final World world = world();
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    list.add(world.getBlockAt(x, y, z));
                }
            }
        }
        return list;
    }

    public @NotNull List<Player> playersInside() {
        final List<Player> list = new ArrayList<>();
        for (final Player player : world().getPlayers()) {
            if (contains(player)) list.add(player);
        }
        return list;
    }

    public @NotNull Cuboid expand(final int amount) {
        final World world = world();
        return new Cuboid(
                new Location(world, minX - amount, minY - amount, minZ - amount),
                new Location(world, maxX + amount, maxY + amount, maxZ + amount)
        );
    }

    @Override
    public @NotNull Iterator<Block> iterator() {
        return blocks().iterator();
    }
}
