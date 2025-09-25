package com.psy.docTemplate.service;

import com.psy.docTemplate.dto.DocFinder;
import com.psy.docTemplate.entity.DocTemplate;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

public interface DocTemplateServ {
    //保存模板文件
    int save(DocTemplate doc);
    //根据id集合删除
    int deleteByIds(String ids);
    //查询模板
    Page<DocTemplate> find(DocFinder find);
    //获取相关参数
    Map findParam();
    //根据id获取模板文件
    DocTemplate getById(String id);

    List<DocTemplate> getByCode(String code);

    //根据类型获取模板文件
    List<DocTemplate> getByType(String type);

    List<DocTemplate> getByNo(String no);

    int start(String id);


    int stop(String id);
}
