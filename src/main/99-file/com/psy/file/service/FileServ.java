package com.psy.file.service;

import com.psy.base.UploadFile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Map;

/*************************************************************************************
 * 大文件切片上传
 * 文件切片、保存到硬盘，可以兼容负载均衡服务器，速度会有一定延迟
 *************************************************************************************/

public interface FileServ {

    /**
     * 上传大文件切片保存到临时文件夹
     *
     * @param file
     * @param total
     * @param index
     * @param filePath
     */
    Integer uploadSliceFile(String key,
                            MultipartFile file,
                            Integer total,
                            Integer index,
                            String filePath);

    /**
     * 文件集合合并保存到
     *
     * @param fileName
     * @param tempPath
     * @param filePath
     */
    File mergeSave(String key, String fileName, String tempPath, String filePath);

    UploadFile saveFile(MultipartFile file, String filePath);

    Integer saveDownloadMap(String key, File file, Integer eachSize);

    byte[] getSliceByIndex(String key, Integer index);

    void removeDownloadMap(String key);

    Map saveHeadImg(MultipartFile file);

}




