package com.psy.base;

import com.psy.admin.entity.Dept;
import com.psy.admin.entity.User;
import com.psy.admin.service.UserServ;
import com.psy.admin.util.UserContextHolder;
import com.psy.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.io.Serializable;
import java.util.List;
import java.util.UUID;


public abstract class BaseSrvImpl<T extends BaseEntity, ID extends Serializable> implements BaseService<T, ID> {

    @PersistenceContext
    protected EntityManager em;

    protected Page<T> findPageByHql(final String hql, final int pageSize, final int startIndex) {
        Long totalCount = 0l;
        String query = hql;
        //select count(*) 时候不能fetch抓取
        query = "select COUNT(1) " + query.substring(query.indexOf("from")).replace("fetch", "");

        List<Long> rl = em.createQuery(query).getResultList();
        if (rl.size()>0) {
            totalCount = rl.parallelStream().reduce((a,b)->a+b).orElse(0l).longValue();
        }
        List<?> results = em.createQuery(hql).setFirstResult(startIndex).setMaxResults(pageSize).getResultList();
        return new Page(results, totalCount, pageSize, startIndex);
    }

    /**
     * 通过hql获取List<T>
     * @author G/2016-4-28 下午4:07:09
     * @param hql
     * @return
     */
    @SuppressWarnings("unchecked")
    public List<T> findListByHql(final String hql){
        try{
            return em.createQuery(hql).getResultList();
        }catch(Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    protected User getUser(){
        return UserContextHolder.get().getUser();
    }
    @Autowired
    UserServ userService;
    @Autowired
    OrganService organService;


    protected User getUserById(String userId) {
        return userService.findById(userId);
    }
/*
    protected List<User> getUserByRoleKeyAndDeptId(String roleKey, String deptId) {
        return organService.getByRoleAndDeptId(roleKey, deptId);
    }

    protected List<User> getUserByPostCodeAndDeptId(String postCode, String deptId) {
        return organService.getDeptLeader(postCode, deptId);
    }
*/

    //获取部门信息
    protected Dept getDeptById(String deptId) {
        return organService.getDeptById(deptId);
    }

    protected void rollback() {
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
    }

    /**
     * 基本操作
     * 实体对象必须继承自 BaseEntity
     *
     * @param n 新的实体对象
     * @param o 旧的实体对象
     */
    protected void setBaseInfo(T n, T o) {
        User user = getUser();
        //如果旧的对象为空
        if (null == o) {
            n.setId(getAutoId());
            n.setCreateBy(user.getId());
            n.setCreateName(user.getUserName());
            n.setCreateTime(DateUtil.now());
        } else {
            n.setId(o.getId());
            n.setCreateBy(o.getCreateBy());
            n.setCreateName(o.getCreateName());
            n.setCreateTime(o.getCreateTime());
        }

        n.setUpdateBy(user.getId());
        n.setUpdateName(user.getUserName());
        n.setUpdateTime(DateUtil.now());
    }

    protected void setUpdateInfo(T n) {
        User user = getUser();
        n.setUpdateBy(user.getId());
        n.setUpdateName(user.getUserName());
        n.setUpdateTime(DateUtil.now());
    }

/*

    @Autowired
    IDictDataService dictDataService;
    //字典键值转名称
    protected String getByDictByKey(String type, String key) {
        DictData dictData = new DictData();
        dictData.setDictType(type);
        return dictDataService.selectDictDataList(dictData).stream().filter(d -> d.getDictValue().equals(key)).map(DictData::getDictLabel).findAny().orElse("");
    }

    //字典名称转键值
    protected String getByDictByLabel(String type, String label) {
        DictData dictData = new DictData();
        dictData.setDictType(type);
        return dictDataService.selectDictDataList(dictData).stream().filter(d -> d.getDictLabel().equals(label)).map(DictData::getDictValue).findAny().orElse("");
    }

*/


    protected String getAutoId() {
        return UUID.randomUUID().toString().trim().replaceAll("-", "");
    }


}
