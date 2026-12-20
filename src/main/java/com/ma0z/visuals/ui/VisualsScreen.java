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
    private static final int ACCENT = 0xFFE85B7A;

    private final List<CardWidget> cards = new ArrayList<>();
    private String activeGroup = "Cosmetics";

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
        int startX = 210, startY = 80;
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
                    {"keybinds", "Keybinds", "Клавиши", true}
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
        // Фон на весь экран
        ctx.fill(0, 0, this.width, this.height, BG);

        // Сайдбар (слева)
        int sidebarW = 180;
        ctx.fill(0, 0, sidebarW, this.height, PANEL);
        ctx.fill(sidebarW, 0, sidebarW + 1, this.height, BORDER);

        // Заголовок
        ctx.drawText(this.textRenderer, "ma0z visuals", 15, 15, 0xFFFFFFFF, true);

        // Группы
        String[] groups = {"Cosmetics", "Render", "Player", "Util"};
        int gy = 60;
        for (int i = 0; i < groups.length; i++) {
            boolean active = groups[i].equals(activeGroup);
            if (active) {
                ctx.fill(8, gy - 3, sidebarW - 8, gy + 13, ACCENT);
            }
            ctx.drawText(this.textRenderer, groups[i], 15, gy,
                    active ? 0xFFFFFFFF : 0xFFAAAAAA, false);
            gy += 26;
        }

        // Поиск
        ctx.fill(210, 20, 400, 44, PANEL);
        ctx.drawText(this.textRenderer, "Поиск...", 220, 30, 0xFF777777, false);

        // Статус фото
        String status = SkinPhotoUtil.hasPhoto() ? "Фото: загружено" : "Фото: не выбрано";
        ctx.drawText(this.textRenderer, status, 210, 56, 0xFFAAAAAA, false);

        // Карточки
        for (CardWidget card : cards) {
            card.render(ctx, this.textRenderer, mouseX, mouseY);
        }

        // Кнопка Выйти
        ctx.fill(8, this.height - 36, sidebarW - 8, this.height - 12, 0xFF2A1418);
        ctx.drawText(this.textRenderer, "Выйти", 60, this.height - 28, 0xFFFF5555, false);

        // Предупреждение
        ctx.drawText(this.textRenderer,
                "Мод косметический. Проверяй правила сервера.",
                210, this.height - 20, 0xFFFF6666, false);

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int sidebarW = 180;

        // Кнопка выйти
        if (mouseX >= 8 && mouseX <= sidebarW - 8 &&
                mouseY >= this.height - 36 && mouseY <= this.height - 12) {
            this.close();
            return true;
        }

        // Клик по группам в сайдбаре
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

        // Клик по карточкам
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
