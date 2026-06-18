package com.roadmap;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RoadMapMod implements ModInitializer {
    public static final String MOD_ID = "roadmap";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("RoadMap initialized!");
    }
}
