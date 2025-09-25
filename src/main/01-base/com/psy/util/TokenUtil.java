package com.psy.util;

/**
 * token 用户身份识别标识
 * 1、作为用户身份的凭证
 * 2、通过token获取用户的信息
 * @author G./2018/6/14 10:29
 */
public class TokenUtil {

    //token加密
    private final static String TOKEN_KEY="AA690306BE1F5C5B";
    /**
     * 1、一个token在登录服务器(生成token的服务器)上的失效时间由登录服务器控制
     *    登录服务器会根据token在服务器上的最后使用时间判断
     * 2、在未注册的服务器上使用，需要根据token内的时间戳判断是否失效
     *    一旦在服务器上使用，失效时间也将交由服务器控制
     * @author G/2018/6/14 16:03
     */

    //token失效分钟数,超过当前分钟数，token失效 小时天月
    private final static Integer TOKEN_EXPIRE=60*24;

    /**
     * 还原token为用户id
     * 1、判断token是否失效
     * 2、返回用户信息
     * @param token
     * @return
     */
    public static Long getMemberId(String token) {
        String tokeStr = AesUtil.getDeCode(token,TOKEN_KEY);
        if(CheckUtil.isEmpty(tokeStr) || tokeStr.split(",").length != 2){
            return 0l;
        }

        Long memberId=Long.parseLong(tokeStr.split(",")[0]);
        //获取token生成时间
        long time = Long.parseLong(tokeStr.split(",")[1]);
        //根据token内的时间戳判断是否失效
        if(isExpire(time)){
            return 0l;
        }
        return memberId;
    }

    public static String getMemberKey(String token) {
        String tokeStr = AesUtil.getDeCode(token,TOKEN_KEY);
        if(CheckUtil.isEmpty(tokeStr) || tokeStr.split(",").length != 2){
            return "EXPIRETOKEN";
        }

        Long memberId=Long.parseLong(tokeStr.split(",")[0]);
        //获取token生成时间
        long time = Long.parseLong(tokeStr.split(",")[1]);
        //根据token内的时间戳判断是否失效
        if(isExpire(time)){
            return "EXPIRETOKEN";
        }
        return "LOGON_"+memberId.hashCode();
    }

    //还原token为用户id
    public static Integer getUserId(String token) {
        String tokeStr = AesUtil.getDeCode(token,TOKEN_KEY);
        if(CheckUtil.isEmpty(tokeStr) || tokeStr.split(",").length != 2){
            return 0;
        }

        Integer userId=Integer.parseInt(tokeStr.split(",")[0]);
        //获取token生成时间
        long time = Long.parseLong(tokeStr.split(",")[1]);
        //根据token内的时间戳判断是否失效
        if(isExpire(time)){
            return 0;
        }
        return userId;
    }

    /**
     * 设置一个token
     * 1、token内包含用户的id
     * 2、id+时间戳(通过时间戳判断是否超时)
     * 3、用户的id加密处理
     *
     * @author G/2018/6/14 10:30
     * @param userId
     */
    public static String getToken(String userId) {
        return AesUtil.getEnCode(userId+","+ DateUtil.now().getTime(),TOKEN_KEY);
    }

    //判断token是否失效
    public static boolean isExpire(long time){
//        LogUtil.print("相差分钟数="+DateUtil.minutesBetween(DateUtil.now(),DateUtil.getDate(time)));
        return (DateUtil.minutesBetween(DateUtil.now(), DateUtil.getDate(time))>TOKEN_EXPIRE);
    }

    //判断token是否失效
    public static boolean isExpire(String token){
        if(getMemberId(token)<1){
            return true;
        }else{
            return false;
        }
    }

//    public static void main(String[] args){
//        Integer id = 1933;
//        String t = getToken(id);
//        LogUtil.print("t="+t);
//        id = getUserId(t);
//        LogUtil.print("id="+id);
//    }
}
