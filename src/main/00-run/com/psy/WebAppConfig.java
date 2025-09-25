//package com.psy;
//
//import com.psy.util.LogUtil;
//import org.springframework.boot.context.properties.ConfigurationProperties;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
//import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;
//
///**
// * 系统访问控制类
// * @author G/2018/3/29 15:17
// */
//@Configuration
////@Component
//@ConfigurationProperties(prefix = "psy")
//public class WebAppConfig extends WebMvcConfigurerAdapter {
//
//	//设置服务器保存文件路径
//	public void setFileUrl(String path) {
//		LogUtil.setFileUrl(path);
//	}
//
//	//设置服务器保存文件路径
//	public void setFileSavePath(String path) {
//		LogUtil.setFileSavePath(path);
//	}
//
///*
//	//设置服务器应用id
//	public void setAppid(String path) {
//		SignUtil.setAppid(path);
//	}
//
//	//设置服务器应用秘钥
//	public void setSecret(String path) {
//		SignUtil.setSecret(path);
//	}
//*/
//
//
//	/**
//	 * 注入拦截器
//	 * @author G/2018-09-26 17:50
//	 */
//	@Bean
//	public AdminLogInterceptor adminLogInterceptor(){
//		return new AdminLogInterceptor();
//	}
//
//
//	/**
//	 * 添加拦截器配置
//	 */
//	public void addInterceptors(InterceptorRegistry registry) {
//		registry.addInterceptor(adminLogInterceptor())
//				.addPathPatterns("/admin/**")
//				.addPathPatterns("/member/**")
//				.addPathPatterns("/advert/**")
//				.addPathPatterns("/approval/**");
//	}
//
//}
