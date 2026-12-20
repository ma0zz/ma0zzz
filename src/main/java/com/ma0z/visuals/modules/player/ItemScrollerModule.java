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
        if (client.player == null) return;

        if (!(client.currentScreen instanceof HandledScreen<?> screen)) {
            sourceSlot = -1;
            wasLeftPressed = false;
            return;
        }

        boolean leftPressed = GLFW.glfwGetMouseButton(
                client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;

        double mouseX = client.mouse.getX() * (double) client.getWindow().getScaledWidth() / (double) client.getWindow().getWidth();
        double mouseY = client.mouse.getY() * (double) client.getWindow().getScaledHeight() / (double) client.getWindow().getHeight();

        HandledScreenAccessor accessor = (HandledScreenAccessor) screen;

        if (leftPressed && !wasLeftPressed) {
            Slot focused = accessor.invokeGetSlotAt(mouseX, mouseY);
            if (focused != null) sourceSlot = focused.id;
        }

        if (leftPressed && sourceSlot != -1) {
            Slot focused = accessor.invokeGetSlotAt(mouseX, mouseY);
            if (focused != null && focused.id != sourceSlot && focused.hasStack()) {
                client.interactionManager.clickSlot(
                        screen.getScreenHandler().syncId,
                        sourceSlot,
                        0,
                        SlotActionType.QUICK_MOVE,
                        client.player
                );
                sourceSlot = focused.id;
            }
        }

        if (!leftPressed) sourceSlot = -1;
        wasLeftPressed = leftPressed;
    }
}
