package com.ma0z.visuals.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class KeybindsScreen extends Screen {
    private static final int BG = 0xFF0D0D10;
    private static final int PANEL = 0xFF141418;

    public KeybindsScreen() {
        super(Text.literal("Keybinds"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, BG);
        ctx.drawText(this.textRenderer, "Keybinds (ma0z visuals)", 20, 20, 0xFFFFFFFF, true);
        ctx.drawText(this.textRenderer, "Menu: Right Shift", 20, 60, 0xFFAAAAAA, false);
        ctx.drawText(this.textRenderer, "Zoom: Z", 20, 80, 0xFFAAAAAA, false);
        ctx.drawText(this.textRenderer, "Toggle Skin Photo: K", 20, 100, 0xFFAAAAAA, false);
        ctx.fill(20, this.height - 40, 140, this.height - 15, 0xFF2A1418);
        ctx.drawText(this.textRenderer, "Назад", 60, this.height - 32, 0xFFFF5555, false);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (mx >= 20 && mx <= 140 && my >= this.height - 40 && my <= this.height - 15) {
            this.close();
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
