package com.psy.util;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class PdfToTextUtil {

    private static String pdfFile = "D:/ht.pdf";

    public static void main(String[] args) throws IOException {
        toText();
    }

    private static void toText() {
        try{
            PDDocument doc = PDDocument.load(new File(pdfFile));
            int pagenumber = doc.getNumberOfPages();
            pdfFile = pdfFile.substring(0, pdfFile.lastIndexOf("."));
            String fileName = pdfFile + ".txt";
            File file = new File(fileName);
            if (!file.exists()){
            file.createNewFile();
            }
            FileOutputStream fos = new FileOutputStream(fileName);


            Writer writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);// 排序
            stripper.setStartPage(1);// 设置转换的开始页
            stripper.setEndPage(pagenumber);// 设置转换的结束页
            stripper.writeText(doc, writer);
            writer.close();
            doc.close();
        }
        catch (IOException e){
            e.printStackTrace();
        }
    }

}