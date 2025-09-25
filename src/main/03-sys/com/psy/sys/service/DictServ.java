package com.psy.sys.service;

import com.psy.base.Finder;
import com.psy.sys.entity.Dict;

import java.util.List;

public interface DictServ {

    int save(Dict dict);

    int delete(String id);

    Dict findById(String id);
    List<Dict> findAll();


    org.springframework.data.domain.Page<Dict> find(Finder finder);

    Dict findByCode(String code);
}
