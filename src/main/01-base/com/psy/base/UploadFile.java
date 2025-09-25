package com.psy.base;

import com.psy.util.LogUtil;
import lombok.Data;

@Data
public class UploadFile {
    //文件名称
    String fileName;
    //访问文件的连接
    String filePath;
    //本地路径
    String localPath;
    //标识
    Integer type;

    public String getLocalPath() {
        return filePath.replace(LogUtil.getFilePath(), LogUtil.getLocalPath());
//        return (null != localPath && !localPath.isEmpty()) ? localPath : filePath.replace(LogUtil.getFilePath(), LogUtil.getLocalPath());
    }
    public String getFilePath() {
//        return filePath;
        return (null != filePath && !filePath.isEmpty()) ? filePath : (null == localPath || localPath.isEmpty()) ? "" : localPath.replace(LogUtil.getLocalPath(),LogUtil.getLocalPath());
    }

    public static void main(String[] args) {
        UploadFile uploadFile = new UploadFile();
        uploadFile.filePath="/profile/upload/20250912/2025912112111_779936077.txt";
        System.out.println(LogUtil.getLocalPath());
        System.out.println(LogUtil.getFilePath());
        System.out.println(uploadFile.getLocalPath());
    }

}
