package com.ma0z.visuals.ui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public class CardWidget {
    public final int x, y, w, h;
    public final String id, title, subtitle;
    public boolean active;
    public boolean showGear;

    public CardWidget(int x, int y, int w, int h, String id, String title, String subtitle,
                      boolean active, boolean showGear) {
        this.x = x; this.y = y; this.w = w; this.h = h;
        this.id = id; this.title = title; this.subtitle = subtitle;
        this.active = active;
        this.showGear = showGear;
    }

    public void render(DrawContext ctx, TextRenderer tr, int mouseX, int mouseY,
                       int borderColor, int accentColor) {
        boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        int bg = active ? 0xFF2A2238 : (hover ? 0xFF1E1E24 : 0xFF141418);
        ctx.fill(x, y, x + w, y + h, bg);

        ctx.fill(x, y, x + w, y + 1, borderColor);
        ctx.fill(x, y + h - 1, x + w, y + h, borderColor);
        ctx.fill(x, y, x + 1, y + h, borderColor);
        ctx.fill(x + w - 1, y, x + w, y + h, borderColor);

        ctx.drawText(tr, title, x + 8, y + 8, 0xFFFFFFFF, true);
        ctx.drawText(tr, subtitle, x + 8, y + 24, 0xFF888888, false);
        ctx.drawText(tr, active ? "ВКЛ" : "ВЫКЛ", x + w - 30, y + 8,
                active ? accentColor : 0xFF555555, false);

        if (showGear) {
            ctx.drawText(tr, "⚙", x + w - 14, y + h - 14, 0xFFAAAAAA, false);
        }
    }

    public boolean mouseClicked(double mx, double my) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    public boolean gearClicked(double mx, double my) {
        if (!showGear) return false;
        return mx >= x + w - 18 && mx <= x + w && my >= y + h - 18 && my <= y + h;
    }
}
