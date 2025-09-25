package com.psy.sys.api;

import com.psy.base.BaseController;
import com.psy.base.ResultUtil;
import com.psy.sys.dto.SubDictCheck;
import com.psy.sys.entity.SubDict;
import com.psy.sys.service.DictServ;
import com.psy.sys.service.SubDictServ;
import com.psy.util.CheckUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public final class SubDictApi extends BaseController {

    @Autowired
    DictServ dictServ;
    @Autowired
    SubDictServ subDictServ;


    @RequestMapping("/sys/sub_dict/save")
    public Map save(@RequestBody SubDict subDict) {
        SubDictCheck check = new SubDictCheck(subDict);
        if (check.hasErrors()) {
            return ResultUtil.error(check.getMsg());
        }

        int r = subDictServ.save(subDict);
        if (r>0) {
            return ResultUtil.error();
        }

        return ResultUtil.success();
    }

    @RequestMapping("/sys/sub_dict/delete")
    public Map delete(@RequestBody SubDict p) {
        if (CheckUtil.isEmpty(p.getId())) {
            return ResultUtil.error();
        }

        int r = subDictServ.delete(p.getId());
        if (r > 0) {
            return ResultUtil.error();
        }

        return ResultUtil.success();
    }



}
