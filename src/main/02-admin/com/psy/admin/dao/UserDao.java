package com.psy.admin.dao;

import com.psy.admin.entity.User;
import com.psy.base.IDao;
import com.psy.base.Page;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface UserDao extends IDao<User,String> {
	/**
	 * hql 批量删除用户
	 * @author G/2018年1月6日
	 * @param ids
	 */
	@Modifying
    @Transactional
    @Query(value = "delete from User where id in ?1 ")
	void deleteByIds(List<String> ids);

	/**
	 * 根据名称查询
	 * @author:G/2018年1月18日
	 * @param 
	 * @return
	 */
	@Query(value = "select count(id) from User where userName = ?1  or mobile = ?1")
	int findIfRegistered(String userName);
	
	/**
	 * 根据名称查询
	 * @author:G/2018年1月18日
	 * @param 
	 * @return
	 */
	@Query(value = "select u from User u where u.userName = ?1 or u.mobile = ?1")
	List<User> findByUserName(String userName);
	
	/**
	 * 根据id集合批量查询
	 * @author:G/2018年1月18日
	 * @param 
	 * @return
	 */
	@Query(value = "select u from User u where u.id in ?1 ")
	List<User> findByIds(List<String> ids);
	/**
	 * 查找已删除的用户
	 * @author G/2018/5/21 11:44
	 * @param userList
	 */
	@Query(value = "select u from User u where u.status=-1 and u.id in ?1 ")
	List<User> findDeleteByIds(List<String> userList);


}
