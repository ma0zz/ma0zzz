package com.ma0z.visuals.modules.player;

import com.ma0z.visuals.Ma0zVisualsClient;
import com.ma0z.visuals.mixin.HandledScreenAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

public class ItemScrollerModule {
    private static int sourceSlot = -1;
    private static boolean wasLeftPressed = false;

    public static void tick(MinecraftClient client) {
        if (!Ma0zVisualsClient.config.itemScroller) return;
        if (client.player == null || client.interactionManager == null) return;

        if (!(client.currentScreen instanceof HandledScreen<?> screen)) {
            sourceSlot = -1;
            wasLeftPressed = false;
            return;
        }

        boolean leftPressed = GLFW.glfwGetMouseButton(
                client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;

        // Слот под курсором — Майнкрафт сам его обновляет
        Slot focused = ((HandledScreenAccessor) screen).getFocusedSlot();

        if (leftPressed && !wasLeftPressed) {
            if (focused != null) sourceSlot = focused.id;
        }

        if (leftPressed && sourceSlot != -1 && focused != null && focused.id != sourceSlot && focused.hasStack()) {
            client.interactionManager.clickSlot(
                    screen.getScreenHandler().syncId,
                    sourceSlot,
                    0,
                    SlotActionType.QUICK_MOVE,
                    client.player
            );
            sourceSlot = focused.id;
        }

        if (!leftPressed) sourceSlot = -1;
        wasLeftPressed = leftPressed;
    }
}
