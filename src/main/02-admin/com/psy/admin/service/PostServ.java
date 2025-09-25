package com.psy.admin.service;

import com.psy.admin.dto.PostFinder;
import com.psy.admin.entity.Post;

import java.util.List;

/**
 * 关于岗位的操作
 */
public interface PostServ {

    int create(final Post post);

    int update(final Post post);

    /**
     * @param ids
     * @postor G/2017年7月20日 下午5:05:42
     */
    int delete(List<String> ids);

    /**
     * 获取一个岗位
     *
     * @param postId
     * @return
     * @postor G_2017年12月26日 下午1:50:47
     */
    Post findById(String postId);

    /**
     * 获取所有操作岗位
     *
     * @param
     * @postor G/2018/5/19 15:17
     */
    List<Post> findAll();


    org.springframework.data.domain.Page<Post> find(PostFinder finder);

    int start(String id);

    int stop(String id);
}
