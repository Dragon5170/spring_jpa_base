package com.psy.sys.service;

import com.psy.base.BaseSrvImpl;
import com.psy.base.StatusEnum;
import com.psy.sys.dao.SubDictDao;
import com.psy.sys.entity.SubDict;
import com.psy.util.CheckUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class SubDictServImpl extends BaseSrvImpl implements SubDictServ{

    @Autowired
    SubDictDao dao;

    @Override
    @Transactional
    public int save(SubDict subDict){
        SubDict old = dao.findIdByPidAndCode(subDict.getPid(), subDict.getCode());
        setBaseInfo(subDict,old);
        dao.save(subDict);
        return 0;
    }

    @Override
    @Transactional
    public int update(SubDict subDict){
        setBaseInfo(subDict,null);
        dao.save(subDict);
        return 0;
    }


    @Override
    @Transactional
    public int delete(String id){
        /*Optional<SubDict> opt = dao.findById(id);
        if(!opt.isPresent() || StatusEnum.已删除.status.equals(opt.get().getStatus())){
            return 1;
        }
        SubDict old = opt.get();
        setUpdateInfo(old);
        dao.save(old);*/

        dao.deleteById(id);
        return 0;
    }

    @Override
    public SubDict findById(String id){
        return dao.findById(id).orElse(null);
    }

    @Override
    public List<SubDict> findAll() {
        return dao.findAll();
    }

    @Override
    public List<SubDict> findByPid(String pid) {
        return dao.findByPid(pid);
    }
}
