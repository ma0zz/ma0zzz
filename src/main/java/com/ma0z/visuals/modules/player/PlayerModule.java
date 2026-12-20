package com.ma0z.visuals.modules.player;

import com.ma0z.visuals.modules.render.RenderModule;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.ActionResult;

public class PlayerModule {
    public static void init() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient()) {
                RenderModule.onAttack(MinecraftClient.getInstance(), entity);
            }
            return ActionResult.PASS;
        });
    }
}
