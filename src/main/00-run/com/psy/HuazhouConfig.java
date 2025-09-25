//package com.psy;
//
//import org.springframework.boot.context.properties.ConfigurationProperties;
//import org.springframework.stereotype.Component;
//
///**
// * 读取项目相关配置
// *
// * @author huazhou
// */
//@Component
//@ConfigurationProperties(prefix = "huazhou")
//public class HuazhouConfig
//{
//    /** 机构名称 */
//    private String officeName;
//
//    /** 项目名称 */
//    private String systemName;
//    /** 版本 */
//    private String version;
//    /** 版权年份 */
//    private String copyrightYear;
//
//    public static String userId = "70120008";
//
//    public static String  webserviceUrl;
//
//    public static String privateKey;
//
//    private Integer queryNum;
//    /** 上传路径 */
//    private static String profile;
//
//    private static String staticAccessPath;
//
//    private static String staticAccess;
//
//    public static String exportExcelPath="d:/export/excel/";
//
//    public static String  fileExt=".png|.jpg|.jpeg|.gif|.bmp|.rar|.zip|.doc|.docx|.xls|.xlsx|.ppt|.pptx|.pdf|.txt|.exbs|.exbt|.mp4|.avi";
//
//    public String getSystemName() {
//		return systemName;
//	}
//
//	public void setSystemName(String systemName) {
//		this.systemName = systemName;
//	}
//
//
//
//
//	public String getOfficeName() {
//		return officeName;
//	}
//
//	public void setOfficeName(String officeName) {
//		this.officeName = officeName;
//	}
//
//	public String getVersion()
//    {
//        return version;
//    }
//
//    public void setVersion(String version)
//    {
//        this.version = version;
//    }
//
//    public String getCopyrightYear()
//    {
//        return copyrightYear;
//    }
//
//    public void setCopyrightYear(String copyrightYear)
//    {
//        this.copyrightYear = copyrightYear;
//    }
//
//	public static String getUserId() {
//		return userId;
//	}
//
//	public static void setUserId(String userId) {
//		HuazhouConfig.userId = userId;
//	}
//
//	public static String getWebserviceUrl() {
//		return webserviceUrl;
//	}
//
//	public static void setWebserviceUrl(String webserviceUrl) {
//		HuazhouConfig.webserviceUrl = webserviceUrl;
//	}
//
//	public Integer getQueryNum() {
//		return queryNum;
//	}
//
//	public void setQueryNum(Integer queryNum) {
//		this.queryNum = queryNum;
//	}
//
//    public static String getProfile()
//    {
//        return profile;
//    }
//
//    public static void setProfile(String profile)
//    {
//    	HuazhouConfig.profile = profile;
//    }
//
//	public static String getPrivateKey() {
//		return privateKey;
//	}
//
//	public static void setPrivateKey(String privateKey) {
//		HuazhouConfig.privateKey = privateKey;
//	}
//
//	public static String getExportExcelPath() {
//		return exportExcelPath;
//	}
//
//	public static void setExportExcelPath(String exportExcelPath) {
//		HuazhouConfig.exportExcelPath = exportExcelPath;
//	}
//
//	public static String getStaticAccessPath() {
//		return staticAccessPath;
//	}
//
//	public static void setStaticAccessPath(String staticAccessPath) {
//		HuazhouConfig.staticAccessPath = staticAccessPath;
//	}
//
//	public static String getStaticAccess() {
//		return staticAccess;
//	}
//
//	public static void setStaticAccess(String staticAccess) {
//		HuazhouConfig.staticAccess = staticAccess;
//	}
//
//	public static String getFileExt() {
//		return fileExt;
//	}
//
//	public static void setFileExt(String fileExt) {
//		HuazhouConfig.fileExt = fileExt;
//	}
//
//	/**
//	 * 获取下载路径
//	 */
//	public static String getDownloadPath()
//	{
//		return getProfile() + "/download/";
//	}
//}
