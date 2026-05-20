package net.reanstudios.utility;

import org.bukkit.Chunk;
import org.bukkit.ChunkSnapshot;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public final class ChunkSnapshotUtil {

    private ChunkSnapshotUtil() {
        throw new AssertionError();
    }

    public static @NotNull CompletableFuture<ChunkSnapshot> getSnapshot(final @NotNull World world, final int chunkX, final int chunkZ, final boolean generate) {
        return world.getChunkAtAsync(chunkX, chunkZ, generate).thenApply(Chunk::getChunkSnapshot);
    }


}
