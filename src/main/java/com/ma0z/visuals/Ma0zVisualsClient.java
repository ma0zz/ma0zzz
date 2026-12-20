package com.ma0z.visuals;

import com.ma0z.visuals.config.Ma0zConfig;
import com.ma0z.visuals.modules.player.PlayerModule;
import com.ma0z.visuals.modules.render.RenderModule;
import com.ma0z.visuals.particle.ModParticles;
import com.ma0z.visuals.ui.VisualsScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.File;
import java.io.FileInputStream;

public class Ma0zVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "ma0zvisuals";

    public static final Identifier TEX_SKINPHOTO = Identifier.of(MOD_ID, "textures/entity/skinphoto.png");
    public static final Identifier TEX_WINGS = Identifier.of(MOD_ID, "textures/entity/wings.png");
    public static final Identifier TEX_CAPE = Identifier.of(MOD_ID, "textures/entity/cape.png");
    public static final Identifier TEX_HAT = Identifier.of(MOD_ID, "textures/entity/hat.png");

    public static Ma0zConfig config;
    private static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        config = Ma0zConfig.load();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ma0zvisuals.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.ma0zvisuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new VisualsScreen());
                }
            }
            RenderModule.tick(client);
        });

        PlayerModule.init();
        ModParticles.init();
        reloadAllTextures();
    }

    public static void reloadAllTextures() {
        loadConfigTexture("config/ma0zvisuals/skinphotos/" + config.skinPhotoFile, TEX_SKINPHOTO);
        loadConfigTexture("config/ma0zvisuals/capes/" + config.capeFile, TEX_CAPE);
        loadConfigTexture("config/ma0zvisuals/wings/" + config.wingsFile, TEX_WINGS);
        loadConfigTexture("config/ma0zvisuals/hats/" + config.hatFile, TEX_HAT);
    }

    private static void loadConfigTexture(String path, Identifier id) {
        try {
            File f = new File(path);
            if (!f.exists()) return;
            try (FileInputStream fis = new FileInputStream(f)) {
                NativeImage img = NativeImage.read(fis);
                NativeImageBackedTexture tex = new NativeImageBackedTexture(img);
                MinecraftClient.getInstance().getTextureManager().registerTexture(id, tex);
                tex.upload(); // <-- БЕЗ ЭТОГО ТЕКСТУРА ПУСТАЯ!
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
