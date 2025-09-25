package com.psy.admin.dao;

import com.psy.admin.entity.LoginLog;
import com.psy.base.IDao;

public interface LoginLogDao extends IDao<LoginLog,String> {
//    @Query("select lr from LoginRec lr where lr.userName=?1 order by lr.id desc")
    LoginLog findFirstByUserNameOrderByIdDesc(String userName);
}
