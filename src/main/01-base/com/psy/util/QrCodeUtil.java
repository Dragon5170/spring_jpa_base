package com.psy.util;

import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import net.coobird.thumbnailator.Thumbnails;
import net.coobird.thumbnailator.geometry.Positions;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Hashtable;


/**
 * 二维码生成工具
 *  @author G/2015-3-13
 *
 */
public class QrCodeUtil {

	//编码格式,采用utf-8
	private static final String UNICODE = "utf-8";
	//图片格式
	private static final String FORMAT = "JPG";
	//二维码宽度像素pixels数量
	private static final int QRCODE_WIDTH = 250;
	//二维码高度像素pixels数量
	private static final int QRCODE_HEIGHT = 250;
	//LOGO宽度像素pixels数量
	private static final int LOGO_WIDTH = 50;
	//LOGO高度像素pixels数量
	private static final int LOGO_HEIGHT = 50;


	/**
	 * 单位二维码生成，并生成图片文件
	 * @author G/2015-2-4 上午10:25:00
	 * @param contents  二维码内容
	 * @param width		二维码宽度
	 * @param height	二维码高度
	 * @return	true|false 是否创建成功
	 */
	public final static boolean createQrCode(String contents,String format,File file,int width,int height) {
		boolean r = false;
		try {
			Hashtable<EncodeHintType, Object> hints = new Hashtable<EncodeHintType,Object>();
			// 指定纠错等级
	        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.L);
	        // 指定编码格式
	        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
			BitMatrix matrix = new MultiFormatWriter().encode(contents,BarcodeFormat.QR_CODE,width,height,hints);
	        MatrixToImageWriter.writeToFile(matrix,format,file);
	        r=true;
		 } catch (Exception e) {
		     e.printStackTrace();
		 }
		return r;
	}

