package com.psy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 启动程序
 */
@SpringBootApplication
/*
@EnableAutoConfiguration(exclude = {
//        org.springframework.boot.autoconfigure.security.SecurityAutoConfiguration.class,
//        org.activiti.spring.boot.SecurityAutoConfiguration.class,
        DataSourceAutoConfiguration.class })
*/
//@MapperScan({"com.psy.**.dao"})
@ServletComponentScan
//开启事务支持后，然后在访问数据库的Service方法上添加注解 @Transactional
@EnableTransactionManagement
//@EnableCaching
@EnableScheduling
@EnableConfigurationProperties
@EnableJpaRepositories(basePackages = "com.psy.**.dao")
public class  MainApplication{
    public static void main(String[] args){
        SpringApplication.run(MainApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ" +
                "  启动成功   ლ(´ڡ`ლ)ﾞ  " );
    }
}