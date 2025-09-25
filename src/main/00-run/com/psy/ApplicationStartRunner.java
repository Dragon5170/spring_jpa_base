package com.psy;

import com.psy.admin.util.AccessDecision;
import com.psy.admin.service.UserServ;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 启动执行器
 * @author G./2018/8/4 14:48
 */
@Component
public class ApplicationStartRunner implements ApplicationRunner {

    @Autowired
    private UserServ userServ;

    @Override
    public void run(ApplicationArguments var1) throws Exception{
        //加载访问权限
        AccessDecision.setAllAuthList(userServ.findAuth());
    }

}