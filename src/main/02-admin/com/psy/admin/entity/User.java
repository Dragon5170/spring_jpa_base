package com.psy.admin.entity;

import com.psy.base.BaseEntity;
import com.psy.base.StatusEnum;
import com.psy.util.CheckUtil;
import com.psy.util.DateUtil;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.persistence.*;
import java.util.*;
import java.util.stream.Collectors;


@Data
@Entity
@Table(name = "SYS_USER")
public class User extends BaseEntity {

    String userName;

    String password;

    //昵称
    String nickName;
    //手机号
    String mobile;

    //邮箱
    String email;

    //性别 = [男女]
    String gender = "男";

    //头像
    String imgUrl;

    String memo;

    //上岗日期
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    Date entryDate;

    String workStep;

    //员工状态
    Integer status = StatusEnum.正常.status;

    //所属部门
    String deptId;

    @Transient
    Dept dept;

    @Transient
    String roleIdsStr;

    //其他部门
    String deptIds;

    //岗位代码
    String postId;

    public String getUserId() {
        return id;
    }

    //==============================员工权限设置start========================================//
    @OrderBy("id asc")
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "USER_ROLE",                        //指定第三张表
            joinColumns = {@JoinColumn(name = "USER_ID")},            //本表与中间表的外键对应
            inverseJoinColumns = {@JoinColumn(name = "ROLE_ID")})    //另一张表与第三张表的外键的对应关系
    Set<Role> roles = new HashSet<>();

    //==============================员工权限设置end========================================//

    public void addToRoles(Role role) {
        getRoles().add(role);
    }


    /**
     * 获取用户基本信息
     *
     * @param
     * @author G/2018/5/10 11:05
     */
    public final Map getBaseJson() {
        Map jo = new TreeMap();
        jo.put("id", this.getId());
        jo.put("userName", Optional.ofNullable(this.getUserName()).orElse(""));
        jo.put("nickName", Optional.ofNullable(this.getNickName()).orElse(""));
        jo.put("imgUrl", Optional.ofNullable(this.getImgUrl()).orElse(""));
        return jo;
    }

    /**
     * 获取用户基本json信息
     *
     * @return
     * @author G/2018年1月6日
     */
    public final Map getJson() {
        Map jo = getBaseJson();
        jo.put("memo", Optional.ofNullable(this.getMemo()).orElse(""));
        jo.put("mobile", Optional.ofNullable(this.getMobile()).orElse(""));
        jo.put("email", Optional.ofNullable(this.getEmail()).orElse(""));

        jo.put("dept", Optional.ofNullable(this.getDept()).map(Dept::getJson).orElse(new HashMap()));
        jo.put("roles", getRolesJson());

        jo.put("createTime", DateUtil.dateTime2Str(this.getCreateTime()));
        jo.put("updateTime", DateUtil.dateTime2Str(this.getUpdateTime()));

        jo.put("entryDate", Optional.ofNullable(this.getEntryDate()).map(entryDate -> DateUtil.date2Str(this.entryDate)).orElse(""));
        jo.put("workStep", Optional.ofNullable(this.getWorkStep()).orElse(""));

        jo.put("status", this.getStatus());
        return jo;
    }

    public final Object[] getRolesJson() {
        return this.getRoles().stream().filter(role -> role.getStatus() == 1).map(Role::getBaseJson).toArray();
    }

    public final List<String> getRoleIds() {
        return getRoles().parallelStream().map(Role::getId).collect(Collectors.toList());
    }

    /**
     * 获取用户角色集合
     *
     * @author G_2017年12月22日 下午1:25:14
     */
    public final String getRoleIdsStr() {
        return null!=roleIdsStr?roleIdsStr:getRoles().parallelStream().map(Role::getId).collect(Collectors.joining(","));
    }


    public String getStatusTips(){
        return StatusEnum.getTips(status);
    }



}
