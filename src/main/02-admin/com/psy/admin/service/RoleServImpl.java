package com.psy.admin.service;

import com.psy.admin.dao.AuthDao;
import com.psy.admin.dao.RoleDao;
import com.psy.admin.entity.Auth;
import com.psy.admin.entity.Role;
import com.psy.admin.entity.User;
import com.psy.base.BaseSrvImpl;
import com.psy.base.Finder;
import com.psy.base.Page;
import com.psy.base.ResultUtil;
import com.psy.util.CheckUtil;
import com.psy.util.DateUtil;
import com.psy.util.FuncUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;
import com.psy.base.StatusEnum;

@Service
public class RoleServImpl extends BaseSrvImpl implements RoleServ {

    @Autowired
    RoleDao roleDao;
    @Autowired
    AuthDao authDao;

    @Override
    public Map findRoleUserChecked(Finder f, String roleIds) {
        Page page = findRoleAll(f);
        return ResultUtil.success(page.getTotalCount(), page.getItems());
    }

    /**
     * 关于角色操作
     */
    @Override
    @Transactional
    public int create(Role role) {
        Role oldRole = roleDao.findByName(role.getName());
        if (!CheckUtil.isEmpty(oldRole)) {
            return 1;
        }


        //添加权限
        if (!CheckUtil.isEmpty(role.getAuthIdsStr())) {
            List<Auth> auths = authDao.findByIds(FuncUtil.Str2StringList(role.getAuthIdsStr()));
            auths.forEach(auth -> role.addToAuths(auth));
        }

        //新对象状态
        role.setStatus(StatusEnum.正常.status);

        setBaseInfo(role,oldRole);

        roleDao.save(role);
        return 0;
    }

    @Override
    @Transactional
    public int update(Role role) {
        Optional<Role> opt = roleDao.findById(role.getId());
        if (!opt.isPresent()) {
            return 1;
        }
        Role oldRole = opt.get();
        //创建时间不能修改
        role.setCreateTime(oldRole.getCreateTime());
        //控制字段不允许在此处修改
        role.setStatus(oldRole.getStatus());

        //绑定用户不在此修改
        role.setUsers(oldRole.getUsers());

        //添加权限
        if (!CheckUtil.isEmpty(role.getAuthIdsStr())) {
            List<Auth> auths = authDao.findByIds(FuncUtil.Str2StringList(role.getAuthIdsStr()));
            auths.forEach(auth -> role.addToAuths(auth));
        }

        //设置修改时间
        role.setUpdateTime(DateUtil.now());
        roleDao.save(role);
        return 0;
    }

    @Override
    @Transactional
    public int deleteRole(final List<String> ids) {
        //被引用的角色id集合
        List<String> boundIds = roleDao.findBoundByIds(ids);
        if (!CheckUtil.isEmpty(boundIds)) {
            return 1;
        }

        List<Role> list = roleDao.findByIds(ids);
        list.forEach(u->{
            u.setStatus(StatusEnum.已删除.status);
            setUpdateInfo(u);
            roleDao.save(u);
        });

        //删除
//        roleDao.deleteByIds(ids);

        return 0;
    }

    @Override
    public List<Role> findRoleAll() {
        return roleDao.findAll();
    }

    @Override
    public List findRoleAllJson(String keyword) {
        List<Role> roles = findAll();
        if (CheckUtil.isEmpty(roles)) {
            return Arrays.asList();
        }

        if (CheckUtil.isEmpty(keyword)) {
            return roles.parallelStream().map(Role::getJson).collect(Collectors.toList());
        }


        return roles.parallelStream()
                .filter(role -> role.getName().indexOf(keyword) > -1 || role.getMemo().indexOf(keyword.toLowerCase()) > -1)
                .map(Role::getJson)
                .collect(Collectors.toList());


        /*
        roles.forEach(role -> {
            if (role.getName().indexOf(keyword) > -1
                    || role.getMemo().indexOf(keyword.toLowerCase()) > -1
                    || PinYinUtil.getFirstSpell(role.getMemo()).indexOf(keyword.toLowerCase()) > -1
                    || PinYinUtil.getFirstSpell(role.getName()).indexOf(keyword.toLowerCase()) > -1
            ) {
            }
        });
         */
    }

    @Override
    public Map findRolePageJson(Finder f) {
        Page<Role> page = findRoleAll(f);
        List collect = page.getItems().parallelStream().map(Role::getJson).collect(Collectors.toList());
        return ResultUtil.success(page.getTotalCount(), collect);
    }

    @Override
    public Map findRoleById(String id) {
        Optional<Role> opt = roleDao.findById(id);
        if (!opt.isPresent()) {
            return null;
        }
        return opt.get().getJson();
    }

    @Override
    public List<Role> findRoleByIds(final List<String> ids) {
        return roleDao.findByIds(ids);
    }

    /**
     * @author G/2018-10-08 10:06
     */
    List<Role> findAll() {
        String hql = " select r from Role r where 1=1";
        hql += " order by r.updateTime desc";
        return findListByHql(hql);
    }

    @Override
    public Page<Role> findRoleAll(Finder f) {
        String hql = "select r from Role r where 1=1 ";
        if (!CheckUtil.isEmpty(f.getKeyword())) {
            hql += " and (locate(lower('" + f.getKeyword() + "'),lower(r.name))>0 "
                    + " or locate(lower('" + f.getKeyword() + "'),lower(r.memo))>0)";
        }
        hql += " order by r.updateTime desc";
        return findPageByHql(hql, f.getPageSize(), f.getStartIndex());
    }

    @Override
    public int start(String id) {
        Optional<Role> opt = roleDao.findById(id);
        if (!opt.isPresent()) {
            return 1;
        }

        Role role = opt.get();
        role.setStatus(StatusEnum.正常.status);

        setUpdateInfo(role);

        roleDao.save(role);
        return 0;
    }

    @Override
    public int stop(String id) {
        Optional<Role> opt = roleDao.findById(id);
        if (!opt.isPresent()) {
            return 1;
        }

        Role role = opt.get();
        role.setStatus(StatusEnum.停用.status);
        setUpdateInfo(role);

        roleDao.save(role);
        return 0;
    }


    @Override
    public void addProjectIdByUser(Long projectId, User user) {
        List<Role> roleList = roleDao.findByUserId(user.getId());
        if (!CheckUtil.isEmpty(roleList)) {
            Role role = roleList.get(0);
            if (CheckUtil.isEmpty(role.getProjectIds())) {
                role.setProjectIds(projectId.toString());
            } else {
                role.setProjectIds(FuncUtil.CleanComma(role.getProjectIds() + "," + projectId));
            }
            roleDao.save(role);
        }
    }
}
