package com.psy.admin.api;

import com.psy.admin.dto.AuthCheck;
import com.psy.admin.dto.AuthDto;
import com.psy.admin.entity.Auth;
import com.psy.admin.entity.User;
import com.psy.admin.service.AuthServ;
import com.psy.base.BaseController;
import com.psy.base.Finder;
import com.psy.base.ResultUtil;
import com.psy.util.CheckUtil;
import com.psy.util.RespTips;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;


@RestController
public final class AuthApi extends BaseController {

    @Autowired
    AuthServ authServ;

    /**
     * 保存资源
     *
     * @author G_2017年12月26日 下午3:37:02
     */
    @RequestMapping("/admin/auth/save")
    public Map save(@RequestBody Auth auth) {
        AuthCheck check = new AuthCheck(auth);
        if (check.hasErrors()) {
            return ResultUtil.error(check.getMsg());
        }

        if (auth.getId() != null) {
            authServ.update(auth);
        } else {
            authServ.create(auth);
        }
        return ResultUtil.success(auth.getJson());
    }

    /**
     * 删除资源
     *
     * @author G_2017年12月26日 下午3:39:00
     */
    @RequestMapping("/admin/auth/delete")
    public Map delete(@RequestBody Auth p) {
        if (CheckUtil.isEmpty(p.getId())) {
            return ResultUtil.error("参数错误！");
        }

        int r = authServ.deleteAuth(Arrays.asList(p.getId()));
        if (r == 0) {
            return ResultUtil.success();
        } else {
            return ResultUtil.error(RespTips.DATA_CANT_DELETE.tips);
        }

    }

    @RequestMapping("/admin/auth/get_parent")
    public Map findAuthParent(String id, String type) {
        List list = authServ.findAuthParentChecked(id, type);
        return ResultUtil.success(list);
    }

    @RequestMapping("/admin/auth/get")
    public Map getAuth(String id) {
        if (id == null) {
            return ResultUtil.error("参数错误！");
        }
        Map auth = authServ.findAuthById(id);
        return ResultUtil.success(auth);
    }

    @RequestMapping("/admin/auth/find")
    public Map list(Finder f) {
        return authServ.findAuthAllJson(f);
    }

    @RequestMapping("/admin/auth/find/tree")
    public Map list(String groupType) {
        if(CheckUtil.isEmpty(groupType)){
            groupType= Auth.GroupType.web.name();
        }
        User user = getUser();
        if("admin".equals(user.getUserName())){
            return ResultUtil.success(authServ.findMenuTree(groupType));
        }

        return ResultUtil.success(authServ.findMenuTree(groupType,user.getRoleIds()));
    }


    @RequestMapping("/admin/auth/start")
    public Map start(String id) {
        if(CheckUtil.isEmpty(id)) {
            return ResultUtil.error("参数错误！");
        }
        int r=authServ.start(id);
        if(r>0){
            return ResultUtil.error();
        }
        return ResultUtil.success();
    }

    @RequestMapping("/admin/auth/stop")
    public Map stop(String id) {
        if(CheckUtil.isEmpty(id)) {
            return ResultUtil.error("参数错误！");
        }
        int r=authServ.stop(id);
        if(r>0){
            return ResultUtil.error();
        }

        return ResultUtil.success();
    }
}
