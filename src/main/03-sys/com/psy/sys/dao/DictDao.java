package com.psy.sys.dao;

import com.psy.base.IDao;
import com.psy.sys.entity.Dict;

import java.util.Optional;

public interface DictDao extends IDao<Dict,String> {
    Optional<Dict> findByCode(String code);
}
