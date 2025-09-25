package com.psy.admin.entity;

import com.psy.base.BaseEntity;
import com.psy.util.CheckUtil;
import lombok.Data;

import javax.persistence.*;
import java.util.*;

import com.psy.base.StatusEnum;

/**
 * user		用户
 * ->role  角色
 * ->auth  权限
 * 权限类保存角色的操作权限、菜单设置
 *
 * @author G/2018/2/27 17:35
 */

@Data
@Entity
@Table(name = "SYS_AUTH")
public class Auth extends BaseEntity {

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

    /*@ManyToOne
    @JoinColumn(name = "pid")
    */
    @Transient
    Auth parentAuth;

    @Transient
    List children;

    @ManyToMany
    @JoinTable(name = "ROLE_AUTH",
            joinColumns = {@JoinColumn(name = "AUTH_ID")},
            inverseJoinColumns = {@JoinColumn(name = "ROLE_ID")})
    Set<Role> roles = new HashSet<Role>();

    public Map getNameJson() {
        Map jo = new TreeMap();
        jo.put("id", this.getId());
        jo.put("name", this.getName());
        return jo;
    }

    /**
     * pojo转json
     * 格式统一转
     *
     * @return
     * @author G_2017年12月21日 下午5:03:18
     */
    public Map getJson() {
        Map jo = getNameJson();
        jo.put("type", this.getType());
        jo.put("pid", CheckUtil.isEmpty(parentAuth)?"":parentAuth.getId());
        jo.put("icon", Optional.ofNullable(this.getIcon()).orElse(""));
        //操作，星去重
        jo.put("value", this.getValue() != null ? this.getValue().replaceAll("\\*+", "*") : "");
        //优先级
        jo.put("sort", Optional.ofNullable(this.getSort()).orElse(0));
        return jo;
    }

    public enum GroupType {
        app, web
    }


    public String getStatusTips(){
        return StatusEnum.getTips(status);
    }

    public String getTypeTips() {
        return Type.getTips(type);
    }

    //预警设置状态
    public enum Type {
        操作(0),目录(1), 菜单(2), 按钮(3);

        public Integer type;

        Type(Integer type) {
            this.type = type;
        }

        public static String getTips(Integer type) {
            return Arrays.stream(values())
                    .filter(d -> d.type.equals(type))
                    .findFirst()
                    .map(d -> d.name())
                    .orElse("未知");
        }
    }
}
