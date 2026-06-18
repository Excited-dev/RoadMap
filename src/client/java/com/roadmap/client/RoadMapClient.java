package com.roadmap.client;

import com.roadmap.RoadMapMod;
import com.roadmap.client.hud.MinimapHudElement;
import com.roadmap.client.keybind.KeyBindings;
import com.roadmap.client.minimap.ChunkColorSampler;
import com.roadmap.client.minimap.MinimapDataCache;
import com.roadmap.client.minimap.MinimapTextureBuffer;
import com.roadmap.common.config.ConfigManager;
import com.roadmap.common.config.RoadMapConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;

public class RoadMapClient implements ClientModInitializer {
    private static final Identifier MINIMAP_ID = Identifier.fromNamespaceAndPath(RoadMapMod.MOD_ID, "minimap");

    @Override
    public void onInitializeClient() {
        ConfigManager.load();
        RoadMapConfig config = ConfigManager.getConfig();

        KeyBindings.register();

        MinimapDataCache cache = new MinimapDataCache();
        ChunkColorSampler sampler = new ChunkColorSampler(cache);
        MinimapTextureBuffer textureBuffer = new MinimapTextureBuffer(config.minimapSize);
        MinimapHudElement minimap = new MinimapHudElement(config, cache, sampler, textureBuffer);

        HudElementRegistry.attachElementAfter(
            VanillaHudElements.BOSS_BAR,
            MINIMAP_ID,
            minimap
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            minimap.tick(client);

            while (KeyBindings.toggleMinimap.consumeClick()) {
                config.minimapEnabled = !config.minimapEnabled;
                ConfigManager.save();
            }
            while (KeyBindings.zoomIn.consumeClick()) {
                config.minimapZoom = Math.max(1, config.minimapZoom - 1);
                ConfigManager.save();
            }
            while (KeyBindings.zoomOut.consumeClick()) {
                config.minimapZoom = Math.min(8, config.minimapZoom + 1);
                ConfigManager.save();
            }
        });

        ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> {
            sampler.markChunkDirty(chunk.getPos().x(), chunk.getPos().z());
        });

        ClientChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> {
            cache.removeChunk(chunk.getPos().x(), chunk.getPos().z());
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            ConfigManager.save();
            sampler.shutdown();
            minimap.dispose();
        });

        RoadMapMod.LOGGER.info("RoadMap client initialized");
    }
}
