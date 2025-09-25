package com.psy.admin.service;

import com.psy.admin.dao.DeptDao;
import com.psy.admin.dao.UserDao;
import com.psy.admin.dto.DeptFinder;
import com.psy.admin.entity.Dept;
import com.psy.admin.entity.User;
import com.psy.base.BaseSrvImpl;
import com.psy.base.Finder;
import com.psy.base.Page;
import com.psy.base.StatusEnum;
import com.psy.util.CheckUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Predicate;
import java.util.*;
import java.util.stream.Collectors;

@Service("deptServ")
public class DeptServImpl extends BaseSrvImpl<Dept,String> implements DeptServ {

    @Autowired
    DeptDao deptDao;

    @Autowired
    UserDao userDao;

    /**
     * 关于部门的操作
     */
    @Override
    @Transactional
    public int create(Dept dept) {

        Optional<User> opt = userDao.findById(dept.getManagerId());
        if (!opt.isPresent()) {
            return 2;
        }

        User manager = opt.get();

        //新对象状态
        dept.setStatus(StatusEnum.正常.status);
        dept.setManager(manager);

        setBaseInfo(dept,null);

        deptDao.save(dept);
        return 0;
    }

    @Override
    @Transactional
    public int update(Dept dept) {
        Dept oldDept = deptDao.findById(dept.getId()).orElse(null);
        if (CheckUtil.isEmpty(oldDept)) {
            return 1;
        }


        setBaseInfo(dept,oldDept);

        //保持下级用户
        dept.setUsers(oldDept.getUsers());

        //部门负责人
        User manager = userDao.getOne(dept.getManagerId());
        if (manager == null) {
            return 2;
        }
        dept.setManager(manager);
        dept.setStatus(oldDept.getStatus());

        deptDao.save(dept);

        return 0;
    }

    @Override
    @Transactional
    public int delete(List<String> ids) {
        if(CheckUtil.isEmpty(ids)){
            return 1;
        }

        List<Dept> list = deptDao.findByIds(ids);
        list.forEach(u->{
            u.setStatus(StatusEnum.已删除.status);
            setUpdateInfo(u);
            deptDao.save(u);
        });
        return 0;

        /*try {
            //物理删除
            deptDao.deleteByIds(ids);
        } catch (Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return 1;
        }
        return 0;*/
    }

    @Override
    public Dept findById(String id) {
        return deptDao.findById(id).orElse(null);
    }

    @Override
    public Page findPage(Finder f) {
        Page page = findAll(f);
        return page;
    }

    @Override
    public List findAll(String keyword) {
        List<Dept> list = deptDao.findAll();
        if(CheckUtil.isEmpty(list)){
            return list;
        }
        if(CheckUtil.isEmpty(keyword)) {
            return list.parallelStream().map(Dept::getJson).collect(Collectors.toList());
        }


        return list.parallelStream()
                .filter(dept->dept.getName().indexOf(keyword) > -1 || dept.getMemo().indexOf(keyword.toLowerCase()) > -1)
                .map(Dept::getJson).collect(Collectors.toList());

        /*for (Dept dept : depts) {
            if (dept.getName().indexOf(keyword) > -1
                    || dept.getMemo().indexOf(keyword.toLowerCase()) > -1
                    || PinYinUtil.getFirstSpell(dept.getMemo()).indexOf(keyword.toLowerCase()) > -1
                    || PinYinUtil.getFirstSpell(dept.getName()).indexOf(keyword.toLowerCase()) > -1
            ) {
                ja.add(dept.getJson());
            }
        }
        return ja;
        */
    }

    @Override
    public List list() {
        List<Dept> list = deptDao.findAll();
        return list;
    }

    Page findAll(Finder f) {
        String hql = " select dpt from Dept dpt left join dpt.manager m where 1=1 ";
        if (!CheckUtil.isEmpty(f.getKeyword())) {
            hql += " and (locate('" + f.getKeyword() + "',dpt.name)>0 "
                    + " or locate('" + f.getKeyword() + "',dpt.memo)>0 "
                    + " or locate('" + f.getKeyword() + "',dpt.phone)>0 "
                    + " or locate('" + f.getKeyword() + "',m.nickName)>0 "
                    + " or locate('" + f.getKeyword() + "',m.userName)>0) ";

        }

        hql += " order by dpt.updateTime desc";
        return findPageByHql(hql, f.getPageSize(), f.getStartIndex());
    }


    @Override
    public org.springframework.data.domain.Page<Dept> find(DeptFinder finder) {
        Specification query = (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(criteriaBuilder.isNotNull(root.get("id")));
            //状态集合
            if (!CheckUtil.isEmpty(finder.getStatusList())) {
                CriteriaBuilder.In status = criteriaBuilder.in(root.get("status"));
                finder.getStatusList().forEach(s -> status.value(s));
                predicates.add(status);
            }



//            predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("status"), Company.StatusEnum.闲置.status));

            //入库时段
/*
            if (!CheckUtil.isEmpty(finder.getStartTime()) && !CheckUtil.isEmpty(finder.getEndTime())) {
                predicates.add(criteriaBuilder.between(root.get("assetReg").get("arrivalDate"), DateUtil.str2Date(finder.getStartTime()), DateUtil.str2DateTime(finder.getEndTime())));
            }
*/


           /*

            //资产编号集合
            if (!CheckUtil.isEmpty(finder.getCategoryNos())) {
                Predicate[] ps = new Predicate[finder.getCategoryNos().size()];
                for (int i = 0; i < finder.getCategoryNos().size(); i++) {
                    ps[i] = criteriaBuilder.like(root.get("assetReg").get("assetCategoryNo"), finder.getCategoryNos().get(i) + "%");
                }

                predicates.add(criteriaBuilder.or(ps));
            }

            //领用单位集合
            if (!CheckUtil.isEmpty(finder.getDeptIds())) {
                CriteriaBuilder.In deptIds = criteriaBuilder.in(root.get("assetReg").get("deptId"));
                finder.getDeptIds().forEach(s -> deptIds.value(s));
                predicates.add(deptIds);
            }

            //排除资产id集合
            if (!CheckUtil.isEmpty(finder.getExCompanyIds())) {
                CriteriaBuilder.In ids = criteriaBuilder.in(root.get("id"));
                finder.getExCompanyIds().forEach(s -> ids.value(s));
                predicates.add(criteriaBuilder.not(ids));
            }
*/
            return criteriaQuery
                    .where(predicates.isEmpty() ? null : criteriaBuilder.and(predicates.toArray(new Predicate[0])))
                    .orderBy(criteriaBuilder.desc(root.get("updateTime")))
                    .getRestriction();
        };

        return deptDao.findAll(query, PageRequest.of(finder.getPageNo(), finder.getPageSize()));
    }


}
