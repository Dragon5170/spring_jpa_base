package com.psy.admin.api;

import com.psy.admin.dto.DeptCheck;
import com.psy.admin.dto.DeptFinder;
import com.psy.admin.entity.Dept;
import com.psy.admin.service.DeptServ;
import com.psy.admin.util.DeptUtil;
import com.psy.base.BaseController;
import com.psy.base.ResultUtil;
import com.psy.util.CheckUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @author G./2018/3/5 10:27
 */
@RestController
public class DeptApi extends BaseController {
    @Autowired
     DeptServ deptServ;

    @RequestMapping("/admin/dept/save")
    public Map saveDept(@RequestBody Dept dept){
        DeptCheck check = new DeptCheck(dept);
        if (check.hasErrors()) {
            return ResultUtil.error(check.getMsg());
        }

        if(CheckUtil.isEmpty(dept.getId())) {
            deptServ.create(dept);
        }else {
            deptServ.update(dept);
        }
        //返回成功
        return ResultUtil.success();
    }

    @RequestMapping("/admin/dept/delete")
    public Map deleteDept(@RequestBody Dept p){
        //校参
        if (CheckUtil.isEmpty(p.getId())){
            return ResultUtil.error("参数错误！");
        }
        //执行重置
        deptServ.delete(Arrays.asList(p.getId()));
        //返回成功
        return ResultUtil.success();
    }

    @RequestMapping("/admin/dept/get")
    public Map getDeptJson(String id) {
        if(null == id) {
            return ResultUtil.error("参数错误！");
        }
        Dept dept = deptServ.findById(id);
        if(CheckUtil.isEmpty(dept)){

            return ResultUtil.error("参数错误！");
        }
        return ResultUtil.success(dept.getJson());
    }

    @RequestMapping("/admin/dept/find")
    public Map list(DeptFinder f){
        Page<Dept> page = deptServ.find(f);
        return ResultUtil.success(page);
    }

    @RequestMapping("/admin/dept/find/tree")
    public Map findTree(DeptFinder f){
        Page<Dept> page = deptServ.find(f);
        List<Dept> treeList = DeptUtil.getTreeList(page.getContent());
        return ResultUtil.success(page.getTotalElements(),treeList);
    }


    @RequestMapping("/admin/dept/list_all")
    public Map findAll(String keyword){
        List list = deptServ.findAll(keyword);
        return ResultUtil.success(list);
    }
}
