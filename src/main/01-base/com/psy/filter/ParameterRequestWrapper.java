package com.psy.filter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringEscapeUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class ParameterRequestWrapper extends HttpServletRequestWrapper {

    private Map<String, String[]> params = new HashMap<>();

    public ParameterRequestWrapper(HttpServletRequest request) {
        // 将request交给父类，以便于调用对应方法的时候，将其输出，其实父亲类的实现方式和第一种new的方式类似
        super(request);
        //将参数表，赋予给当前的Map以便于持有request中的参数
        Map<String, String[]> requestMap = request.getParameterMap();
        this.params.putAll(requestMap);
        this.modifyParameterValues();
    }

    @Override
    public String[] getParameterValues(String name) {
        String[] parameterValues = super.getParameterValues(name);
        if (parameterValues == null) {
            return null;
        }
        for (int i = 0; i < parameterValues.length; i++) {
            String value = parameterValues[i];
            parameterValues[i] = clean(value);
        }
        return parameterValues;
    }

    @Override
    public String getParameter(String name) {
        String value = super.getParameter(name);
        if (!StringUtils.isEmpty(value)) {
            value = clean(value);
        }
        return value;
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {
        /** 非json类型，直接返回 */
        if (!super.getHeader(HttpHeaders.CONTENT_TYPE).equalsIgnoreCase(MediaType.APPLICATION_JSON_VALUE)) {
            return super.getInputStream();
        }

        //为空，直接返回
        String json = IOUtils.toString(super.getInputStream(), StandardCharsets.UTF_8);
        if (StringUtils.isEmpty(json)) {
            return super.getInputStream();
        }

        System.out.println("过滤前的json：" + json);
        Map<String, Object> map = jsonStringToMap(json);
        System.out.println("过滤后的json：" + JSON.toJSONString(map));

        //重新生成 ByteArrayInputStream
        ByteArrayInputStream bis = new ByteArrayInputStream(JSON.toJSONString(map).getBytes(StandardCharsets.UTF_8));

        //返回重建的servletInputStream
        return new ServletInputStream() {
            @Override
            public boolean isFinished() {
                return true;
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setReadListener(ReadListener readListener) {
            }

            @Override
            public int read() {
                return bis.read();
            }
        };

    }

    /**
     * @Title: modifyParameterValues
     * @Description: 将parameter的值去除空格后重写回去
     * @DateTime 2020-7-23 10:31:12
     */
    public void modifyParameterValues() {
        Set<String> set = params.keySet();
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            String key = it.next();
            String[] values = params.get(key);
            values[0] = values[0].trim();
            params.put(key, values);
        }
    }

    Map<String, Object> jsonStringToMap(String jsonString) {
        Map<String, Object> map = new HashMap<>();
        JSONObject jsonObject = JSONObject.parseObject(jsonString);
        for (Object k : jsonObject.keySet()) {
            Object o = jsonObject.get(k);
            if (o instanceof JSONArray) {
                List<Object> list = new ArrayList<>();
                Iterator<Object> it = ((JSONArray) o).iterator();
                while (it.hasNext()) {
                    Object obj = it.next();
                    //G_20220415修复
                    if(obj instanceof JSONObject){
                        list.add(jsonStringToMap(obj.toString()));
                    }else{
                        list.add(obj);
                    }
                }
                map.put(k.toString(), list);
            } else if (o instanceof JSONObject) {
                // 如果内层是json对象的话，继续解析
                map.put(k.toString(), jsonStringToMap(o.toString()));
            } else {
                if (o instanceof String) {
                    map.put(k.toString(), clean(o.toString()));
                } else {
                    map.put(k.toString(), o);
                }
            }
        }
        return map;
    }


    String clean(String val){
        return cleanXss(val);
    }

    //Xss过滤器
    String cleanXss(String val){
        return StringEscapeUtils.escapeHtml4(val.trim());
    }

    final static String regex = "and|or|not|use|insert|delete|update|select|count|group|union|create|drop|truncate|alter|grant|execute|exec|xp_cmdshell|call|declare|source|sql";
    String escapeSql(String param){
        //(?i)不区分⼤⼩写替换
        return param.replaceAll("(?i)"+regex, "");
    }


    public static void main(String[] args) {
//        String a1 = "₍ᐢ..ᐢ₎- ̗̀(๑ᵔ⌔ᵔ๑)˙Ⱉ˙ฅ工商'银行'河®南省分行¶©®£¤";
        String a1 = "设备 > 信息化设备 > 计算机 > 服务器";
        String s1 = StringEscapeUtils.escapeHtml4(a1);
        System.out.println(s1);
//        String a = "设备&gt;信息化设备&gt;计算机&gt;服务器";
        String a = "设备&amp;gt;车辆&amp;gt;载货汽车".replaceAll("amp;","");
        String s = StringEscapeUtils.unescapeHtml4(a);
        System.out.println(s);
    }
}
