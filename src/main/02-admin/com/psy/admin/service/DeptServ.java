package com.psy.admin.service;

import com.psy.admin.dto.DeptFinder;
import com.psy.admin.entity.Dept;
import com.psy.base.Finder;
import com.psy.base.Page;

import java.util.List;


public interface DeptServ {
    /**
     * 保存部门
     * @author G/2018年1月12日
     * @param dept
     * @return 0:成功，1：失败
     */
    int create(Dept dept);
    int update(Dept dept);
    int delete(List<String> ids);
    Page findPage(Finder f);
    /** 
     * 获取全部部门信息
     * @author G/2018/5/29 14:13
     */
    List findAll(String keyword);

    Dept findById(String id);

    List list();

    org.springframework.data.domain.Page<Dept> find(DeptFinder finder);
}
