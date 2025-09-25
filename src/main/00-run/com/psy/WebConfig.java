package com.psy;

import com.psy.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@ConfigurationProperties(prefix = "psy")
public class WebConfig implements WebMvcConfigurer {
    @Autowired
    private AdminLogInterceptor adminLogInterceptor;

    private static final String[] EXCLUDE_PATHS = {
            "/admin/login",
            "/admin/register",
            "/admin/is_login",
            "/profile/",
            "/admin/check_img"
    };

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminLogInterceptor)
//                .addPathPatterns("/admin/**","/sys/**","/customer/**","/finance/**")
                .addPathPatterns("/**")  // 拦截所有请求
                .excludePathPatterns(EXCLUDE_PATHS);
    }


    //设置服务器保存本地文件路径
    public void setLocalPath(String path) {
        LogUtil.setLocalPath(path);
    }

    //设置服务器访问文件路径
    public void setFilePath(String path) {
        LogUtil.setFilePath(path);
    }
}