package com.psy.file.dao;

import com.psy.base.IDao;
import com.psy.file.entity.FileIndex;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import javax.transaction.Transactional;
import java.util.List;

public interface FileIndexDao extends IDao<FileIndex,String> {

    @Transactional
    @Modifying
    @Query(value = "delete from FileIndex where id in ?1")
    void deleteByIds(List<String> ids);

    @Query(value = "select f from FileIndex f where f.id in ?1")
    List<FileIndex> findByIds(List<String> ids);

    @Query(value = "select f.path from FileIndex f ")
    List<String> findAllPath();
}