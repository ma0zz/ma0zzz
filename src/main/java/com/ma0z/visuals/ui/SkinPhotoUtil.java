package com.ma0z.visuals.ui;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class SkinPhotoUtil {
    public static final File PHOTO_FILE = new File("config/ma0zvisuals/skinphoto.png");

    // Открывает окно выбора фото и сохраняет его как skinphoto.png (128x128)
    public static boolean chooseAndSavePhoto() {
        FileDialog dialog = new FileDialog((Frame) null, "Выбери фото", FileDialog.LOAD);
        dialog.setFile("*.png;*.jpg;*.jpeg");
        dialog.setVisible(true);

        String dir = dialog.getDirectory();
        String name = dialog.getFile();
        if (dir == null || name == null) return false;

        File chosen = new File(dir, name);
        try {
            BufferedImage img = ImageIO.read(chosen);
            if (img == null) return false;

            PHOTO_FILE.getParentFile().mkdirs();
            BufferedImage out = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = out.createGraphics();
            g.drawImage(img, 0, 0, 128, 128, null);
            g.dispose();
            ImageIO.write(out, "png", PHOTO_FILE);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean hasPhoto() {
        return PHOTO_FILE.exists();
    }
}
