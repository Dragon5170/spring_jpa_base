package com.psy.admin.api;

import com.psy.admin.dto.PostCheck;
import com.psy.admin.dto.PostFinder;
import com.psy.admin.entity.Post;
import com.psy.admin.service.PostServ;
import com.psy.base.BaseController;
import com.psy.base.ResultUtil;
import com.psy.util.CheckUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Map;

/**
 * @author G./2018/3/5 10:27
 */
@RestController
public class PostApi extends BaseController {
    @Autowired
     PostServ postServ;

    @RequestMapping("/admin/post/save")
    public Map savePost(@RequestBody Post post){
        PostCheck check = new PostCheck(post);
        if (check.hasErrors()) {
            return ResultUtil.error(check.getMsg());
        }

        if(CheckUtil.isEmpty(post.getId())) {
            postServ.create(post);
        }else {
            postServ.update(post);
        }
        //返回成功
        return ResultUtil.success();
    }

    @RequestMapping("/admin/post/delete")
    public Map deletePost(@RequestBody Post p){
        //校参
        if (CheckUtil.isEmpty(p.getId())){
            return ResultUtil.error("参数错误！");
        }
        //执行重置
        postServ.delete(Arrays.asList(p.getId()));
        //返回成功
        return ResultUtil.success();
    }

    @RequestMapping("/admin/post/get")
    public Map getPostJson(String id) {
        if(null == id) {
            return ResultUtil.error("参数错误！");
        }
        Post post = postServ.findById(id);
        if(CheckUtil.isEmpty(post)){
            return ResultUtil.error("参数错误！");
        }
        return ResultUtil.success(post);
    }

    @RequestMapping("/admin/post/find")
    public Map list(PostFinder f){
        Page<Post> page = postServ.find(f);
        return ResultUtil.success(page);
    }

    @RequestMapping("/admin/post/start")
    public Map start(String id) {
        if(CheckUtil.isEmpty(id)) {
            return ResultUtil.error("参数错误！");
        }
        int r=postServ.start(id);
        if(r>0){
            return ResultUtil.error();
        }
        return ResultUtil.success();
    }

    @RequestMapping("/admin/post/stop")
    public Map stop(String id) {
        if(CheckUtil.isEmpty(id)) {
            return ResultUtil.error("参数错误！");
        }
        int r=postServ.stop(id);
        if(r>0){
            return ResultUtil.error();
        }

        return ResultUtil.success();
    }

}
