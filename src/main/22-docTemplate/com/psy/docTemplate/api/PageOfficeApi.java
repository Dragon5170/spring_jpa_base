//package com.psy.docTemplate.api;
//
//import com.psy.base.BaseController;
//import com.psy.docTemplate.service.DocTemplateServ;
//import com.zhuozhengsoft.pageoffice.FileSaver;
//import com.zhuozhengsoft.pageoffice.OpenModeType;
//import com.zhuozhengsoft.pageoffice.PageOfficeCtrl;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.util.ResourceUtils;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.servlet.ModelAndView;
//
//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpServletResponse;
//import java.io.FileNotFoundException;
//import java.util.Map;
//
//@RestController
//@RequestMapping
//public class PageOfficeApi extends BaseController {
//
////    //获取doc目录的磁盘路径
//    private String dir = getDirPath() + "static/doc/";
//
//    @Autowired
//    ContractServ contractServ;
//    @Autowired
//    DocTemplateServ docTemplateServ;
//    @RequestMapping(value = "/pageOffice/contract")
//    public ModelAndView contract(Map params, Map<String, Object> map) {
////        Contract contract = contractServ.get(contractId);
////        if(CheckUtil.isEmpty(contract)){
////            return new ModelAndView("paggeOffice/Word1");
////        }
//
////        DocTemplate doctemp = docTemplateServ.getById(docTemplateId);
////        if(CheckUtil.isEmpty(doctemp)
////                || CheckUtil.isEmpty(doctemp.getDocArray())){
////            return new ModelAndView("paggeOffice/Word1");
////        }
//
////        JSONArray ja = JSON.parseArray(doctemp.getDocArray());
////        JSONObject jo = (JSONObject)ja.get(0);
//
//
//        PageOfficeCtrl poCtrl = new PageOfficeCtrl(getRequest());
//        poCtrl.setServerPage(getRequest().getContextPath() + "/poserver.zz");//设置服务页面
//        //添加自定义按钮
//        poCtrl.addCustomToolButton("保存", "Save", 1);
//        poCtrl.addCustomToolButton("打印设置", "PrintSet", 0);
//        poCtrl.addCustomToolButton("打印", "PrintFile", 6);
//        poCtrl.addCustomToolButton("全屏/还原", "IsFullScreen", 4);
//        poCtrl.addCustomToolButton("-", "", 0);
//        poCtrl.addCustomToolButton("关闭", "Close", 21);
//        //设置保存页面
//        poCtrl.setSaveFilePage("save");//设置处理文件保存的请求方法
//        //打开Word文档
//        poCtrl.webOpen("/doc/contract/dls.docx", OpenModeType.docNormalEdit, "张三");
////        poCtrl.webOpen(jo.getString("localPath"), OpenModeType.docNormalEdit, "张三");
//        map.put("pageoffice", poCtrl.getHtmlCode("PageOfficeCtrl1"));
//        return new ModelAndView("paggeOffice/Word1");
//    }
//
//
//    @RequestMapping("/pageOffice/save")
//    public void save(HttpServletRequest request, HttpServletResponse response) {
//        FileSaver fs = new FileSaver(request, response);
//        fs.saveToFile(dir + "contract/" + fs.getFileName());
//        fs.close();
//    }
//
//
//    public static String getDirPath ()  {
//        String path;
//        try {
//            path= ResourceUtils.getURL("classpath:").getPath();
//        } catch (FileNotFoundException e) {
//            e.printStackTrace();
//            throw new RuntimeException("没有找到项目根目录!");
//        }
//        return path;
//    }
//
//}