package com.example.visualsnow;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class SnowConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("visual_snow.json");

    public boolean enabled = true;
    public boolean everywhere = true; // true = в любом биоме, false = только в холодных биомах
    public boolean onlyWhenRaining = false; // true = только при ванильном дожде/снеге
    public int particlesPerTick = 8; // плотность снежинок вокруг игрока за тик
    public int spawnRadius = 18; // горизонтальный радиус спавна частиц

    public static SnowConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                SnowConfig loaded = GSON.fromJson(json, SnowConfig.class);
                if (loaded != null) {
                    loaded.clamp();
                    return loaded;
                }
            } catch (IOException e) {
                VisualSnowMod.LOGGER.warn("Не удалось прочитать конфиг visual_snow.json, используем значения по умолчанию", e);
            }
        }
        SnowConfig config = new SnowConfig();
        config.save();
        return config;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
        } catch (IOException e) {
            VisualSnowMod.LOGGER.warn("Не удалось сохранить конфиг visual_snow.json", e);
        }
    }

    private void clamp() {
        if (particlesPerTick < 1) particlesPerTick = 1;
        if (particlesPerTick > 64) particlesPerTick = 64;
        if (spawnRadius < 4) spawnRadius = 4;
        if (spawnRadius > 48) spawnRadius = 48;
    }
}
