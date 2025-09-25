package com.psy.admin.dao;

import com.psy.admin.entity.Dept;
import com.psy.base.IDao;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


public interface DeptDao extends IDao<Dept,String> {

	@Modifying
    @Transactional
	@Query("delete from Dept where id in ?1")
	void deleteByIds(List<String> ids);

	/**
	 * deptId集合获取
	 * @author G/2018年1月6日
	 * @param ids
	 * @return
	 */
	@Query(value="select dpt from Dept dpt where dpt.id in ?1")
	List<Dept> findByIds(List<String> ids);

	@Query(value="select dpt from Dept dpt where dpt.managerId = ?1")
	List<Dept> findByManagerId(String managerId);

}
