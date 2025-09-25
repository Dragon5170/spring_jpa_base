//package com.psy;
//
//import com.psy.base.BaseBean;
//import com.psy.util.CheckUtil;
//import com.psy.util.DateUtil;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//import java.util.List;
//
///**
// * 设置系统定时任务
// */
//@Component
//public class SchedulingConfig extends BaseBean {
//
//    @Autowired
//    TaskAlarmServ taskAlarmServ;
//    @Autowired
//    IXTKZMXService ixtkzmxService;
//    @Autowired
//    IXTKZService ixtkzService;
//
//    protected List<XTKZMX> getXtkz(String s) {
//        XTKZ xt = new XTKZ();
//        xt.setKZDM(s);
//        List<XTKZ> xtkzs = ixtkzService.selectXTKZList(xt);
//
//        XTKZ xtkz = xtkzs.stream().findAny().orElse(null);
//        if (xtkz == null) {
//            return null;
//        }
//
//        XTKZMX xtkzmx = new XTKZMX();
//        xtkzmx.setXTKZID(xtkz.getID());
//        return ixtkzmxService.selectXTKZMXList(xtkzmx);
//    }
//
//    //每小时执行一次
////    @Scheduled(cron = "0 0 */1 * * ?")
//
//    //每5分钟执行一次
//    @Scheduled(cron = "0 */15 * * * ?")
//    public void autoRunAlarm() {
//
//        List<XTKZMX> list = getXtkz("TASK_ALARM_TIME");
//        String startTime = list.parallelStream().filter(mx -> mx.getKey().equals("START_TIME")).map(XTKZMX::getSZ).findFirst().orElse(null);
//        String endTime = list.parallelStream().filter(mx -> mx.getKey().equals("END_TIME")).map(XTKZMX::getSZ).findFirst().orElse(null);
//        if (!CheckUtil.isEmpty(startTime) && !CheckUtil.isEmpty(endTime)) {
//            startTime = DateUtil.date2Str(DateUtil.now()) + " " + startTime;
//            endTime = DateUtil.date2Str(DateUtil.now()) + " " + endTime;
//            if (DateUtil.str2DateTime(startTime).before(DateUtil.now()) && DateUtil.str2DateTime(endTime).after(DateUtil.now())) {
//                taskAlarmServ.autoRun();
//            }
//        } else {
//            //启动预警消息定时任务
//            taskAlarmServ.autoRun();
//        }
//    }
//
//
////
////    @Autowired
////    private ICategoryService categoryService;
////    @Scheduled(cron = "0 0 */4 * * ?")
////    public void autoRun4hours() {
//    //定时加载分类信息
////        categoryService.selectCategoryTreeData();
////    }
//
//
//
///*
//    //重新统计库中商品数量
//    @Autowired
//    WebBidPackageService webBidPackageService;
//
//    @Scheduled(fixedRate=1000*60*60*24)
//    public void autoRunWebCount(){
//
//        //重新抓取数据
//        webBidPackageService.grab(1,10,1);
//        //重新抓取数据
//        webBidPackageService.grab(1,10,2);
//
//        P("60分钟任务，统计总数");
//        webBidPackageService.autoCount();
//    }
// */
//}
