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
    private static final int BG = 0xFF0D0D10;
    private static final int PANEL = 0xFF141418;
    private static final int BORDER = 0xFF26262E;
    private static final int ACCENT = 0xFFE85B7A;

    private final List<CardWidget> cards = new ArrayList<>();
    private String activeGroup = "Cosmetics";
    private String selectedCardId = null;
    private boolean panelOpen = false;

    public VisualsScreen() {
        super(Text.literal("ma0z visuals"));
    }

    @Override
    protected void init() {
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
                    {"skinPhoto", "Skin Photo", "Фото на скин", cfg.skinPhoto},
                    {"customCape", "Custom Cape", "Плащ", cfg.customCape},
                    {"wings", "Wings", "Крылья", cfg.wings},
                    {"hats", "Hats", "Шляпы", cfg.hats},
                    {"trailParticles", "Trail Particles", "Частицы", cfg.trailParticles}
            };
        } else if (activeGroup.equals("Render")) {
            data = new Object[][]{
                    {"nametags", "Nametags", "Ники", cfg.nametags},
                    {"zoom", "Zoom", "Приближение", cfg.zoom}
            };
        } else if (activeGroup.equals("Player")) {
            data = new Object[][]{
                    {"antiAfk", "Anti AFK", "Микро-поворот", cfg.antiAfk}
            };
        } else {
            data = new Object[][]{
                    {"configs", "Configs", "Конфиги", true},
                    {"themes", "Themes", "Темы", false},
                    {"keybinds", "Keybinds", "Клавиши", false}
            };
        }

        for (Object[] d : data) {
            int x = startX + col * (cardW + 10);
            int y = startY + row * (cardH + 10);
            cards.add(new CardWidget(x, y, cardW, cardH,
                    (String) d[0], (String) d[1], (String) d[2], (boolean) d[3]));
            col++;
            if (col >= 2) { col = 0; row++; }
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, BG);

        int sidebarW = 180;
        ctx.fill(0, 0, sidebarW, this.height, PANEL);
        ctx.fill(sidebarW, 0, sidebarW + 1, this.height, BORDER);

        ctx.drawText(this.textRenderer, "ma0z visuals", 15, 15, 0xFFFFFFFF, true);

        String[] groups = {"Cosmetics", "Render", "Player", "Util"};
        int gy = 60;
        for (String g : groups) {
            boolean active = g.equals(activeGroup);
            if (active) ctx.fill(8, gy - 3, sidebarW - 8, gy + 13, ACCENT);
            ctx.drawText(this.textRenderer, g, 15, gy, active ? 0xFFFFFFFF : 0xFFAAAAAA, false);
            gy += 26;
        }

        ctx.fill(210, 20, 400, 44, PANEL);
        ctx.drawText(this.textRenderer, "Поиск...", 220, 30, 0xFF777777, false);

        String status = SkinPhotoUtil.hasPhoto() ? "Фото: загружено" : "Фото: не выбрано";
        ctx.drawText(this.textRenderer, status, 210, 56, 0xFFAAAAAA, false);

        for (CardWidget card : cards) card.render(ctx, this.textRenderer, mouseX, mouseY);

        // Выдвижная панель настроек справа
        if (panelOpen && selectedCardId != null) {
            int panelX = this.width - 180;
            ctx.fill(panelX, 80, this.width, this.height - 60, PANEL);
            ctx.fill(panelX, 80, panelX + 1, this.height - 60, BORDER);
            ctx.drawText(this.textRenderer, "Настройки: " + selectedCardId, panelX + 10, 90, 0xFFFFFFFF, true);

            // Ползунок размера
            ctx.drawText(this.textRenderer, "Размер", panelX + 10, 130, 0xFFAAAAAA, false);
            ctx.fill(panelX + 10, 145, this.width - 10, 150, BORDER);
            ctx.fill(panelX + 10, 145, panelX + 90, 150, ACCENT);

            ctx.drawText(this.textRenderer, "Цвет", panelX + 10, 170, 0xFFAAAAAA, false);
            int[] colors = {0xFFFFFF, 0xFF5555, 0x55FF55, 0x5555FF, 0xFFFF55, 0xFF55FF};
            for (int i = 0; i < colors.length; i++) {
                int cx = panelX + 10 + i * 22;
                ctx.fill(cx, 185, cx + 18, 203, 0xFF000000 | colors[i]);
            }
        }

        ctx.fill(8, this.height - 36, sidebarW - 8, this.height - 12, 0xFF2A1418);
        ctx.drawText(this.textRenderer, "Выйти", 60, this.height - 28, 0xFFFF5555, false);

        ctx.drawText(this.textRenderer, "Мод косметический. Проверяй правила сервера.", 210, this.height - 20, 0xFFFF6666, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int sidebarW = 180;

        if (mouseX >= 8 && mouseX <= sidebarW - 8 && mouseY >= this.height - 36 && mouseY <= this.height - 12) {
            this.close();
            return true;
        }

        String[] groups = {"Cosmetics", "Render", "Player", "Util"};
        int gy = 60;
        for (String g : groups) {
            if (mouseX >= 8 && mouseX <= sidebarW - 8 && mouseY >= gy - 3 && mouseY <= gy + 13) {
                activeGroup = g;
                buildCards();
                return true;
            }
            gy += 26;
        }

        Ma0zConfig cfg = Ma0zVisualsClient.config;
        for (CardWidget card : cards) {
            if (card.gearClicked(mouseX, mouseY)) {
                selectedCardId = card.id;
                panelOpen = true;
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
                } else if (card.id.equals("customCape")) { cfg.customCape = !cfg.customCape; card.active = cfg.customCape; }
                else if (card.id.equals("wings")) { cfg.wings = !cfg.wings; card.active = cfg.wings; }
                else if (card.id.equals("hats")) { cfg.hats = !cfg.hats; card.active = cfg.hats; }
                else if (card.id.equals("nametags")) { cfg.nametags = !cfg.nametags; card.active = cfg.nametags; }
                else if (card.id.equals("zoom")) { cfg.zoom = !cfg.zoom; card.active = cfg.zoom; }
                else if (card.id.equals("antiAfk")) { cfg.antiAfk = !cfg.antiAfk; card.active = cfg.antiAfk; }
                else if (card.id.equals("keybinds")) {
                    this.close();
                    MinecraftClient.getInstance().setScreen(new KeybindsScreen());
                    return true;
                }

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
