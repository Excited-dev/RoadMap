package com.roadmap.common.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("roadmap.json");

    private static RoadMapConfig instance;

    public static RoadMapConfig getConfig() {
        if (instance == null) {
            load();
        }
        return instance;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                instance = GSON.fromJson(json, RoadMapConfig.class);
                if (instance == null) {
                    instance = RoadMapConfig.defaults();
                }
            } catch (Exception e) {
                instance = RoadMapConfig.defaults();
            }
        } else {
            instance = RoadMapConfig.defaults();
        }
        save();
    }

    public static void save() {
        if (instance == null) return;
        try {
            String json = GSON.toJson(instance);
            Path tempPath = CONFIG_PATH.resolveSibling("roadmap.json.tmp");
            Files.writeString(tempPath, json);
            Files.move(tempPath, CONFIG_PATH, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            // Silently fail - config will use defaults next time
        }
    }
}
