package com.roadmap.client.hud;

import com.roadmap.common.config.RoadMapConfig;
import com.roadmap.common.util.DirectionUtil;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class InfoPanelElement implements HudElement {
    private final RoadMapConfig config;

    private String cachedCoords = "";
    private String cachedBiome = "";
    private String cachedDirection = "";
    private String cachedFps = "";
    private String cachedTime = "";
    private String cachedLight = "";

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public InfoPanelElement(RoadMapConfig config) {
        this.config = config;
    }

    public void tick(Minecraft client) {
        if (client.player == null || client.level == null) return;

        if (config.showCoords) {
            int x = (int) client.player.getX();
            int y = (int) client.player.getY();
            int z = (int) client.player.getZ();
            cachedCoords = String.format("%d, %d, %d", x, y, z);
        }

        if (config.showBiome) {
            BlockPos pos = client.player.blockPosition();
            String biomeName = client.level.getBiome(pos).unwrapKey()
                .map(key -> key.identifier().getPath())
                .orElseGet(() -> "unknown");
            cachedBiome = biomeName;
        }

        if (config.showDirection) {
            float yaw = client.player.getYRot();
            cachedDirection = DirectionUtil.getCardinalDirection(yaw);
        }

        if (config.showFps) {
            cachedFps = client.getFps() + " FPS";
        }

        if (config.showTime) {
            cachedTime = LocalTime.now().format(TIME_FORMAT);
        }

        if (config.showLight) {
            BlockPos pos = client.player.blockPosition();
            int light = client.level.getBrightness(LightLayer.BLOCK, pos);
            int skyLight = client.level.getBrightness(LightLayer.SKY, pos);
            cachedLight = light + "/" + skyLight;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!config.infoPanelEnabled) return;

        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        Font font = client.font;
        int x = config.infoPanelX;
        int y = config.infoPanelY;
        int lineHeight = font.lineHeight + 3;

        int alpha = (int) (config.infoPanelOpacity * 255);
        int bgColor = (alpha << 24);
        int borderColor = ((int)(alpha * 0.8f) << 24) | 0x2A2A2A;

        int panelWidth = 140;
        int lineCount = countEnabledLines();
        int panelHeight = lineCount * lineHeight + 12;

        graphics.fill(x - 4, y - 4, x + panelWidth + 4, y + panelHeight, borderColor);
        graphics.fill(x - 3, y - 3, x + panelWidth + 3, y + panelHeight - 1, bgColor);

        int currentY = y + 2;

        if (config.showDirection) {
            graphics.text(font, cachedDirection, x, currentY, 0xFFFF8888, true);
            currentY += lineHeight;
        }

        if (config.showCoords) {
            graphics.text(font, cachedCoords, x, currentY, 0xFFEEEEEE, true);
            currentY += lineHeight;
        }

        if (config.showBiome) {
            graphics.text(font, cachedBiome, x, currentY, 0xFF88FF88, true);
            currentY += lineHeight;
        }

        if (config.showFps) {
            int fpsColor = client.getFps() > 60 ? 0xFF88FF88 : (client.getFps() > 30 ? 0xFFFFFF88 : 0xFFFF8888);
            graphics.text(font, cachedFps, x, currentY, fpsColor, true);
            currentY += lineHeight;
        }

        if (config.showTime) {
            graphics.text(font, cachedTime, x, currentY, 0xFF88CCFF, true);
            currentY += lineHeight;
        }

        if (config.showLight) {
            graphics.text(font, cachedLight, x, currentY, 0xFFFFCC88, true);
        }
    }

    private int countEnabledLines() {
        int count = 0;
        if (config.showDirection) count++;
        if (config.showCoords) count++;
        if (config.showBiome) count++;
        if (config.showFps) count++;
        if (config.showTime) count++;
        if (config.showLight) count++;
        return count;
    }
}
