package com.ma0z.visuals.ui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public class ToggleWidget {
    public final int x, y, w, h;
    public boolean state;
    public final String label;

    public ToggleWidget(int x, int y, int w, int h, String label, boolean state) {
        this.x = x; this.y = y; this.w = w; this.h = h;
        this.label = label; this.state = state;
    }

    public void render(DrawContext ctx, TextRenderer tr, int mouseX, int mouseY) {
        // Фон плашки
        int bg = 0xFF1E1E24;
        ctx.fill(x, y, x + w, y + h, bg);
        // Рамка
        ctx.fill(x, y, x + w, y + 1, 0xFF2A2A32);
        ctx.fill(x, y + h - 1, x + w, y + h, 0xFF2A2A32);
        ctx.fill(x, y, x + 1, y + h, 0xFF2A2A32);
        ctx.fill(x + w - 1, y, x + w, y + h, 0xFF2A2A32);

        // Текст
        ctx.drawText(tr, label, x + 8, y + (h - 8) / 2, 0xFFFFFFFF, false);

        // Тумблер (справа)
        int tw = 24, th = 12;
        int tx = x + w - tw - 8;
        int ty = y + (h - th) / 2;
        int offColor = 0xFF55555F;
        int onColor = 0xFF3B82F6; // синий как на скрине
        ctx.fill(tx, ty, tx + tw, ty + th, state ? onColor : offColor);

        // Кружок
        int knobSize = 10;
        int kx = state ? tx + tw - knobSize - 1 : tx + 1;
        ctx.fill(kx, ty + 1, kx + knobSize, ty + 1 + knobSize, 0xFFFFFFFF);
    }

    public boolean mouseClicked(double mx, double my) {
        if (mx >= x && mx <= x + w && my >= y && my <= y + h) {
            state = !state;
            return true;
        }
        return false;
    }
}
