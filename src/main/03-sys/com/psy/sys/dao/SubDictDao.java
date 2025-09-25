package com.psy.sys.dao;

import com.psy.base.IDao;
import com.psy.sys.entity.SubDict;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SubDictDao extends IDao<SubDict,String> {

  /*  @Modifying
    @Transactional
    @Query("update AssetCard t set t.inventoryTIme =?1  where t.assetReg.id =?2")
    void setInventoryTIme(Date date, String id);
*/

    @Query("select t.id from SubDict t where t.pid = ?1")
    List<SubDict> findIdByPid(String pid);

    @Query("select t from SubDict t where t.pid = ?1 and t.code=?2")
    SubDict findIdByPidAndCode(String pid,String code);

    @Query("select t from SubDict t where t.pid = ?1 and t.status >-1")
    List<SubDict> findByPid(String pid);

}
