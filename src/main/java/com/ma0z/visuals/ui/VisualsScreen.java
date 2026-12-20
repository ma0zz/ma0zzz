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

    private float panelAnim = 0f;
    private boolean panelTarget = false;

    private final List<File> skinPhotos = new ArrayList<>();
    private final List<Identifier> skinPhotoTex = new ArrayList<>();
    private final List<Integer> skinPhotoX = new ArrayList<>();
    private final List<Integer> skinPhotoY = new ArrayList<>();

    private final List<File> capeFiles = new ArrayList<>();
    private final List<Identifier> capeTex = new ArrayList<>();
    private final List<Integer> capeX = new ArrayList<>();
    private final List<Integer> capeY = new ArrayList<>();

    private final List<File> particleFiles = new ArrayList<>();
    private final List<Identifier> particleTex = new ArrayList<>();
    private final List<Integer> particleX = new ArrayList<>();
    private final List<Integer> particleY = new ArrayList<>();

    private final List<File> themeBgs = new ArrayList<>();
    private final List<Identifier> themeBgTex = new ArrayList<>();
    private final List<Integer> themeBgX = new ArrayList<>();
    private final List<Integer> themeBgY = new ArrayList<>();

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
                    {"antiAfk", "Anti AFK", "Микро-поворот", cfg.antiAfk, true},
                    {"itemScroller", "Item Scroller", "Быстрый скролл", cfg.itemScroller, true}
            };
        } else {
            data = new Object[][]{
                    {"configs", "Configs", "Конфиги", true, false},
                    {"themes", "Themes", "Темы", false, true},
                    {"keybinds", "Keybinds", "Клавиши", false, true}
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

    private void loadFolder(String path, List<File> files, List<Identifier> tex, List<Integer> xs, List<Integer> ys, String prefix) {
        files.clear();
        tex.clear();
        xs.clear();
        ys.clear();

        File folder = new File(path);
        if (!folder.exists()) folder.mkdirs();
        File[] list = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".png"));
        if (list != null) for (File f : list) files.add(f);

        for (int i = 0; i < files.size(); i++) {
            Identifier id = Identifier.of("ma0zvisuals", prefix + "_" + i);
            try (FileInputStream fis = new FileInputStream(files.get(i))) {
                NativeImage image = NativeImage.read(fis);
                NativeImageBackedTexture texture = new NativeImageBackedTexture(image);
                MinecraftClient.getInstance().getTextureManager().registerTexture(id, texture);
            } catch (Exception e) {
                e.printStackTrace();
            }
            tex.add(id);
            xs.add(0);
            ys.add(0);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        applyTheme();
        ctx.fill(0, 0, this.width, this.height, 0xCC000000);

        int radius = Ma0zVisualsClient.config.menuCornerRadius;
        drawRoundedRect(ctx, winX, winY, winW, winH, panel, radius);

        if (panelTarget) panelAnim = Math.min(1f, panelAnim + delta * 8f);
        else panelAnim = Math.max(0f, panelAnim - delta * 8f);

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

        ctx.fill(winX + sidebarW + 10, winY + 10, winX + winW - 10, winY + 34, panel);
        ctx.drawText(this.textRenderer, "Поиск...", winX + sidebarW + 18, winY + 18, 0xFF777777, false);

        String status = SkinPhotoUtil.hasPhoto() ? "Фото: загружено" : "Фото: не выбрано";
        ctx.drawText(this.textRenderer, status, winX + sidebarW + 10, winY + 44, 0xFFAAAAAA, false);

        for (CardWidget card : cards) {
            card.render(ctx, this.textRenderer, mouseX, mouseY, border, accent);
        }

        if (selectedCardId != null && panelAnim > 0.01f) {
            int subW = 190;
            int subH = 280;
            int subX = winX + winW + 10;
            int subY = winY;
            int offset = (int) ((1f - panelAnim) * 30);
            subX += offset;

            int subColor = Ma0zVisualsClient.config.submenuColor;
            drawRoundedRect(ctx, subX, subY, subW, subH, subColor, radius);

            ctx.drawText(this.textRenderer, selectedCardId, subX + 8, subY + 8, 0xFFFFFFFF, true);

            if (selectedCardId.equals("skinPhoto")) {
                loadFolder("config/ma0zvisuals/skinphotos", skinPhotos, skinPhotoTex, skinPhotoX, skinPhotoY, "sp");
                int perRow = 4, tile = 32, pad = 8;
                for (int i = 0; i < skinPhotos.size(); i++) {
                    int tx = subX + 8 + (i % perRow) * (tile + pad);
                    int ty = subY + 34 + (i / perRow) * (tile + pad);
                    ctx.fill(tx - 2, ty - 2, tx + tile + 2, ty + tile + 2, border);
                    ctx.drawTexture(RenderLayer::getGuiTextured,
                            skinPhotoTex.get(i), tx, ty, 0f, 0f, tile, tile, tile, tile, tile, tile);
                    skinPhotoX.set(i, tx);
                    skinPhotoY.set(i, ty);
                }
                ctx.drawText(this.textRenderer, "Размер", subX + 8, subY + 180, 0xFFAAAAAA, false);
                int sliderX = subX + 8, sliderY = subY + 194, sliderW = subW - 16;
                ctx.fill(sliderX, sliderY, sliderX + sliderW, sliderY + 4, border);
                int fillW = (int) (sliderW * Math.min(1f, Ma0zVisualsClient.config.skinPhotoScale / 2f));
                ctx.fill(sliderX, sliderY, sliderX + fillW, sliderY + 4, accent);
            } else if (selectedCardId.equals("customCape")) {
                loadFolder("config/ma0zvisuals/capes", capeFiles, capeTex, capeX, capeY, "cape");
                int perRow = 4, tile = 32, pad = 8;
                for (int i = 0; i < capeFiles.size(); i++) {
                    int tx = subX + 8 + (i % perRow) * (tile + pad);
                    int ty = subY + 34 + (i / perRow) * (tile + pad);
                    ctx.fill(tx - 2, ty - 2, tx + tile + 2, ty + tile + 2, border);
                    ctx.drawTexture(RenderLayer::getGuiTextured,
                            capeTex.get(i), tx, ty, 0f, 0f, tile, tile, tile, tile, tile, tile);
                    capeX.set(i, tx);
                    capeY.set(i, ty);
                }
            } else if (selectedCardId.equals("wings")) {
                ctx.drawText(this.textRenderer, "Модель", subX + 8, subY + 34, 0xFFAAAAAA, false);
                String[] models = {"model1", "model2", "model3"};
                for (int i = 0; i < models.length; i++) {
                    int bx = subX + 8 + i * 60, by = subY + 50;
                    ctx.fill(bx, by, bx + 54, by + 20, border);
                    ctx.drawText(this.textRenderer, models[i], bx + 6, by + 6, 0xFFFFFFFF, false);
                }
                ctx.drawText(this.textRenderer, "Размер", subX + 8, subY + 80, 0xFFAAAAAA, false);
                int sliderX = subX + 8, sliderY = subY + 94, sliderW = subW - 16;
                ctx.fill(sliderX, sliderY, sliderX + sliderW, sliderY + 4, border);
                int fillW = (int) (sliderW * Math.min(1f, Ma0zVisualsClient.config.wingsScale / 2f));
                ctx.fill(sliderX, sliderY, sliderX + fillW, sliderY + 4, accent);
                ctx.drawText(this.textRenderer, "Палитра", subX + 8, subY + 110, 0xFFAAAAAA, false);
                drawHueSlider(ctx, subX + 8, subY + 124, subW - 16, 12, Ma0zVisualsClient.config.wingsColor);
            } else if (selectedCardId.equals("hats")) {
                ctx.drawText(this.textRenderer, "Модель", subX + 8, subY + 34, 0xFFAAAAAA, false);
                String[] models = {"hat1", "hat2", "hat3"};
                for (int i = 0; i < models.length; i++) {
                    int bx = subX + 8 + i * 60, by = subY + 50;
                    ctx.fill(bx, by, bx + 54, by + 20, border);
                    ctx.drawText(this.textRenderer, models[i], bx + 6, by + 6, 0xFFFFFFFF, false);
                }
                ctx.drawText(this.textRenderer, "Палитра", subX + 8, subY + 80, 0xFFAAAAAA, false);
                drawHueSlider(ctx, subX + 8, subY + 94, subW - 16, 12, Ma0zVisualsClient.config.hatColor);
            } else if (selectedCardId.equals("trailParticles")) {
                loadFolder("config/ma0zvisuals/particles", particleFiles, particleTex, particleX, particleY, "pt");
                int perRow = 4, tile = 32, pad = 8;
                for (int i = 0; i < particleFiles.size(); i++) {
                    int tx = subX + 8 + (i % perRow) * (tile + pad);
                    int ty = subY + 34 + (i / perRow) * (tile + pad);
                    ctx.fill(tx - 2, ty - 2, tx + tile + 2, ty + tile + 2, border);
                    ctx.drawTexture(RenderLayer::getGuiTextured,
                            particleTex.get(i), tx, ty, 0f, 0f, tile, tile, tile, tile, tile, tile);
                    particleX.set(i, tx);
                    particleY.set(i, ty);
                }
                ctx.drawText(this.textRenderer, "Палитра", subX + 8, subY + 180, 0xFFAAAAAA, false);
                drawHueSlider(ctx, subX + 8, subY + 194, subW - 16, 12, Ma0zVisualsClient.config.particleColor);
            } else if (selectedCardId.equals("nametags")) {
                ctx.drawText(this.textRenderer, "Размер", subX + 8, subY + 34, 0xFFAAAAAA, false);
                int sliderX = subX + 8, sliderY = subY + 48, sliderW = subW - 16;
                ctx.fill(sliderX, sliderY, sliderX + sliderW, sliderY + 4, border);
                int fillW = (int) (sliderW * Math.min(1f, Ma0zVisualsClient.config.nametagSize / 2f));
                ctx.fill(sliderX, sliderY, sliderX + fillW, sliderY + 4, accent);
                ctx.drawText(this.textRenderer, "Палитра", subX + 8, subY + 64, 0xFFAAAAAA, false);
                drawHueSlider(ctx, subX + 8, subY + 78, subW - 16, 12, Ma0zVisualsClient.config.nametagColor);
            } else if (selectedCardId.equals("zoom")) {
                ctx.drawText(this.textRenderer, "Плавность", subX + 8, subY + 34, 0xFFAAAAAA, false);
                int sliderX = subX + 8, sliderY = subY + 48, sliderW = subW - 16;
                ctx.fill(sliderX, sliderY, sliderX + sliderW, sliderY + 4, border);
                int fillW = (int) (sliderW * Ma0zVisualsClient.config.zoomSmoothness);
                ctx.fill(sliderX, sliderY, sliderX + fillW, sliderY + 4, accent);
                ctx.drawText(this.textRenderer, "Дальность", subX + 8, subY + 64, 0xFFAAAAAA, false);
                ctx.fill(sliderX, sliderY + 20, sliderX + sliderW, sliderY + 24, border);
                int fillW2 = (int) (sliderW * Math.min(1f, Ma0zVisualsClient.config.zoomDistance / 3f));
                ctx.fill(sliderX, sliderY + 20, sliderX + fillW2, sliderY + 24, accent);
            } else if (selectedCardId.equals("themes")) {
                loadFolder("config/ma0zvisuals/themes", themeBgs, themeBgTex, themeBgX, themeBgY, "th");
                int perRow = 4, tile = 32, pad = 8;
                for (int i = 0; i < themeBgs.size(); i++) {
                    int tx = subX + 8 + (i % perRow) * (tile + pad);
                    int ty = subY + 34 + (i / perRow) * (tile + pad);
                    ctx.fill(tx - 2, ty - 2, tx + tile + 2, ty + tile + 2, border);
                    ctx.drawTexture(RenderLayer::getGuiTextured,
                            themeBgTex.get(i), tx, ty, 0f, 0f, tile, tile, tile, tile, tile, tile);
                    themeBgX.set(i, tx);
                    themeBgY.set(i, ty);
                }
                ctx.drawText(this.textRenderer, "Тема", subX + 8, subY + 150, 0xFFAAAAAA, false);
                int sliderX = subX + 8, sliderY = subY + 164, sliderW = subW - 16;
                ctx.fill(sliderX, sliderY, sliderX + sliderW, sliderY + 4, border);
                int fillW = (int) (sliderW * (Ma0zVisualsClient.config.theme / 3f));
                ctx.fill(sliderX, sliderY, sliderX + fillW, sliderY + 4, accent);
                ctx.drawText(this.textRenderer, "Блюр", subX + 8, subY + 180, 0xFFAAAAAA, false);
                ctx.fill(sliderX, sliderY + 20, sliderX + sliderW, sliderY + 24, border);
                int fillW2 = (int) (sliderW * Ma0zVisualsClient.config.menuBlur);
                ctx.fill(sliderX, sliderY + 20, sliderX + fillW2, sliderY + 24, accent);
                ctx.drawText(this.textRenderer, "Закругление", subX + 8, subY + 200, 0xFFAAAAAA, false);
                ctx.fill(sliderX, sliderY + 40, sliderX + sliderW, sliderY + 44, border);
                int fillW3 = (int) (sliderW * Math.min(1f, Ma0zVisualsClient.config.menuCornerRadius / 20f));
                ctx.fill(sliderX, sliderY + 40, sliderX + fillW3, sliderY + 44, accent);
                ctx.drawText(this.textRenderer, "Цвет меню", subX + 8, subY + 220, 0xFFAAAAAA, false);
                drawHueSlider(ctx, subX + 8, subY + 234, subW - 16, 12, Ma0zVisualsClient.config.submenuColor);
            } else if (selectedCardId.equals("keybinds")) {
                ctx.drawText(this.textRenderer, "Оверлей кнопок", subX + 8, subY + 34, 0xFFAAAAAA, false);
                ctx.fill(subX + 8, subY + 50, subX + 48, subY + 70,
                        Ma0zVisualsClient.config.keybindOverlay ? accent : border);
                ctx.drawText(this.textRenderer,
                        Ma0zVisualsClient.config.keybindOverlay ? "ВКЛ" : "ВЫКЛ",
                        subX + 14, subY + 56, 0xFFFFFFFF, false);
            }
        }

        ctx.fill(winX + 8, winY + winH - 32, winX + sidebarW - 8, winY + winH - 8, 0xFF2A1418);
        ctx.drawText(this.textRenderer, "Выйти", winX + 50, winY + winH - 24, 0xFFFF5555, false);

        ctx.drawText(this.textRenderer, "Мод косметический. Проверяй правила сервера.",
                winX + sidebarW + 10, winY + winH - 16, 0xFFFF6666, false);
    }

    private void drawHueSlider(DrawContext ctx, int x, int y, int w, int h, int currentColor) {
        int segments = 60;
        int segW = Math.max(1, w / segments);
        for (int i = 0; i < segments; i++) {
            float hue = i / (float) segments;
            int color = java.awt.Color.HSBtoRGB(hue, 1f, 1f) & 0xFFFFFF;
            ctx.fill(x + i * segW, y, x + (i + 1) * segW, y + h, 0xFF000000 | color);
        }
        int currentHue = (int) (java.awt.Color.RGBtoHSB(
                (currentColor >> 16) & 0xFF,
                (currentColor >> 8) & 0xFF,
                currentColor & 0xFF, null)[0] * w);
        ctx.fill(x + currentHue, y - 2, x + currentHue + 3, y + h + 2, 0xFFFFFFFF);
    }

    // Реальное скругление: рисуем прямоугольник и срезаем углы цветом фона
    private void drawRoundedRect(DrawContext ctx, int x, int y, int w, int h, int color, int r) {
        int rr = Math.min(r, Math.min(w, h) / 2);
        if (rr <= 0) {
            ctx.fill(x, y, x + w, y + h, color);
            return;
        }
        ctx.fill(x + rr, y, x + w - rr, y + h, color);
        ctx.fill(x, y + rr, x + w, y + h - rr, color);

        // Срезаем углы (рисуем треугольники фоном)
        int bgColor = 0xCC000000;
        for (int i = 0; i < rr; i++) {
            int cut = rr - i;
            ctx.fill(x + i, y + i, x + i + cut, y + i + 1, bgColor);
            ctx.fill(x + w - i - cut, y + i, x + w - i, y + i + 1, bgColor);
            ctx.fill(x + i, y + h - i - 1, x + i + cut, y + h - i, bgColor);
            ctx.fill(x + w - i - cut, y + h - i - 1, x + w - i, y + h - i, bgColor);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseX >= winX + 8 && mouseX <= winX + 130 &&
                mouseY >= winY + winH - 32 && mouseY <= winY + winH - 8) {
            this.close();
            return true;
        }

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

        if (selectedCardId != null) {
            int subX = winX + winW + 10;
            int subY = winY;
            int subW = 190;

            if (selectedCardId.equals("skinPhoto")) {
                for (int i = 0; i < skinPhotos.size(); i++) {
                    int tx = skinPhotoX.get(i), ty = skinPhotoY.get(i);
                    if (mouseX >= tx && mouseX <= tx + 32 && mouseY >= ty && mouseY <= ty + 32) {
                        Ma0zVisualsClient.config.skinPhotoFile = skinPhotos.get(i).getName();
                        Ma0zVisualsClient.config.skinPhoto = true;
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                }
                int sliderX = subX + 8, sliderY = subY + 194, sliderW = subW - 16;
                if (mouseY >= sliderY - 4 && mouseY <= sliderY + 8 &&
                        mouseX >= sliderX && mouseX <= sliderX + sliderW) {
                    Ma0zVisualsClient.config.skinPhotoScale = Math.max(0.2f, (float) ((mouseX - sliderX) / sliderW) * 2f);
                    Ma0zVisualsClient.config.save();
                    return true;
                }
            } else if (selectedCardId.equals("customCape")) {
                for (int i = 0; i < capeFiles.size(); i++) {
                    int tx = capeX.get(i), ty = capeY.get(i);
                    if (mouseX >= tx && mouseX <= tx + 32 && mouseY >= ty && mouseY <= ty + 32) {
                        Ma0zVisualsClient.config.capeFile = capeFiles.get(i).getName();
                        Ma0zVisualsClient.config.customCape = true;
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                }
            } else if (selectedCardId.equals("wings")) {
                String[] models = {"model1", "model2", "model3"};
                for (int i = 0; i < models.length; i++) {
                    int bx = subX + 8 + i * 60, by = subY + 50;
                    if (mouseX >= bx && mouseX <= bx + 54 && mouseY >= by && mouseY <= by + 20) {
                        Ma0zVisualsClient.config.wingsModel = models[i];
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                }
                int sliderX = subX + 8, sliderY = subY + 94, sliderW = subW - 16;
                if (mouseY >= sliderY - 4 && mouseY <= sliderY + 8 &&
                        mouseX >= sliderX && mouseX <= sliderX + sliderW) {
                    Ma0zVisualsClient.config.wingsScale = Math.max(0.2f, (float) ((mouseX - sliderX) / sliderW) * 2f);
                    Ma0zVisualsClient.config.save();
                    return true;
                }
                int palX = subX + 8, palY = subY + 124, palW = subW - 16;
                if (mouseY >= palY && mouseY <= palY + 12 && mouseX >= palX && mouseX <= palX + palW) {
                    float hue = (float) ((mouseX - palX) / palW);
                    Ma0zVisualsClient.config.wingsColor = java.awt.Color.HSBtoRGB(hue, 1f, 1f) & 0xFFFFFF;
                    Ma0zVisualsClient.config.save();
                    return true;
                }
            } else if (selectedCardId.equals("hats")) {
                String[] models = {"hat1", "hat2", "hat3"};
                for (int i = 0; i < models.length; i++) {
                    int bx = subX + 8 + i * 60, by = subY + 50;
                    if (mouseX >= bx && mouseX <= bx + 54 && mouseY >= by && mouseY <= by + 20) {
                        Ma0zVisualsClient.config.hatModel = models[i];
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                }
                int palX = subX + 8, palY = subY + 94, palW = subW - 16;
                if (mouseY >= palY && mouseY <= palY + 12 && mouseX >= palX && mouseX <= palX + palW) {
                    float hue = (float) ((mouseX - palX) / palW);
                    Ma0zVisualsClient.config.hatColor = java.awt.Color.HSBtoRGB(hue, 1f, 1f) & 0xFFFFFF;
                    Ma0zVisualsClient.config.save();
                    return true;
                }
            } else if (selectedCardId.equals("trailParticles")) {
                for (int i = 0; i < particleFiles.size(); i++) {
                    int tx = particleX.get(i), ty = particleY.get(i);
                    if (mouseX >= tx && mouseX <= tx + 32 && mouseY >= ty && mouseY <= ty + 32) {
                        Ma0zVisualsClient.config.particleFile = particleFiles.get(i).getName();
                        Ma0zVisualsClient.config.trailParticles = true;
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                }
                int palX = subX + 8, palY = subY + 194, palW = subW - 16;
                if (mouseY >= palY && mouseY <= palY + 12 && mouseX >= palX && mouseX <= palX + palW) {
                    float hue = (float) ((mouseX - palX) / palW);
                    Ma0zVisualsClient.config.particleColor = java.awt.Color.HSBtoRGB(hue, 1f, 1f) & 0xFFFFFF;
                    Ma0zVisualsClient.config.save();
                    return true;
                }
            } else if (selectedCardId.equals("nametags")) {
                int sliderX = subX + 8, sliderY = subY + 48, sliderW = subW - 16;
                if (mouseY >= sliderY - 4 && mouseY <= sliderY + 8 &&
                        mouseX >= sliderX && mouseX <= sliderX + sliderW) {
                    Ma0zVisualsClient.config.nametagSize = Math.max(0.2f, (float) ((mouseX - sliderX) / sliderW) * 2f);
                    Ma0zVisualsClient.config.save();
                    return true;
                }
                int palX = subX + 8, palY = subY + 78, palW = subW - 16;
                if (mouseY >= palY && mouseY <= palY + 12 && mouseX >= palX && mouseX <= palX + palW) {
                    float hue = (float) ((mouseX - palX) / palW);
                    Ma0zVisualsClient.config.nametagColor = java.awt.Color.HSBtoRGB(hue, 1f, 1f) & 0xFFFFFF;
                    Ma0zVisualsClient.config.save();
                    return true;
                }
            } else if (selectedCardId.equals("zoom")) {
                int sliderX = subX + 8, sliderY = subY + 48, sliderW = subW - 16;
                if (mouseY >= sliderY - 4 && mouseY <= sliderY + 8 &&
                        mouseX >= sliderX && mouseX <= sliderX + sliderW) {
                    Ma0zVisualsClient.config.zoomSmoothness = (float) ((mouseX - sliderX) / sliderW);
                    Ma0zVisualsClient.config.save();
                    return true;
                }
                if (mouseY >= sliderY + 16 && mouseY <= sliderY + 28 &&
                        mouseX >= sliderX && mouseX <= sliderX + sliderW) {
                    Ma0zVisualsClient.config.zoomDistance = Math.max(0.5f, (float) ((mouseX - sliderX) / sliderW) * 3f);
                    Ma0zVisualsClient.config.save();
                    return true;
                }
            } else if (selectedCardId.equals("themes")) {
                for (int i = 0; i < themeBgs.size(); i++) {
                    int tx = themeBgX.get(i), ty = themeBgY.get(i);
                    if (mouseX >= tx && mouseX <= tx + 32 && mouseY >= ty && mouseY <= ty + 32) {
                        Ma0zVisualsClient.config.menuBackground = themeBgs.get(i).getName();
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                }
                int sliderX = subX + 8, sliderY = subY + 164, sliderW = subW - 16;
                if (mouseY >= sliderY - 4 && mouseY <= sliderY + 8 &&
                        mouseX >= sliderX && mouseX <= sliderX + sliderW) {
                    Ma0zVisualsClient.config.theme = (int) (((mouseX - sliderX) / sliderW) * 3f);
                    applyTheme();
                    Ma0zVisualsClient.config.save();
                    return true;
                }
                if (mouseY >= sliderY + 16 && mouseY <= sliderY + 28 &&
                        mouseX >= sliderX && mouseX <= sliderX + sliderW) {
                    Ma0zVisualsClient.config.menuBlur = (float) ((mouseX - sliderX) / sliderW);
                    Ma0zVisualsClient.config.save();
                    return true;
                }
                if (mouseY >= sliderY + 36 && mouseY <= sliderY + 48 &&
                        mouseX >= sliderX && mouseX <= sliderX + sliderW) {
                    Ma0zVisualsClient.config.menuCornerRadius = (int) (((mouseX - sliderX) / sliderW) * 20f);
                    Ma0zVisualsClient.config.save();
                    return true;
                }
                int palX = subX + 8, palY = subY + 234, palW = subW - 16;
                if (mouseY >= palY && mouseY <= palY + 12 && mouseX >= palX && mouseX <= palX + palW) {
                    float hue = (float) ((mouseX - palX) / palW);
                    Ma0zVisualsClient.config.submenuColor = 0xFF000000 |
                            (java.awt.Color.HSBtoRGB(hue, 0.2f, 0.15f) & 0xFFFFFF);
                    Ma0zVisualsClient.config.save();
                    return true;
                }
            } else if (selectedCardId.equals("keybinds")) {
                if (mouseX >= subX + 8 && mouseX <= subX + 48 &&
                        mouseY >= subY + 50 && mouseY <= subY + 70) {
                    Ma0zVisualsClient.config.keybindOverlay = !Ma0zVisualsClient.config.keybindOverlay;
                    Ma0zVisualsClient.config.save();
                    return true;
                }
            }
        }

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
                if (card.id.equals("keybinds")) {
                    this.close();
                    MinecraftClient.getInstance().setScreen(new KeybindsScreen());
                    return true;
                } else if (card.id.equals("customCape")) { cfg.customCape = !cfg.customCape; card.active = cfg.customCape; }
                else if (card.id.equals("wings")) { cfg.wings = !cfg.wings; card.active = cfg.wings; }
                else if (card.id.equals("hats")) { cfg.hats = !cfg.hats; card.active = cfg.hats; }
                else if (card.id.equals("nametags")) { cfg.nametags = !cfg.nametags; card.active = cfg.nametags; }
                else if (card.id.equals("zoom")) { cfg.zoom = !cfg.zoom; card.active = cfg.zoom; }
                else if (card.id.equals("antiAfk")) { cfg.antiAfk = !cfg.antiAfk; card.active = cfg.antiAfk; }
                else if (card.id.equals("itemScroller")) { cfg.itemScroller = !cfg.itemScroller; card.active = cfg.itemScroller; }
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
