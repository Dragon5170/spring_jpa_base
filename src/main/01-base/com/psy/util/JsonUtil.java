package com.psy.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.*;

public class JsonUtil {
	/**
	 * 遍历json树
	 * @author G/2018年1月15日
	 * @param jo
	 * @param id
	 * @return
	 */
	public static JSONObject findById(JSONObject jo, String id) {
		JSONObject resultJo = new JSONObject();
		if(null != jo.get("id") && id.equals(jo.getString("id"))){
        	resultJo = jo;
        }else if(null != jo.get("children") && !jo.getJSONArray("children").isEmpty()){
        	resultJo = findById(jo.getJSONArray("children"),id);
        }
		return resultJo;
	}
	
	/**
	 * 遍历jsonArray树
	 * @author G/2018年1月15日
	 * @param ja
	 * @param id
	 * @return
	 */
	public static JSONObject findById(JSONArray ja, String id) {
		JSONObject resultJo = new JSONObject();
		for(int i = 0; i < ja.size(); i++) {
			resultJo = findById(ja.getJSONObject(i),id);
			if(resultJo.isEmpty()){
				continue;
			}else {
				break;
			}
	    }
		return resultJo;
	}
	
	/**
	 * json对象加上check
	 * @author G/2018年1月16日
	 * @param jo  json对象
	 * @param ids id集合
	 * @return
	 */
	public static JSONObject addChecked(JSONObject jo,String ids) {
		if(null != jo.get("id")&& FuncUtil.CountSubStr(jo.getString("id"),ids)>0){
        	jo.put("checked",true);
        }else{
			jo.put("checked",false);
		}
		
		if(null != jo.get("children") && !jo.getJSONArray("children").isEmpty()){
        	jo.put("children",addChecked(jo.getJSONArray("children"),ids));
        }
		return jo;
	}
	
	/**
	 * json 数组加上 checked
	 * @author G/2018年1月16日
	 * @param ja json数组
	 * @param ids id集合
	 * @return
	 */
	public static JSONArray addChecked(JSONArray ja,String ids) {
		JSONArray reja=new JSONArray();
		for(int i = 0; i < ja.size(); i++) {
			reja.add(addChecked(ja.getJSONObject(i),ids));
	    }
		return reja;
	}

	/** 
	 * 去掉json中="null" 的项目
	 * @author G/2018/6/21 14:48
	 * @param jo       
	 */
	public final static JSONObject getClean(JSONObject jo){
		JSONObject rejo = new JSONObject();
		Iterator iterator = jo.keySet().iterator();
		while(iterator.hasNext()){
			String key =(String) iterator.next();
			String value=jo.getString(key);
			if(!value.equals("null")){
				rejo.put(key,value);
			}
		}
		return rejo;
	}

	/**
	 * 使用fastjson 可以快速转换
	 * @param filePath
	 * @return
	 */
	public static com.alibaba.fastjson.JSONObject readJsonObject(String filePath) {
		String s = FuncUtil.readFromFile(filePath);
		return JSON.parseObject(s);
	}

	/**
	 * 使用fastjson 可以快速转换
	 * @param filePath
	 * @return
	 */
	public static com.alibaba.fastjson.JSONArray readJsonArray(String filePath) {
		String s = FuncUtil.readFromFile(filePath);
		return JSON.parseArray(s);
	}


	public static Map<String, Object> jsonStringToMap(String jsonString) {
		Map<String, Object> map = new HashMap<>();
		JSONObject jsonObject = JSONObject.parseObject(jsonString);
		for (Object k : jsonObject.keySet()) {
			Object o = jsonObject.get(k);
			if (o instanceof JSONArray) {
				List list = new ArrayList<>();
				Iterator<Object> it = ((JSONArray) o).iterator();
				while (it.hasNext()) {
					Object obj = it.next();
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
					map.put(k.toString(), (o.toString()));
				} else {
					map.put(k.toString(), o);
				}
			}
		}
		return map;
	}


	public static void main(String[] args) {
		String b="{\"1\":\"2019-07-13 15:23:55\",\"4\":\"2019-07-20 09:41:32\"}";
//
//		JSONObject j = JSONObject.parseObject(a);
//		j.remove("4");
//		LogUtil.print(j);


//		String b="{'a':'a','b':[{'123':'123'},{'234':'234'},{'456':'456'}]}";
//		String b="{'a':'a','b':['123','234','456']}";
		Map<String, Object> map = jsonStringToMap(b);
		LogUtil.print(map);
	}
}
