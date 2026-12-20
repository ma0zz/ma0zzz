package com.ma0z.visuals;

import com.ma0z.visuals.config.Ma0zConfig;
import com.ma0z.visuals.modules.player.ItemScrollerModule;
import com.ma0z.visuals.modules.player.PlayerModule;
import com.ma0z.visuals.modules.render.RenderModule;
import com.ma0z.visuals.particle.ModParticles;
import com.ma0z.visuals.ui.VisualsScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class Ma0zVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "ma0zvisuals";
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
            ItemScrollerModule.tick(client);
        });

        PlayerModule.init();
        ModParticles.init();
    }
}
