package com.ma0z.visuals.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;

public class PhotoPickerScreen extends Screen {
    private static final int BG = 0xFF0D0D10;
    private static final int PANEL = 0xFF141418;
    private static final int BORDER = 0xFF26262E;

    private final String folderPath;
    private final boolean isParticle;
    private final List<File> files = new ArrayList<>();
    private final List<Identifier> textures = new ArrayList<>();
    private final List<Integer> tileX = new ArrayList<>();
    private final List<Integer> tileY = new ArrayList<>();

    public PhotoPickerScreen(String folderPath, boolean isParticle) {
        super(Text.literal("Выбор"));
        this.folderPath = folderPath;
        this.isParticle = isParticle;
    }

    @Override
    protected void init() {
        files.clear();
        textures.clear();
        tileX.clear();
        tileY.clear();

        File folder = new File(folderPath);
        if (!folder.exists()) folder.mkdirs();

        File[] list = folder.listFiles((dir, name) ->
                name.toLowerCase().endsWith(".png") || name.toLowerCase().endsWith(".jpg"));
        if (list != null) {
            for (File f : list) files.add(f);
        }

        int tileSize = 64;
        int gap = 12;
        int cols = Math.max(1, (this.width - 40) / (tileSize + gap));
        for (int i = 0; i < files.size(); i++) {
            int col = i % cols;
            int row = i / cols;
            tileX.add(20 + col * (tileSize + gap));
            tileY.add(90 + row * (tileSize + gap + 12));

            Identifier id = Identifier.of("ma0zvisuals", "picker_" + (isParticle ? "p_" : "s_") + i);
            loadTexture(files.get(i), id);
            textures.add(id);
        }
    }

    private void loadTexture(File file, Identifier id) {
        try (FileInputStream fis = new FileInputStream(file)) {
            NativeImage image = NativeImage.read(fis);
            NativeImageBackedTexture texture = new NativeImageBackedTexture(image);
            MinecraftClient.getInstance().getTextureManager().registerTexture(id, texture);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, BG);

        ctx.drawText(this.textRenderer,
                isParticle ? "Выбери частицу" : "Выбери фото скина",
                20, 15, 0xFFFFFFFF, true);

        int[] colors = {0xFFFFFF, 0xFF5555, 0x55FF55, 0x5555FF, 0xFFFF55, 0xFF55FF};
        for (int i = 0; i < colors.length; i++) {
            int cx = 20 + i * 22;
            int cy = 45;
            ctx.fill(cx, cy, cx + 18, cy + 18, 0xFF000000 | colors[i]);
            ctx.fill(cx, cy, cx + 18, cy + 1, BORDER);
            ctx.fill(cx, cy + 17, cx + 18, cy + 18, BORDER);
            ctx.fill(cx, cy, cx + 1, cy + 18, BORDER);
            ctx.fill(cx + 17, cy, cx + 18, cy + 18, BORDER);
        }

        for (int i = 0; i < files.size(); i++) {
            int x = tileX.get(i);
            int y = tileY.get(i);
            ctx.fill(x - 2, y - 2, x + 66, y + 66, PANEL);
            ctx.fill(x - 1, y - 1, x + 65, y + 65, BORDER);
            // В 1.21.4 drawTexture требует рендер-слой.
            // Используем ванильный слой GUI (RenderLayer::getGuiTextured).
            ctx.drawTexture(net.minecraft.client.render.RenderLayer::getGuiTextured,
                    textures.get(i), x, y, 0f, 0f, 64, 64, 64, 64, 64, 64);
            String name = files.get(i).getName();
            if (name.length() > 10) name = name.substring(0, 10) + "..";
            ctx.drawText(this.textRenderer, name, x, y + 68, 0xFFAAAAAA, false);
        }

        ctx.fill(20, this.height - 35, 120, this.height - 10, 0xFF2A1418);
        ctx.drawText(this.textRenderer, "Назад", 60, this.height - 27, 0xFFFF5555, false);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (mx >= 20 && mx <= 120 && my >= this.height - 35 && my <= this.height - 10) {
            this.close();
            return true;
        }

        int[] colors = {0xFFFFFF, 0xFF5555, 0x55FF55, 0x5555FF, 0xFFFF55, 0xFF55FF};
        for (int i = 0; i < colors.length; i++) {
            int cx = 20 + i * 22;
            int cy = 45;
            if (mx >= cx && mx <= cx + 18 && my >= cy && my <= cy + 18) {
                com.ma0z.visuals.Ma0zVisualsClient.config.tintColor = colors[i];
                com.ma0z.visuals.Ma0zVisualsClient.config.save();
                return true;
            }
        }

        for (int i = 0; i < files.size(); i++) {
            int x = tileX.get(i);
            int y = tileY.get(i);
            if (mx >= x && mx <= x + 64 && my >= y && my <= y + 64) {
                String name = files.get(i).getName();
                if (isParticle) {
                    com.ma0z.visuals.Ma0zVisualsClient.config.particleType = name;
                    com.ma0z.visuals.Ma0zVisualsClient.config.trailParticles = true;
                } else {
                    com.ma0z.visuals.Ma0zVisualsClient.config.skinPhotoFile = name;
                    com.ma0z.visuals.Ma0zVisualsClient.config.skinPhoto = true;
                }
                com.ma0z.visuals.Ma0zVisualsClient.config.save();
                this.close();
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
