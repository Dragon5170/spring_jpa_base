package com.psy.admin.api;

import com.psy.admin.dto.UserCheck;
import com.psy.admin.entity.User;
import com.psy.admin.service.UserServ;
import com.psy.base.BaseController;
import com.psy.base.Finder;
import com.psy.base.Page;
import com.psy.base.ResultUtil;
import com.psy.util.CheckUtil;
import com.psy.util.FuncUtil;
import com.psy.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Map;

@RestController
public final class UserApi extends BaseController {

//    @Autowired
//    FileServ fileServ;

    @Autowired
    UserServ userServ;


    /**
     * 保存用户
     *
     * @author G_2017年12月26日 下午2:22:46
     */
    @RequestMapping(value = {"/admin/user/save"})
    public Map save(@RequestBody User user) {
        UserCheck check = new UserCheck(user);
        if (check.hasErrors()) {
            return ResultUtil.error(check.getMsg());
        }


        if (CheckUtil.isEmpty(user.getPassword()) || user.getPassword().length()<8) {
            return ResultUtil.error("密码必须大于8位");
        }

        //增加
        int r = userServ.create(user, FuncUtil.Str2StringList(user.getRoleIdsStr()));
        if (r > 0) {
            return ResultUtil.error("参数错误！");
        }

        return ResultUtil.success();
    }

    /**
     * 保存用户
     *
     * @author G_2017年12月26日 下午2:22:46
     */
    @RequestMapping(value = {"/admin/user/update"})
    public Map update(@RequestBody User user) {
        //校参
        UserCheck check = new UserCheck(user);
        if (check.hasErrors()) {
            return ResultUtil.error(check.getMsg());
        }

        //如果用户名和用户id不匹配返回true
        boolean found = userServ.findUserNotSame(user.getId(), user.getUserName());
        if (found) {
            return ResultUtil.error("参数错误！");
        }

        //修改
        int r = userServ.update(user, FuncUtil.Str2StringList(user.getRoleIdsStr()));
        if (r > 0) {
            return ResultUtil.error("参数错误！");
        }

        //返回成功
        return ResultUtil.success();
    }

    /**
     * 删除用户
     *
     * @author G_2017年12月26日 下午2:24:17
     */
    @RequestMapping("/admin/user/delete")
    public Map delete(@RequestBody User p) {
        //校参
        if (CheckUtil.isEmpty(p.getId())) {
            return ResultUtil.error("参数错误！");
        }

        //删除用户
        int r = userServ.deleteUser(Arrays.asList(p.getId()));
        if (r == 1) {
            return ResultUtil.error("参数错误！");
        }
        //返回成功
        return ResultUtil.success();

    }

    /**
     * 管理员批量重置密码
     *
     * @author G/2018年1月6日
     */
    @RequestMapping("/admin/password/reset")
    public Map passwordReset(String[] ids) {
        //校参
        if (CheckUtil.isEmpty(ids)) {
            return ResultUtil.error("参数错误！");
        }
        //执行重置
        userServ.passwordReset(Arrays.asList(ids));
        //返回成功
        return ResultUtil.success();
    }

    /**
     * 用户密码自己的修改
     *
     * @param oldPassword
     * @param newPassword
     * @author G/2018年1月6日
     */
    @RequestMapping("/admin/password/update")
    public Map updatePassword( String oldPassword, String newPassword) {
        if (CheckUtil.isEmpty(oldPassword)
                || CheckUtil.isEmpty(newPassword)) {

            return ResultUtil.error("参数错误！");
        }

        User user = getUser();

        // 验证旧密码
        if (!user.getPassword().equals(PasswordUtil.encode(user.getUserName(), oldPassword))) {
            return ResultUtil.error("旧密码输入错误！");
        }

        //修改密码
        userServ.updatePassword(user, newPassword);
        return ResultUtil.success();
    }

    @RequestMapping("/admin/user/get")
    public Map find(String id) {
        if (id == null) {

            return ResultUtil.error("参数错误！");
        }
        User user = userServ.findById(id);
        if (CheckUtil.isEmpty(user)) {

            return ResultUtil.error("参数错误！");
        }
        return ResultUtil.success(user.getJson());
    }

    @RequestMapping("/admin/user/start")
    public Map start(String id) {
        if (CheckUtil.isEmpty(id)) {
            return ResultUtil.error("参数错误！");
        }

        int r = userServ.start(id);
        if (r == 1) {
            return ResultUtil.error("参数错误！");
        }
        return ResultUtil.success();
    }

    @RequestMapping("/admin/user/stop")
    public Map stop(String id) {
        if (CheckUtil.isEmpty(id)) {
            return ResultUtil.error("参数错误！");
        }

        int r = userServ.stop(id);
        if (r > 0) {
            return ResultUtil.error("参数错误！");
        }
        return ResultUtil.success();
    }

    @RequestMapping("/admin/user/find")
    public Map list( Finder f) {
        return userServ.findUserJson(f);
    }

}
