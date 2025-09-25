package com.psy.util;

import java.io.InputStream;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class ImageLoader {
    public static BufferedImage loadImage(String imageName) {
        // 获取图片资源作为输入流
        InputStream inputStream = ImageLoader.class.getClassLoader().getResourceAsStream("static/images/" + imageName);
        try {
            // 使用ImageIO读取输入流得到BufferedImage对象
            return ImageIO.read(inputStream);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void main(String[] args) {
        BufferedImage image = loadImage("example.jpg");
        if (image != null) {
            // 处理图片对象
        }
    }
}