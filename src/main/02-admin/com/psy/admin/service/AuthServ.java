package com.psy.admin.service;

import com.psy.admin.dto.AuthDto;
import com.psy.admin.dto.AuthFinder;
import com.psy.admin.entity.Auth;
import com.psy.base.Finder;

import java.util.List;
import java.util.Map;

/**
 * 关于权限的操作
 */
public interface AuthServ {

    int create(final Auth auth);

    int update(final Auth auth);

    /**
     * @author G/2017年7月20日 下午5:05:42
     * @param ids
     */
    int deleteAuth(List<String> ids);

    /**
     * 获取一个权限
     * @author G_2017年12月26日 下午1:50:47
     * @param authId
     * @return
     */
    Map findAuthById(String authId);

    /**
     * 获取父类权限
     * @author G/2018/4/26 15:23
     * @param authId
     * @param type 类型
     */
    List findAuthParentChecked(String authId,String type);

    Map findAuthAllJson(Finder f);

    /**
     * 获取所有操作权限
     * @author G/2018/5/19 15:17
     * @param
     */
    List<Auth> findAuth();

    /**
     * 获取所有权限(不包含菜单)
     * 角色选中的权限添加checked标记
     * @author G/2018年1月17日
     * @param roleId
     * @return
     */
    List findAuthRoleChecked(String roleId);

    /**
     * 获取所有菜单权限(仅菜单)
     * 角色选中的权限添加checked标记
     * @author G/2018年1月17日
     * @param roleId
     * @return
     */
    List findMenuRoleChecked(String roleId);


    /***
     * 返回角色对应的权限集合
     * @param roleIds
     * @return
     */
    List<Auth> findAuthByRoleIds(List<String> roleIds);

    org.springframework.data.domain.Page<Auth> find(AuthFinder finder);

    List<AuthDto> findMenuTree(String groupType, List<String> roleIds);

    List<AuthDto> findMenuTree(String groupType);

    int start(String id);

    int stop(String id);
}
