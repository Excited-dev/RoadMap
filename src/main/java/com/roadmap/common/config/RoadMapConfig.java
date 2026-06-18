package com.roadmap.common.config;

public class RoadMapConfig {
    public boolean minimapEnabled = true;
    public int minimapSize = 200;
    public int minimapZoom = 1;
    public boolean minimapRotation = true;
    public float minimapOpacity = 0.8f;
    public boolean minimapShowEntities = true;

    public boolean infoPanelEnabled = true;
    public int infoPanelX = 5;
    public int infoPanelY = 5;
    public float infoPanelOpacity = 0.7f;
    public boolean showCoords = true;
    public boolean showBiome = true;
    public boolean showDirection = true;
    public boolean showFps = true;
    public boolean showTime = true;
    public boolean showLight = true;

    public boolean statusEffectsEnabled = true;

    public static RoadMapConfig defaults() {
        return new RoadMapConfig();
    }
}
