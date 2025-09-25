package com.psy.sys.service;

import com.psy.sys.entity.SubDict;

import java.util.List;

public interface SubDictServ {
    
    int save(SubDict dict);

    int update(SubDict dict);

    int delete(String id);

    SubDict findById(String id);
    List<SubDict> findAll();

    List<SubDict> findByPid(String id);
}
