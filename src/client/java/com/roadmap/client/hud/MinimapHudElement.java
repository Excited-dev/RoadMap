package com.roadmap.client.hud;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.roadmap.client.minimap.ChunkColorSampler;
import com.roadmap.client.minimap.MinimapDataCache;
import com.roadmap.client.minimap.MinimapTextureBuffer;
import com.roadmap.common.config.RoadMapConfig;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public class MinimapHudElement implements HudElement {
    private static final int DIRTY_CHUNK_BUDGET = 4;

    private final RoadMapConfig config;
    private final MinimapDataCache cache;
    private final ChunkColorSampler sampler;
    private final MinimapTextureBuffer textureBuffer;

    private RenderPipeline minimapPipeline;
    private GpuSampler linearSampler;
    private String cachedCoords = "";

    public MinimapHudElement(RoadMapConfig config, MinimapDataCache cache, ChunkColorSampler sampler, MinimapTextureBuffer textureBuffer) {
        this.config = config;
        this.cache = cache;
        this.sampler = sampler;
        this.textureBuffer = textureBuffer;
    }

    public void tick(Minecraft client) {
        if (client.player == null || !config.minimapEnabled) return;

        sampler.processDirtyChunks(DIRTY_CHUNK_BUDGET);

        int centerX = (int) client.player.getX();
        int centerY = (int) client.player.getY();
        int centerZ = (int) client.player.getZ();
        cachedCoords = centerX + ", " + centerY + ", " + centerZ;
        int zoom = config.minimapZoom;
        int halfSize = config.minimapSize / 2;

        int minChunkX = (centerX - halfSize * zoom) >> 4;
        int maxChunkX = (centerX + halfSize * zoom) >> 4;
        int minChunkZ = (centerZ - halfSize * zoom) >> 4;
        int maxChunkZ = (centerZ + halfSize * zoom) >> 4;

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (cache.getChunk(cx, cz) == null) {
                    sampler.sampleChunk(cx, cz);
                }
            }
        }

        textureBuffer.updateFromCache(cache, centerX, centerZ, zoom);
        textureBuffer.updateArrow(client.player.getYRot());
    }

    private void ensurePipeline() {
        if (minimapPipeline != null) return;

        minimapPipeline = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("roadmap", "minimap_circle"))
            .withVertexShader(Identifier.fromNamespaceAndPath("roadmap", "core/minimap"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("roadmap", "core/minimap"))
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS)
            .build();

        linearSampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!config.minimapEnabled) return;

        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        int size = config.minimapSize;
        int x = 15;
        int y = 15;

        textureBuffer.upload();
        ensurePipeline();

        int texSize = textureBuffer.getSize();
        graphics.blit(minimapPipeline, textureBuffer.getTextureId(), x, y, 0.0f, 0.0f, size, size, texSize, texSize);

        Font font = client.font;
        int textWidth = font.width(cachedCoords);
        int textX = x + (size - textWidth) / 2;
        int textY = y + size + 4;
        graphics.fill(textX - 3, textY - 2, textX + textWidth + 3, textY + font.lineHeight + 1, 0x80000000);
        graphics.text(font, cachedCoords, textX, textY, 0xFFEEEEEE, true);
    }

    public void dispose() {
        textureBuffer.dispose();
    }
}
