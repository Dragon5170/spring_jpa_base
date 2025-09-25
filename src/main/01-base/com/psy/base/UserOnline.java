package com.psy.base;

import com.psy.admin.api.UserDetails;
import com.psy.admin.entity.User;
import com.psy.util.CheckUtil;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class UserOnline {
    /**
     * 登录用户向量(本地服务器有效)
     * 此方案会在服务器的多个实例上，不能保证一致性。
     * 优化方案应将登录信息放置在缓存服务器上。
     * @author G/2018/6/14 15:49
     */

     static ConcurrentHashMap<String, UserDetails> userMap=new ConcurrentHashMap<>();
    //保存对象
     boolean saveUserDetail(String token,UserDetails userDetails){
        //保存到缓存
        try{
            userMap.put("USER"+ token,userDetails);
            return true;
        }catch (Exception e){
            return false;
        }
    }

    //获取对象
     UserDetails getUserDetail(String token){
        //从缓存中获取
        UserDetails md= userMap.get("USER"+token);
        //如果为空下线
        if(CheckUtil.isEmpty(md)){
            return null;
        }
        return md;
    }

    //删除对象
     void removeUserDetail(String token){
        userMap.remove("USER"+token);
    }




    //登录注册
    public void login(String token,UserDetails ud) {
        //保存到缓存
        saveUserDetail(token,ud);
    }

    //判断token是否已经登录
    public final boolean isLogin(String token){
        if(null == getCurrentUser(token)){
            return false;
        }
        return true;
    }

    /**
     * 注销当前用户
     * @author G/2018年1月6日
     * @param token
     */
    public void logout(String token){
        //清空登录用户向量
        removeUserDetail(token);
    }

    /**
     * 获取当前登录用户
     * 如果logedUsers登录向量没有找到，则根据token重新加载用户信息
     * @author G/2018/6/8 17:40
     * @param token 根据令牌获取登录用户
     */
    public final UserDetails getCurrentUser(String token) {
        return getUserDetail(token);
    }

    /**
     * 获取当前用户信息
     * @author G/2018/6/8 17:41
     * @param token
     */
    public final User getUser(String token) {
        UserDetails md = getCurrentUser(token);
        if(null == md){
            return null;
        }
        return md.getUser();
    }

}
