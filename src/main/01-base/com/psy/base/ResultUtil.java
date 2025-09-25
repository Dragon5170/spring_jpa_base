package com.psy.base;

import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

public class ResultUtil {

    public static FMap success(String ... msg) {
        return new HashFMap<>().p("code",200).p("msg",msg == null || msg.length<1 ? "操作成功" : msg);
    }
    public static FMap success(com.psy.base.Page page) {
        return new HashFMap<>().p("code",200).p("msg","操作成功").p("total",page.getTotalCount()).p("data",page.getItems());
    }
    public static FMap success(org.springframework.data.domain.Page page) {
        return new HashFMap<>().p("code",200).p("msg","操作成功").p("total",page.getTotalElements()).p("data",page.getContent());
    }

    public static FMap success(Object data) {
        if(data instanceof String){
            return new HashFMap<>().p("code",200).p("msg",data);
        }
        return new HashFMap<>().p("code",200).p("msg","操作成功").p("data",data);
    }

    public static FMap success(Number total, Collection collect) {
        return new HashFMap<>().p("code",200).p("msg","操作成功").p("total",total).p("data",collect);
    }

    public static FMap error(String... msg) {
        return new HashFMap<>().p("code",400).p("msg",msg == null || msg.length<1 ? "操作失败" : Arrays.asList(msg).stream().collect(Collectors.joining(",")));
    }

    public static FMap error(Integer code,String... msg) {
        return new HashFMap<>().p("code",code).p("msg",msg == null || msg.length<1 ? "操作失败" : Arrays.asList(msg).stream().collect(Collectors.joining(",")));
    }

    public static FMap error(BindingResult validator) {
        return new HashFMap<>().p("code",400).p("msg",validator.getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(",")));
    }

}
