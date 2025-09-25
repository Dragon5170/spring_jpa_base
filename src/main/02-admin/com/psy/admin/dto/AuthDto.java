package com.psy.admin.dto;

import com.psy.admin.entity.Auth;
import com.psy.base.StatusEnum;
import lombok.Data;

import java.util.List;


@Data
public class AuthDto{
    String id;
    //名称
    String name;

    //图标(菜单类)
    String icon;

    //优先级
    Integer sort = 0;

    //类型
    Integer type;

    //[菜单 操作值,类名] type=1
    String value;

    //级别
    Integer grade;

    //分组(app,web)
    String groupType = GroupType.web.name();

    Integer status = StatusEnum.正常.status;


    String pid;

    AuthDto parentAuth;

    List children;

    public enum GroupType {
        app, web
    }


    public String getStatusTips(){
        return StatusEnum.getTips(status);
    }

    public String getTypeTips() {
        return Auth.Type.getTips(type);
    }


}
