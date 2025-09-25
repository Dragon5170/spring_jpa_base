package com.psy.admin.entity;

import com.psy.base.BaseEntity;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Table;


/**
 *
 * 登录日志
 */
@Data
@Entity
@Table(name = "login_record")
public class LoginLog extends BaseEntity {
    String userName; //名称

    String ipAddress = ""; //登录地址

    String areaName = "";

    public LoginLog() {
    }

    public LoginLog(String userName, String ipAddress) {
        this.setUserName(userName);
        this.setIpAddress(ipAddress);
    }

}
