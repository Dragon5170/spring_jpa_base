package com.psy.util;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;

import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import javax.imageio.ImageIO;

public class ImageAnd64Binary {

	/**
	 * 将图片文件转化为字节数组字符串，并对其进行Base64编码处理
	 * @param imgSrcPath 生成64编码的图片的路径
	 * @return
	 */
	public static String getImageStr(String imgSrcPath) {
		InputStream in = null;
		byte[] data = null;

		// 读取图片字节数组
		try {
			in = new FileInputStream(imgSrcPath);
			data = new byte[in.available()];
			in.read(data);
			in.close();
		} catch (IOException e) {
			e.printStackTrace();
		}

		// 对字节数组Base64编码
		BASE64Encoder encoder = new BASE64Encoder();

		return encoder.encode(data);// 返回Base64编码过的字节数组字符串
	}

	/**
	 * 对字节数组字符串进行Base64解码并生成图片
	 * @param imgStr 转换为图片的字符串
	 * @param imgCreatePath 将64编码生成图片的路径
	 * @return
	 */
	public static boolean generateImage(String imgStr, String imgCreatePath) {
		if (imgStr == null) // 图像数据为空
			return false;
		BASE64Decoder decoder = new BASE64Decoder();
		try {
			// Base64解码
			byte[] b = decoder.decodeBuffer(imgStr.replace("data:image/png;base64,",""));
			for (int i = 0; i < b.length; ++i) {
				if (b[i] < 0) {// 调整异常数据
					b[i] += 256;
				}
			}

			OutputStream out = new FileOutputStream(imgCreatePath);
			out.write(b);
			out.flush();
			out.close();
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	/**
	 * 对字节数组字符串进行Base64解码并生成图片
	 * @param imgStr 转换为图片的字符串
	 * @return
	 */
	public static InputStream generateImage(String imgStr) {
		if (imgStr == null) // 图像数据为空
			return null;
		BASE64Decoder decoder = new BASE64Decoder();
		try {
			// Base64解码
			byte[] b = decoder.decodeBuffer(imgStr.replace("data:image/png;base64,",""));
			for (int i = 0; i < b.length; ++i) {
				if (b[i] < 0) {// 调整异常数据
					b[i] += 256;
				}
			}
			return new ByteArrayInputStream(b);
		} catch (Exception e) {
			return null;
		}
	}

	//文字生成水印
	public static void Txt2WaterMark(String str, File outFile) throws Exception {
        // 每张图片的高度
        int height = 800;
        int width = 600;
        Txt2WaterMark(str, outFile, width, height);
	}

	public static void Txt2WaterMark(String str, File outFile,int width,int height) throws Exception {
		Font font = new Font("微软雅黑", Font.BOLD, 26); // 字体大小
		int line_height = 220; // 每行或者每个文字的高度

		// 创建图片
		BufferedImage image = new BufferedImage(width, height,BufferedImage.TYPE_INT_BGR);
		Graphics2D g = image.createGraphics();

		//设置图片透明
		image = g.getDeviceConfiguration().createCompatibleImage(width, height, Transparency.TRANSLUCENT);
		g = image.createGraphics();

		//字体颜色
		g.setColor(Color.lightGray);

		// 设置画笔字体
		g.setFont(font);

		// 抗锯齿
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

		// 水印旋转
		g.rotate(Math.toRadians(-35));

		// 0.3f是透明系数 ，透明系数取值范围是 0 ~ 1.0
		g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));

		// 画布
		for(int i=0;i<10;i++){
			g.drawString(str +"     "+ str, -35*(i+8), i*line_height);
		}
		// 释放资源
		g.dispose();

		// 输出png图片
		ImageIO.write(image, "png", outFile);
	}

	//生成空白图片
	public static void BlankImage(File outFile,int width,int height) throws Exception {
		// 创建图片
		BufferedImage image = new BufferedImage(width, height,BufferedImage.TYPE_INT_BGR);
		Graphics2D g = image.createGraphics();

		//设置图片透明
		image = g.getDeviceConfiguration().createCompatibleImage(width, height, Transparency.TRANSLUCENT);
		g = image.createGraphics();

		// 释放资源
		g.dispose();

		// 输出png图片
		ImageIO.write(image, "png", outFile);
	}

	public static void main(String[] args) throws Exception {
/*
		String imgSrcPath = "d:/abc/123.jpg"; // 生成64编码的图片的路径
		String imgCreatePath = "E:\\apache-tomcat-6.0.37\\webapps/pro/ueditor2/jsp/upload1/20140318/480ace2bfc6e44608595bd4adbdeb067.jpg"; // 将64编码生成图片的路径
		imgCreatePath = imgCreatePath.replaceAll("\\\\", "/");
		System.out.println(imgCreatePath);
		String strImg = getImageStr(imgSrcPath);
		System.out.println(strImg);
		generateImage(strImg, imgCreatePath);*/

		File outFile = new File("C:\\Users\\Lenovo\\Desktop\\bar23.png");

		String str = "孙悟空 "+DateUtil.yearMonthDayTime();

//		Txt2WaterMark(str,outFile);

        BlankImage(outFile,792,1120);


	}

}