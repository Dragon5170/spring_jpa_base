package com.psy.sys.api;

import com.psy.base.BaseController;
import com.psy.base.Finder;
import com.psy.base.ResultUtil;
import com.psy.sys.dto.DictCheck;
import com.psy.sys.entity.Dict;
import com.psy.sys.service.DictServ;
import com.psy.sys.service.SubDictServ;
import com.psy.util.CheckUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public final class DictApi extends BaseController {

    @Autowired
    DictServ dictServ;

    @Autowired
    SubDictServ subDictServ;


    @RequestMapping("/sys/dict/save")
    public Map save(@RequestBody Dict dict) {
        DictCheck check = new DictCheck(dict);
        if (check.hasErrors()) {
            return ResultUtil.error(check.getMsg());
        }

        int r = dictServ.save(dict);
        if (r>0) {
            return ResultUtil.error();
        }


        return ResultUtil.success();
    }

    @RequestMapping("/sys/dict/get")
    public Map get(String id) {
        if (CheckUtil.isEmpty(id)) {
            return ResultUtil.error();
        }

        Dict byId = dictServ.findById(id);

        return ResultUtil.success(byId);
    }

    @RequestMapping("/sys/dict/code")
    public Map getByCode(String code) {
        if (CheckUtil.isEmpty(code)) {
            return ResultUtil.error();
        }

        Dict byId = dictServ.findByCode(code);

        return ResultUtil.success(byId);
    }

    @RequestMapping("/sys/dict/delete")
    public Map delete(@RequestBody Dict p) {
        if (CheckUtil.isEmpty(p.getId())) {
            return ResultUtil.error();
        }

        int r = dictServ.delete(p.getId());
        if (r > 0) {
            return ResultUtil.error();
        }

        return ResultUtil.success();
    }

   @RequestMapping("/sys/dict/find")
    public Map find(Finder finder) {
       Page<Dict> dicts = dictServ.find(finder);

       return ResultUtil.success(dicts);
    }



}
