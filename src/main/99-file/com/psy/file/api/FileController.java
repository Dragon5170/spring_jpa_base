package com.psy.file.api;

import com.psy.base.BaseController;
import com.psy.base.HashFMap;
import com.psy.base.ResultUtil;
import com.psy.base.UploadFile;
import com.psy.file.service.FileServ;
import com.psy.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件上传处理类
 */

@RestController("file")
public final class FileController extends BaseController {

    @Autowired
    FileServ fileServ;


    @RequestMapping("/profile/**")
    public void handleFilesV1(HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        String filePath = requestURI.substring("/profile".length());

        String localPath = LogUtil.getLocalPath() + filePath;
        // 获取文件路径
        File newFile = new File(localPath);
        sendFile(newFile);
    }


    @RequestMapping("/sys/upload/save")
    public Map upload(MultipartFile file) {
        if (CheckUtil.isEmpty(file)) {
            return ResultUtil.error();
        }
        String ext = "." + FileUtil.getFileExtension(file.getOriginalFilename());
        if (!LogUtil.fileExt.contains(ext)) {
            return ResultUtil.error("不支持上传" + ext + "类型文件");
        }

        String filePath = "/upload/" + DateUtil.yyyymmdd();

        UploadFile uploadFile = fileServ.saveFile(file, filePath);
        if (null == uploadFile) {
            return ResultUtil.error();
        }

        //返回web可访问的地址
        return ResultUtil.success(uploadFile);
    }


    /**
     * 大文件上传
     *
     * @param file  上传文件
     * @param index 当前文件切片
     * @param total 切片总数量
     */

    @PostMapping("/sys/bigfile/upload")
    public Map saveBigFile(@RequestParam("file") MultipartFile file,
                           Integer index,
                           Integer total) {

        //文件不能为空
        if (CheckUtil.isEmpty(file)
                || CheckUtil.isEmpty(total)
                || CheckUtil.isEmpty(index)
                || index < 0
                || index >= total) {
            return ResultUtil.error();
        }

        String ext = "." + FileUtil.getFileExtension(file.getOriginalFilename());
        if (!LogUtil.fileExt.contains(ext)) {
            return ResultUtil.error("不支持上传" + ext + "类型文件");
        }

        //加锁key
        String key = getUser().getUserName();
        //根据当前用户id
        if (!LockUtil.lock(key)) {
            return ResultUtil.error();
        }

        try {
            //切片文件临时存放路径
            String tempPath = "/temp/" + key;
            //文件合并后存放路径
            String filePath = "/upload/" + DateUtil.yyyymmdd();

            Integer flag = fileServ.uploadSliceFile(key, file, total, index, LogUtil.getLocalPath() + tempPath);
            if (flag == 1) {
                //如果 flag =1 表示全部切片接收完毕
                File result = fileServ.mergeSave(key, file.getOriginalFilename(), LogUtil.getLocalPath() + tempPath, LogUtil.getLocalPath() + filePath);
                if (CheckUtil.isEmpty(result)) {
                    return ResultUtil.error("文件合并失败！");
                }

                //把本地文件地址转换为web可访问的文件地址
                UploadFile uploadFile = new UploadFile();
                uploadFile.setFileName(file.getOriginalFilename());
                uploadFile.setFilePath(LogUtil.getFilePath() + filePath + "/" + result.getName());

                System.out.println("uploadFile.fileName = " + uploadFile.getFileName());

                //返回web可访问的地址
                return ResultUtil.success(uploadFile);

            } else if (flag == 0) {
                //表示当前切片上传成功
                return ResultUtil.success();
            } else {
                //表示当前切片上传失败
                return ResultUtil.error();
            }
        } finally {
            LockUtil.unlock(key);
        }

    }

