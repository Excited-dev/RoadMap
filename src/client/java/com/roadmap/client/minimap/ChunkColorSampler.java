package com.roadmap.client.minimap;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;

public class ChunkColorSampler {
    private static final int CHUNK_SIZE = 16;
    private final MinimapDataCache cache;
    private final LongOpenHashSet dirtyChunks = new LongOpenHashSet();

    public ChunkColorSampler(MinimapDataCache cache) {
        this.cache = cache;
    }

    public void sampleChunk(int chunkX, int chunkZ) {
        Minecraft client = Minecraft.getInstance();
        Level level = client.level;
        if (level == null) return;

        int[] colors = new int[CHUNK_SIZE * CHUNK_SIZE];
        int[] heights = new int[CHUNK_SIZE * CHUNK_SIZE];
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int minY = level.getMinY();
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;

        for (int localX = 0; localX < CHUNK_SIZE; localX++) {
            int blockX = baseX + localX;
            for (int localZ = 0; localZ < CHUNK_SIZE; localZ++) {
                int blockZ = baseZ + localZ;
                int idx = localZ * CHUNK_SIZE + localX;
                heights[idx] = level.getHeight(Heightmap.Types.MOTION_BLOCKING, blockX, blockZ);
                colors[idx] = sampleBlockColor(level, blockX, blockZ, minY, heights[idx], pos);
            }
        }

        for (int localX = 0; localX < CHUNK_SIZE; localX++) {
            for (int localZ = 0; localZ < CHUNK_SIZE; localZ++) {
                int idx = localZ * CHUNK_SIZE + localX;
                int h = heights[idx];
                int hN = localZ > 0 ? heights[idx - CHUNK_SIZE] : h;
                int hW = localX > 0 ? heights[idx - 1] : h;
                float dN = h - hN;
                float dW = h - hW;
                float light = 1.0f + (dN + dW) * 0.025f;
                float elevation = 1.0f + Math.max(-0.25f, Math.min(0.2f, (h - 63) * 0.002f));
                float shade = Math.max(0.6f, Math.min(1.35f, light * elevation));

                int c = colors[idx];
                int r = Math.min(255, (int) (((c >> 16) & 0xFF) * shade));
                int g = Math.min(255, (int) (((c >> 8) & 0xFF) * shade));
                int b = Math.min(255, (int) ((c & 0xFF) * shade));
                colors[idx] = 0xFF000000 | (r << 16) | (g << 8) | b;
            }
        }

        cache.putChunk(chunkX, chunkZ, colors);
    }

    private int sampleBlockColor(Level level, int blockX, int blockZ, int minY, int surfaceY, BlockPos.MutableBlockPos pos) {
        if (surfaceY <= minY) {
            surfaceY = minY + level.getHeight();
        }

        for (int y = surfaceY; y >= minY; y--) {
            pos.set(blockX, y, blockZ);

            if (!level.isLoaded(pos)) {
                continue;
            }

            BlockState state = level.getBlockState(pos);

            if (state.isAir()) {
                continue;
            }

            MapColor mapColor = state.getMapColor(level, pos);
            if (mapColor != null && mapColor != MapColor.NONE) {
                return 0xFF000000 | (mapColor.col & 0xFFFFFF);
            }

            return 0xFF808080;
        }

        return 0xFF2D2D2D;
    }

    public void markChunkDirty(int chunkX, int chunkZ) {
        synchronized (dirtyChunks) {
            dirtyChunks.add(packChunkPos(chunkX, chunkZ));
        }
    }

    public int processDirtyChunks(int budget) {
        int processed = 0;
        synchronized (dirtyChunks) {
            var it = dirtyChunks.longIterator();
            while (it.hasNext() && processed < budget) {
                long key = it.nextLong();
                it.remove();
                int chunkX = (int) (key >> 32);
                int chunkZ = (int) key;
                sampleChunk(chunkX, chunkZ);
                processed++;
            }
        }
        return processed;
    }

    public void shutdown() {
        synchronized (dirtyChunks) {
            dirtyChunks.clear();
        }
    }

    private static long packChunkPos(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL);
    }
}
