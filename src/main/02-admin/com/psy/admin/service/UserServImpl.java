package com.psy.admin.service;

import com.psy.admin.dao.AuthDao;
import com.psy.admin.dao.DeptDao;
import com.psy.admin.dao.RoleDao;
import com.psy.admin.dao.UserDao;
import com.psy.admin.entity.Auth;
import com.psy.admin.entity.Dept;
import com.psy.admin.entity.Role;
import com.psy.admin.entity.User;
import com.psy.base.*;
import com.psy.util.CheckUtil;
import com.psy.util.FuncUtil;
import com.psy.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service("userServ")
public class UserServImpl extends BaseSrvImpl implements UserServ {

    @Autowired
    UserDao userDao;
    @Autowired
    DeptDao deptDao;
    @Autowired
    AuthDao authDao;
    @Autowired
    RoleDao roleDao;

    @Transactional
    @Override
    public int create(User user, List<String> roleIds) {

        //如果已经注册过了
        if (findIfRegistered(user.getUserName())) {
            return 1;
        }

        //手机号也不许重复
//		if (findIfRegistered(user.getMobile())){
//			return 1;
//		}

        //新对象密码加密
        user.setPassword(PasswordUtil.encode(user.getUserName(), user.getPassword(), "md5"));

        //如果昵称没填则等于用户名
        if (CheckUtil.isEmpty(user.getNickName())) {
            user.setNickName(user.getUserName());
        }

        //新对象的角色,参数是role的id数组集合
        List<Role> roles = roleDao.findByIds(roleIds);
        if (!CheckUtil.isEmpty(roles)) {
            roles.forEach(role -> user.addToRoles(role));
        }

        setBaseInfo(user,null);

        userDao.save(user);
        //返回成功
        return 0;
    }

    @Transactional
    @Override
    public int update(User user, List<String> roleIds) {
        Optional<User> opt = userDao.findById(user.getId());
        if (!opt.isPresent()) {
            return 1;
        }
        //控制字段不允许在此处修改
//		user.setStatus(oldUser.getStatus());
        //账号不允许在此修改
//		user.setUserName(oldUser.getUserName());

        //设置部门
        if (!CheckUtil.isEmpty(user.getDeptId())) {
            Optional<Dept> opt1 = deptDao.findById(user.getDeptId());
            if (opt1.isPresent()) {
                user.setDept(opt1.get());
            }
        }

        User oldUser = opt.get();


        //如果设置了正确的密码格式则修改用户密码,否则还用旧的密码
        if (CheckUtil.isPassword(user.getPassword())) {
            //密码如果设置就表示修改
            user.setPassword(PasswordUtil.encode(user.getUserName(), user.getPassword()));
        } else {
            user.setPassword(oldUser.getPassword());
        }


        //对象的角色,参数是role的id数组集合
        if (!CheckUtil.isEmpty(roleIds)) {
            List<Role> roles = roleDao.findByIds(roleIds);
            if (!CheckUtil.isEmpty(roles)) {
                roles.forEach(role -> user.addToRoles(role));
            }
        }

        //设置修改时间
        setBaseInfo(user,oldUser);

        userDao.save(user);
        return 0;
    }

    @Override
    public void updateUserInfo(String userId, String nickName, String mobile, String imgUrl) {
        Optional<User> opt = userDao.findById(userId);
        if (!opt.isPresent()) {
            return;
        }

        User oldUser = opt.get();
        oldUser.setNickName(nickName);
        oldUser.setMobile(mobile);
        //如果不为空则更新
        if (!CheckUtil.isEmpty(imgUrl)) {
            oldUser.setImgUrl(imgUrl);
        }
        userDao.save(oldUser);
    }

    @Transactional
    @Override
    public void passwordReset(List<String> ids) {
        List<User> users = userDao.findByIds(ids);
        users.forEach(user -> {
            //密码重置
            user.setPassword(PasswordUtil.encode(user.getUserName(), user.getUserName()));
            user.setUpdateTime(new Date());
            userDao.save(user);
        });
    }

    @Transactional
    @Override
    public void updatePassword(User user, String newPassword) {
        user.setPassword(PasswordUtil.encode(user.getUserName(), newPassword));
        user.setUpdateTime(new Date());
        userDao.save(user);
    }

    @Override
    @Transactional
    public int deleteUser(List<String> ids) {
        if(CheckUtil.isEmpty(ids)){
            return 1;
        }

        List<User> list = userDao.findByIds(ids);
        list.forEach(u->{
            u.setStatus(StatusEnum.已删除.status);
            setUpdateInfo(u);
            userDao.save(u);
        });
       /* try {
            //删除用户
            userDao.deleteByIds(ids);
        } catch (Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return 1;
        }*/
        return 0;
    }

    @Override
    public int start(String id) {
        Optional<User> opt = userDao.findById(id);
        if (!opt.isPresent()) {
            return 1;
        }
        User oldUser = opt.get();
        oldUser.setStatus(1);
        userDao.save(oldUser);
        return 0;
    }

    @Override
    public int stop(String id) {
        Optional<User> opt = userDao.findById(id);
        if (!opt.isPresent()) {
            return 1;
        }
        User oldUser = opt.get();
        oldUser.setStatus(0);
        userDao.save(oldUser);
        return 0;
    }

    @Override
    public User findById(String id) {
        return userDao.findById(id).orElse(null);
    }

    @Override
    public boolean findIfRegistered(String userName) {
        boolean f = false;
        int r = userDao.findIfRegistered(userName);
        if (r > 0) f = true;
        return f;
    }

    @Override
    public boolean findUserNotSame(String id, String userName) {
        List<User> userList = userDao.findByUserName(userName);
        if (userList != null && userList.size() > 0) {
            for (User u : userList) {
                if (!u.getId().equals(id)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public User findUser(String userName, String password) {
        List<User> userList = userDao.findByUserName(userName);
        if (CheckUtil.isEmpty(userList)) {
            return null;
        }

        //如果获取了多个用户则去第一个
        User user = userList.get(0);

        //用户名或者手机号都可以通过认证
        if (user.getStatus() > 0
                && PasswordUtil.encode(user.getUserName(), password).equals(user.getPassword())) {
            return user;
        }
        return null;
    }

    @Override
    public Map findUserJson(Finder f) {
        Page page = findAll(f);
        if (CheckUtil.isEmpty(page)) {
            return ResultUtil.success(0,Arrays.asList());
        }

        List<User> userList = (List<User>) page.getItems();
        return ResultUtil.success(page.getTotalCount(),userList.parallelStream().map(User::getJson).collect(Collectors.toList()));
    }

    /**
     * 查询用户列表
     *
     * @param f
     * @author G/2018-08-20 16:25
     */
    Page findAll(Finder f) {
        String hql = " select u from User u where 1=1 ";
        if (!CheckUtil.isEmpty(f.getKeyword())) {
            hql += " and (locate('" + f.getKeyword() + "',u.nickName)>0 " +
                    "or locate('" + f.getKeyword() + "',u.userName)>0 " +
                    ") ";
        }
        hql += " order by u.updateTime desc";
        return findPageByHql(hql, f.getPageSize(), f.getStartIndex());
    }

    @Override
    public List<Auth> findAuth(String ids) {
        return authDao.findAuths(FuncUtil.Str2StringList(ids));
    }

    @Override
    public List<Auth> findAuth() {
        return authDao.findAuths();
    }
}

