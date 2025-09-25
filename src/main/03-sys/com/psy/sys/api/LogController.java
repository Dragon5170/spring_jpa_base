package com.psy.sys.api;

import com.psy.base.*;
import com.psy.util.LogUtil;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class LogController extends BaseController {

    @RequestMapping("/log/sys")
    public void sysLog(String date){
        sendHtml(LogUtil.readSysErrorLog(LogUtil.getFilePath(),date));
    }

    @RequestMapping(value="/log/info")
    public Map test(){
        Map jo = new HashFMap();
        jo.put("file-path",LogUtil.getFilePath());
        jo.put("local-path",LogUtil.getLocalPath());
        //返回结果
        return ResultUtil.success(jo);
    }
}
