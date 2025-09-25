package com.psy.admin.service;

import com.psy.admin.dao.LoginLogDao;
import com.psy.admin.entity.LoginLog;
import com.psy.base.*;
import com.psy.util.DateUtil;
import com.psy.util.FuncUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoginLogServImpl extends BaseSrvImpl implements LoginLogServ {
    @Autowired
    LoginLogDao loginLogDao;

    @Override
    @Transactional
    public void save(String userName, String ipAddress) {
        LoginLog loginLog = new LoginLog(userName, ipAddress);
        loginLog.setCreateTime(DateUtil.now());
        loginLog.setAreaName(FuncUtil.getByIp(loginLog.getIpAddress()));
        loginLogDao.save(loginLog);
    }

    @Override
    public LoginLog getLastLogin(String userName) {
        LoginLog loginLog = loginLogDao.findFirstByUserNameOrderByIdDesc(userName);
        if (loginLog == null) {
            return null;
        } else {
            return loginLog;
        }
    }

    @Override
    public Page find(Finder finder) {
        Page page = findPage(finder);
        return page;
    }

    Page findPage(Finder finder) {
        String hql = "select l from LoginRec l";
        return findPageByHql(hql, finder.getPageSize(), finder.getStartIndex());
    }
}
