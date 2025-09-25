package com.psy.file.service;

import com.psy.base.HashFMap;
import com.psy.base.UploadFile;
import com.psy.file.dao.FileIndexDao;
import com.psy.file.entity.FileIndex;
import com.psy.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class FileServImpl implements FileServ {

    final static String fileSavePath = "/upload";


    @Override
    public UploadFile saveFile(MultipartFile file, String filePath) {
        try {
            //有些文件上传时用的urlEncode,这里转回来
            String fileName = CodeUtil.urlDecode(file.getOriginalFilename());

            filePath = filePath + "/" + DateUtil.yearMonthDayTimeShort() + "_" + Math.abs(fileName.hashCode()) + fileName.substring(fileName.lastIndexOf("."));
            // 如果文件不存在,则新建.
            File newFile = FileUtil.createFileOrFolder(LogUtil.getLocalPath() + filePath);
            file.transferTo(newFile);

            saveToDb(fileName,LogUtil.getLocalPath() + filePath,0,file.getSize());

            //把本地文件地址转换为web可访问的文件地址
            String url = LogUtil.getFilePath() + filePath;

            UploadFile uploadFile = new UploadFile();
            uploadFile.setFileName(fileName);
            uploadFile.setFilePath(url);

            return uploadFile;

        } catch (IOException e) {
            //当前切片上传失败
            e.printStackTrace();

            return null;
        }
    }




    /**
     * 大文件拆分并保存的临时文件夹
     * 1、以用户登录token加上切片总数+当前切片保存为临时文件
     * =>token.total.index
     * 2、以文件名查询当前文件总数如果总数等于total数量返回文件集合
     *
     * @param file
     * @param total
     * @param index
     * @param tempPath
     */

    @Override
    public Integer uploadSliceFile(String key,
                                   MultipartFile file,
                                   Integer total,
                                   Integer index,
                                   String tempPath) {

        //临时文件夹中保存的文件名称
        String fileName = key + "." + total + "." + (index < 10 ? ("000" + index) : index < 100 ? ("00" + index) : index < 1000 ? ("0" + index) : index);



        try {
            // 如果文件不存在,则新建.
            File newFile = FileUtil.createFileOrFolder(tempPath + "/" + fileName);
            file.transferTo(newFile);
        } catch (IOException e) {
            //当前切片上传失败
            return -1;
        }

        //文件全部保存成功返回文件集合
        List<File> fileList = FileUtil.findByfileName(FileUtil.getFileNameWithoutExtension(fileName), tempPath);
        if (fileList.size() == total) {
            //所有切片都已经上传
            return 1;
        }

        //表示当前切片上传成功
        return 0;

    }

    /**
     * 文件集合合并保存到
     *
     * @param fileName 文件名称
     * @param tempPath 切片文件临时存储路径
     * @param filePath 最终的文件存储路径
     */
    @Override
    @Transactional
    public File mergeSave(String key,  String fileName, String tempPath, String filePath) {
        List<File> fileList = FileUtil.findByfileName(key, tempPath);
        //合并后的文件存储路径
        filePath = filePath + "/" + DateUtil.yearMonthDayTimeShort() + "_" + Math.abs(fileName.hashCode()) + fileName.substring(fileName.lastIndexOf("."));
        try {
            // 如果文件不存在,则新建.
            File newFile = FileUtil.createFileOrFolder(filePath);
            //文件合并保存
            FileUtil.mergeFiles(fileList, newFile);

            fileList.forEach(file -> {
                FileUtil.deleteFromDisk(file.getAbsolutePath());
            });

            return newFile;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    @Override
    @Transactional
    public Map saveHeadImg(MultipartFile file) {
        //原始文件名
        String fileName = file.getOriginalFilename();

        //头像文件存储路径
        String filePath = fileSavePath+"/head/"+DateUtil.yearMonthDayTimeShort()+"_"+Math.abs(fileName.hashCode())+fileName.substring(fileName.lastIndexOf("."));

        //保存文件
        try {
            // 如果文件不存在,则新建.
            File newFile=FileUtil.createFileOrFolder(LogUtil.getLocalPath()+filePath);
            file.transferTo(newFile);

            //头像等比压缩 尺寸=100X100
            byte[] fb = ImageUtil.zoomImage(newFile,100,100,true);
            //二次保存
            ImageUtil.byte2file(fb,newFile);

            //保存到数据库
            FileIndex fi = saveToDb(fileName,LogUtil.getFilePath()+filePath,0,file.getSize());

            //构建返回值
            return new HashFMap().p("id",fi.getId()).p("fileName",fileName).p("filePath",LogUtil.getFilePath()+filePath);
        } catch (IOException e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            e.printStackTrace();
            return null;
        }
    }



    /**
     * 保存文件上传切片集合
     * @author G/2018-08-21 9:40
     */
    private static Map<String, Map> userTempFileUploadMap = new HashMap<>();
    /**
     * 保存切片集合
     * @author G/2018-08-18 16:26
     */
    private static Map<String,Map> userTempFileDownloadMap = new HashMap<>();


    @Override
    public Integer saveDownloadMap(String key, File file, Integer eachSize) {
        Map<Integer,byte[]> tempFileMap = FileUtil.splitFile(file,eachSize);
        if (tempFileMap!=null && tempFileMap.size()>0){
            userTempFileDownloadMap.put(key,tempFileMap);
            return tempFileMap.size();
        }else{
            return 0;
        }
    }

    //获取当前用户切片数据
    @Override
    public byte[] getSliceByIndex(String key, Integer index) {
        Map<Integer,byte[]> downloadMap = userTempFileDownloadMap.get(key);
        if(downloadMap!=null && downloadMap.size()>0){
            return downloadMap.get(index);
        }
        return new byte[0];
    }

    @Override
    public void removeDownloadMap(String key) {
        userTempFileDownloadMap.remove(key);
    }


    @Autowired
    FileIndexDao fileIndexDao;
    FileIndex saveToDb(String fileName, String filePath, int type, long size){
        FileIndex fd=new FileIndex();
        fd.setId(UUID.randomUUID().toString().trim().replaceAll("-", ""));

        fd.setName(CodeUtil.urlDecode(fileName));
//        fd.setName(fileName);
        fd.setPath(filePath);
        fd.setUpdateTime(DateUtil.now());
        fd.setFileSize(size);
        fd.setType(type);
        fd.setStatus(1);
        fileIndexDao.save(fd);
        return fd;
    }
}
