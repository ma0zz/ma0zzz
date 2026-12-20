package com.ma0z.visuals.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class Ma0zConfig {
    public boolean skinPhoto = false;
    public boolean customCape = false;
    public boolean wings = false;
    public boolean hats = false;
    public boolean trailParticles = false;
    public boolean nametags = true;
    public boolean zoom = false;
    public boolean antiAfk = false;

    public String skinPhotoFile = "1.png";
    public String particleType = "star.png";

    // Цвета
    public int tintColor = 0xFFFFFF;
    public int borderColor = 0xFF26262E;
    public int accentColor = 0xFFE85B7A;
    public int submenuColor = 0xFF141418;

    // Размеры и прочее
    public float particleSize = 1.0f;
    public float wingScale = 1.0f;
    public int theme = 0;

    // Оформление окна меню
    public int menuCornerRadius = 10;
    public float menuBlur = 0.0f;
    public String menuBackground = "";
    public boolean blurEnabled = false;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = new File(
            FabricLoader.getInstance().getConfigDir().toFile(),
            "ma0zvisuals/config.json"
    );

    public static Ma0zConfig load() {
        if (!FILE.exists()) {
            Ma0zConfig cfg = new Ma0zConfig();
            cfg.save();
            return cfg;
        }
        try (FileReader reader = new FileReader(FILE)) {
            return GSON.fromJson(reader, Ma0zConfig.class);
        } catch (Exception e) {
            return new Ma0zConfig();
        }
    }

    public void save() {
        try {
            FILE.getParentFile().mkdirs();
            try (FileWriter writer = new FileWriter(FILE)) {
                GSON.toJson(this, writer);
            }
        } catch (Exception ignored) {}
    }
}
