package com.psy.docTemplate.dao;

import com.psy.base.IDao;
import com.psy.docTemplate.entity.DocTemplate;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface DocTemplateDao extends IDao<DocTemplate, String> {

    @Transactional
    @Modifying
    @Query("delete from DocTemplate t where t.id in ?1")
    void deleteByIds(List<String> asList);

    @Query("select t from DocTemplate t where t.status = 1 and t.code = ?1")
    List<DocTemplate> findByCode(String code);
    @Query("select t from DocTemplate t where t.status = 1 and t.type = ?1")
    List<DocTemplate> findByType(String type);

    @Query("select t from DocTemplate t where t.status = 1 and t.no = ?1")
    List<DocTemplate> findByNo(String no);
}
