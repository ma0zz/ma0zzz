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
    public boolean nametags = false;
    public boolean zoom = false;
    public boolean antiAfk = false;
    public boolean itemScroller = false;
    public boolean keybindOverlay = false;

    public String skinPhotoFile = "1.png";
    public float skinPhotoScale = 1.0f;

    public String capeFile = "1.png";

    public String wingsModel = "model1";
    public int wingsColor = 0xFFFFFF;
    public float wingsScale = 1.0f;

    public String hatModel = "hat1";
    public int hatColor = 0xFFFFFF;

    public String particleFile = "star.png";
    public int particleColor = 0xFFFFFF;
    public float particleSize = 1.0f;

    public float nametagSize = 1.0f;
    public int nametagColor = 0xFFFFFF;

    public float zoomSmoothness = 0.5f;
    public float zoomDistance = 1.5f;

    public int theme = 0;
    public String menuBackground = "";
    public float menuBlur = 0.0f;
    public int menuCornerRadius = 10;
    public int submenuColor = 0xFF141418;

    public int tintColor = 0xFFFFFF;
    public int borderColor = 0xFF26262E;
    public int accentColor = 0xFFE85B7A;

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
            Ma0zConfig cfg = GSON.fromJson(reader, Ma0zConfig.class);
            // Принудительно выключаем визуалы и itemScroller при загрузке,
            // чтобы старые конфиги не включали всё сразу.
            if (cfg != null) {
                cfg.skinPhoto = false;
                cfg.customCape = false;
                cfg.wings = false;
                cfg.hats = false;
                cfg.trailParticles = false;
                cfg.itemScroller = false;
                cfg.nametags = false;
                cfg.zoom = false;
                cfg.antiAfk = false;
                cfg.save();
                return cfg;
            }
            return new Ma0zConfig();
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