    //参数指定文件名称，及本服务器上的连接地址
    @RequestMapping("/system/download/file")
    public void open(UploadFile uploadFile) {
        if (CheckUtil.isEmpty(uploadFile)
                || CheckUtil.isEmpty(uploadFile.getFileName())
                || CheckUtil.isEmpty(uploadFile.getFilePath())) {
            return;
        }
        File file = FileUtil.getFileBySavePath(uploadFile.getLocalPath());
        if (CheckUtil.isEmpty(file)) {
            return;
        }

        download(uploadFile.getFileName(), file);
    }

/**
 * 传递word文件地址,返回pdf文件地址
 * filePath为必填项，网页链接地址
 * 实例：
 *  /system/change/word2pdf?filePath=/profile/upload/asset/A020231113163756-1.docx&fileName=河南医学高等专科学校固定资产卡1.docx
 */
/*

    @RequestMapping("/system/change/word2pdf")
    public Map changeWord2Pdf(UploadFile uploadFile){
        if(CheckUtil.isEmpty(uploadFile)
                || CheckUtil.isEmpty(uploadFile.getFilePath())
                || CheckUtil.isEmpty(uploadFile.getLocalPath())
                || uploadFile.getLocalPath().lastIndexOf(".doc")<0
        ){
            return ResultUtil.error("只能查看docx格式文件");
        }

        //加载docx文件
        String docxPath = uploadFile.getLocalPath();
        File docFile = FileUtil.getFileBySavePath(docxPath);
        if(CheckUtil.isEmpty(docFile)){
            return ResultUtil.error("word文件不存在");
        }

        //如果文件名为空
        String pdfName = "******.pdf";
        if(!CheckUtil.isEmpty(uploadFile.getFileName())){
            pdfName = uploadFile.getFileName().replaceAll(".docx",".pdf");
        }

        String pdfPath = uploadFile.getLocalPath().replaceAll(".docx",".pdf").replaceAll(".doc",".pdf");
        //获取pdf文件
        File file = FileUtil.getFileBySavePath(pdfPath);
        //如果pdf不存在,docx转换pdf
        if(CheckUtil.isEmpty(file)){
            AsposeWordUtil.wordToPdf(docxPath,pdfPath);
        }
        //生成返回结果
        UploadFile p = new UploadFile();
        p.setFileName(pdfName);
        p.setLocalPath(pdfPath);

        return ResultUtil.success(p);
    }


    */

    /**
     * 切片下载准备
     *
     * @param filePath
     */
    @RequestMapping("/bigfile/download/check")
    public Map getDownloadCheck(String filePath) {
        if (CheckUtil.isEmpty(filePath)) {
            return ResultUtil.error();
        }

        //如果filePath是本地文件地址 D://upload/
        File file = FileUtil.getFileBySavePath(filePath);
        if (CheckUtil.isEmpty(file)) {
            //如果为空则转换为本地文件地址
            String path = LogUtil.getLocalPath() + filePath;
            file = FileUtil.getFileBySavePath(path);
        }

        if (CheckUtil.isEmpty(file)) {
            return ResultUtil.error("文件不存在");
        }

        Integer eachSize = 1024 * 1024;


        //加载文件切片
        Integer total = fileServ.saveDownloadMap(getUser().getId(), file, eachSize);

        if (total.equals(0)) {
            return ResultUtil.error("文件不存在");
        }

        return ResultUtil.success(new HashFMap<>()
                .p("total", total)
                .p("eachSize", eachSize)
                .p("totalSize", file.length())
                .p("fileName", file.getName())
                .p("filePath", filePath)
        );
    }

    /**
     * 切片下载
     *
     * @param filePath
     * @param index    切片
     */

    @RequestMapping("/bigfile/download/slice")
    public Map getDownloadSlice(String filePath, Integer index) {
        if (CheckUtil.isEmpty(filePath) || CheckUtil.isEmpty(index)) {
            return ResultUtil.error();
        }

        //如果filePath是本地文件地址 D://upload/
        File file = FileUtil.getFileBySavePath(filePath);
        if (CheckUtil.isEmpty(file)) {
            //如果为空则转换为本地文件地址
            String path = LogUtil.getLocalPath() + filePath;
            file = FileUtil.getFileBySavePath(path);
        }

        if (CheckUtil.isEmpty(file)) {
            return ResultUtil.error("文件不存在");
        }

        byte[] sliceByte = fileServ.getSliceByIndex(getUser().getId(), index);

        return ResultUtil.success(sliceByte).p("index", index);
    }

    /**
     * 切片删除
     * 下载完成后删除切片集合
     */

    @RequestMapping("/bigfile/download/slice/clear")
    public Map clearDownloadSlice() {
        fileServ.removeDownloadMap(getUser().getId());
        return ResultUtil.success();
    }


    @RequestMapping(value = "test_path")
    public Map test() {
        Map jo = new HashMap();
        jo.put("file-url", LogUtil.getFilePath());
        jo.put("file-save-path", LogUtil.getLocalPath());
        jo.put("local-path", LogUtil.getLocalPath());
        jo.put("url-root", LogUtil.getWebRootUrl());
        //返回结果
        return ResultUtil.success(jo);
    }

}
