package com.ma0z.visuals.ui;

import com.ma0z.visuals.Ma0zVisualsClient;
import com.ma0z.visuals.config.Ma0zConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;

public class VisualsScreen extends Screen {
    private int bg, panel, border, accent;

    private final List<CardWidget> cards = new ArrayList<>();
    private String activeGroup = "Cosmetics";
    private String selectedCardId = null;

    // Анимация
    private float panelAnim = 0f;
    private boolean panelTarget = false;

    // Фото для подменю Skin Photo
    private final List<File> skinPhotos = new ArrayList<>();
    private final List<Identifier> skinPhotoTex = new ArrayList<>();
    private final List<Integer> skinPhotoX = new ArrayList<>();
    private final List<Integer> skinPhotoY = new ArrayList<>();

    // Фото для подменю Themes (фон)
    private final List<File> themeBgs = new ArrayList<>();
    private final List<Identifier> themeBgTex = new ArrayList<>();
    private final List<Integer> themeBgX = new ArrayList<>();
    private final List<Integer> themeBgY = new ArrayList<>();

    // Окно меню (не на весь экран)
    private int winX, winY, winW = 560, winH = 420;

    public VisualsScreen() {
        super(Text.literal("ma0z visuals"));
    }

    private void applyTheme() {
        int t = Ma0zVisualsClient.config.theme;
        if (t == 1) { bg = 0xFF120D0D; panel = 0xFF1C1414; border = 0xFF3A2626; accent = 0xFFE85B5B; }
        else if (t == 2) { bg = 0xFF0D0F1A; panel = 0xFF141A2A; border = 0xFF26324A; accent = 0xFF3B6BE8; }
        else { bg = 0xFF0D0D10; panel = 0xFF141418; border = Ma0zVisualsClient.config.borderColor; accent = Ma0zVisualsClient.config.accentColor; }
    }

    @Override
    protected void init() {
        applyTheme();
        winX = (this.width - winW) / 2;
        winY = (this.height - winH) / 2;
        buildCards();
    }

    private void buildCards() {
        cards.clear();
        Ma0zConfig cfg = Ma0zVisualsClient.config;

        int cardW = 140, cardH = 48;
        int startX = winX + 150, startY = winY + 70;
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

    private void loadSkinPhotos() {
        skinPhotos.clear();
        skinPhotoTex.clear();
        skinPhotoX.clear();
        skinPhotoY.clear();

        File folder = new File("config/ma0zvisuals/skinphotos");
        if (!folder.exists()) folder.mkdirs();
        File[] list = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".png"));
        if (list != null) {
            for (File f : list) skinPhotos.add(f);
        }

