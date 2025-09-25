package com.psy.admin.api;

import com.psy.admin.entity.Role;
import com.psy.admin.entity.User;
import com.psy.admin.service.AuthServ;
import com.psy.admin.service.RoleServ;
import com.psy.admin.service.UserServ;

import com.psy.admin.util.AccessDecision;
import com.psy.base.BaseController;
import com.psy.base.Finder;
import com.psy.base.ResultUtil;
import com.psy.util.CheckUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
public final class RoleApi extends BaseController {

	@Autowired
	 RoleServ roleServ;
	@Autowired
	 AuthServ authServ;
	@Autowired
	 UserServ userServ;

	/**
	 * 保存角色
	 * @author G_2017年12月26日 下午2:22:46
	 */
	@RequestMapping("/admin/role/save")
	public Map save(@RequestBody Role role) {
		//校参
		if (CheckUtil.isEmpty(role.getName())
				|| CheckUtil.isEmpty(role.getMemo())
			){
			
			return ResultUtil.error("参数错误！");
		}

		//修改
		if (!CheckUtil.isEmpty(role.getId())){
			int r = roleServ.update(role);
			if(r>0){
				return ResultUtil.error("参数错误！");
			}
		}else{
			//增加
			int r = roleServ.create(role);
			if(r>0){
				return ResultUtil.error("参数错误！");
			}
		}

		//刷新系统权限
//		AccessDecision.setAllAuthList(authServ.findAuth());

		return ResultUtil.success();
	}

	/**
	 * 删除角色
	 * @author G_2017年12月26日 下午2:24:17
	 */
	@RequestMapping("/admin/role/delete")
	public Map delete(@RequestBody Role p) {
		//校参
		if (CheckUtil.isEmpty(p.getId())){
			return ResultUtil.error("参数错误！");
		}

		//删除角色
		int r=roleServ.deleteRole(Arrays.asList(p.getId()));
		if(r==1){
			return ResultUtil.error("参数错误！");
		}

		//刷新系统权限
		AccessDecision.setAllAuthList(authServ.findAuth());

		//返回成功
		return ResultUtil.success();

	}

	@RequestMapping("/admin/role/get")
	public Map getJson(String id) {
		if(null == id) {
			
			return ResultUtil.error("参数错误！");
		}
		return ResultUtil.success(roleServ.findRoleById(id));
	}

	@RequestMapping("/admin/role/start")
	public Map start(String id) {
		if(null == id) {
			return ResultUtil.error("参数错误！");
		}
		int r=roleServ.start(id);
		if(r>0){
			return ResultUtil.error();
		}
		return ResultUtil.success();
	}

	@RequestMapping("/admin/role/stop")
	public Map stop(String id) {
		if(CheckUtil.isEmpty(id)) {
			return ResultUtil.error("参数错误！");
		}
		int r=roleServ.stop(id);
		if(r>0){
			return ResultUtil.error();
		}

		return ResultUtil.success();
	}

	/**
	 * 返回角色分页信息
	 * @author G/2018/5/28 17:17
	 * @param f
	 */
	@RequestMapping("/admin/role/find")
	public Map list(Finder f) {
		return roleServ.findRolePageJson(f);
	}

	/** 
	 * 返回全部角色集合
	 * @author G/2018/5/28 17:16
	 * @param        
	 */
	@RequestMapping("/admin/role/list")
	public Map listAll(String keyword) {
		return ResultUtil.success(roleServ.findRoleAllJson(keyword));
	}

	/**
     * 当前角色选中的权限和未选中的集合
	 * @param id 角色id
	 */
	@RequestMapping("/admin/role/auth/list")
	public Map roleAuthList(String id) {
		List list = authServ.findAuthRoleChecked(id);

		return ResultUtil.success(list);
	}

	/**
	 * 获取管理员菜单
	 * @author G/2018/3/8 14:59
	 * @param
	 */
	@RequestMapping("/admin/menu/get")
	public Map getMenu(String groupType){
		if(CheckUtil.isEmpty(groupType)){
			
			return ResultUtil.error("参数错误！");
		}

		List menu = authServ.findMenuTree(groupType,getUser().getRoleIds());

		return ResultUtil.success(menu);
	}

	/**
	 * 当前角色选中的菜单和未选中的集合
	 * @param id 角色id
	 */
	@RequestMapping("/admin/role/menu/list")
	public Map roleMenuList(String id) {
		if(CheckUtil.isEmpty(id)){
			return ResultUtil.error("参数错误！");
		}
		List list = authServ.findMenuRoleChecked(id);
		return ResultUtil.success(list);
	}

	/**
	 * 根据用户id获取该用户已选中的角色
	 * 据此修改用的角色
	 * @author G/2018/3/9 10:21
	 * @param f
	 * @param id 用户id
	 */
	@RequestMapping("/admin/user/role/list")
	public Map userRolelist(Finder f, String id) {
		if(CheckUtil.isEmpty(id)) {
			return ResultUtil.error("参数错误！");
		}
		User user = userServ.findById(id);
		if(CheckUtil.isEmpty(user)){
			return ResultUtil.success();
		}

		return roleServ.findRoleUserChecked(f, user.getRoleIdsStr());

	}

}
