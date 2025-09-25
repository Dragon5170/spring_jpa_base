package com.psy.util;

import org.apache.commons.io.FileUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.PosixFilePermission;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class FileUtil {


    /**
     * 按照给定的位置，通过文件名获取文件集合
     * fileName 指文件名的头部 临时文件文件名的头部应该相同
     *
     * @param directoryPath 文件夹
     * @param fileName      文件名
     */
    public static void clearTmpFiles(String directoryPath, String fileName) {
        File baseFile = new File(directoryPath);
        if (baseFile.isFile() || !baseFile.exists()) {
            return;
        }

        //获取已经上传文件
        File[] files = baseFile.listFiles();
        for (File file : files) {
            if (!file.isDirectory()
                    && file.getName().indexOf(fileName) >= 0) {
                deleteFromDisk(file.getAbsolutePath());
            }
        }
    }

    /**
     * 按照给定的位置，通过文件名获取文件集合
     *
     * @param name
     * @param directoryPath
     */
    public static List<File> findByfileName(String name, String directoryPath) {
        List<File> fileList = new ArrayList<>();

        File baseFile = new File(directoryPath);
        if (baseFile.isFile() || !baseFile.exists()) {
            return null;
        }

        //获取已经上传文件
        File[] files = baseFile.listFiles();
        for (File file : files) {
            if (!file.isDirectory()
                    && file.getName().indexOf(name) >= 0
            ) {
                fileList.add(file);
            }
        }

        //按文件名称排序
        return fileList.stream().sorted(Comparator.comparing(File::getName)).collect(Collectors.toList());
    }

    public static List<File> findByDirectory(String directoryPath) {
        List<File> fileList = new ArrayList<>();

        File baseFile = new File(directoryPath);
        if (baseFile.isFile() || !baseFile.exists()) {
            return null;
        }

        //获取已经上传文件
        File[] files = baseFile.listFiles();
        for (File file : files) {
            if (!file.isDirectory()) {
                fileList.add(file);
            }
        }
        return fileList;
    }

    /**
     * 获取路径下的所有文件/文件夹
     *
     * @param directoryPath  需要遍历的文件夹路径
     * @param isAddDirectory 是否将子文件夹的路径也添加到list集合中
     * @return
     */
    public static List<String> getAllFiles(String directoryPath, boolean isAddDirectory) {
        List<String> fileList = new ArrayList<String>();
        File baseFile = new File(directoryPath);
        if (baseFile.isFile() || !baseFile.exists()) {
            return fileList;
        }

        File[] files = baseFile.listFiles();
        for (File file : files) {
            if (file.isDirectory()) {
                if (isAddDirectory) {
                    fileList.add(file.getAbsolutePath());
                }
                fileList.addAll(getAllFiles(file.getAbsolutePath(), isAddDirectory));
            } else {
                fileList.add(file.getAbsolutePath());
            }
        }
        return fileList;
    }

    /**
     * 获取文件名去除路径名
     *
     * @param filePath
     */
    public static String getFileNameWithoutDirect(String filePath) {
        if (CheckUtil.isEmpty(filePath)) {
            return "";
        } else if (filePath.lastIndexOf("/") > 0) {
            return filePath.substring(filePath.lastIndexOf("/") + 1);
        } else if (filePath.lastIndexOf("\\") > 0) {
            return filePath.substring(filePath.lastIndexOf("\\") + 1);
        } else {
            return filePath;
        }
    }

    /**
     * 获取文件路径及名称 不包含扩展名
     *
     * @param filePath
     */
    public static String getFileNameWithoutExtension(String filePath) {
        if (CheckUtil.isEmpty(filePath)) {
            return "";
        } else if (filePath.lastIndexOf(".") > 0) {
            return filePath.substring(0, filePath.lastIndexOf("."));
        } else {
            return filePath;
        }
    }

    /**
     * 获取文件扩展名
     *
     * @param filePath
     * @return
     */
    public static String getFileExtension(String filePath) {
        if (!CheckUtil.isEmpty(filePath) && filePath.lastIndexOf(".") > 0) {
            return filePath.substring(filePath.lastIndexOf(".") + 1);
        } else {
            return "";
        }
    }

    /**
     * 按照行读取文件
     *
     * @param file
     */
    public static StringBuilder readLineFromFile(File file, String split) {
        StringBuilder sb = new StringBuilder();
        try {
            // 如果文件不存在,则新建.
            createFileOrFolder(file);
            Scanner sc = new Scanner(file);
            // 先读出旧文件内容,并暂存sb中;
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                if (line.trim().isEmpty()) {
                    continue;
                }
                sb.append(line);
                // 换行符作为间隔,扫描器读不出来,因此要自己添加.
                sb.append(split);
            }
            sc.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sb;
    }

    /**
     * 按照行写入文件
     *
     * @param file
     */
    public static boolean writeLinetoFile(File file, String sb) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file), true)) {
            // A.写入旧文件内容.
            pw.println(sb);
            pw.flush();
            //写入成功标志
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * linux 服务器设置访问权限
     *
     * @param file
     */
    private static void setFileOrFolderRights(File file) {
        //如果不是linux
        if (!SysUtil.isLinux()) {
            return;
        }

        try {
            //设置文件夹权限
            Set<PosixFilePermission> perms = new HashSet<>();
            perms.add(PosixFilePermission.OWNER_READ);
            perms.add(PosixFilePermission.OWNER_WRITE);
            perms.add(PosixFilePermission.OWNER_EXECUTE);
            perms.add(PosixFilePermission.GROUP_READ);
            perms.add(PosixFilePermission.GROUP_WRITE);
            perms.add(PosixFilePermission.GROUP_EXECUTE);
            perms.add(PosixFilePermission.OTHERS_READ);
            perms.add(PosixFilePermission.OTHERS_WRITE);
            perms.add(PosixFilePermission.OTHERS_EXECUTE);

            Path path = Paths.get(file.getAbsolutePath());

            Files.setPosixFilePermissions(path, perms);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 系统创建文件的方法
     *
     * @param filePath
     */
    public static File createFileOrFolder(String filePath) {
        File newFile = new File(filePath);
        createFileOrFolder(newFile);
        return newFile;
    }

    public static void createFileOrFolder(File newFile) {
        try {
            //如果文件已存在
            if (newFile.exists()) {
                return;
            }

            //否则创建文件
            File parentDir = new File(newFile.getParent());
            // 如果所在目录不存在,则新建.
            if (!parentDir.exists()) {
                //创建文件夹
                parentDir.mkdirs();
                //设置文件夹权限
                setFileOrFolderRights(parentDir);
            }
            newFile.createNewFile();
            //设置文件权限
            setFileOrFolderRights(newFile);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 文件切割
     *
     * @param file
     */
    public static Map<Integer, byte[]> splitFile(File file, Integer eachSize) {
        try (InputStream fis = new BufferedInputStream(new FileInputStream(file))) {
            Map<Integer, byte[]> resultMap = new TreeMap<>();
            //每片大小
            byte[] buf = new byte[eachSize];
            int len = 0;
            int count = 1;
            while ((len = fis.read(buf)) != -1) {
                byte[] tempBuf = new byte[len];
                System.arraycopy(buf, 0, tempBuf, 0, len);
                resultMap.put(count++, tempBuf);
            }
            //返回切片集合
            return resultMap;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 文件合并保存
     */
    public static void mergeFiles(List<File> fileList, File saveFile) {
        try (FileOutputStream fos = new FileOutputStream(saveFile)) {
            /**
             * 需求：使用SequenceInputStream类来合并碎片文件
             * 1.创建一个list集合,来保存指定文件夹碎片流集合
             * 2.用集合工具类方法Collections.enumeration()方法将list集合转换为Enumeration
             * 3.新建一个SequenceInputStream流对象，并传入第2步的Enumeration
             * 4.创建一个输出流对象，创建缓冲区循环写第3步SequenceInputStream读取的内容
             */
            List<FileInputStream> list = new ArrayList<>();
            for (File file : fileList) {
                FileInputStream fis = new FileInputStream(file);
                list.add(fis);
            }
            Enumeration<FileInputStream> en = Collections.enumeration(list);
            SequenceInputStream sis = new SequenceInputStream(en);
            byte[] buf = new byte[1024];
            int len = 0;
            while ((len = sis.read(buf)) != -1) {
                fos.write(buf, 0, len);
            }
            sis.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    //文件切片保存到map中
    public static void mergeFiles(Map<Integer, byte[]> bytes, File saveFile) {
        try (FileOutputStream fos = new FileOutputStream(saveFile)) {
            for (Integer index : bytes.keySet()) {
                fos.write(bytes.get(index));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 文件从磁盘删除
     * 1、数据库文件路径filePath=url+realPath
     * 2、先去掉url路径LogUtil.getFileUrl()
     * 3、加上本地LogUtil.getLocalPath()+realPath
     *
     * @param filePath
     */
    public static boolean deleteFromDisk(String filePath) {
        File delFile = new File(filePath);
        if (delFile.exists() && delFile.isFile()) {
            return delFile.delete();
        } else {
            return false;
        }
    }

    /**
     * 删除文件夹中的文件
     *
     * @param dir
     */
    public static void deleteByDir(String dir) {
        findByDirectory(dir).forEach((file -> {
            deleteFromDisk(file.getAbsolutePath());
        }));
    }

    public static File getFileBySavePath(String savePath) {
        File file = new File(savePath);
        if (file.exists() && file.isFile()) {
            return file;
        } else {
            return null;
        }
    }

    public static void copy(File source, File dest) throws IOException {
        FileUtils.copyFile(source, dest);
    }

    public static void main(String[] args) throws IOException {
//        String filePath=getFileNameWithoutExtension("user.doc");
//        LogUtil.print("filePath="+filePath);

/*
        String p="C:\\Users\\Lenovo\\Desktop\\采查帮测试问题0926.docx";

        String pf = getFileNameWithoutExtension(p);
        String fe = getFileExtension(p);
        File fs = getFileBySavePath(p);
        System.out.println("pf="+pf);
        System.out.println("fe="+fe);
        System.out.println("fe="+fs.getName());
        System.out.println("fe="+fs.getAbsolutePath());
        System.out.println("fs="+fs.getAbsoluteFile());
        System.out.println("fs="+fs.getAbsoluteFile().getName().contains(".docx"));
*/

//        File f = new File(p);
//        Map<Integer,byte[]> r =splitFile(f);
//        for(Integer i:r.keySet()){
//            LogUtil.print("filePath="+r.get(i));
//            break;
//        }


//        String path="D:\\File\\uploadfile\\2022\\1026\\71cc21d9d06e4c278273d0773d0779e8\\52819fa759db4ad39430ec7f0d4446b3/900093da5f8145cdadeb5005c788975a/%E6%B5%8B%E8%AF%95%E6%8B%9B%E6%A0%87%E6%96%87%E4%BB%B6.docx";
        String path = "D:\\File\\uploadfile\\2022\\1026\\71cc21d9d06e4c278273d0773d0779e8\\52819fa759db4ad39430ec7f0d4446b3\\900093da5f8145cdadeb5005c788975a\\%E6%B5%8B%E8%AF%95%E6%8B%9B%E6%A0%87%E6%96%87%E4%BB%B6.pdf";
        File docxFile = FileUtil.getFileBySavePath(path);
        System.out.println(docxFile.getAbsolutePath());

        String fileNameWithoutDirect = getFileExtension(docxFile.getName());
        System.out.println("ext = " + fileNameWithoutDirect);
    }

    /**
     * 在Linux系统下修改文件或文件夹的权限问题
     *
     * @param dirFile 文件
     */
    public static void changeFolderPermission(File dirFile) {
        Set<PosixFilePermission> perms = new HashSet<>();
        perms.add(PosixFilePermission.OWNER_READ);
        perms.add(PosixFilePermission.OWNER_WRITE);
        perms.add(PosixFilePermission.OWNER_EXECUTE);
        perms.add(PosixFilePermission.GROUP_READ);
        perms.add(PosixFilePermission.GROUP_WRITE);
        perms.add(PosixFilePermission.GROUP_EXECUTE);
        perms.add(PosixFilePermission.OTHERS_READ);
        perms.add(PosixFilePermission.OTHERS_WRITE);
        perms.add(PosixFilePermission.OTHERS_EXECUTE);
        try {
            Files.setPosixFilePermissions(dirFile.toPath(), perms);
        } catch (Exception e) {
            e.printStackTrace();
            // logUtil.error("Change folder " + dirFile.getAbsolutePath() + " permission failed.", e);
        }
    }


    void getPath() throws IOException {
        // 第一种：获取类加载的根路径 D:\git\daotie\daotie\target\classes
        File f = new File(this.getClass().getResource("/").getPath());
        System.out.println(f);

        // 获取当前类的所在工程路径; 如果不加“/” 获取当前类的加载目录 D:\git\daotie\daotie\target\classes\my
        File f2 = new File(this.getClass().getResource("").getPath());
        System.out.println(f2);

        // 第二种：获取项目路径 D:\git\daotie\daotie
        File directory = new File("");// 参数为空
        String courseFile = directory.getCanonicalPath();
        System.out.println(courseFile);


        // 第三种： file:/D:/git/daotie/daotie/target/classes/
        URL xmlpath = this.getClass().getClassLoader().getResource("image/time1.png");
        System.out.println(xmlpath);

        // 第四种： D:\git\daotie\daotie
        System.out.println(System.getProperty("user.dir"));
        /*
         * 结果： C:\Documents and Settings\Administrator\workspace\projectName
         * 获取当前工程路径
         */

        // 第五种： 获取所有的类路径 包括jar包的路径
        System.out.println(System.getProperty("java.class.path"));
    }

    public static byte[] getByInputStream(InputStream in) {
        try {
            byte[] buffer = new byte[in.available()];
            in.read(buffer);
            in.close();
            return buffer;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    /**
     * 文本保存到文件
     *
     * @param content
     * @param path
     */
    public static void save2File(String content, String path) {
        try {
            Files.write(Paths.get(path), content.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    /**
     * 读取文本文件内容
     *
     * @param filePath 文件所在路径
     * @return 文本内容
     * @throws IOException 异常
     */
    public static String readFile(String filePath){
        StringBuffer sb = new StringBuffer();
        readToBuffer(sb, filePath);
        return sb.toString();
    }

    /**
     * 将文本文件中的内容读入到buffer中
     *
     * @param buffer
     * @param filePath 文件路径
     * @throws IOException 异常
     */
    public static void readToBuffer(StringBuffer buffer, String filePath) {
        try (
                InputStream is = new FileInputStream(filePath);
                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        ) {
            // 用来保存每行读取的内容
            String line;
            // 读取第一行
            line = reader.readLine();
            while (line != null) { // 如果 line 为空说明读完了
                buffer.append(line); // 将读到的内容添加到 buffer 中
                buffer.append("\n"); // 添加换行符
                line = reader.readLine(); // 读取下一行
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 文件分片存储到临时文件夹
     * 1、以用户登录token加上切片总数+当前切片保存为临时文件
     * =>key.total.index
     * 2、以文件名查询当前文件总数如果总数等于total数量返回文件集合
     * 3、所有切片都已经上传成功后，可以调用 mergeFiles(List,File) 合并保存
     *
     * @param file  切片文件
     * @param name  文件名关键字
     * @param total 切片数量
     * @param index 当前切片编号
     * @param dir   切片保存的路径
     */
    public Integer saveSliceFile(MultipartFile file,
                                 String name,
                                 Integer total,
                                 Integer index,
                                 String dir) {

        //原始文件名
        String fileName = name + "." + total + "." + index;
        //新文件名存储
        String filePath = dir + fileName;

        //保存文件
        try {
            // 如果文件不存在,则新建.
            File newFile = FileUtil.createFileOrFolder(filePath);
            file.transferTo(newFile);
        } catch (IOException e) {
            e.printStackTrace();
            return -1;
        }

        //文件全部保存成功返回文件集合
        List<File> fileList = findByDirectory(dir);
        if (fileList.size() < total) {
            //表示当前切片上传成功
            return 0;
        }

        //所有切片都已经上传
        return 1;
    }

    /**
     * 文件夹名称是否包含非法字符
     */
    public static boolean validDirName(String name) {
        return Pattern.compile("[\\/:*?\"<>|\\.]").matcher(name).find();
    }


    /*public static String getLocalPath(String filePath) {
        return filePath.replace(HuazhouConfig.getStaticAccess(), HuazhouConfig.getProfile());
    }
    public static String getFilePath(String localPath) {
        return localPath.replace(HuazhouConfig.getProfile(),HuazhouConfig.getStaticAccess());
    }
    */
}
