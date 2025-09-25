//package com.psy;
//
//import com.psy.base.ResultUtil;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.shiro.authz.AuthorizationException;
//import org.springframework.web.bind.annotation.ExceptionHandler;
//import org.springframework.web.bind.annotation.RestControllerAdvice;
//
//import java.io.IOException;
//import java.util.Map;
//
///**
// * 全局异常捕获
// */
//@Slf4j
//@RestControllerAdvice
//public class GlobalExceptionHandler {
//
//    @ExceptionHandler(AuthorizationException.class)
//    public Map AuthorizationException(AuthorizationException ex) {
//        return ResultUtil.error("您没有数据的访问权限，请联系管理员!");
//    }
//
//    @ExceptionHandler(ValidException.class)
//    public Map ValidException(ValidException ex) {
//        return ResultUtil.error(ex.getMessage());
//    }
//
//    @ExceptionHandler(IOException.class)
//    public Map NullPointerException(IOException ex) {
//        log.error("系统IO异常：",ex);
//        return ResultUtil.error(500,"空指针异常，请联系管理员！");
//    }
//    @ExceptionHandler(NullPointerException.class)
//    public Map NullPointerException(NullPointerException ex) {
//        log.error("空指针异常：",ex);
//        return ResultUtil.error(500,"空指针异常，请联系管理员！");
//    }
//
//    @ExceptionHandler(Exception.class)
//    public Map Exception(Exception ex) {
//        log.error("系统异常：",ex);
//        return ResultUtil.error(500,"系统异常，请联系管理员！");
//    }
//
//}