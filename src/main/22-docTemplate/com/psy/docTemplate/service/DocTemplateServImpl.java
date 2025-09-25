package com.psy.docTemplate.service;

import com.psy.base.BaseSrvImpl;
import com.psy.base.HashFMap;
import com.psy.base.UploadFile;
import com.psy.docTemplate.dao.DocTemplateDao;
import com.psy.docTemplate.dto.DocFinder;
import com.psy.docTemplate.entity.DocTemplate;
import com.psy.util.CheckUtil;
import com.psy.util.FileUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.Predicate;
import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DocTemplateServImpl extends BaseSrvImpl<DocTemplate, String> implements DocTemplateServ {
    @Autowired
    DocTemplateDao docTemplateDao;

    @Override
    @Transactional
    public int save(DocTemplate docTemplate) {
        DocTemplate old = null;
        if (!CheckUtil.isEmpty(docTemplate.getId())) {
            old = docTemplateDao.getOne(docTemplate.getId());
        }

        setBaseInfo(docTemplate, old);

        docTemplateDao.save(docTemplate);
        return 0;
    }

    @Override
    @Transactional
    public int deleteByIds(String ids) {
        docTemplateDao.deleteByIds(Arrays.asList(ids.split(",")));
        return 0;
    }

    @Override
    public Page<DocTemplate> find(DocFinder f) {
        Specification query = (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(criteriaBuilder.equal(root.get("status"), CheckUtil.isEmpty(f.getStatus()) ? DocTemplate.Status.启用.status : f.getStatus()));


            if (CheckUtil.isNotEmpty(f.getType())) {
                predicates.add(criteriaBuilder.equal(root.get("type"), f.getType()));
            }

            if (!CheckUtil.isEmpty(f.getName())) {
                predicates.add(criteriaBuilder.like(root.get("name"), "%" + f.getName() + "%"));

            }
            if (!CheckUtil.isEmpty(f.getCategory())) {
                predicates.add(criteriaBuilder.equal(root.get("category"), f.getCategory()));
            }
            if (!CheckUtil.isEmpty(f.getNo())) {
                predicates.add(criteriaBuilder.like(root.get("no"), "%" + f.getNo() + "%"));
            }

            return criteriaQuery.where(criteriaBuilder.and(predicates.toArray(new Predicate[0])))
                    .orderBy(criteriaBuilder.desc(root.get("updateTime")))
                    .getRestriction();
        };

        return docTemplateDao.findAll(query, PageRequest.of(f.getPageNo(), f.getPageSize()));

    }

    @Override
    public Map findParam() {
        return new HashFMap<>()
                .p("type", "DocTemplate.Type.getList()")
                .p("category", "DocTemplate.Category.getList()")
                .p("status", DocTemplate.Status.getList());
    }

    @Override
    public DocTemplate getById(String id) {
        return docTemplateDao.findById(id).orElse(null);
    }

    @Override
    public List<DocTemplate> getByCode(String code) {
        List<DocTemplate> list = docTemplateDao.findByCode(code);
        if(CheckUtil.isEmpty(list)){
            return null;
        }

        //过滤掉物理不存在的
        list.forEach(docTemplate -> {
            List<UploadFile> docList = docTemplate.getDocList();
            List<UploadFile> collect = docList
                    .stream()
                    .filter(f -> {
                        File file = FileUtil.getFileBySavePath(f.getLocalPath());
                        return (null != file) ? true : false;
                    })
                    .collect(Collectors.toList());
            docTemplate.setDocList(collect);
        });

        //返回模板文件不为空的
        return list.stream().filter(docTemplate -> !CheckUtil.isEmpty(docTemplate.getDocList())).collect(Collectors.toList());
    }

    @Override
    public List<DocTemplate> getByType(String type) {
        List<DocTemplate> list = docTemplateDao.findByType(type);
        if(CheckUtil.isEmpty(list)){
            return null;
        }

        //过滤掉物理不存在的
        list.forEach(docTemplate -> {
            List<UploadFile> docList = docTemplate.getDocList();
            List<UploadFile> collect = docList
                    .stream()
                    .filter(f -> {
                        File file = FileUtil.getFileBySavePath(f.getLocalPath());
                        return (null != file) ? true : false;
                    })
                    .collect(Collectors.toList());
            docTemplate.setDocList(collect);
        });

        //返回模板文件不为空的
        return list.stream().filter(docTemplate -> !CheckUtil.isEmpty(docTemplate.getDocList())).collect(Collectors.toList());
    }

    @Override
    public List<DocTemplate> getByNo(String no) {
        List<DocTemplate> list = docTemplateDao.findByNo(no);

        if(CheckUtil.isEmpty(list)){
            return null;
        }

        //过滤掉物理不存在的
        list.forEach(docTemplate -> {
            List<UploadFile> docList = docTemplate.getDocList();
            List<UploadFile> collect = docList
                    .stream()
                    .filter(f -> {
                        File file = FileUtil.getFileBySavePath(f.getLocalPath());
                        return (null != file) ? true : false;
                    })
                    .collect(Collectors.toList());
            docTemplate.setDocList(collect);
        });

        //返回模板文件不为空的
        return list.stream().filter(docTemplate -> !CheckUtil.isEmpty(docTemplate.getDocList())).collect(Collectors.toList());
    }

    @Override
    public int start(String id) {
        Optional<DocTemplate> opt = docTemplateDao.findById(id);
        if(!opt.isPresent()){
            return 1;
        }
        DocTemplate template = opt.get();
        template.setStatus(DocTemplate.Status.启用.status);
        docTemplateDao.save(template);
        return 0;
    }

    @Override
    public int stop(String id) {
        Optional<DocTemplate> opt = docTemplateDao.findById(id);
        if(!opt.isPresent()){
            return 1;
        }
        DocTemplate template = opt.get();
        template.setStatus(DocTemplate.Status.禁用.status);
        docTemplateDao.save(template);
        return 0;
    }


}
