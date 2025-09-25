package com.psy.util;

import java.util.StringJoiner;

/**
 * @Author G.
 * 基本校验工具
 */
public abstract class DtoCheckUtil<T> {
    protected T t;
    boolean hasErrors = false;
    String msg = "";
    StringJoiner messages = new StringJoiner(" ");

    //构造函数
    public DtoCheckUtil(T t) {
        this.t = t;
        check();
    }

    //校验结果
    public boolean hasErrors() {
        return this.hasErrors;
    }

    public void setErrors(String msg) {
        this.hasErrors = true;
        this.msg = msg;
    }

    public void addErrors(String msg) {
        this.hasErrors = true;
        this.messages.add(msg);
    }

    //返回参数校验结果
    public String getMsg() {
        return !isEmpty(this.msg) ? this.msg : this.messages.length() > 1 ? this.messages.toString() : "";
    }

    /**
     * 校验收款业务单参数
     */
    protected abstract void check();

    /**
     * 是否为空
     *
     * @param param
     * @return
     */
    protected boolean isEmpty(Object param) {
        return CheckUtil.isEmpty(param);
    }

    /**
     * 校验参数长度是否正确
     * @param param
     * @param min
     * @param max
     * @return
     */
    protected boolean isCorrect(String param, int min, int max) {
        return CheckUtil.isCorrect(param,min,max);
    }


}