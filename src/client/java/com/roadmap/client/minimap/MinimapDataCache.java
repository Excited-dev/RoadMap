package com.roadmap.client.minimap;

import java.util.concurrent.ConcurrentHashMap;

public class MinimapDataCache {
    private static final int CHUNK_SIZE = 16;
    private final ConcurrentHashMap<Long, int[]> chunkColors = new ConcurrentHashMap<>();

    public void putChunk(int chunkX, int chunkZ, int[] colors) {
        long key = packChunkPos(chunkX, chunkZ);
        chunkColors.put(key, colors);
    }

    public int[] getChunk(int chunkX, int chunkZ) {
        long key = packChunkPos(chunkX, chunkZ);
        return chunkColors.get(key);
    }

    public void removeChunk(int chunkX, int chunkZ) {
        long key = packChunkPos(chunkX, chunkZ);
        chunkColors.remove(key);
    }

    public void clear() {
        chunkColors.clear();
    }

    public int getColor(int blockX, int blockZ) {
        int chunkX = blockX >> 4;
        int chunkZ = blockZ >> 4;
        int[] colors = getChunk(chunkX, chunkZ);
        if (colors == null) {
            return 0xFF1A1A1A;
        }
        int localX = blockX & 15;
        int localZ = blockZ & 15;
        return colors[localZ * CHUNK_SIZE + localX];
    }

    private static long packChunkPos(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL);
    }
}
