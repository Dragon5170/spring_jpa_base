package com.psy.admin.dao;

import com.psy.admin.entity.Role;
import com.psy.base.IDao;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


public interface RoleDao extends IDao<Role,String> {

	/**
	 * roleId集合获取
	 * @author G/2018年1月6日
	 * @param ids
	 * @return
	 */
	@Query(value="select r from Role r where r.id in ?1")
	List<Role> findByIds(List<String> ids);

	/**
	 * hql 批量删除角色
	 * @author G/2018年1月6日
	 * @param ids
	 */
	@Modifying
    @Transactional
	@Query("delete from Role where id in ?1")
	void deleteByIds(List<String> ids);

	@Query("select r.id from Role r left join r.users u where r.id in ?1 and u is not null ")
    List<String> findBoundByIds(List<String> deleteList);

	@Modifying
	@Transactional
	@Query("update Role r set r.status=-1,r.updateTime=now() where r.id in ?1")
	void deleteFakeByIds(List<String> roleList);

    Role findByName(String name);

	@Query(value="select r from Role r join r.users u where u.id = ?1")
    List<Role> findByUserId(String userId);
}
