package com.psy.admin.dao;

import com.psy.admin.entity.Post;
import com.psy.base.IDao;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


public interface PostDao extends IDao<Post,String> {

	@Modifying
	@Transactional
	@Query("delete from Post where id in ?1")
	void deleteByIds(List<String> ids);

	@Query("select t from Post t where t.id in ?1")
	List<Post> findByIds(List<String> ids);
}
