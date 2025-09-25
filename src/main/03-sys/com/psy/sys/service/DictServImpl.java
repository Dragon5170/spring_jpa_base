package com.psy.sys.service;

import com.psy.base.BaseSrvImpl;
import com.psy.base.Finder;
import com.psy.base.StatusEnum;
import com.psy.sys.dao.DictDao;
import com.psy.sys.entity.Dict;
import com.psy.sys.entity.SubDict;
import com.psy.util.CheckUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Predicate;
import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DictServImpl extends BaseSrvImpl implements DictServ {

    @Autowired
    SubDictServ subDictServ;
    @Autowired
    DictDao dao;

    @Override
    @Transactional
    public int save(Dict dict) {
        Dict old = null;
        if (!CheckUtil.isEmpty(dict.getId())) {
            Optional<Dict> opt = dao.findById(dict.getId());
            if (opt.isPresent()) {
                old = opt.get();
            }
        }else if (!CheckUtil.isEmpty(dict.getCode())) {
            Optional<Dict> opt = dao.findByCode(dict.getCode());
            if (opt.isPresent()) {
                old = opt.get();
            }
        }

        setBaseInfo(dict, old);
        dao.save(dict);
        return 0;
    }


    @Override
    @Transactional
    public int delete(String id) {
        Optional<Dict> opt = dao.findById(id);
        if (!opt.isPresent()) {
            return 1;
        }
        Dict old = opt.get();

        setUpdateInfo(old);

        old.setStatus(StatusEnum.已删除.status);
        dao.save(old);

        return 0;
    }

    @Override
    public Dict findById(String id) {
        Dict dict = dao.findById(id).orElse(null);
        if(CheckUtil.isEmpty(dict) || StatusEnum.已删除.status.equals(dict.getStatus())){
            return null;
        }

        List<SubDict> list = subDictServ.findByPid(dict.getId());
        dict.setSubDictSet(list);

        return dict;

    }

    @Override
    public List<Dict> findAll() {
        return dao.findAll();
    }

    @Override
    public org.springframework.data.domain.Page<Dict> find(Finder finder) {
        Specification query = (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(criteriaBuilder.isNotNull(root.get("id")));
            //状态集合
            if (!CheckUtil.isEmpty(finder.getStatusList())) {
                CriteriaBuilder.In status = criteriaBuilder.in(root.get("status"));
                finder.getStatusList().forEach(s -> status.value(s));
                predicates.add(status);
            }

            return criteriaQuery
                    .where(predicates.isEmpty() ? null : criteriaBuilder.and(predicates.toArray(new Predicate[0])))
                    .orderBy(criteriaBuilder.desc(root.get("updateTime")))
                    .getRestriction();
        };

        return dao.findAll(query, PageRequest.of(finder.getPageNo(), finder.getPageSize()));
    }

    @Override
    public Dict findByCode(String code) {
        Optional<Dict> opt = dao.findByCode(code);
        if(!opt.isPresent()){
            return null;
        }
        Dict dict = opt.get();
        List<SubDict> list = subDictServ.findByPid(dict.getId());
        dict.setSubDictSet(list);

        return dict;
    }
}
