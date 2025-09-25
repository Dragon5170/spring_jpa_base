package com.psy.base;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

@Data
public class Result {
    Integer code;
    Number total;
    String msg;
    Object data;
    String map;

    public static Result success() {
        return new Result(200,"操作成功");
    }

    public static Result success(Object data) {
        if(data instanceof String){
            return new Result(200,(String)data);
        }
        return new Result(200,"操作成功",data);
    }

    public static Result success(Number total, Collection data) {
        return new Result(200,total,data);
    }

    public static Result error(String... msg) {
        return new Result(400, (msg == null || msg.length<1 ? "操作失败" : Arrays.asList(msg).stream().collect(Collectors.joining(","))));
    }

    Result(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    Result(Integer code,String msg,Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    Result(Integer code,Number total,Collection data) {
        this.code = code;
        this.total = total;
        this.data = data;
    }

    public Result p(String k, Object v)                                                                           {
        JSONObject jo = getMap();
        if(null == jo){
            jo = new JSONObject();
        }

        jo.put(k,v);

        this.map = jo.toJSONString();

        return this;
    }

    public Result put(String k, Object v) {
        return p(k,v);
    }

    public JSONObject getMap() {
        return JSON.parseObject(this.map);
    }

    public String toString() {
        return JSON.toJSONString(this);
    }

}
