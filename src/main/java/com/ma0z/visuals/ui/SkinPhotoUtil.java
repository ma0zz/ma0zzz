package com.ma0z.visuals.ui;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class SkinPhotoUtil {
    // Папка, куда надо кидать фото (config/ma0zvisuals/skinphoto.png)
    public static final File PHOTO_FILE = new File("config/ma0zvisuals/skinphoto.png");

    // Вместо окна просто проверяем, есть ли файл по пути
    public static boolean chooseAndSavePhoto() {
        try {
            if (!PHOTO_FILE.exists()) {
                return false; // Файла нет — ничего не делаем
            }
            BufferedImage img = ImageIO.read(PHOTO_FILE);
            if (img == null) return false;
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean hasPhoto() {
        return PHOTO_FILE.exists();
    }
}
