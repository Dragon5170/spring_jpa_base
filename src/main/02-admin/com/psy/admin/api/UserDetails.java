/**
 * 
 */
package com.psy.admin.api;

import com.psy.admin.entity.Auth;
import com.psy.admin.entity.User;
import com.psy.admin.util.AccessDecision;
import com.psy.util.DateUtil;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *  @author G/2017年4月24日
 *
 */
@Data
public class UserDetails  implements Serializable {
	  String id;
	  String userName;
	  String nickName;
	  String mobile;
	  String email;
	  String imgUrl="/resource/images/user_icon.png";  //用户头像
	  String passWord;
	  String province;
	  String city;
	  String ipAddress;
	  long time;
	  boolean enabled;  
	  User user;
	 
	 //存放当前用户角色集合
	  Object[] roles;
	 //存放当前用户的访问权限集合
	  List<Auth> auths;
	 //存放当前用户菜单
//	  List menus = new ArrayList();
	
	 public UserDetails(User user,boolean enabled) {  
		 this.id = user.getId();
	     this.userName = user.getUserName();  
	     this.passWord = user.getPassword();
	     this.nickName = user.getNickName();
	     this.mobile = user.getMobile()!=null?user.getMobile():"";
	     this.email = user.getEmail()!=null?user.getEmail():"";
	     this.enabled = enabled;
	     if(user.getImgUrl()!=null){
			 this.imgUrl = user.getImgUrl();
		 }
	     this.user = user;
		 this.time = DateUtil.now().getTime();
	 }

	 public void updateUserInfo(String nickName,String mobile,String imgUrl) {
		this.nickName = nickName;
		this.mobile = mobile;
		if(imgUrl!=null){
			this.imgUrl = imgUrl;
		}

		this.user.setNickName(nickName);
		this.user.setMobile(mobile);
		this.user.setImgUrl(imgUrl);
	 }


	/**
	 * 判断是否有访问权限
	 * @author G/2017年4月26日 下午4:26:30
	 * @param path
	 * @return
	 */
	public boolean hasRights(String path) {
		boolean f=false;
		if(null==path){
			return f;
		}
		//获取该资源的最小的访问权限及重要度
		Map ar= AccessDecision.getMatchLength(path);
		//获取当前用户对该资源的访问权限及重要度
		Map mr=getMatchLength(path);
		//如果匹配度一样则有访问权
		if(mr.get("l").equals(ar.get("l"))){
			f=true;
		}else if(Integer.parseInt(mr.get("v").toString())>Integer.parseInt(ar.get("v").toString())){//如果匹配的长度小于？？
			//如果匹配度小但是级别高,也可以获得访问权
			f=true;
		}
		return f;
	}
	
	/**
	 * 判断资源与权限匹配程度以及重要度
	 * 此链接在当前用户拥有的资源中可以匹配到的最大长度
	 * @author G/2017年4月26日 下午4:26:49
	 * @param path
	 * @return l等于匹配度，v等于重要程度
	 */
	public Map getMatchLength(String path){
		Map r=new HashMap();
		Integer l=0,v=0;

		for(Auth auth:this.auths){
			//如果包含*
			if(auth.getValue().indexOf("*")>0){
				//把多个*变成一个*
				auth.setValue(auth.getValue().replaceAll("\\*+","*"));
			}else{
				auth.setValue(auth.getValue()+"*");
			}
			//如果包含*
			Pattern p = Pattern.compile(auth.getValue());
			Matcher  m = p.matcher(path+"@");
			if(m.find() && m.end()>l){
				l=m.end();
				v=auth.getSort();
			}
		}
		//匹配长度
		r.put("l",l);
		//重要度
		r.put("v",v);
		return r;
	}


	/**
	 * "success":true,"userName":"admin","name":"李强","role":"ROLE_ADMIN"
	 * @author G_2017年12月23日 下午1:26:47
	 * @return
	 */
	public Map getJson() {
		Map jo = new HashMap();
		jo.put("id",this.id);
		jo.put("userName",this.userName);
		jo.put("loginTime",DateUtil.yearMonthDayTime());
		jo.put("nickName", this.nickName);
		jo.put("mobile", this.mobile);
		jo.put("email", this.email);
		jo.put("imgUrl", this.imgUrl);
		jo.put("roles",this.roles);
		return jo;
	}

	/**
	 * 获取一个实例
	 * @author G/2018/6/11 18:03
	 * @param User
	 * @param auths
	 */
/*	public final static UserDetails getInstance(User User,List<Auth> auths){
		//生成在线会员类
		UserDetails ud = new UserDetails(User,true);
		//会员角色
//		ud.setRoles(User.getRolesJson());
		//把会员的访问权限添加到
		ud.setAuths(auths);
		return ud;
	}*/
	
}
