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

    private final List<File> wingFiles = new ArrayList<>();
    private final List<Identifier> wingTex = new ArrayList<>();
    private final List<Integer> wingX = new ArrayList<>();
    private final List<Integer> wingY = new ArrayList<>();

    private final List<File> hatFiles = new ArrayList<>();
    private final List<Identifier> hatTex = new ArrayList<>();
    private final List<Integer> hatX = new ArrayList<>();
    private final List<Integer> hatY = new ArrayList<>();

    private final List<File> particleFiles = new ArrayList<>();
    private final List<Identifier> particleTex = new ArrayList<>();
    private final List<Integer> particleX = new ArrayList<>();
    private final List<Integer> particleY = new ArrayList<>();

    private final List<File> themeBgs = new ArrayList<>();
    private final List<Identifier> themeBgTex = new ArrayList<>();
    private final List<Integer> themeBgX = new ArrayList<>();
    private final List<Integer> themeBgY = new ArrayList<>();

    private int winX, winY, winW = 620, winH = 440;
    private String activeSlider = null;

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

        int cardW = 200, cardH = 56;
        int startX = winX + 160, startY = winY + 90;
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

    private void loadFolder(String path, List<File> files, List<Identifier> tex,
                            List<Integer> xs, List<Integer> ys, String prefix) {
        files.clear(); tex.clear(); xs.clear(); ys.clear();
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
                texture.upload();
            } catch (Exception e) {
                e.printStackTrace();
            }
            tex.add(id); xs.add(0); ys.add(0);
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

        int sidebarW = 140;
        ctx.fill(winX + 1, winY + 1, winX + sidebarW, winY + winH - 1, panel);
        ctx.drawText(this.textRenderer, "ma0z visuals", winX + 14, winY + 12, 0xFFFFFFFF, true);

        String[] groups = {"Cosmetics", "Render", "Player", "Util"};
        int gy = winY + 50;
        for (String g : groups) {
            boolean active = g.equals(activeGroup);
            if (active) ctx.fill(winX + 6, gy - 3, winX + sidebarW - 6, gy + 21, accent | 0xFF000000);
            ctx.drawText(this.textRenderer, getIcon(g), winX + 12, gy, active ? 0xFFFFFFFF : 0xFFAAAAAA, false);
            ctx.drawText(this.textRenderer, g, winX + 30, gy, active ? 0xFFFFFFFF : 0xFFAAAAAA, false);
            gy += 30;
        }

        ctx.drawText(this.textRenderer, activeGroup, winX + sidebarW + 12, winY + 14, 0xFFFFFFFF, true);
        ctx.fill(winX + winW - 220, winY + 10, winX + winW - 40, winY + 30, border);
        ctx.drawText(this.textRenderer, "Поиск", winX + winW - 212, winY + 16, 0xFF777777, false);
        ctx.drawText(this.textRenderer, "⚙", winX + winW - 26, winY + 14, 0xFFAAAAAA, false);

        String status = SkinPhotoUtil.hasPhoto() ? "Фото: загружено" : "Фото: не выбрано";
        ctx.drawText(this.textRenderer, status, winX + sidebarW + 12, winY + 44, 0xFFAAAAAA, false);

        for (CardWidget card : cards) {
            card.render(ctx, this.textRenderer, mouseX, mouseY, border, accent);
        }

        if (selectedCardId != null && panelAnim > 0.01f) {
            int subW = 220, subH = 360;
            int subX = winX + winW + 10;
            int subY = winY;
            int offset = (int) ((1f - panelAnim) * 30);
            subX += offset;

            int subColor = Ma0zVisualsClient.config.submenuColor | 0xFF000000;
            drawRoundedRect(ctx, subX, subY, subW, subH, subColor, radius);
            ctx.drawText(this.textRenderer, selectedCardId, subX + 8, subY + 8, 0xFFFFFFFF, true);

            if (selectedCardId.equals("skinPhoto")) {
                loadFolder("config/ma0zvisuals/skinphotos", skinPhotos, skinPhotoTex, skinPhotoX, skinPhotoY, "sp");
                int perRow = 4, tile = 32, pad = 8;
                for (int i = 0; i < skinPhotos.size(); i++) {
                    int px = subX + 8 + (i % perRow) * (tile + pad);
                    int py = subY + 34 + (i / perRow) * (tile + pad);
                    boolean chosen = skinPhotos.get(i).getName().equals(Ma0zVisualsClient.config.skinPhotoFile);
                    ctx.fill(px - 2, py - 2, px + tile + 2, py + tile + 2, chosen ? (accent | 0xFF000000) : border);
                    ctx.drawTexture(RenderLayer::getGuiTextured,
                            skinPhotoTex.get(i), px, py, 0f, 0f, tile, tile, tile, tile, tile, tile);
                    skinPhotoX.set(i, px);
                    skinPhotoY.set(i, py);
                }
                String chosenName = Ma0zVisualsClient.config.skinPhotoFile;
                ctx.drawText(this.textRenderer, "Выбрано: " + (chosenName.isEmpty() ? "нет" : chosenName),
                        subX + 8, subY + 150, 0xFFAAAAAA, false);
                ctx.drawText(this.textRenderer, "Размер", subX + 8, subY + 168, 0xFFAAAAAA, false);
                drawRoundSlider(ctx, subX + 8, subY + 186, subW - 16,
                        Math.min(1f, Ma0zVisualsClient.config.skinPhotoScale / 2f));
            } else if (selectedCardId.equals("customCape")) {
                loadFolder("config/ma0zvisuals/capes", capeFiles, capeTex, capeX, capeY, "cape");
                int perRow = 4, tile = 32, pad = 8;
                for (int i = 0; i < capeFiles.size(); i++) {
                    int px = subX + 8 + (i % perRow) * (tile + pad);
                    int py = subY + 34 + (i / perRow) * (tile + pad);
                    boolean chosen = capeFiles.get(i).getName().equals(Ma0zVisualsClient.config.capeFile);
                    ctx.fill(px - 2, py - 2, px + tile + 2, py + tile + 2, chosen ? (accent | 0xFF000000) : border);
                    ctx.drawTexture(RenderLayer::getGuiTextured,
                            capeTex.get(i), px, py, 0f, 0f, tile, tile, tile, tile, tile, tile);
                    capeX.set(i, px);
                    capeY.set(i, py);
                }
                String chosenName = Ma0zVisualsClient.config.capeFile;
                ctx.drawText(this.textRenderer, "Выбрано: " + (chosenName.isEmpty() ? "нет" : chosenName),
                        subX + 8, subY + 150, 0xFFAAAAAA, false);
            } else if (selectedCardId.equals("wings")) {
                loadFolder("config/ma0zvisuals/wings", wingFiles, wingTex, wingX, wingY, "wg");
                int perRow = 4, tile = 32, pad = 8;
                for (int i = 0; i < wingFiles.size(); i++) {
                    int px = subX + 8 + (i % perRow) * (tile + pad);
                    int py = subY + 34 + (i / perRow) * (tile + pad);
                    boolean chosen = wingFiles.get(i).getName().equals(Ma0zVisualsClient.config.wingsFile);
                    ctx.fill(px - 2, py - 2, px + tile + 2, py + tile + 2, chosen ? (accent | 0xFF000000) : border);
                    ctx.drawTexture(RenderLayer::getGuiTextured,
                            wingTex.get(i), px, py, 0f, 0f, tile, tile, tile, tile, tile, tile);
                    wingX.set(i, px);
                    wingY.set(i, py);
                }
                ctx.drawText(this.textRenderer, "Модель (3D)", subX + 8, subY + 86, 0xFFAAAAAA, false);
                String[] models = {"vshape", "wide", "angel"};
                for (int i = 0; i < models.length; i++) {
                    int bx = subX + 8 + i * 68, by = subY + 102;
                    boolean chosen = models[i].equals(Ma0zVisualsClient.config.wingsModel);
                    ctx.fill(bx, by, bx + 62, by + 20, chosen ? (accent | 0xFF000000) : border);
                    ctx.drawText(this.textRenderer, models[i], bx + 4, by + 6, 0xFFFFFFFF, false);
                }
                ctx.drawText(this.textRenderer, "Размер", subX + 8, subY + 132, 0xFFAAAAAA, false);
                drawRoundSlider(ctx, subX + 8, subY + 150, subW - 16,
                        Math.min(1f, Ma0zVisualsClient.config.wingsScale / 2f));
                ctx.drawText(this.textRenderer, "Палитра", subX + 8, subY + 170, 0xFFAAAAAA, false);
                drawHueSlider(ctx, subX + 8, subY + 188, subW - 16, 12, Ma0zVisualsClient.config.wingsColor);
            } else if (selectedCardId.equals("hats")) {
                loadFolder("config/ma0zvisuals/hats", hatFiles, hatTex, hatX, hatY, "ht");
                int perRow = 4, tile = 32, pad = 8;
                for (int i = 0; i < hatFiles.size(); i++) {
                    int px = subX + 8 + (i % perRow) * (tile + pad);
                    int py = subY + 34 + (i / perRow) * (tile + pad);
                    boolean chosen = hatFiles.get(i).getName().equals(Ma0zVisualsClient.config.hatFile);
                    ctx.fill(px - 2, py - 2, px + tile + 2, py + tile + 2, chosen ? (accent | 0xFF000000) : border);
                    ctx.drawTexture(RenderLayer::getGuiTextured,
                            hatTex.get(i), px, py, 0f, 0f, tile, tile, tile, tile, tile, tile);
                    hatX.set(i, px);
                    hatY.set(i, py);
                }
                ctx.drawText(this.textRenderer, "Модель (3D)", subX + 8, subY + 86, 0xFFAAAAAA, false);
                String[] models = {"cone", "brim", "crown"};
                for (int i = 0; i < models.length; i++) {
                    int bx = subX + 8 + i * 68, by = subY + 102;
                    boolean chosen = models[i].equals(Ma0zVisualsClient.config.hatModel);
                    ctx.fill(bx, by, bx + 62, by + 20, chosen ? (accent | 0xFF000000) : border);
                    ctx.drawText(this.textRenderer, models[i], bx + 4, by + 6, 0xFFFFFFFF, false);
                }
                ctx.drawText(this.textRenderer, "Размер", subX + 8, subY + 132, 0xFFAAAAAA, false);
                drawRoundSlider(ctx, subX + 8, subY + 150, subW - 16,
                        Math.min(1f, Ma0zVisualsClient.config.hatScale / 2f));
                ctx.drawText(this.textRenderer, "Палитра", subX + 8, subY + 170, 0xFFAAAAAA, false);
                drawHueSlider(ctx, subX + 8, subY + 188, subW - 16, 12, Ma0zVisualsClient.config.hatColor);
            } else if (selectedCardId.equals("trailParticles")) {
                loadFolder("config/ma0zvisuals/particles", particleFiles, particleTex, particleX, particleY, "pt");
                int perRow = 4, tile = 32, pad = 8;
                for (int i = 0; i < particleFiles.size(); i++) {
                    int px = subX + 8 + (i % perRow) * (tile + pad);
                    int py = subY + 34 + (i / perRow) * (tile + pad);
                    boolean chosen = particleFiles.get(i).getName().equals(Ma0zVisualsClient.config.particleFile);
                    ctx.fill(px - 2, py - 2, px + tile + 2, py + tile + 2, chosen ? (accent | 0xFF000000) : border);
                    ctx.drawTexture(RenderLayer::getGuiTextured,
                            particleTex.get(i), px, py, 0f, 0f, tile, tile, tile, tile, tile, tile);
                    particleX.set(i, px);
                    particleY.set(i, py);
                }
                String chosenName = Ma0zVisualsClient.config.particleFile;
                ctx.drawText(this.textRenderer, "Выбрано: " + (chosenName.isEmpty() ? "нет" : chosenName),
                        subX + 8, subY + 150, 0xFFAAAAAA, false);
                ctx.drawText(this.textRenderer, "Размер", subX + 8, subY + 168, 0xFFAAAAAA, false);
                drawRoundSlider(ctx, subX + 8, subY + 186, subW - 16,
                        Math.min(1f, Ma0zVisualsClient.config.particleSize / 4f));
                ctx.drawText(this.textRenderer, "Палитра", subX + 8, subY + 206, 0xFFAAAAAA, false);
                drawHueSlider(ctx, subX + 8, subY + 224, subW - 16, 12, Ma0zVisualsClient.config.particleColor);
            } else if (selectedCardId.equals("nametags")) {
                ctx.drawText(this.textRenderer, "Размер", subX + 8, subY + 34, 0xFFAAAAAA, false);
                drawRoundSlider(ctx, subX + 8, subY + 52, subW - 16,
                        Math.min(1f, Ma0zVisualsClient.config.nametagSize / 2f));
                ctx.drawText(this.textRenderer, "Палитра", subX + 8, subY + 72, 0xFFAAAAAA, false);
                drawHueSlider(ctx, subX + 8, subY + 90, subW - 16, 12, Ma0zVisualsClient.config.nametagColor);
            } else if (selectedCardId.equals("zoom")) {
                ctx.drawText(this.textRenderer, "Плавность", subX + 8, subY + 34, 0xFFAAAAAA, false);
                drawRoundSlider(ctx, subX + 8, subY + 52, subW - 16,
                        Ma0zVisualsClient.config.zoomSmoothness);
                ctx.drawText(this.textRenderer, "Дальность", subX + 8, subY + 72, 0xFFAAAAAA, false);
                drawRoundSlider(ctx, subX + 8, subY + 90, subW - 16,
                        Math.min(1f, Ma0zVisualsClient.config.zoomDistance / 3f));
            } else if (selectedCardId.equals("themes")) {
                loadFolder("config/ma0zvisuals/themes", themeBgs, themeBgTex, themeBgX, themeBgY, "th");
                int perRow = 4, tile = 32, pad = 8;
                for (int i = 0; i < themeBgs.size(); i++) {
                    int px = subX + 8 + (i % perRow) * (tile + pad);
                    int py = subY + 34 + (i / perRow) * (tile + pad);
                    boolean chosen = themeBgs.get(i).getName().equals(Ma0zVisualsClient.config.menuBackground);
                    ctx.fill(px - 2, py - 2, px + tile + 2, py + tile + 2, chosen ? (accent | 0xFF000000) : border);
                    ctx.drawTexture(RenderLayer::getGuiTextured,
                            themeBgTex.get(i), px, py, 0f, 0f, tile, tile, tile, tile, tile, tile);
                    themeBgX.set(i, px);
                    themeBgY.set(i, py);
                }
                ctx.drawText(this.textRenderer, "Цвет тумблеров", subX + 8, subY + 150, 0xFFAAAAAA, false);
                drawHueSlider(ctx, subX + 8, subY + 168, subW - 16, 12, Ma0zVisualsClient.config.accentColor);
                ctx.drawText(this.textRenderer, "Цвет фона/рамок", subX + 8, subY + 188, 0xFFAAAAAA, false);
                drawHueSlider(ctx, subX + 8, subY + 206, subW - 16, 12, Ma0zVisualsClient.config.borderColor);
                ctx.drawText(this.textRenderer, "Блюр", subX + 8, subY + 226, 0xFFAAAAAA, false);
                drawRoundSlider(ctx, subX + 8, subY + 244, subW - 16, Ma0zVisualsClient.config.menuBlur);
            } else if (selectedCardId.equals("keybinds")) {
                ctx.drawText(this.textRenderer, "Оверлей кнопок", subX + 8, subY + 34, 0xFFAAAAAA, false);
                ctx.fill(subX + 8, subY + 50, subX + 48, subY + 70,
                        Ma0zVisualsClient.config.keybindOverlay ? (accent | 0xFF000000) : border);
                ctx.drawText(this.textRenderer,
                        Ma0zVisualsClient.config.keybindOverlay ? "ВКЛ" : "ВЫКЛ",
                        subX + 14, subY + 56, 0xFFFFFFFF, false);
            }
        }

        ctx.drawText(this.textRenderer, "ma0zzz", winX + 14, winY + winH - 30, 0xFFFFFFFF, true);
        ctx.drawText(this.textRenderer, "User", winX + 14, winY + winH - 18, 0xFF777777, false);

        ctx.drawText(this.textRenderer, "Выйти", winX + sidebarW + 14, winY + winH - 24, 0xFFFF5555, false);

        ctx.drawText(this.textRenderer, "Мод косметический. Проверяй правила сервера.",
                winX + sidebarW + 70, winY + winH - 24, 0xFFFF6666, false);
    }

    private String getIcon(String group) {
        return switch (group) {
            case "Cosmetics" -> "☻";
            case "Render" -> "◉";
            case "Player" -> "✦";
            default -> "⚙";
        };
    }

    private void drawRoundSlider(DrawContext ctx, int x, int y, int w, float value) {
        int h = 6;
        ctx.fill(x, y, x + w, y + h, border);
        int fillW = (int) (w * Math.max(0f, Math.min(1f, value)));
        ctx.fill(x, y, x + fillW, y + h, accent | 0xFF000000);
        int knob = 10;
        int kx = x + fillW - knob / 2;
        ctx.fill(kx, y - 2, kx + knob, y + h + 2, 0xFFFFFFFF);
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

    private void drawRoundedRect(DrawContext ctx, int x, int y, int w, int h, int color, int r) {
        int rr = Math.min(r, Math.min(w, h) / 2);
        if (rr <= 0) { ctx.fill(x, y, x + w, y + h, color); return; }
        ctx.fill(x + rr, y, x + w - rr, y + h, color);
        ctx.fill(x, y + rr, x + w, y + h - rr, color);
        int bgColor = 0xCC000000;
        for (int i = 0; i < rr; i++) {
            int cut = rr - i;
            ctx.fill(x + i, y + i, x + i + cut, y + i + 1, bgColor);
            ctx.fill(x + w - i - cut, y + i, x + w - i, y + i + 1, bgColor);
            ctx.fill(x + i, y + h - i - 1, x + i + cut, y + h - i, bgColor);
            ctx.fill(x + w - i - cut, y + h - i - 1, x + w - i, y + h - i, bgColor);
        }
    }

    private boolean isSlider(int x, int y, int w, double mx, double my) {
        return mx >= x && mx <= x + w && my >= y - 6 && my <= y + 12;
    }

    private boolean isHue(int x, int y, int w, double mx, double my) {
        return mx >= x && mx <= x + w && my >= y - 4 && my <= y + 16;
    }

    private int hueFromMouse(double mx, int x, int w) {
        float hue = (float) ((mx - x) / w);
        hue = Math.max(0f, Math.min(1f, hue));
        return 0xFF000000 | (java.awt.Color.HSBtoRGB(hue, 1f, 1f) & 0xFFFFFF);
    }

    private void updateSlider(String name, double mouseX, int x, int w, float max) {
        float rel = (float) ((mouseX - x) / w);
        rel = Math.max(0f, Math.min(1f, rel));
        switch (name) {
            case "skinPhotoScale" -> Ma0zVisualsClient.config.skinPhotoScale = Math.max(0.2f, rel * max);
            case "wingsScale" -> Ma0zVisualsClient.config.wingsScale = Math.max(0.2f, rel * max);
            case "hatScale" -> Ma0zVisualsClient.config.hatScale = Math.max(0.2f, rel * max);
            case "particleSize" -> Ma0zVisualsClient.config.particleSize = Math.max(0.2f, rel * max);
            case "nametagSize" -> Ma0zVisualsClient.config.nametagSize = Math.max(0.2f, rel * max);
            case "zoomSmoothness" -> Ma0zVisualsClient.config.zoomSmoothness = rel;
            case "zoomDistance" -> Ma0zVisualsClient.config.zoomDistance = Math.max(0.5f, rel * max);
            case "menuBlur" -> Ma0zVisualsClient.config.menuBlur = rel;
        }
        Ma0zVisualsClient.config.save();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        activeSlider = null;

        int sidebarW = 140;

        if (mouseX >= winX + sidebarW + 10 && mouseX <= winX + sidebarW + 70 &&
                mouseY >= winY + winH - 32 && mouseY <= winY + winH - 12) {
            this.close();
            return true;
        }

        String[] groups = {"Cosmetics", "Render", "Player", "Util"};
        int gy = winY + 50;
        for (String g : groups) {
            if (mouseX >= winX + 6 && mouseX <= winX + sidebarW - 6 &&
                    mouseY >= gy - 3 && mouseY <= gy + 21) {
                activeGroup = g;
                selectedCardId = null;
                panelTarget = false;
                buildCards();
                return true;
            }
            gy += 30;
        }

        if (selectedCardId != null) {
            int subX = winX + winW + 10;
            int subY = winY;
            int subW = 220;

            if (selectedCardId.equals("skinPhoto")) {
                for (int i = 0; i < skinPhotos.size(); i++) {
                    int px = skinPhotoX.get(i), py = skinPhotoY.get(i);
                    if (mouseX >= px && mouseX <= px + 32 && mouseY >= py && mouseY <= py + 32) {
                        Ma0zVisualsClient.config.skinPhotoFile = skinPhotos.get(i).getName();
                        Ma0zVisualsClient.config.skinPhoto = true;
                        Ma0zVisualsClient.config.save();
                        Ma0zVisualsClient.reloadAllTextures();
                        return true;
                    }
                }
                if (isSlider(subX + 8, subY + 186, subW - 16, mouseX, mouseY)) {
                    activeSlider = "skinPhotoScale";
                    updateSlider("skinPhotoScale", mouseX, subX + 8, subW - 16, 2f);
                    return true;
                }
            } else if (selectedCardId.equals("customCape")) {
                for (int i = 0; i < capeFiles.size(); i++) {
                    int px = capeX.get(i), py = capeY.get(i);
                    if (mouseX >= px && mouseX <= px + 32 && mouseY >= py && mouseY <= py + 32) {
                        Ma0zVisualsClient.config.capeFile = capeFiles.get(i).getName();
                        Ma0zVisualsClient.config.customCape = true;
                        Ma0zVisualsClient.config.save();
                        Ma0zVisualsClient.reloadAllTextures();
                        return true;
                    }
                }
            } else if (selectedCardId.equals("wings")) {
                for (int i = 0; i < wingFiles.size(); i++) {
                    int px = wingX.get(i), py = wingY.get(i);
                    if (mouseX >= px && mouseX <= px + 32 && mouseY >= py && mouseY <= py + 32) {
                        Ma0zVisualsClient.config.wingsFile = wingFiles.get(i).getName();
                        Ma0zVisualsClient.config.wings = true;
                        Ma0zVisualsClient.config.save();
                        Ma0zVisualsClient.reloadAllTextures();
                        return true;
                    }
                }
                String[] models = {"vshape", "wide", "angel"};
                for (int i = 0; i < models.length; i++) {
                    int bx = subX + 8 + i * 68, by = subY + 102;
                    if (mouseX >= bx && mouseX <= bx + 62 && mouseY >= by && mouseY <= by + 20) {
                        Ma0zVisualsClient.config.wingsModel = models[i];
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                }
                if (isSlider(subX + 8, subY + 150, subW - 16, mouseX, mouseY)) {
                    activeSlider = "wingsScale";
                    updateSlider("wingsScale", mouseX, subX + 8, subW - 16, 2f);
                    return true;
                }
                if (isHue(subX + 8, subY + 188, subW - 16, mouseX, mouseY)) {
                    Ma0zVisualsClient.config.wingsColor = hueFromMouse(mouseX, subX + 8, subW - 16);
                    Ma0zVisualsClient.config.save();
                    return true;
                }
            } else if (selectedCardId.equals("hats")) {
                for (int i = 0; i < hatFiles.size(); i++) {
                    int px = hatX.get(i), py = hatY.get(i);
                    if (mouseX >= px && mouseX <= px + 32 && mouseY >= py && mouseY <= py + 32) {
                        Ma0zVisualsClient.config.hatFile = hatFiles.get(i).getName();
                        Ma0zVisualsClient.config.hats = true;
                        Ma0zVisualsClient.config.save();
                        Ma0zVisualsClient.reloadAllTextures();
                        return true;
                    }
                }
                String[] models = {"cone", "brim", "crown"};
                for (int i = 0; i < models.length; i++) {
                    int bx = subX + 8 + i * 68, by = subY + 102;
                    if (mouseX >= bx && mouseX <= bx + 62 && mouseY >= by && mouseY <= by + 20) {
                        Ma0zVisualsClient.config.hatModel = models[i];
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                }
                if (isSlider(subX + 8, subY + 150, subW - 16, mouseX, mouseY)) {
                    activeSlider = "hatScale";
                    updateSlider("hatScale", mouseX, subX + 8, subW - 16, 2f);
                    return true;
                }
                if (isHue(subX + 8, subY + 188, subW - 16, mouseX, mouseY)) {
                    Ma0zVisualsClient.config.hatColor = hueFromMouse(mouseX, subX + 8, subW - 16);
                    Ma0zVisualsClient.config.save();
                    return true;
                }
            } else if (selectedCardId.equals("trailParticles")) {
                for (int i = 0; i < particleFiles.size(); i++) {
                    int px = particleX.get(i), py = particleY.get(i);
                    if (mouseX >= px && mouseX <= px + 32 && mouseY >= py && mouseY <= py + 32) {
                        Ma0zVisualsClient.config.particleFile = particleFiles.get(i).getName();
                        Ma0zVisualsClient.config.trailParticles = true;
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                }
                if (isSlider(subX + 8, subY + 186, subW - 16, mouseX, mouseY)) {
                    activeSlider = "particleSize";
                    updateSlider("particleSize", mouseX, subX + 8, subW - 16, 4f);
                    return true;
                }
                if (isHue(subX + 8, subY + 224, subW - 16, mouseX, mouseY)) {
                    Ma0zVisualsClient.config.particleColor = hueFromMouse(mouseX, subX + 8, subW - 16);
                    Ma0zVisualsClient.config.save();
                    return true;
                }
            } else if (selectedCardId.equals("nametags")) {
                if (isSlider(subX + 8, subY + 52, subW - 16, mouseX, mouseY)) {
                    activeSlider = "nametagSize";
                    updateSlider("nametagSize", mouseX, subX + 8, subW - 16, 2f);
                    return true;
                }
                if (isHue(subX + 8, subY + 90, subW - 16, mouseX, mouseY)) {
                    Ma0zVisualsClient.config.nametagColor = hueFromMouse(mouseX, subX + 8, subW - 16);
                    Ma0zVisualsClient.config.save();
                    return true;
                }
            } else if (selectedCardId.equals("zoom")) {
                if (isSlider(subX + 8, subY + 52, subW - 16, mouseX, mouseY)) {
                    activeSlider = "zoomSmoothness";
                    updateSlider("zoomSmoothness", mouseX, subX + 8, subW - 16, 1f);
                    return true;
                }
                if (isSlider(subX + 8, subY + 90, subW - 16, mouseX, mouseY)) {
                    activeSlider = "zoomDistance";
                    updateSlider("zoomDistance", mouseX, subX + 8, subW - 16, 3f);
                    return true;
                }
            } else if (selectedCardId.equals("themes")) {
                for (int i = 0; i < themeBgs.size(); i++) {
                    int px = themeBgX.get(i), py = themeBgY.get(i);
                    if (mouseX >= px && mouseX <= px + 32 && mouseY >= py && mouseY <= py + 32) {
                        Ma0zVisualsClient.config.menuBackground = themeBgs.get(i).getName();
                        Ma0zVisualsClient.config.save();
                        return true;
                    }
                }
                if (isHue(subX + 8, subY + 168, subW - 16, mouseX, mouseY)) {
                    Ma0zVisualsClient.config.accentColor = hueFromMouse(mouseX, subX + 8, subW - 16);
                    Ma0zVisualsClient.config.save();
                    return true;
                }
                if (isHue(subX + 8, subY + 206, subW - 16, mouseX, mouseY)) {
                    Ma0zVisualsClient.config.borderColor = hueFromMouse(mouseX, subX + 8, subW - 16);
                    Ma0zVisualsClient.config.save();
                    return true;
                }
                if (isSlider(subX + 8, subY + 244, subW - 16, mouseX, mouseY)) {
                    activeSlider = "menuBlur";
                    updateSlider("menuBlur", mouseX, subX + 8, subW - 16, 1f);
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
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (activeSlider != null && selectedCardId != null) {
            int subX = winX + winW + 10;
            int subW = 220;
            float rel = (float) ((mouseX - (subX + 8)) / (subW - 16));
            rel = Math.max(0f, Math.min(1f, rel));

            switch (activeSlider) {
                case "skinPhotoScale" -> Ma0zVisualsClient.config.skinPhotoScale = Math.max(0.2f, rel * 2f);
                case "wingsScale" -> Ma0zVisualsClient.config.wingsScale = Math.max(0.2f, rel * 2f);
                case "hatScale" -> Ma0zVisualsClient.config.hatScale = Math.max(0.2f, rel * 2f);
                case "particleSize" -> Ma0zVisualsClient.config.particleSize = Math.max(0.2f, rel * 4f);
                case "nametagSize" -> Ma0zVisualsClient.config.nametagSize = Math.max(0.2f, rel * 2f);
                case "zoomSmoothness" -> Ma0zVisualsClient.config.zoomSmoothness = rel;
                case "zoomDistance" -> Ma0zVisualsClient.config.zoomDistance = Math.max(0.5f, rel * 3f);
                case "menuBlur" -> Ma0zVisualsClient.config.menuBlur = rel;
            }
            Ma0zVisualsClient.config.save();
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
