package com.psy.admin.api;

import com.psy.admin.dto.UserDto;
import com.psy.admin.entity.Auth;
import com.psy.admin.entity.User;
import com.psy.admin.service.AuthServ;
import com.psy.admin.service.LoginLogServ;
import com.psy.admin.service.UserServ;
import com.psy.admin.util.UserContextHolder;
import com.psy.base.*;
import com.psy.util.CheckUtil;
import com.psy.util.FuncUtil;
import com.psy.util.ImageUtil;
import com.psy.util.TokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public final class LoginApi extends BaseController {

    @Autowired
    UserOnline userOnline;

    @Autowired
    UserServ userServ;
    @Autowired
    LoginLogServ loginLogServ;
    @Autowired
    AuthServ authServ;


    /**
     * 管理员登录
     */
    @RequestMapping(value = {"/admin/login"})
    public Map login(@RequestBody UserDto userDto) {
        if (CheckUtil.isEmpty(userDto.getUserName())
                || CheckUtil.isEmpty(userDto.getPassword())
        ) {

            return ResultUtil.error("参数错误！");
        }

/*		HttpSession session = getSession();

		Integer errorTimes=0;
		//记录口令错误的次数
		if(session.getAttribute("errorTimes") != null){
			errorTimes=(Integer)session.getAttribute("errorTimes");
		}

		//口令错误大于5次需要图片验证码
		if(errorTimes>5){
			//如果验证码为空或未输入则返回
			String code = (String) session.getAttribute("code");
			if (!CheckUtil.isSameCode(code,imgCode)) {
				Map jo=new HashMap();
				jo.put("success",false);
				jo.put("code", RespTips.IMG_CODE_NEED.code);
				jo.put("errorTimes",errorTimes);
				jo.put("msg",RespTips.IMG_CODE_NEED.tips);
				sendJson(jo);
				return ResultUtil.error("参数错误！");
			}
		}*/

        //获取登录用户
        User user = userServ.findUser(userDto.getUserName(), userDto.getPassword());
        if (user == null) {
//			errorTimes=errorTimes+1;
//			session.setAttribute("errorTimes",errorTimes);
            return ResultUtil.error("参数错误！");
        }


        //生成在线用户类
        UserDetails ud = new UserDetails(user, true);
        //把用户的访问权限添加到
        ud.setAuths(authServ.findAuthByRoleIds(user.getRoleIds()));


        /*
        if("admin".equals(user.getUserName())){
            ud.setMenus(authServ.findMenuTree(Auth.GroupType.web.name()));
        }else{
            //把用户菜单添加到
            ud.setMenus(authServ.findMenuTree(Auth.GroupType.web.name(),user.getRoleIds()));
        }*/


        //获取用户角色信息
        Object[] rolesJson = user.getRolesJson();
        //如果用户没有角色信息则不能登录
        if (!CheckUtil.isEmpty(rolesJson)) {
            //把用户角色
            ud.setRoles(rolesJson);
        }


        //判断手机登录权限
        if (isMobile() && !ud.hasRights("/app/login")) {
            return ResultUtil.error("参数错误！");
        }

        //返回登录结果
        return ResultUtil.success(login(ud));
    }

    final Map login(UserDetails userDetails) {

        //创建当前用户token;
        String token = TokenUtil.getToken(userDetails.getId());
        //注册当前会员
        userOnline.login(token, userDetails);
        Map jo = userDetails.getJson();
        //回传当前登录会员token
        jo.put("token", token);
        return jo;
    }

    /**
     *
     */
    @RequestMapping("/admin/logout")
    public Map logout() {

        return ResultUtil.success("退出成功");
    }

    /**
     * 用户注册
     *
     * @param userName
     * @param password
     * @author G/2018/3/8 15:08
     */
    @RequestMapping("/admin/register")
    public Map register(String userName, String password) {
        if (CheckUtil.isEmpty(userName)
                || CheckUtil.isEmpty(password)
        ) {

            return ResultUtil.error("参数错误！");
        }

/*
        User user = new User();
        user.setUserName(userName);
        user.setPassword(password);

        //增加
        int r = userServ.save(user, Arrays.asList());
        if (r > 0) {
            return ResultUtil.error("参数错误！");
        }
*/

        return ResultUtil.success();
    }

    /**
     * 判断是否登录过
     * 需要考虑手机端
     */
    @RequestMapping("/admin/is_login")
    public Map isLogin() {
        if (getUser() != null) {
            return ResultUtil.success("已经登录");
        } else {
            return ResultUtil.error( "已经失效");
        }
    }

    /**
     * 获取当前用户数据
     * 用户名称，头像，菜单等
     */
    @RequestMapping("/admin/user/info")
    public Map userData() {
        return ResultUtil.success(getUser().getJson());
    }


    /**
     * 修改用户昵称，手机，头像
     *
     * @author G_2017年12月26日 下午2:22:46
     */
    @RequestMapping(value = "/admin/user/info/update")
    public Map update(@RequestBody User obj) {
        //校参
        if (CheckUtil.isEmpty(obj.getNickName())
                || !CheckUtil.isMobile(obj.getMobile())
        ) {
            return ResultUtil.error("");
        }

        User user = getUser();

        //默认是原来的用户头像
        String imgUrl = user.getImgUrl();
        //判断是否是image
//        if (file != null && !file.isEmpty() && CheckUtil.isImage(file.getContentType())) {
        //保存头像
//            Map jo = fileServ.saveHeadImg(file);
//            imgUrl = jo.get("filePath").toString();
//        }

        //修改
        userServ.updateUserInfo(user.getId(), obj.getNickName(), obj.getMobile(), imgUrl);

        UserDetails ud = getCurrentUser();

        //更新当前用户信息
        ud.updateUserInfo(obj.getNickName(), obj.getMobile(), imgUrl);

        UserContextHolder.set(ud);

        //返回成功并且包含头像路径
        return ResultUtil.success(UserContextHolder.get().getJson());
    }


    /**
     * 验证码图片
     * @author G/2017年5月8日 下午3:29:09
     */
    @RequestMapping("/admin/check_img")
    public void getCheckImg() {
        String code = FuncUtil.getRandCode(4);
        getSession().setAttribute("code", code);
        sendImage(ImageUtil.getRandCodeImg(code), "jpeg");
    }

    @RequestMapping("/admin/loginLog/find")
    public Map getLoginLog(Finder finder) {
        Page page = loginLogServ.find(finder);
        return ResultUtil.success(page);
    }

/*
    @RequestMapping("/admin/menu_get")
    public Map getMenu(){
        List menus = getCurrentUser().getMenus();
        return ResultUtil.success(menus);
    }
*/

}
