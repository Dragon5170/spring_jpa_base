package com.psy.admin.service;


import com.psy.admin.entity.LoginLog;
import com.psy.base.Finder;
import com.psy.base.Page;

public interface LoginLogServ {

    void save(String userName,String ipAddress);

    LoginLog getLastLogin(String userName);

    Page find(Finder finder);
}
