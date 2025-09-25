package com.psy.util;

public class PasswordCheck extends DtoCheckUtil<String>{

    public PasswordCheck(String s) {
        super(s);
    }

//    static String errorMsg = "密码必须包含字母、数字及符号";
//    static String errorMsg = "密码必须包含字母及数字";
    static String errorMsg = "密码长度必须大于等于6位";

    @Override
    protected void check() {
        if (t.isEmpty()) {
            setErrors("密码不能为空");
            return;
        }


        //判断密码是否包含数字
        if (!t.matches(".*\\d+.*")) {
            setErrors(errorMsg);
            return;
        }

/*
        //判断密码是否包含小写字母
        if (!t.matches(".*[a-zA-Z]+.*")) {
            setErrors(errorMsg);
            return;
        }


        //判断密码必须包含特殊字符
        if (!t.matches(".*[~!@#$%^&*()_+|<>,.?/:;'\\[\\]{}\"]+.*")) {
            setErrors(errorMsg);
            return;
        }
*/

        //判断密码长度是否小于6位
        if (t.length()<6) {
            setErrors("密码长度必须大于等于6位");
            return;
        }

        if (t.length()>16) {
            setErrors("密码长度必须小于等于16位");
            return;
        }


    }


    public static void main(String[] args) {
        DtoCheckUtil check = new PasswordCheck("123111");
        if(check.hasErrors){
            System.out.println(check.getMsg());
        }
    }
}
