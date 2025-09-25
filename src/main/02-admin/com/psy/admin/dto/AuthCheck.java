package com.psy.admin.dto;

import com.psy.admin.entity.Auth;
import com.psy.util.CheckUtil;
import com.psy.util.DtoCheckUtil;

public class AuthCheck extends DtoCheckUtil<Auth> {
    public AuthCheck(Auth user) {
        super(user);
    }

    @Override
    protected void check() {

        if (isEmpty(t.getName())) {
            setErrors("名称不能为空");
            return;
        }
        if (isEmpty(t.getType())) {
            setErrors("类型不能为空！");
            return;
        }

        //二级菜单或者类型必须要有上级菜单
        if ((Auth.Type.菜单.type.equals(t.getType()) || Auth.Type.按钮.type.equals(t.getType())) && CheckUtil.isEmpty(t.getPid())) {
            setErrors("二级菜单或者按钮必须要有上级菜单");
            return;
        }

        //操作权限和三级菜单必须要有上级菜单
        if ((Auth.Type.操作.type.equals(t.getType()) || Auth.Type.菜单.type.equals(t.getType())) && CheckUtil.isEmpty(t.getValue())){
            setErrors("操作权限和二级菜单必须要有值");
            return;
        }

        //操作权限必须有排序
        if (Auth.Type.操作.type.equals(t.getType()) && !CheckUtil.isEmpty(t.getSort())){
            setErrors("操作权限必须有排序");
            return;
        }

    }
}
