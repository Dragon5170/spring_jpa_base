package com.psy.admin.entity;

import com.psy.base.BaseEntity;
import com.psy.base.StatusEnum;
import com.psy.util.DateUtil;
import lombok.Data;

import javax.persistence.*;
import java.util.*;
import java.util.stream.Collectors;

@Data
@Entity
@Table(name = "SYS_ROLE")
public class Role extends BaseEntity {

    //名称
    String name;
    //描述
    String memo;

    int sort = 1;

    //状态
    Integer status =  StatusEnum.正常.status;


    @ManyToMany
    @JoinTable(name = "USER_ROLE",
            joinColumns = {@JoinColumn(name = "ROLE_ID")},
            inverseJoinColumns = {@JoinColumn(name = "USER_ID")})
    Set<User> users = new HashSet<User>();

    @OrderBy("id asc")
    @ManyToMany
    @JoinTable(name = "ROLE_AUTH",
            joinColumns = {@JoinColumn(name = "ROLE_ID")},
            inverseJoinColumns = {@JoinColumn(name = "AUTH_ID")})
    Set<Auth> auths = new HashSet<Auth>();

    //可访问项目
    String projectIds = "";                    //访问权限id集合对应project表中的id集合


    @Transient
    String authIdsStr;

    /**
     * 添加权限
     *
     * @param auth
     * @author G/2018年1月9日
     */
    public void addToAuths(Auth auth) {
        if (getAuths() == null) setAuths(new HashSet<Auth>());
        getAuths().add(auth);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Role role = (Role) o;

        return id != null ? id.equals(role.id) : role.id == null;
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    /**
     * 获取角色authid集合
     *
     * @return
     * @author G_2017年12月22日 下午1:25:14
     */
    public String getAuthIds() {
        return auths.parallelStream()
                .map(Auth::getId)
                .collect(Collectors.joining(","));
    }

    public Map getBaseJson() {
        Map jo = new HashMap();
        jo.put("id", this.getId());
        jo.put("name", this.getName());
        jo.put("memo", Optional.ofNullable(this.getMemo()).orElse(""));
        return jo;
    }

    public Map getJson() {
        Map jo = getBaseJson();
        jo.put("createTime", DateUtil.dateTime2Str(this.getCreateTime()));
        jo.put("updateTime", DateUtil.dateTime2Str(this.getUpdateTime()));
        jo.put("userSize", this.getUsers().size());
        jo.put("status", this.getStatus());
        jo.put("authIds", Optional.ofNullable(this.getAuthIds()).orElse(""));
        jo.put("projectIds", Optional.ofNullable(this.getProjectIds()).orElse(""));
        return jo;
    }


    public String getStatusTips(){
        return StatusEnum.getTips(status);
    }

}