        for (int i = 0; i < skinPhotos.size(); i++) {
            Identifier id = Identifier.of("ma0zvisuals", "skinphoto_" + i);
            try (FileInputStream fis = new FileInputStream(skinPhotos.get(i))) {
                NativeImage image = NativeImage.read(fis);
                NativeImageBackedTexture texture = new NativeImageBackedTexture(image);
                MinecraftClient.getInstance().getTextureManager().registerTexture(id, texture);
            } catch (Exception e) {
                e.printStackTrace();
            }
            skinPhotoTex.add(id);
            skinPhotoX.add(0);
            skinPhotoY.add(0);
        }
    }

    private void loadThemeBackgrounds() {
        themeBgs.clear();
        themeBgTex.clear();
        themeBgX.clear();
        themeBgY.clear();

        File folder = new File("config/ma0zvisuals/themes");
        if (!folder.exists()) folder.mkdirs();
        File[] list = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".png"));
        if (list != null) {
            for (File f : list) themeBgs.add(f);
        }

        for (int i = 0; i < themeBgs.size(); i++) {
            Identifier id = Identifier.of("ma0zvisuals", "themebg_" + i);
            try (FileInputStream fis = new FileInputStream(themeBgs.get(i))) {
                NativeImage image = NativeImage.read(fis);
                NativeImageBackedTexture texture = new NativeImageBackedTexture(image);
                MinecraftClient.getInstance().getTextureManager().registerTexture(id, texture);
            } catch (Exception e) {
                e.printStackTrace();
            }
            themeBgTex.add(id);
            themeBgX.add(0);
            themeBgY.add(0);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        applyTheme();

        // Затемнённый фон за окном
        ctx.fill(0, 0, this.width, this.height, 0xCC000000);

        // Окно меню (скруглённое через полосы)
        int radius = Ma0zVisualsClient.config.menuCornerRadius;
        drawRoundedRect(ctx, winX, winY, winW, winH, panel, radius);
        drawRoundedBorder(ctx, winX, winY, winW, winH, border, radius);

        // Анимация подменю
        if (panelTarget) panelAnim = Math.min(1f, panelAnim + delta * 8f);
        else panelAnim = Math.max(0f, panelAnim - delta * 8f);

        // Сайдбар
        int sidebarW = 130;
        ctx.fill(winX + 1, winY + 1, winX + sidebarW, winY + winH - 1, panel);
        ctx.drawText(this.textRenderer, "ma0z visuals", winX + 12, winY + 12, 0xFFFFFFFF, true);

        String[] groups = {"Cosmetics", "Render", "Player", "Util"};
        int gy = winY + 50;
        for (String g : groups) {
            boolean active = g.equals(activeGroup);
            if (active) ctx.fill(winX + 6, gy - 3, winX + sidebarW - 6, gy + 13, accent);
            ctx.drawText(this.textRenderer, g, winX + 12, gy, active ? 0xFFFFFFFF : 0xFFAAAAAA, false);
            gy += 26;
        }

        // Поиск
        ctx.fill(winX + sidebarW + 10, winY + 10, winX + winW - 10, winY + 34, panel);
        ctx.drawText(this.textRenderer, "Поиск...", winX + sidebarW + 18, winY + 18, 0xFF777777, false);

        String status = SkinPhotoUtil.hasPhoto() ? "Фото: загружено" : "Фото: не выбрано";
        ctx.drawText(this.textRenderer, status, winX + sidebarW + 10, winY + 44, 0xFFAAAAAA, false);

        for (CardWidget card : cards) {
            card.render(ctx, this.textRenderer, mouseX, mouseY, border, accent);
        }

        // Подменю настроек
        if (selectedCardId != null && panelAnim > 0.01f) {
            CardWidget selectedCard = null;
            for (CardWidget c : cards) if (c.id.equals(selectedCardId)) { selectedCard = c; break; }

            if (selectedCard != null) {
                int subX = selectedCard.x + selectedCard.w + 10;
                int subY = selectedCard.y;
                int subW = 180;
                int subH = 260;
                int offset = (int) ((1f - panelAnim) * 30);
                subX += offset;

                int subColor = Ma0zVisualsClient.config.submenuColor;
                drawRoundedRect(ctx, subX, subY, subW, subH, subColor, radius);
                drawRoundedBorder(ctx, subX, subY, subW, subH, border, radius);

                ctx.drawText(this.textRenderer, selectedCardId, subX + 8, subY + 8, 0xFFFFFFFF, true);

                if (selectedCardId.equals("skinPhoto")) {
                    // Список фоток скина прямо в подменю
                    loadSkinPhotos();
                    int perRow = 4;
                    int tile = 32;
                    int pad = 8;
                    for (int i = 0; i < skinPhotos.size(); i++) {
                        int tx = subX + 8 + (i % perRow) * (tile + pad);
                        int ty = subY + 34 + (i / perRow) * (tile + pad);
                        ctx.fill(tx - 2, ty - 2, tx + tile + 2, ty + tile + 2, border);
                        ctx.drawTexture(RenderLayer::getGuiTextured,
                                skinPhotoTex.get(i), tx, ty, 0f, 0f, tile, tile, tile, tile, tile, tile);
                        skinPhotoX.set(i, tx);
                        skinPhotoY.set(i, ty);
                    }
                    // Ползунок размера
                    ctx.drawText(this.textRenderer, "Размер", subX + 8, subY + 150, 0xFFAAAAAA, false);
                    int sliderX = subX + 8, sliderY = subY + 164, sliderW = subW - 16;
                    ctx.fill(sliderX, sliderY, sliderX + sliderW, sliderY + 4, border);
                    int fillW = (int) (sliderW * Math.min(1f, Ma0zVisualsClient.config.particleSize / 2f));
                    ctx.fill(sliderX, sliderY, sliderX + fillW, sliderY + 4, accent);
                    // Палитра
                    ctx.drawText(this.textRenderer, "Палитра", subX + 8, subY + 180, 0xFFAAAAAA, false);
                    drawHueSlider(ctx, subX + 8, subY + 194, subW - 16, 12);
                    // Цвет подменю
                    ctx.drawText(this.textRenderer, "Цвет меню", subX + 8, subY + 214, 0xFFAAAAAA, false);
                    drawHueSlider(ctx, subX + 8, subY + 228, subW - 16, 12);
                } else if (selectedCardId.equals("themes")) {
                    // Выбор фона + блюр + закругление
                    loadThemeBackgrounds();
                    ctx.drawText(this.textRenderer, "Фон меню", subX + 8, subY + 34, 0xFFAAAAAA, false);
                    int perRow = 4, tile = 32, pad = 8;
                    for (int i = 0; i < themeBgs.size(); i++) {
                        int tx = subX + 8 + (i % perRow) * (tile + pad);
                        int ty = subY + 50 + (i / perRow) * (tile + pad);
                        ctx.fill(tx - 2, ty - 2, tx + tile + 2, ty + tile + 2, border);
                        ctx.drawTexture(RenderLayer::getGuiTextured,
                                themeBgTex.get(i), tx, ty, 0f, 0f, tile, tile, tile, tile, tile, tile);
                        themeBgX.set(i, tx);
                        themeBgY.set(i, ty);
                    }
                    ctx.drawText(this.textRenderer, "Блюр", subX + 8, subY + 150, 0xFFAAAAAA, false);
                    int sliderX = subX + 8, sliderY = subY + 164, sliderW = subW - 16;
                    ctx.fill(sliderX, sliderY, sliderX + sliderW, sliderY + 4, border);
                    int fillW = (int) (sliderW * Ma0zVisualsClient.config.menuBlur);
                    ctx.fill(sliderX, sliderY, sliderX + fillW, sliderY + 4, accent);
                    ctx.drawText(this.textRenderer, "Закругление", subX + 8, subY + 180, 0xFFAAAAAA, false);
                    ctx.fill(sliderX, sliderY + 20, sliderX + sliderW, sliderY + 24, border);
                    int fillW2 = (int) (sliderW * Math.min(1f, Ma0zVisualsClient.config.menuCornerRadius / 20f));
                    ctx.fill(sliderX, sliderY + 20, sliderX + fillW2, sliderY + 24, accent);
                    ctx.drawText(this.textRenderer, "Цвет меню", subX + 8, subY + 214, 0xFFAAAAAA, false);
                    drawHueSlider(ctx, subX + 8, subY + 228, subW - 16, 12);
                } else {
                    // Обычные настройки
                    ctx.drawText(this.textRenderer, "Размер", subX + 8, subY + 34, 0xFFAAAAAA, false);
                    int sliderX = subX + 8, sliderY = subY + 48, sliderW = subW - 16;
                    ctx.fill(sliderX, sliderY, sliderX + sliderW, sliderY + 4, border);
                    int fillW = (int) (sliderW * Math.min(1f, Ma0zVisualsClient.config.particleSize / 2f));
                    ctx.fill(sliderX, sliderY, sliderX + fillW, sliderY + 4, accent);
                    ctx.drawText(this.textRenderer, "Палитра", subX + 8, subY + 64, 0xFFAAAAAA, false);
                    drawHueSlider(ctx, subX + 8, subY + 78, subW - 16, 12);
                    ctx.drawText(this.textRenderer, "Рамки", subX + 8, subY + 98, 0xFFAAAAAA, false);
                    drawHueSlider(ctx, subX + 8, subY + 112, subW - 16, 12);
                    ctx.drawText(this.textRenderer, "Цвет меню", subX + 8, subY + 132, 0xFFAAAAAA, false);
                    drawHueSlider(ctx, subX + 8, subY + 146, subW - 16, 12);
                }
            }
        }

        ctx.fill(winX + 8, winY + winH - 32, winX + sidebarW - 8, winY + winH - 8, 0xFF2A1418);
        ctx.drawText(this.textRenderer, "Выйти", winX + 50, winY + winH - 24, 0xFFFF5555, false);

        ctx.drawText(this.textRenderer, "Мод косметический. Проверяй правила сервера.",
                winX + sidebarW + 10, winY + winH - 16, 0xFFFF6666, false);
    }

    private void drawHueSlider(DrawContext ctx, int x, int y, int w, int h) {
        int segments = 60;
        int segW = Math.max(1, w / segments);
        for (int i = 0; i < segments; i++) {
            float hue = i / (float) segments;
            int color = java.awt.Color.HSBtoRGB(hue, 1f, 1f) & 0xFFFFFF;
            ctx.fill(x + i * segW, y, x + (i + 1) * segW, y + h, 0xFF000000 | color);
        }
        int currentHue = java.awt.Color.RGBtoHSB(
                (Ma0zVisualsClient.config.tintColor >> 16) & 0xFF,
                (Ma0zVisualsClient.config.tintColor >> 8) & 0xFF,
                Ma0zVisualsClient.config.tintColor & 0xFF, null)[0] * w;
        ctx.fill(x + currentHue, y - 2, x + currentHue + 3, y + h + 2, 0xFFFFFFFF);
    }

    private void drawRoundedRect(DrawContext ctx, int x, int y, int w, int h, int color, int r) {
        int rr = Math.min(r, Math.min(w, h) / 2);
        ctx.fill(x + rr, y, x + w - rr, y + h, color);
        ctx.fill(x, y + rr, x + w, y + h - rr, color);
        if (rr > 0) {
            ctx.fill(x + 1, y + 1, x + w - 1, y + h - 1, color);
        }
    }

    private void drawRoundedBorder(DrawContext ctx, int x, int y, int w, int h, int color, int r) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Выйти
        if (mouseX >= winX + 8 && mouseX <= winX + 130 &&
                mouseY >= winY + winH - 32 && mouseY <= winY + winH - 8) {
            this.close();
            return true;
        }

        // Вкладки сайдбара
        String[] groups = {"Cosmetics", "Render", "Player", "Util"};
        int gy = winY + 50;
        for (String g : groups) {
            if (mouseX >= winX + 6 && mouseX <= winX + 124 &&
                    mouseY >= gy - 3 && mouseY <= gy + 13) {
                activeGroup = g;
                selectedCardId = null;
                panelTarget = false;
                buildCards();
                return true;
            }
            gy += 26;
        }

        // Клики по подменю
        if (selectedCardId != null) {
            CardWidget selectedCard = null;
            for (CardWidget c : cards) if (c.id.equals(selectedCardId)) { selectedCard = c; break; }

            if (selectedCard != null) {
                int subX = selectedCard.x + selectedCard.w + 10;
                int subY = selectedCard.y;
                int subW = 180;

                if (selectedCardId.equals("skinPhoto")) {
                    for (int i = 0; i < skinPhotos.size(); i++) {
                        int tx = skinPhotoX.get(i);
                        int ty = skinPhotoY.get(i);
                        if (mouseX >= tx && mouseX <= tx + 32 && mouseY >= ty && mouseY <= ty + 32) {
                            Ma0zVisualsClient.config.skinPhotoFile = skinPhotos.get(i).getName();
                            Ma0zVisualsClient.config.skinPhoto = true;
                            Ma0zVisualsClient.config.save();
                            return true;
                        }
                    }
                    int sliderX = subX + 8, sliderY = subY + 164, sliderW = subW - 16;
                    if (mouseY >= sliderY - 4 && mouseY <= sliderY + 8 &&
                            mouseX >= sliderX && mouseX <= sliderX + sliderW) {
                        float val = (float) ((mouseX - sliderX) / sliderW) * 2f;
                        Ma0zVisualsClient.config.particleSize = Math.max(0.2f, val);
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                    // Палитра
                    int palX = subX + 8, palY = subY + 194, palW = subW - 16;
                    if (mouseY >= palY && mouseY <= palY + 12 && mouseX >= palX && mouseX <= palX + palW) {
                        float hue = (float) ((mouseX - palX) / palW);
                        int color = java.awt.Color.HSBtoRGB(hue, 1f, 1f) & 0xFFFFFF;
                        Ma0zVisualsClient.config.tintColor = color;
                        Ma0zVisualsClient.config.accentColor = 0xFF000000 | color;
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                    // Цвет подменю
                    int subPalX = subX + 8, subPalY = subY + 228, subPalW = subW - 16;
                    if (mouseY >= subPalY && mouseY <= subPalY + 12 && mouseX >= subPalX && mouseX <= subPalX + subPalW) {
                        float hue = (float) ((mouseX - subPalX) / subPalW);
                        int color = java.awt.Color.HSBtoRGB(hue, 0.2f, 0.15f) & 0xFFFFFF;
                        Ma0zVisualsClient.config.submenuColor = 0xFF000000 | color;
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                } else if (selectedCardId.equals("themes")) {
                    for (int i = 0; i < themeBgs.size(); i++) {
                        int tx = themeBgX.get(i);
                        int ty = themeBgY.get(i);
                        if (mouseX >= tx && mouseX <= tx + 32 && mouseY >= ty && mouseY <= ty + 32) {
                            Ma0zVisualsClient.config.menuBackground = themeBgs.get(i).getName();
                            Ma0zVisualsClient.config.save();
                            return true;
                        }
                    }
                    int sliderX = subX + 8, sliderY = subY + 164, sliderW = subW - 16;
                    if (mouseY >= sliderY - 4 && mouseY <= sliderY + 8 &&
                            mouseX >= sliderX && mouseX <= sliderX + sliderW) {
                        Ma0zVisualsClient.config.menuBlur = (float) ((mouseX - sliderX) / sliderW);
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                    if (mouseY >= sliderY + 16 && mouseY <= sliderY + 28 &&
                            mouseX >= sliderX && mouseX <= sliderX + sliderW) {
                        Ma0zVisualsClient.config.menuCornerRadius = (int) (((mouseX - sliderX) / sliderW) * 20f);
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                    int subPalX = subX + 8, subPalY = subY + 228, subPalW = subW - 16;
                    if (mouseY >= subPalY && mouseY <= subPalY + 12 && mouseX >= subPalX && mouseX <= subPalX + subPalW) {
                        float hue = (float) ((mouseX - subPalX) / subPalW);
                        int color = java.awt.Color.HSBtoRGB(hue, 0.2f, 0.15f) & 0xFFFFFF;
                        Ma0zVisualsClient.config.submenuColor = 0xFF000000 | color;
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                } else {
                    int sliderX = subX + 8, sliderY = subY + 48, sliderW = subW - 16;
                    if (mouseY >= sliderY - 4 && mouseY <= sliderY + 8 &&
                            mouseX >= sliderX && mouseX <= sliderX + sliderW) {
                        Ma0zVisualsClient.config.particleSize = (float) ((mouseX - sliderX) / sliderW) * 2f;
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                    int palX = subX + 8, palY = subY + 78, palW = subW - 16;
                    if (mouseY >= palY && mouseY <= palY + 12 && mouseX >= palX && mouseX <= palX + palW) {
                        float hue = (float) ((mouseX - palX) / palW);
                        int color = java.awt.Color.HSBtoRGB(hue, 1f, 1f) & 0xFFFFFF;
                        Ma0zVisualsClient.config.tintColor = color;
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                    int brX = subX + 8, brY = subY + 112, brW = subW - 16;
                    if (mouseY >= brY && mouseY <= brY + 12 && mouseX >= brX && mouseX <= brX + brW) {
                        float hue = (float) ((mouseX - brX) / brW);
                        int color = java.awt.Color.HSBtoRGB(hue, 0.7f, 0.7f) & 0xFFFFFF;
                        Ma0zVisualsClient.config.borderColor = 0xFF000000 | color;
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                    int subPalX = subX + 8, subPalY = subY + 146, subPalW = subW - 16;
                    if (mouseY >= subPalY && mouseY <= subPalY + 12 && mouseX >= subPalX && mouseX <= subPalX + subPalW) {
                        float hue = (float) ((mouseX - subPalX) / subPalW);
                        int color = java.awt.Color.HSBtoRGB(hue, 0.2f, 0.15f) & 0xFFFFFF;
                        Ma0zVisualsClient.config.submenuColor = 0xFF000000 | color;
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                }
            }
        }

        // Карточки
        Ma0zConfig cfg = Ma0zVisualsClient.config;
        for (CardWidget card : cards) {
            if (card.gearClicked(mouseX, mouseY)) {
                if (selectedCardId != null && selectedCardId.equals(card.id)) {
                    selectedCardId = null;
                    panelTarget = false;
                } else {
                    selectedCardId = card.id;
                    panelTarget = true;
                    panelAnim = 0f;
                }
                return true;
            }
            if (card.mouseClicked(mouseX, mouseY)) {
                if (card.id.equals("themes")) {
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
                else if (card.id.equals("skinPhoto")) { cfg.skinPhoto = !cfg.skinPhoto; card.active = cfg.skinPhoto; }
                else if (card.id.equals("trailParticles")) { cfg.trailParticles = !cfg.trailParticles; card.active = cfg.trailParticles; }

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
