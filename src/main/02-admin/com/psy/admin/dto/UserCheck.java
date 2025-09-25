package com.psy.admin.dto;

import com.psy.admin.entity.User;
import com.psy.util.DtoCheckUtil;

public class UserCheck extends DtoCheckUtil<User> {
    public UserCheck(User user) {
        super(user);
    }

    @Override
    protected void check() {

        if (isEmpty(t.getUserName())) {
            setErrors("用户名必须是字母开头且大于4位或者手机号");
            return;
        }
        if (isEmpty(t.getNickName())) {
            setErrors("参数错误");
            return;
        }

        if (isEmpty(t.getRoleIdsStr())) {
            setErrors("请选择用户角色");
            return;
        }

    }
}
