package com.psy.admin.entity;

import com.psy.base.BaseEntity;
import com.psy.base.StatusEnum;
import com.psy.util.CheckUtil;
import lombok.Data;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.util.*;

/**
 * 单位的部门类
 * 单位->部门
 * Unit->Dept
 *
 * @author G
 */
@Data
@Entity
@Table(name = "SYS_DEPT")
public class Dept extends BaseEntity {
    //名称
    String name;
    //备注
    String memo;
    //电话
    String phone;

    //状态
    Integer status = StatusEnum.正常.status;

    //单位类型
    String type = TypeEnum.单位.name();

    //上级部门
    String pid;

    String managerId;

    //下级
    @Transient
    List children;

    //负责人
    @Transient
    User manager;

    @Transient
    Set<User> users;

    public String getDeptId(){
        return id;
    }
    public String getDeptName(){
        return name;
    }

    public Map getNameJson() {
        Map jo = new HashMap();
        jo.put("id", this.getId());
        jo.put("name", this.getName());
        return jo;
    }

    public Map getJson() {
        Map jo = getNameJson();
        jo.put("memo", memo);
        jo.put("managerId", CheckUtil.isEmpty(manager)?"":manager.getId());
        jo.put("managerName", CheckUtil.isEmpty(manager)?"":manager.getNickName());
        jo.put("phone", phone);
        jo.put("createTime", createTime);
        jo.put("updateTime", updateTime);
        jo.put("status", status);
        jo.put("statusTips", getStatusTips());
        return jo;
    }

    public String getStatusTips(){
        return StatusEnum.getTips(status);
    }

    public enum TypeEnum{
        单位,一级部门,二级部门
    }
}
