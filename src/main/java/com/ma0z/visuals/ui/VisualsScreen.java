package com.ma0z.visuals.ui;

import com.ma0z.visuals.Ma0zVisualsClient;
import com.ma0z.visuals.config.Ma0zConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class VisualsScreen extends Screen {
    private static final int BG = 0xFF0D0D10;
    private static final int PANEL = 0xFF141418;
    private static final int BORDER = 0xFF26262E;

    private final List<CardWidget> cards = new ArrayList<>();

    public VisualsScreen() {
        super(Text.literal("ma0z visuals"));
    }

    @Override
    protected void init() {
        cards.clear();
        Ma0zConfig cfg = Ma0zVisualsClient.config;

        int cardW = 180, cardH = 60;
        int startX = 230, startY = 90;
        int col = 0, row = 0;

        Object[][] data = {
                {"skinPhoto", "Skin Photo", "Фото на скин", cfg.skinPhoto},
                {"customCape", "Custom Cape", "Плащ", cfg.customCape},
                {"wings", "Wings", "Крылья", cfg.wings},
                {"hats", "Hats", "Шляпы", cfg.hats},
                {"trailParticles", "Trail Particles", "Частицы", cfg.trailParticles},
                {"nametags", "Nametags", "Ники над головой", cfg.nametags},
                {"zoom", "Zoom", "Приближение", cfg.zoom},
                {"antiAfk", "Anti AFK", "Микро-поворот", cfg.antiAfk}
        };

        for (Object[] d : data) {
            int x = startX + col * (cardW + 14);
            int y = startY + row * (cardH + 14);
            cards.add(new CardWidget(x, y, cardW, cardH,
                    (String) d[0], (String) d[1], (String) d[2], (boolean) d[3]));
            col++;
            if (col >= 2) { col = 0; row++; }
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, BG);

        // Сайдбар
        ctx.fill(0, 0, 200, this.height, PANEL);
        ctx.fill(200, 0, 201, this.height, BORDER);

        ctx.drawText(this.textRenderer, "ma0z visuals", 20, 25, 0xFFFFFFFF, true);

        String[] groups = {"Cosmetics", "Render", "Player", "Util"};
        int gy = 80;
        for (int i = 0; i < groups.length; i++) {
            boolean active = i == 0;
            if (active) {
                ctx.fill(10, gy - 4, 190, gy + 16, 0xFFE85B7A);
            }
            ctx.drawText(this.textRenderer, groups[i], 20, gy,
                    active ? 0xFFFFFFFF : 0xFFAAAAAA, false);
            gy += 30;
        }

        // Поиск (визуал)
        ctx.fill(220, 25, 420, 50, PANEL);
        ctx.drawText(this.textRenderer, "Поиск...", 230, 34, 0xFF777777, false);

        // Статус фото
        String photoStatus = SkinPhotoUtil.hasPhoto() ? "Фото загружено" : "Фото не выбрано";
        ctx.drawText(this.textRenderer, photoStatus, 230, 65, 0xFFAAAAAA, false);

        // Карточки
        for (CardWidget card : cards) {
            card.render(ctx, this.textRenderer, mouseX, mouseY);
        }

        // Кнопка Выйти
        ctx.fill(10, this.height - 40, 190, this.height - 15, 0xFF2A1418);
        ctx.drawText(this.textRenderer, "Выйти", 85, this.height - 32, 0xFFFF5555, false);

        // Предупреждение
        ctx.drawText(this.textRenderer,
                "Мод косметический. Проверяй правила сервера.",
                230, this.height - 25, 0xFFFF6666, false);

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Кнопка выйти
        if (mouseX >= 10 && mouseX <= 190 && mouseY >= this.height - 40 && mouseY <= this.height - 15) {
            this.close();
            return true;
        }

        Ma0zConfig cfg = Ma0zVisualsClient.config;
        for (CardWidget card : cards) {
            if (card.mouseClicked(mouseX, mouseY)) {
                if (card.id.equals("skinPhoto")) {
                    boolean ok = SkinPhotoUtil.chooseAndSavePhoto();
                    if (ok) {
                        card.active = true;
                        cfg.skinPhoto = true;
                    }
                } else if (card.id.equals("customCape")) { cfg.customCape = !cfg.customCape; card.active = cfg.customCape; }
                else if (card.id.equals("wings")) { cfg.wings = !cfg.wings; card.active = cfg.wings; }
                else if (card.id.equals("hats")) { cfg.hats = !cfg.hats; card.active = cfg.hats; }
                else if (card.id.equals("trailParticles")) { cfg.trailParticles = !cfg.trailParticles; card.active = cfg.trailParticles; }
                else if (card.id.equals("nametags")) { cfg.nametags = !cfg.nametags; card.active = cfg.nametags; }
                else if (card.id.equals("zoom")) { cfg.zoom = !cfg.zoom; card.active = cfg.zoom; }
                else if (card.id.equals("antiAfk")) { cfg.antiAfk = !cfg.antiAfk; card.active = cfg.antiAfk; }

                cfg.save();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
