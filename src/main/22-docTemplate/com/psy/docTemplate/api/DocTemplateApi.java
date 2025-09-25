package com.psy.docTemplate.api;

import com.psy.base.BaseController;
import com.psy.base.ResultUtil;
import com.psy.docTemplate.dto.DocCheck;
import com.psy.docTemplate.dto.DocFinder;
import com.psy.docTemplate.entity.DocTemplate;
import com.psy.docTemplate.service.DocTemplateServ;
import com.psy.util.CheckUtil;
import com.psy.util.DtoCheckUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class DocTemplateApi extends BaseController {
    @Autowired
    DocTemplateServ docTemplateServ;

    @RequestMapping("/sys/docTemplate/save")
    public Map save(@RequestBody DocTemplate docTemplate) {
        DtoCheckUtil check = new DocCheck(docTemplate);
        if (check.hasErrors()) {
            return ResultUtil.error(check.getMsg());
        }

        int r = docTemplateServ.save(docTemplate);
        if (r == 0) {
            return ResultUtil.success();
        }

        return ResultUtil.error();
    }

    @RequestMapping("/sys/docTemplate/find")
    public Map find(DocFinder finder) {

        Page<DocTemplate> page = docTemplateServ.find(finder);

        return ResultUtil.success(page.getTotalElements(), page.getContent());
    }

    @RequestMapping("/sys/docTemplate/params")
    public Map params() {
        return ResultUtil.success(docTemplateServ.findParam());
    }

    @RequestMapping("/sys/docTemplate/view")
    public Map view(String id) {
        if (CheckUtil.isEmpty(id)) {
            return ResultUtil.error();
        }
        return ResultUtil.success(docTemplateServ.getById(id));
    }

    @RequestMapping("/sys/docTemplate/delete")
    public Map delete(String ids) {
        if (CheckUtil.isEmpty(ids)) {
            return ResultUtil.error();
        }
        int i = docTemplateServ.deleteByIds(ids);
        if (i == 0)
            return ResultUtil.success();

        return ResultUtil.error();
    }

    @RequestMapping("/sys/docTemplate/code/get")
    public Map getByCode(String code) {
        if (CheckUtil.isEmpty(code)) {
            return ResultUtil.error();
        }

        List<DocTemplate> list = docTemplateServ.getByCode(code);

        return ResultUtil.success(list);
    }

    @RequestMapping("/sys/docTemplate/type/view")
    public Map viewByType(String type) {
        if (CheckUtil.isEmpty(type)) {
            return ResultUtil.error();
        }

        List<DocTemplate> list = docTemplateServ.getByType(type);

        return ResultUtil.success(list);
    }

    @RequestMapping("/sys/docTemplate/findByNo")
    public Map viewByNo(String no) {
        if (CheckUtil.isEmpty(no)) {
            return ResultUtil.error();
        }

        List<DocTemplate> list = docTemplateServ.getByNo(no);

        return ResultUtil.success(list);
    }


    @RequestMapping("/sys/docTemplate/stop")
    public Map stop(String id) {
        if (CheckUtil.isEmpty(id)) {
            return ResultUtil.error();
        }
        int i = docTemplateServ.stop(id);
        if (i == 0)
            return ResultUtil.success();

        return ResultUtil.error();
    }


    @RequestMapping("/sys/docTemplate/start")
    public Map start(String id) {
        if (CheckUtil.isEmpty(id)) {
            return ResultUtil.error();
        }
        int i = docTemplateServ.start(id);
        if (i == 0)
            return ResultUtil.success();

        return ResultUtil.error();
    }
}
