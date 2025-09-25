package com.psy.admin.service;

import com.psy.admin.entity.Role;
import com.psy.admin.entity.User;

import com.psy.base.Finder;
import com.psy.base.Page;



import java.util.List;
import java.util.Map;

public interface RoleServ {

    /**
     * 获取所有角色
     * 并且当前用户选中的角色添加checked标记
     * @author G/2018年1月16日
     * @param f
     * @param roleIds
     * @return
     */
    Map findRoleUserChecked(Finder f, String roleIds);

    /**
     * 新建
     * @author G/2018年1月10日
     * @param role
     */
    int create(final Role role);

    /**
     * 修改
     * @author G/2018年1月10日
     * @param role
     */
    int update(final Role role);

    /**
     * 删除一个角色
     * @author G_2017年12月26日 下午3:31:39
     */
    int deleteRole(final List<String> ids);

    /**
     * 根据角色id获取角色
     * @author G_2017年12月26日 下午3:29:43
     * @param id
     * @return
     */
    Map findRoleById(final String id);

    /**
     * 根据角色id集合获取角色集合
     * @author G/2018年1月6日
     * @param ids
     * @return
     */
    List<Role> findRoleByIds(final List<String> ids);

    /**
     * 查询所有角色，供添加用户时使用
     * @author G/2015-11-9 下午2:42:03
     * @return
     */
    List<Role> findRoleAll();

    /**
     * 返回全部角色
     * 1、供用户绑定角色
     * @author G/2018/5/28 17:12
     * @param
     */
    List findRoleAllJson(String keyword);

    /**
     * 返回
     * @author G/2018年1月10日
     * @param f
     * @return
     */
    Map findRolePageJson(Finder f);

    /**
     * 分页显示所有角色
     * @author G/2015-11-9 下午2:43:02
     * @param f
     * @return
     */
    Page findRoleAll(Finder f);

    //启用
    int start(String id);

    //停用
    int stop(String id);

    /**
     * 添加项目的人的角色自动获取项目权限
     * @param projectId
     * @param user
     */
    void addProjectIdByUser(Long projectId, User user);
}