//  /**二维码解码*/
//	 public static String decode(String imgPath) {
//	        BufferedImage image = null;
//	        Result result = null;
//	        try {
//	            image = ImageIO.read(new File(imgPath));
//	            if (image == null) {
//	                System.out.println("the decode image may be not exit.");
//	            }
//	            LuminanceSource source = new BufferedImageLuminanceSource(image);
//	            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
//
//	            Map<DecodeHintType, Object> hints = new HashMap<DecodeHintType, Object>();
//	            hints.put(DecodeHintType.CHARACTER_SET, "UTF-8");
//
//	            result = new MultiFormatReader().decode(bitmap, hints);
//	            return result.getText();
//	        } catch (Exception e) {
//	            e.printStackTrace();
//	        }
//	        return null;
//	    }

	/**
	 * 条形码编码
	 * @author G/2017年7月28日 下午3:50:44
	 * @param contents
	 * @param format
	 * @param file
	 * @param width
	 * @param height
	 */
	public static boolean createBarCode(String contents,String format,File file,int width, int height){
		boolean r = false;
		if (width < 200) width = 200;
        if (height < 50) height = 50;
        try {
        	Hashtable<EncodeHintType, Object> hints = new Hashtable<EncodeHintType,Object>();
	        // 指定编码格式
	        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            BitMatrix matrix = new MultiFormatWriter().encode(contents,BarcodeFormat.CODE_128,width,height,hints);
            MatrixToImageWriter.writeToFile(matrix,format,file);
            r=true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return r;
    }

//    /**条形码解码*/
//    public static String decode(String imgPath) {
//        BufferedImage image = null;
//        Result result = null;
//        try {
//            image = ImageIO.read(new File(imgPath));
//            if (image == null) {
//                System.out.println("the decode image may be not exit.");
//            }
//            LuminanceSource source = new BufferedImageLuminanceSource(image);
//            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
//
//            result = new MultiFormatReader().decode(bitmap, null);
//            return result.getText();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return null;
//    }

	/**
	 * 图片合成方法,参数为两个文件
	 * @param bgfile
	 * @param fgfile
	 * @return 字节码
	 */
	public static byte[] admix(byte[] bgfile,File fgfile){
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		try {
			ByteArrayInputStream image = new ByteArrayInputStream(bgfile);
			BufferedImage fgBufferedImage = Thumbnails.of(fgfile).forceSize(40,40).asBufferedImage();
			Thumbnails.of(image).scale(1f).watermark(Positions.CENTER, fgBufferedImage,1f).toOutputStream(baos);
		} catch (IOException e1) {
			e1.printStackTrace();
		}
		return baos.toByteArray();
	}

	/**
	 * 单位二维码生成，并生成图片文件
	 * @author G/2015-2-4 上午10:25:00
	 * @param contents  二维码内容
	 * @param width		二维码宽度
	 * @param height	二维码高度
	 * @return FileOutputStream 文件缓冲
	 */
	public final static byte[] getQrCodeImg(String contents,String format,int width,int height) {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		try {
			Hashtable<EncodeHintType, String> hints = new Hashtable<EncodeHintType, String>();
	        hints.put(EncodeHintType.CHARACTER_SET, "utf-8");
	        hints.put(EncodeHintType.MARGIN,"1");
			BitMatrix matrix = new MultiFormatWriter().encode(contents,BarcodeFormat.QR_CODE,width,height,hints);
	        MatrixToImageWriter.writeToStream(matrix, format,baos);
		 } catch (Exception e) {
		     e.printStackTrace();
		 }
		return baos.toByteArray();
	}

	public final static byte[] getBarCodeImg(String contents,String format,int width,int height) {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		if (width < 200) width = 200;
        if (height < 50) height = 50;
        try {
        	Hashtable<EncodeHintType, Object> hints = new Hashtable<EncodeHintType,Object>();
	        // 指定编码格式
	        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            BitMatrix matrix = new MultiFormatWriter().encode(contents,BarcodeFormat.CODE_128,width,height,hints);
            MatrixToImageWriter.writeToStream(matrix,format,baos);
        } catch (Exception e) {
            e.printStackTrace();
        }
		return baos.toByteArray();
	}

	/**
	 * 二维码解码
	 * @param image
	 * @return
	 */
	public final static String parseQrCode(BufferedImage image){
		try {
			BufferedImageLuminanceSource source = new BufferedImageLuminanceSource(image);
			BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
			Hashtable hints = new Hashtable();
//			hints.put(DecodeHintType.CHARACTER_SET,"utf-8");
			//优化精度
			hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
			//复杂模式，开启PURE_BARCODE模式
//			hints.put(DecodeHintType., Boolean.TRUE);

			Result result =  new MultiFormatReader().decode(bitmap);
			String resultStr = result.getText();
			return resultStr;
		} catch (NotFoundException e) {
			e.printStackTrace();
		}
		return null;
	}


	/**
	 * 生成二维码图片
	 * @param content 二维码内容
	 * @param logoPath logo图片地址
	 * @return
	 * @throws Exception
	 */
	public static BufferedImage createQrCode2(String content, String logoPath) throws Exception {
		Hashtable<EncodeHintType, Object> hints = new Hashtable();
		hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
		hints.put(EncodeHintType.CHARACTER_SET, UNICODE);
		hints.put(EncodeHintType.MARGIN, 1);

		BitMatrix bitMatrix = new MultiFormatWriter().encode(content,
				BarcodeFormat.QR_CODE, QRCODE_WIDTH, QRCODE_HEIGHT,
				hints);
		int width = bitMatrix.getWidth();
		int height = bitMatrix.getHeight();
		BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				image.setRGB(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
			}
		}

		if (logoPath == null || "".equals(logoPath)) {
			return image;
		}

		// 插入图片
		insertLogo(image, logoPath);
		return image;
	}

	//在图片上插入LOGO
	//source 二维码图片内容
	//logoPath LOGO图片地址
	private static void insertLogo(BufferedImage source, String logoPath) throws Exception {
		File file = new File(logoPath);
		if (!file.exists()) {
			throw new Exception("logo file not found.");
		}
		Image src = ImageIO.read(new File(logoPath));
		int width = src.getWidth(null);
		int height = src.getHeight(null);
		if (width > LOGO_WIDTH) {
			width = LOGO_WIDTH;
		}
		if (height > LOGO_HEIGHT) {
			height = LOGO_HEIGHT;
		}
		Image image = src.getScaledInstance(width, height, Image.SCALE_SMOOTH);
		BufferedImage tag = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		Graphics g = tag.getGraphics();
		g.drawImage(image, 0, 0, null); // 绘制缩小后的图
		g.dispose();
		src = image;
		// 插入LOGO
		Graphics2D graph = source.createGraphics();
		setGraphics2D(graph);
		int x = (QRCODE_WIDTH - width) / 2;
		int y = (QRCODE_HEIGHT - height) / 2;
		graph.drawImage(src, x, y, width, height, null);
		Shape shape = new RoundRectangle2D.Float(x, y, width, width, 6, 6);
		graph.setStroke(new BasicStroke(3f));
		graph.draw(shape);
		graph.dispose();
	}

	/**
	 * 设置 Graphics2D 属性 （抗锯齿）
	 *
	 * @param g2d Graphics2D提供对几何形状、坐标转换、颜色管理和文本布局更为复杂的控制
	 */
	private static void setGraphics2D(Graphics2D g2d) {
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_DEFAULT);
		Stroke s = new BasicStroke(1, BasicStroke.CAP_ROUND, BasicStroke.JOIN_MITER);
		g2d.setStroke(s);
	}









	public static void main(String args[]) {

		String contents ="https://www.baidu.com";
		String format = "jpg";

		String filePath = "C:\\Users\\Lenovo\\Desktop\\二维码.jpg";
		File file = new File(filePath);
		createQrCode(contents, format, file,200,200);



//		File file = new File("d:/ewm.jpg");
//		BufferedImage image = ImageUtil.getBufferedImage(file);
//		print(parseQrCode(file));

	}


}
