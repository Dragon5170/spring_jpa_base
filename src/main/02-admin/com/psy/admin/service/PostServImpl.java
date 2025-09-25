package com.psy.admin.service;

import com.psy.admin.dao.PostDao;
import com.psy.admin.dto.PostFinder;
import com.psy.admin.entity.Post;
import com.psy.admin.entity.Role;
import com.psy.base.BaseSrvImpl;
import com.psy.base.StatusEnum;
import com.psy.util.CheckUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PostServImpl extends BaseSrvImpl implements PostServ {

    @Autowired
    PostDao postDao;

    @Override
    public List<Post> findAll() {
        return postDao.findAll();
    }

    @Override
    @Transactional
    public int create(final Post post) {

        setBaseInfo(post,null);

        post.setStatus(1);
        postDao.save(post);

        return 0;
    }

    @Override
    @Transactional
    public int update(final Post post) {

        Optional<Post> opt = postDao.findById(post.getId());
        if(!opt.isPresent()){
            return 1;
        }

        Post oldPost = opt.get();

        setBaseInfo(post,oldPost);
        post.setStatus(oldPost.getStatus());

        postDao.save(post);

        return 0;
    }

    @Override
    @Transactional
    public int delete(final List<String> ids) {
        if(CheckUtil.isEmpty(ids)){
            return 1;
        }

        List<Post> list = postDao.findByIds(ids);
        list.forEach(u->{
            u.setStatus(StatusEnum.已删除.status);
            setUpdateInfo(u);
            postDao.save(u);
        });
        return 0;


        /*try {
            postDao.deleteByIds(ids);
            return 0;
        } catch (Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return 1;
        }*/
    }

    @Override
    public Post findById(String postId) {
        return postDao.findById(postId).orElse(null);
    }

    @Override
    public org.springframework.data.domain.Page<Post> find(PostFinder finder) {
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

        return postDao.findAll(query, PageRequest.of(finder.getPageNo(), finder.getPageSize()));
    }



    @Override
    public int start(String id) {
        Optional<Post> opt = postDao.findById(id);
        if (!opt.isPresent()) {
            return 1;
        }

        Post post = opt.get();
        post.setStatus(StatusEnum.正常.status);

        setUpdateInfo(post);

        postDao.save(post);
        return 0;
    }

    @Override
    public int stop(String id) {
        Optional<Post> opt = postDao.findById(id);
        if (!opt.isPresent()) {
            return 1;
        }

        Post post = opt.get();
        post.setStatus(StatusEnum.停用.status);
        setUpdateInfo(post);

        postDao.save(post);
        return 0;
    }



}
