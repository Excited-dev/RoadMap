package com.roadmap.client.minimap;

import com.mojang.blaze3d.platform.NativeImage;
import com.roadmap.RoadMapMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;

public class MinimapTextureBuffer {
    private static final int ARROW_SIZE = 48;

    private final int size;
    private final int[] pixels;
    private final int[] terrainPixels;
    private DynamicTexture texture;
    private Identifier textureId;
    private volatile boolean dirty = true;
    private float lastYaw = Float.MAX_VALUE;

    public MinimapTextureBuffer(int size) {
        this.size = size;
        this.pixels = new int[size * size];
        this.terrainPixels = new int[size * size];
        for (int i = 0; i < pixels.length; i++) {
            pixels[i] = 0xFF444444;
            terrainPixels[i] = 0xFF444444;
        }
    }

    public void updateFromCache(MinimapDataCache cache, int centerX, int centerZ, int zoom) {
        int halfSize = size / 2;
        boolean changed = false;

        for (int screenY = 0; screenY < size; screenY++) {
            int blockZ = centerZ + (screenY - halfSize) * zoom;
            int rowOffset = screenY * size;
            for (int screenX = 0; screenX < size; screenX++) {
                int blockX = centerX + (screenX - halfSize) * zoom;

                int color = cache.getColor(blockX, blockZ);
                int index = rowOffset + screenX;

                if (pixels[index] != color) {
                    pixels[index] = color;
                    terrainPixels[index] = color;
                    changed = true;
                }
            }
        }

        if (changed) {
            dirty = true;
        }
    }

    public void updateArrow(float yaw) {
        boolean needsRedraw = (yaw != lastYaw) || dirty;
        if (!needsRedraw) return;
        lastYaw = yaw;

        int texCenter = size / 2;
        int arrowHalf = ARROW_SIZE / 2;
        int offset = texCenter - arrowHalf;

        float ah = ARROW_SIZE / 2.0f;

        for (int ay = 0; ay < ARROW_SIZE; ay++) {
            int ty = ay + offset;
            if (ty < 0 || ty >= size) continue;
            int rowOff = ty * size;
            for (int ax = 0; ax < ARROW_SIZE; ax++) {
                int tx = ax + offset;
                if (tx < 0 || tx >= size) continue;

                int idx = rowOff + tx;
                pixels[idx] = terrainPixels[idx];

                float cdx = (ax + 0.5f) - ah;
                float cdy = (ay + 0.5f) - ah;
                float centerDist = (float) Math.sqrt(cdx * cdx + cdy * cdy);
                if (centerDist < 2.0f) {
                    float dotA = Math.min(1.0f, 2.0f - centerDist);
                    int terrain = pixels[idx];
                    int tr = (terrain >> 16) & 0xFF;
                    int tg = (terrain >> 8) & 0xFF;
                    int tb = terrain & 0xFF;
                    int fr = clamp((int) (tr * (1 - dotA) + 220 * dotA));
                    int fg = clamp((int) (tg * (1 - dotA) + 40 * dotA));
                    int fb = clamp((int) (tb * (1 - dotA) + 40 * dotA));
                    pixels[idx] = 0xFF000000 | (fr << 16) | (fg << 8) | fb;
                }
            }
        }

        dirty = true;
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }

    public void upload() {
        if (!dirty) return;

        if (texture == null) {
            textureId = Identifier.fromNamespaceAndPath(RoadMapMod.MOD_ID, "minimap");
            texture = new DynamicTexture("roadmap_minimap", size, size, false);
            Minecraft.getInstance().getTextureManager().register(textureId, texture);
        }

        NativeImage nativeImage = texture.getPixels();
        if (nativeImage != null) {
            long ptr = nativeImage.getPointer();
            ByteBuffer dst = MemoryUtil.memByteBuffer(ptr, pixels.length * 4);
            IntBuffer intDst = dst.order(ByteOrder.nativeOrder()).asIntBuffer();
            int len = pixels.length;
            for (int i = 0; i < len; i++) {
                int c = pixels[i];
                intDst.put(((c >>> 24) << 24) | ((c & 0xFF) << 16) | ((c >>> 8) & 0xFF00) | ((c >>> 16) & 0xFF));
            }
            intDst.flip();

            texture.upload();
        }

        dirty = false;
    }

    public Identifier getTextureId() {
        return textureId;
    }

    public com.mojang.blaze3d.textures.GpuTextureView getTextureView() {
        return texture != null ? texture.getTextureView() : null;
    }

    public int getSize() {
        return size;
    }

    public void dispose() {
        if (texture != null) {
            texture.close();
            texture = null;
        }
    }
}
