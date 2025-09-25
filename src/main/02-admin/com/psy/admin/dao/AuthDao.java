package com.psy.admin.dao;

import com.psy.admin.entity.Auth;
import com.psy.base.IDao;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;


public interface AuthDao extends IDao<Auth,String> {

	@Modifying
	@Transactional
	@Query("delete from Auth where id in ?1")
	void deleteByIds(List<String> ids);

	@Query("select auth from Auth auth where auth.type in (1,2,3) and auth.status>-1")
	List<Auth> findMenus();

	@Query("select auth from Auth auth where auth.type in (1,2,3) and auth.status>-1 and auth.groupType = ?1")
	List<Auth> findMenus(String groupType);


	@Query("select auth from Auth auth where auth.id in ?1")
	List<Auth> findAuths(List<String> ids);

	@Query("select auth from Auth auth where auth.type = 0")
	List<Auth> findAuths();

	@Query("select auth from Auth auth where auth.type = 0 and auth.groupType = ?1")
	List<Auth> findAuthsByGroup(String groupType);

	@Query("select auth from Auth auth where auth.id in ?1")
	List<Auth> findByIds(List<String> authIds);

	@Query("select auth from Auth auth inner join auth.roles rr where auth.type = 0 and rr.id in ?1 ")
	List<Auth> findAuthByRoleIds(List<String> roleIds);

	@Query("select auth from Auth auth inner join auth.roles rr where auth.type in (1,2,3) and rr.id in ?1 order by auth.sort")
	List<Auth> findMenuByRoleIds(List<String> roleIds);

	@Query("select auth from Auth auth inner join auth.roles rr where auth.type in (1,2,3) and rr.id in ?1 and auth.groupType = ?2 order by auth.sort")
	List<Auth> findMenuByRoleIds(List<String> roleIds,String groupType);

}
