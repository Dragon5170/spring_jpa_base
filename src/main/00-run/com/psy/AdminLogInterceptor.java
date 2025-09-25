package com.psy;

import com.psy.admin.api.UserDetails;
import com.psy.admin.util.UserContextHolder;
import com.psy.base.ResultUtil;
import com.psy.base.UserOnline;
import com.psy.util.CheckUtil;
import com.psy.util.RespTips;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class AdminLogInterceptor implements HandlerInterceptor {

	@Autowired
	private UserOnline userOnline;
	/**
	 * 预处理
	 */
	@Override
	public boolean preHandle(HttpServletRequest request,
							 HttpServletResponse response,
							 Object handler){

		//判断登录状态
		String path = request.getRequestURI();

		// 排除静态资源
		if (path.matches(".+\\.(js|css|png|jpg|jpeg|gif|ico|svg|png|woff|ttf|map)$")) {
			return true; // 放行
		}


		//通过参数传递token的方式确认会员身份
//		String token = (String) getPara("token");
		//通过header -> Authorization -> Bearer参数传递token的方式确认会员身份
		String token = request.getHeader("Authorization");
		if (token == null || !token.startsWith("Bearer ")) {
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			sendJson(response,ResultUtil.error(RespTips.NO_AUTH.tips));

			return false;
		}
		//去掉Bearer 头部
		token = token.replaceAll("Bearer ","");

		//如果是推出登录请求
		if(path.indexOf("/admin/logout") > -1){
			userOnline.logout(token);
			return true;
		}

		//根据token获取登录用户信息
		UserDetails ud = userOnline.getCurrentUser(token);

		//判断是否可以访问  当前路径
		if(CheckUtil.isEmpty(ud) || !ud.hasRights(path)){
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			sendJson(response,ResultUtil.error(RespTips.NO_AUTH.tips));
			return false;
		}

		// UserContextHolder 是 ThreadLocal 工具类
		UserContextHolder.set(ud);

		if(path.indexOf("/admin/user/info") > -1){
			return true;
		}

		return true;
	}

	/**
	 * 后处理回调方法，实现处理器的后处理（但在渲染视图之前）
	 */
	@Override
	public void postHandle(HttpServletRequest request, HttpServletResponse response,
						   Object handler,ModelAndView modelAndView) throws Exception {
	}

	/**
	 * 整个请求处理完毕回调方法，即在视图渲染完毕时回调
	 */
	@Override
	public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
								Object handler,Exception ex){
		UserContextHolder.clear();
	}

	final void sendJson(HttpServletResponse response,Object json) {
		response.setContentType("text/plain;charset=UTF-8");
		try{
			response.getWriter().write(json.toString());
		}catch (final IOException ex){
			ex.printStackTrace();
		}
	}
}
