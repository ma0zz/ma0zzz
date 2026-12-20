package com.ma0z.visuals.ui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public class CardWidget {
    public final int x, y, w, h;
    public final String id, title, subtitle;
    public boolean active;

    public CardWidget(int x, int y, int w, int h, String id, String title, String subtitle, boolean active) {
        this.x = x; this.y = y; this.w = w; this.h = h;
        this.id = id; this.title = title; this.subtitle = subtitle;
        this.active = active;
    }

    public void render(DrawContext ctx, TextRenderer tr, int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        int bg = active ? 0xFF2A2238 : (hover ? 0xFF1E1E24 : 0xFF141418);
        ctx.fill(x, y, x + w, y + h, bg);

        // Рамка
        ctx.fill(x, y, x + w, y + 1, 0xFF26262E);
        ctx.fill(x, y + h - 1, x + w, y + h, 0xFF26262E);
        ctx.fill(x, y, x + 1, y + h, 0xFF26262E);
        ctx.fill(x + w - 1, y, x + w, y + h, 0xFF26262E);

        ctx.drawText(tr, title, x + 10, y + 10, 0xFFFFFFFF, true);
        ctx.drawText(tr, subtitle, x + 10, y + 28, 0xFF888888, false);
        ctx.drawText(tr, active ? "ВКЛ" : "ВЫКЛ", x + w - 40, y + 10,
                active ? 0xFFE85B7A : 0xFF555555, false);
    }

    public boolean mouseClicked(double mx, double my) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
