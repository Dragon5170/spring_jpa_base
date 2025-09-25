//package com.psy;
//
//import com.psy.util.CheckUtil;
//import com.psy.util.DateUtil;
//import lombok.Data;
//import org.springframework.boot.context.properties.ConfigurationProperties;
//import org.springframework.stereotype.Component;
//import org.springframework.validation.annotation.Validated;
//
//import java.io.*;
//import java.net.InetAddress;
//import java.util.Properties;
//import java.util.Scanner;
//import java.util.Vector;
//
//@Validated
//@Data
//@Component
//@ConfigurationProperties(prefix = "psy")
//public class SysConf {
//
//    String systemName;
//    String version;
//    String ServerIp;
//    String localPath = "";
//    //服务器文件保存路径
//    String fileSavePath = "";
//    //服务器文件访问路径
//    String fileUrl = "";
//    Vector<String> sysLog = new Vector<String>();
//    Vector<String> webAccessLog = new Vector<String>();
//    //服务器文件访问Ip
//    String serverIpPath = "";
//
//    public static String  fileExt=".png|.jpg|.jpeg|.gif|.bmp|.rar|.zip|.doc|.docx|.xls|.xlsx|.ppt|.pptx|.pdf|.txt|.exbs|.exbt|.mp4|.avi";
//
//     //加载ip黑名单
//    StringBuffer blackIp = new StringBuffer();
//
//
//    /**
//     * 系统日志写入内存向量
//     *
//     * @param info
//     * @author G/2015-11-2 上午10:56:58
//     */
//    public final void addSysErrorLog(Object info, String level) {
//        String str = DateUtil.yearMonthDayTime() + " " + level + ":   " + info;
//        print(str);
//        webAccessLog.add(str);
//    }
//
//    /**
//     * 保存服务器错误日志到硬盘
//     * 此方法由定时任务管理
//     *
//     * @author G/2015-11-2 下午3:33:14
//     */
//    public final void saveSysErrorLog(String path) {
//        try {
//            if (sysLog.size() > 0) {
//                //保存文件路径
//                String errorLogPath = path + "/log/sys/error" + DateUtil.yearMonthDay() + ".log";
//                File log = createFileOrFolder(errorLogPath);
//                if (write2File(log, sysLog)) {
//                    sysLog.clear();
//                }
//            }
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//
//    /**
//     * 读取系统错误日志
//     *
//     * @param webRoot
//     * @param date
//     * @return
//     */
//    public final String readSysErrorLog(String webRoot, String date) {
//        if (CheckUtil.isEmpty(date)) {
//            date = DateUtil.yearMonthDay();
//        }
//        String path = webRoot + "/log/sys/error" + date + ".log";
//        return readLog(path);
//    }
//
//    /**
//     * 支付结果写入本地文件
//     *
//     * @param str 要写入的内容
//     * @author G/2018年1月21日下午1:10:23
//     */
//    public final void saveTradeLog(String path, String str) {
//        try {
//            //交易日志
//            String tradeLogPath = path + "/log/trade/payMentLog" + DateUtil.yearMonth() + ".log";
//            //获取系统支付日志路径
//            File file = createFileOrFolder(tradeLogPath);
//            write2File(file, DateUtil.yearMonthDayTime() + " " + str);
//        } catch (IOException e) {
//            addSysErrorLog("save TradeLog:" + e.toString(), "error");
//        }
//    }
//
//    /**
//     * 读取交易日志
//     *
//     * @param date
//     * @return
//     */
//    public final String readTradeLog(String path, String date) {
//        if (CheckUtil.isEmpty(date)) {
//            date = DateUtil.yearMonth();
//        }
//        String logPath = path + "/log/trade/payMentLog" + date + ".log";
//        return readLog(logPath);
//    }
//
//    /**
//     * 读取日志文件
//     *
//     * @param path
//     * @return
//     */
//    final String readLog(String path) {
//        StringBuffer re = new StringBuffer();
//        try {
//            File file = new File(path);
//            Scanner sc = new Scanner(file);
//            while (sc.hasNextLine()) {
//                re.append(sc.nextLine());
//                re.append("<br>");
//            }
//            sc.close();
//        } catch (IOException ex) {
//        }
//        return re.toString();
//    }
//
//    /**
//     * 调试输出
//     *
//     * @param str
//     * @author G/2015-11-12 上午9:27:04
//     */
//    public final void print(Object str) {
//        System.out.println("===print===");
//        System.out.println(DateUtil.yearMonthDayTime() + " " + str);
//    }
//
//
//    /**
//     * 内存日志向量写入硬盘
//     * @param newLogs
//     * @return
//     * @author G/2015-11-12 上午9:26:02
//     */
//    final synchronized boolean write2File(File file, Vector<String> newLogs) {
//        boolean flag = false;
//        //如果文件不可写
//        if (!file.exists() || !file.canWrite()) {
//            return flag;
//        }
//        Scanner sc = null;
//        PrintWriter pw = null;
//        try {
//            // 如果文件不存在,则新建.
//            createFileOrFolder(file);
//
//            sc = new Scanner(file);
//            StringBuilder sb = new StringBuilder();
//            // 先读出旧文件内容,并暂存sb中;
//            while (sc.hasNextLine()) {
//                sb.append(sc.nextLine());
//                // 换行符作为间隔,扫描器读不出来,因此要自己添加.
//                sb.append("\r\n");
//            }
//            sc.close();
//
//            pw = new PrintWriter(new FileWriter(file), true);
//
//            // A.写入旧文件内容.
//            pw.println(sb.toString());
//
//            // B.写入新日志.
//            for (String newLog : newLogs) {
////				print("=="+newLog);
//                pw.println(newLog);
//            }
//
//            pw.flush();
//            /*
//             * 如果先写入A,最近日志在文件最后. 如是先写入B,最近日志在文件最前.
//             */
//            pw.close();
//            //写入成功标志
//            flag = true;
//        } catch (IOException ex) {
//            ex.printStackTrace();
//        }
//        return flag;
//    }
//
//    //创建文件及路径
//    public void createFileOrFolder(File newFile) throws IOException {
//        if (!newFile.exists()) {
//            File parentDir = new File(newFile.getParent());
//            // 如果所在目录不存在,则新建.
//            if (!parentDir.exists()) {
//                parentDir.mkdirs();
//                parentDir.setExecutable(true);
//                parentDir.setWritable(true);
//                parentDir.setReadable(true, false);
//            }
//            newFile.createNewFile();
//        }
//    }
//
//    //系统创建文件的方法
//    public File createFileOrFolder(String filePath) throws IOException {
//        File newFile = new File(filePath);
//        createFileOrFolder(newFile);
//        return newFile;
//    }
//
//    /**
//     * 写入本地文件
//     *
//     * @param log
//     * @param file
//     * @return
//     * @author G/2015-11-12 上午9:26:02
//     */
//    final synchronized boolean write2File(File file, String log) {
//        boolean flag = false;
//        //如果文件不可写
//        if (!file.exists() || !file.canWrite()) {
//            return flag;
//        }
//        Scanner sc = null;
//        PrintWriter pw = null;
//        try {
//            // 如果文件不存在,则新建.
//            createFileOrFolder(file);
//
//            sc = new Scanner(file);
//            StringBuilder sb = new StringBuilder();
//            // 先读出旧文件内容,并暂存sb中;
//            while (sc.hasNextLine()) {
//                sb.append(sc.nextLine());
//                // 换行符作为间隔,扫描器读不出来,因此要自己添加.
//                sb.append("\r\n");
//            }
//            sc.close();
//
//            pw = new PrintWriter(new FileWriter(file), true);
//
//            // A.写入旧文件内容.
//            pw.println(sb.toString());
//
//            // B.写入新日志.
//            pw.println(log);
//
//            pw.flush();
//            /*
//             * 如果先写入A,最近日志在文件最后. 如是先写入B,最近日志在文件最前.
//             */
//            pw.close();
//            //写入成功标志
//            flag = true;
//        } catch (IOException ex) {
//        }
//        return flag;
//    }
//
//
//    /**
//     * 获取本机ip
//     *
//     * @return
//     */
//    String[] getAllLocalHostIP() {
//        String[] ret = null;
//        try {
//            String hostName = InetAddress.getLocalHost().getHostName();
//            if (hostName.length() > 0) {
//                InetAddress[] addrs = InetAddress.getAllByName(hostName);
//                if (addrs.length > 0) {
//                    ret = new String[addrs.length];
//                    for (int i = 0; i < addrs.length; i++) {
//                        ret[i] = addrs[i].getHostAddress();
//                    }
//                }
//            }
//
//        } catch (Exception ex) {
//            ret = null;
//        }
//        return ret;
//    }
//
//    public void main(String args[]) throws IOException {
////        String realPath=System.getProperty("user.dir");
////        File directory = new File("");// 参数为空
////        String proRootPath = directory.getCanonicalPath();
////        String allClassPath = System.getProperty("java.class.path");
////        print("realPath="+realPath);
////        print("proRootPath="+proRootPath);
//        System.out.println("中存：xxxx");
//
//
//    }
//}
