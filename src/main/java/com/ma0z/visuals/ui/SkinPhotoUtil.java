package com.ma0z.visuals.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class SkinPhotoUtil {
    public static final File PHOTO_FILE = new File("config/ma0zvisuals/skinphoto.png");

    public static boolean chooseAndSavePhoto() {
        MinecraftClient client = MinecraftClient.getInstance();

        if (!PHOTO_FILE.exists()) {
            if (client.player != null) {
                client.player.sendMessage(Text.literal("§cПоложи фото в config/ma0zvisuals/skinphoto.png"), false);
            }
            return false;
        }

        try {
            BufferedImage img = ImageIO.read(PHOTO_FILE);
            if (img == null) {
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("§cФайл не читается как картинка"), false);
                }
                return false;
            }
            if (client.player != null) {
                client.player.sendMessage(Text.literal("§aФото загружено!"), false);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean hasPhoto() {
        return PHOTO_FILE.exists();
    }
}
