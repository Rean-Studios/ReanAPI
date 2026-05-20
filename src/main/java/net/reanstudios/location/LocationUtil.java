package net.reanstudios.location;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public final class LocationUtil {

    private static final Set<Material> DEFAULT_UNSAFE = Set.of(
            Material.LAVA, Material.WATER, Material.FIRE, Material.SOUL_FIRE,
            Material.MAGMA_BLOCK, Material.CACTUS, Material.SWEET_BERRY_BUSH,
            Material.POWDER_SNOW, Material.WITHER_ROSE, Material.CAMPFIRE,
            Material.SOUL_CAMPFIRE, Material.POINTED_DRIPSTONE
    );

    private LocationUtil() {
        throw new AssertionError();
    }

    public static boolean hasMoved(final @NotNull Location from, final @NotNull Location to) {
        return from.getBlockX() != to.getBlockX()
                || from.getBlockY() != to.getBlockY()
                || from.getBlockZ() != to.getBlockZ();
    }

    public static boolean isSafe(final @NotNull Location location) {
        if (location.getWorld() == null) return false;
        final Block ground = location.getBlock().getRelative(0, -1, 0);
        final Block body = location.getBlock();
        final Block head = location.getBlock().getRelative(0, 1, 0);
        if (DEFAULT_UNSAFE.contains(ground.getType())) return false;
        if (!ground.getType().isSolid()) return false;
        return body.getType().isAir() && head.getType().isAir();
    }

    public static double distanceSquared2D(final @NotNull Location a, final @NotNull Location b) {
        final double dx = a.getX() - b.getX();
        final double dz = a.getZ() - b.getZ();
        return dx * dx + dz * dz;
    }
}
