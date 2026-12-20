package com.ma0z.visuals.ui;

import com.ma0z.visuals.Ma0zVisualsClient;
import com.ma0z.visuals.config.Ma0zConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class VisualsScreen extends Screen {
    private int bg, panel, border, accent;

    private final List<CardWidget> cards = new ArrayList<>();
    private String activeGroup = "Cosmetics";
    private String selectedCardId = null;

    public VisualsScreen() {
        super(Text.literal("ma0z visuals"));
    }

    private void applyTheme() {
        int t = Ma0zVisualsClient.config.theme;
        if (t == 1) { // red
            bg = 0xFF120D0D;
            panel = 0xFF1C1414;
            border = 0xFF3A2626;
            accent = 0xFFE85B5B;
        } else if (t == 2) { // blue
            bg = 0xFF0D0F1A;
            panel = 0xFF141A2A;
            border = 0xFF26324A;
            accent = 0xFF3B6BE8;
        } else { // dark
            bg = 0xFF0D0D10;
            panel = 0xFF141418;
            border = 0xFF26262E;
            accent = 0xFFE85B7A;
        }
    }

    @Override
    protected void init() {
        applyTheme();
        buildCards();
    }

    private void buildCards() {
        cards.clear();
        Ma0zConfig cfg = Ma0zVisualsClient.config;

        int cardW = 150, cardH = 50;
        int startX = 200, startY = 80;
        int col = 0, row = 0;

        Object[][] data;
        if (activeGroup.equals("Cosmetics")) {
            data = new Object[][]{
                    {"skinPhoto", "Skin Photo", "Фото на скин", cfg.skinPhoto, true},
                    {"customCape", "Custom Cape", "Плащ", cfg.customCape, true},
                    {"wings", "Wings", "Крылья", cfg.wings, true},
                    {"hats", "Hats", "Шляпы", cfg.hats, true},
                    {"trailParticles", "Trail Particles", "Частицы", cfg.trailParticles, true}
            };
        } else if (activeGroup.equals("Render")) {
            data = new Object[][]{
                    {"nametags", "Nametags", "Ники", cfg.nametags, true},
                    {"zoom", "Zoom", "Приближение", cfg.zoom, true}
            };
        } else if (activeGroup.equals("Player")) {
            data = new Object[][]{
                    {"antiAfk", "Anti AFK", "Микро-поворот", cfg.antiAfk, true}
            };
        } else {
            data = new Object[][]{
                    {"configs", "Configs", "Конфиги", true, false},
                    {"themes", "Themes", "Темы", false, true},
                    {"keybinds", "Keybinds", "Клавиши", false, false}
            };
        }

        for (Object[] d : data) {
            int x = startX + col * (cardW + 10);
            int y = startY + row * (cardH + 10);
            cards.add(new CardWidget(x, y, cardW, cardH,
                    (String) d[0], (String) d[1], (String) d[2],
                    (boolean) d[3], (boolean) d[4]));
            col++;
            if (col >= 2) { col = 0; row++; }
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, bg);

        int sidebarW = 180;
        ctx.fill(0, 0, sidebarW, this.height, panel);
        ctx.fill(sidebarW, 0, sidebarW + 1, this.height, border);

        ctx.drawText(this.textRenderer, "ma0z visuals", 15, 15, 0xFFFFFFFF, true);

        String[] groups = {"Cosmetics", "Render", "Player", "Util"};
        int gy = 60;
        for (String g : groups) {
            boolean active = g.equals(activeGroup);
            if (active) ctx.fill(8, gy - 3, sidebarW - 8, gy + 13, accent);
            ctx.drawText(this.textRenderer, g, 15, gy, active ? 0xFFFFFFFF : 0xFFAAAAAA, false);
            gy += 26;
        }

        ctx.fill(210, 20, 400, 44, panel);
        ctx.drawText(this.textRenderer, "Поиск...", 220, 30, 0xFF777777, false);

        String status = SkinPhotoUtil.hasPhoto() ? "Фото: загружено" : "Фото: не выбрано";
        ctx.drawText(this.textRenderer, status, 210, 56, 0xFFAAAAAA, false);

        for (CardWidget card : cards) card.render(ctx, this.textRenderer, mouseX, mouseY);

        // Маленькая панель настроек справа (не во весь экран)
        if (selectedCardId != null) {
            int panelW = 170;
            int panelX = this.width - panelW - 10;
            int panelY = 80;
            int panelH = 150;

            ctx.fill(panelX, panelY, panelX + panelW, panelY + panelH, panel);
            ctx.fill(panelX, panelY, panelX + 1, panelY + panelH, border);
            ctx.fill(panelX + panelW - 1, panelY, panelX + panelW, panelY + panelH, border);
            ctx.fill(panelX, panelY, panelX + panelW, panelY + 1, border);
            ctx.fill(panelX, panelY + panelH - 1, panelX + panelW, panelY + panelH, border);

            ctx.drawText(this.textRenderer, "Настройки: " + selectedCardId,
                    panelX + 8, panelY + 8, 0xFFFFFFFF, true);

            // Ползунок размера
            ctx.drawText(this.textRenderer, "Размер", panelX + 8, panelY + 30, 0xFFAAAAAA, false);
            int sliderX = panelX + 8;
            int sliderY = panelY + 45;
            int sliderW = panelW - 16;
            ctx.fill(sliderX, sliderY, sliderX + sliderW, sliderY + 4, border);
            int fillW = (int) (sliderW * Math.min(1f, Ma0zVisualsClient.config.particleSize / 2f));
            ctx.fill(sliderX, sliderY, sliderX + fillW, sliderY + 4, accent);

            // Ползунок палитры (тонкая полоса, меняет tintColor)
            ctx.drawText(this.textRenderer, "Палитра", panelX + 8, panelY + 65, 0xFFAAAAAA, false);
            int palX = panelX + 8;
            int palY = panelY + 80;
            int palW = panelW - 16;
            int palH = 16;

            // Рисуем градиент из 6 сегментов
            int[] colors = {0xFF0000, 0xFFFF00, 0x00FF00, 0x00FFFF, 0x0000FF, 0xFF00FF};
            int segW = palW / 6;
            for (int i = 0; i < 6; i++) {
                ctx.fill(palX + i * segW, palY, palX + (i + 1) * segW, palY + palH, 0xFF000000 | colors[i]);
            }

            // Маркер текущего цвета
            int markerX = palX + (Ma0zVisualsClient.config.tintColor & 0xFFFFFF) % palW;
            ctx.fill(markerX, palY - 2, markerX + 3, palY + palH + 2, 0xFFFFFFFF);
        }

        ctx.fill(8, this.height - 36, sidebarW - 8, this.height - 12, 0xFF2A1418);
        ctx.drawText(this.textRenderer, "Выйти", 60, this.height - 28, 0xFFFF5555, false);

        ctx.drawText(this.textRenderer, "Мод косметический. Проверяй правила сервера.",
                210, this.height - 20, 0xFFFF6666, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int sidebarW = 180;

        if (mouseX >= 8 && mouseX <= sidebarW - 8 &&
                mouseY >= this.height - 36 && mouseY <= this.height - 12) {
            this.close();
            return true;
        }

        String[] groups = {"Cosmetics", "Render", "Player", "Util"};
        int gy = 60;
        for (String g : groups) {
            if (mouseX >= 8 && mouseX <= sidebarW - 8 && mouseY >= gy - 3 && mouseY <= gy + 13) {
                activeGroup = g;
                selectedCardId = null;
                buildCards();
                return true;
            }
            gy += 26;
        }

        // Клики по панели настроек (если открыта)
        if (selectedCardId != null) {
            int panelW = 170;
            int panelX = this.width - panelW - 10;
            int panelY = 80;

            // Ползунок размера
            int sliderX = panelX + 8;
            int sliderY = panelY + 45;
            int sliderW = panelW - 16;
            if (mouseY >= sliderY - 4 && mouseY <= sliderY + 8 &&
                    mouseX >= sliderX && mouseX <= sliderX + sliderW) {
                float val = (float) ((mouseX - sliderX) / sliderW) * 2f;
                Ma0zVisualsClient.config.particleSize = Math.max(0.2f, val);
                Ma0zVisualsClient.config.wingScale = Ma0zVisualsClient.config.particleSize;
                Ma0zVisualsClient.config.save();
                return true;
            }

            // Ползунок палитры
            int palX = panelX + 8;
            int palY = panelY + 80;
            int palW = panelW - 16;
            int palH = 16;
            if (mouseY >= palY && mouseY <= palY + palH &&
                    mouseX >= palX && mouseX <= palX + palW) {
                float t = (float) ((mouseX - palX) / palW);
                int color;
                if (t < 0.17f) color = 0xFF0000;
                else if (t < 0.34f) color = 0xFFFF00;
                else if (t < 0.5f) color = 0x00FF00;
                else if (t < 0.67f) color = 0x00FFFF;
                else if (t < 0.84f) color = 0x0000FF;
                else color = 0xFF00FF;
                Ma0zVisualsClient.config.tintColor = color;
                Ma0zVisualsClient.config.wingColor = color;
                Ma0zVisualsClient.config.hatColor = color;
                Ma0zVisualsClient.config.save();
                return true;
            }
        }

        Ma0zConfig cfg = Ma0zVisualsClient.config;
        for (CardWidget card : cards) {
            if (card.gearClicked(mouseX, mouseY)) {
                if (selectedCardId != null && selectedCardId.equals(card.id)) {
                    selectedCardId = null; // закрыть
                } else {
                    selectedCardId = card.id; // открыть
                }
                return true;
            }
            if (card.mouseClicked(mouseX, mouseY)) {
                if (card.id.equals("skinPhoto")) {
                    this.close();
                    MinecraftClient.getInstance().setScreen(
                            new PhotoPickerScreen("config/ma0zvisuals/skinphotos", false));
                    return true;
                } else if (card.id.equals("trailParticles")) {
                    this.close();
                    MinecraftClient.getInstance().setScreen(
                            new PhotoPickerScreen("config/ma0zvisuals/particles", true));
                    return true;
                } else if (card.id.equals("themes")) {
                    cfg.theme = (cfg.theme + 1) % 3;
                    cfg.save();
                    applyTheme();
                    return true;
                } else if (card.id.equals("keybinds")) {
                    this.close();
                    MinecraftClient.getInstance().setScreen(new KeybindsScreen());
                    return true;
                } else if (card.id.equals("customCape")) { cfg.customCape = !cfg.customCape; card.active = cfg.customCape; }
                else if (card.id.equals("wings")) { cfg.wings = !cfg.wings; card.active = cfg.wings; }
                else if (card.id.equals("hats")) { cfg.hats = !cfg.hats; card.active = cfg.hats; }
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
