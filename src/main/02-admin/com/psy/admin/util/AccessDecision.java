/**
 *
 */
package com.psy.admin.util;

import com.psy.admin.entity.Auth;
import com.psy.util.CheckUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class AccessDecision {
    //所有资源向量
     static List<Auth> allAuthList;

    /**
     * 获取最大的访问权限及重要度
     * 此链接应该匹配到的最大长度
     *
     * @param path
     * @return l匹配长度, v是重要度
     * @author G/2017年4月26日 下午4:30:35
     */
    public static Map getMatchLength(String path) {
        Map r = new HashMap();
        Integer l = 0, v = 0;
        for (Auth rs : allAuthList) {
            //如果包含*
            if (!CheckUtil.isEmpty(rs.getValue())
                    && rs.getValue().indexOf("*") > 0) {
                //把多个*变成一个*
                rs.setValue(rs.getValue().replaceAll("\\*+", "*"));

//			}else{
//				if(rs.getValue().indexOf("@")<0){
//					//如果不包含*也不包含@的则资源尾部添加一个@，为了保证不带*的匹配为0;
//					rs.setValue(rs.getValue()+"@");
//				}
            }
            Pattern p = Pattern.compile(rs.getValue());
            Matcher m = p.matcher(path + "@");
            if (m.find() && m.end() > l) {
                //如果匹配成功，并且当前匹配到的长度比其他都大
                l = m.end();
                v = rs.getSort();
            }
        }
        r.put("l", l);
        r.put("v", v);
        return r;
    }

    /**
     * 添加所有访问资源到
     *
     * @param allAuthList
     * @author G/2017年4月24日 下午4:19:24
     */
    public static void setAllAuthList(List<Auth> allAuthList) {
        if (!CheckUtil.isEmpty(AccessDecision.allAuthList)) {
            AccessDecision.allAuthList.clear();
        }
        AccessDecision.allAuthList = allAuthList;
    }

}
