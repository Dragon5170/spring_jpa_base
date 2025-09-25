package com.psy.admin.service;

import com.psy.admin.entity.Auth;
import com.psy.admin.entity.User;
import com.psy.base.Finder;
import com.psy.base.Page;

import java.util.List;
import java.util.Map;

public interface UserServ {

    User findById(String userId);

    /**
	 * 创建新用户
	 * @author G/2018年1月9日
	 * @param user 要创建的用户
	 * @return 0:成功，1：已存在
	 */
	int create(User user, List<String> roleIds);
	
	/**
	 * 用户的修改
	 * @author G/2018年1月6日
	 * @param user 用户对象
	 * @return 0:成功，1：失败
	 */
	int update(User user,List<String> roleIds);

	/**
	 * 修改用户昵称头像等基本信息
	 * @author G/2018/4/20 16:57
	 * @param nickName
	 * @param mobile
	 * @param imgUrl
	 */
	void updateUserInfo(String userId,String nickName, String mobile, String imgUrl);

	/**
	 * 批量重置密码
	 * @author G/2018年1月6日
	 * @param ids
	 */
	void passwordReset(List<String> ids);

	/**
	 * 用户修改密码
	 * @author G/2018年1月6日
	 * @param user
	 * @param newPassword
	 */
	void updatePassword(User user, String newPassword);

	/**
	 * 假删除id集合
	 * @param ids
	 */
	int deleteUser(List<String> ids);

	int start(String id);

	int stop(String id);

	/**
	 * 根据用户名查询，如果用户名和用户id不匹配返回true
	 * @param id
	 * @param userName
	 * @return
	 */
	boolean findUserNotSame(String id, String userName);

	/**
	 * 用户登录验证
	 * @author G/2017年4月24日 上午8:54:03
	 * @param userName 用户手机号或者用户账号
	 * @param password
	 * @return
	 */
	User findUser(String userName, String password);

	
	/**
	 * 判断账号是否已经注册
	 * @author G/2018年1月10日
	 * @param userName
	 * @return
	 */
	boolean findIfRegistered(final String userName);


	Map findUserJson(Finder f);

	/**
	 * 获取用户对应的权限集合
	 * @param ids
	 * @return
	 */
	List<Auth> findAuth(String ids);

	List<Auth> findAuth();

}
